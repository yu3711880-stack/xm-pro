package com.it.common;

import cn.hutool.core.util.StrUtil;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 富文本白名单清洗（防存储型 XSS）
 * <p>
 * 背景：文章正文是 wangEditor 产出的 HTML，前端用 v-html 渲染，等价于直接设置 innerHTML。
 * 如果正文里混进 &lt;img src=x onerror="..."&gt; 这类内容，就会在“查看的人”的浏览器里执行脚本
 * （员工投稿 → 管理员审核时中招 → 管理员的 Token 被读走）。
 * <p>
 * 思路：只在**写入**时清洗一次（投稿、改稿），库里存的永远是干净内容，读的时候不用再管。
 * 做法是白名单：只保留排版的标签和属性，不在名单里的一律删掉，所以不需要去追哪些写法危险。
 * <p>
 * 注意：白名单天然不含 on* 事件属性、&lt;script&gt;、&lt;iframe&gt;，这是它比“黑名单过滤”可靠的地方。
 */
@Component
public class HtmlSanitizer {

    /** 允许保留的标签与属性：只留排版，能执行脚本的一概不在名单里 */
    private static final Safelist SAFELIST = buildSafelist();

    /** 允许保留的内联样式属性（wangEditor 主要靠 text-align 之类的 style 排版） */
    private static final Set<String> SAFE_STYLES = new HashSet<>(Arrays.asList(
            "text-align", "text-indent", "line-height", "letter-spacing", "word-spacing",
            "font-size", "font-family", "font-weight", "font-style",
            "color", "background-color",
            "margin", "margin-top", "margin-bottom", "margin-left", "margin-right",
            "padding", "padding-left", "padding-right",
            "list-style-type", "list-style-position",
            "width", "height", "max-width",
            "border", "border-width", "border-style", "border-color", "border-collapse"
    ));

    /** 样式值里出现这些片段就整条丢弃：url() 能把数据往外带，expression/behavior 是老 IE 的执行入口 */
    private static final String[] DANGEROUS_STYLE_VALUE = {
            "url(", "expression(", "javascript:", "vbscript:", "@import", "behavior:", "\\"
    };

    private static Safelist buildSafelist() {
        return Safelist.relaxed()
                // relaxed 已含 p/div/span/a/img/table/ul/ol/li/h1~h6 等常规排版标签，这里补上编辑器常用的几个
                .addTags("h1", "h2", "h3", "h4", "h5", "h6",
                        "figure", "figcaption", "hr", "s", "del", "ins", "mark", "video")
                // 全局允许 style，但下面会在 cleanStyle 里逐条过滤 CSS 声明
                .addAttributes(":all", "style", "class")
                .addAttributes("a", "target", "rel")
                .addAttributes("td", "colspan", "rowspan")
                .addAttributes("th", "colspan", "rowspan")
                .addAttributes("table", "border", "cellpadding", "cellspacing")
                .addAttributes("img", "width", "height", "alt", "src")
                .addAttributes("video", "src", "controls", "width", "height", "poster")
                // 链接必须限定协议：a href="javascript:..." 点一下就会执行
                .addProtocols("a", "href", "http", "https", "mailto", "tel")
                .addProtocols("img", "src", "http", "https")
                .addProtocols("video", "src", "http", "https")
                .addProtocols("video", "poster", "http", "https");
    }

    /**
     * 清洗一段富文本 HTML，返回可以安全交给 v-html 的内容
     *
     * @param html 原始 HTML，可为空
     * @return 清洗后的 HTML；入参为空时原样返回
     */
    public String clean(String html) {
        if (StrUtil.isBlank(html)) {
            return html;
        }
        String safe = Jsoup.clean(html, "", SAFELIST, new Document.OutputSettings().prettyPrint(false));
        return cleanStyle(safe);
    }

    /**
     * jsoup 不解析 CSS 内容，style 里仍可能塞 url(...) 之类的东西，
     * 所以再对每条内联样式做一次“属性名 + 值特征”的双重过滤。
     */
    private String cleanStyle(String html) {
        if (!html.contains("style=")) {
            return html;
        }
        Document doc = Jsoup.parseBodyFragment(html);
        doc.outputSettings().prettyPrint(false);
        for (Element el : doc.select("[style]")) {
            String kept = filterDeclarations(el.attr("style"));
            if (kept.isEmpty()) {
                el.removeAttr("style");
            } else {
                el.attr("style", kept);
            }
        }
        return doc.body().html();
    }

    private String filterDeclarations(String style) {
        List<String> kept = new ArrayList<>();
        for (String declaration : style.split(";")) {
            int colon = declaration.indexOf(':');
            if (colon <= 0) {
                continue;
            }
            String name = declaration.substring(0, colon).trim().toLowerCase();
            String value = declaration.substring(colon + 1).trim();
            if (!SAFE_STYLES.contains(name) || value.isEmpty() || value.length() > 120) {
                continue;
            }
            String compact = value.toLowerCase().replace(" ", "");
            boolean dangerous = false;
            for (String evil : DANGEROUS_STYLE_VALUE) {
                if (compact.contains(evil)) {
                    dangerous = true;
                    break;
                }
            }
            if (!dangerous) {
                kept.add(name + ": " + value);
            }
        }
        return String.join("; ", kept);
    }
}
