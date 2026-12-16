package com.it.common;

import cn.hutool.core.util.StrUtil;
import cn.hutool.dfa.WordTree;
import com.it.exception.CustomException;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 文章内容安全检查
 * <p>
 * 两层：
 * 1. 敏感词：用 Hutool 的 DFA（WordTree）匹配标题、简介和正文，命中直接拒绝投稿；
 *    词库放在 classpath:sensitive-words.txt，匹配前统一去掉空白/标点并转小写，简单变形也能拦到。
 * 2. 联系方式/外链：正则识别手机号、微信号、QQ、邮箱、网址。这类内容不硬拦，
 *    只返回提示给作者，同时写入文章 risk_tip，管理员审核列表里会看到“风险”标记，重点看一眼。
 * <p>
 * 为什么联系方式只提示不拦截：内网文章里正常引用网址、留联系方式通知的情形是存在的，
 * 一刀切拒绝会误伤；提示 + 管理员复核更合适。
 */
@Component
public class ContentSafetyChecker {

    private static final Logger log = LoggerFactory.getLogger(ContentSafetyChecker.class);

    private static final String WORD_FILE = "sensitive-words.txt";

    /** 手机号：可选 +86/0086 前缀，允许 138-1234-5678 / 138 1234 5678 这类分隔 */
    private static final Pattern PHONE = Pattern.compile(
            "(?<![\\d+])(?:(?:\\+|00)86[\\s-]?)?1[3-9]\\d[\\s-]?\\d{4}[\\s-]?\\d{4}(?!\\d)");

    /** 微信号：微信/威信/vx/weixin/wechat/wx + 6~20 位字母开头的账号 */
    private static final Pattern WECHAT = Pattern.compile(
            "(?i)(?:微信|威信|薇信|v信|vx|weixin|wechat|wx)\\s*[:：号]?\\s*[a-zA-Z][-_a-zA-Z0-9]{5,19}");

    /** “加微信/私聊QQ”这类引流话术，没写具体账号也提示 */
    private static final Pattern ADD_CONTACT = Pattern.compile(
            "(?i)(?:加|添加|联系|私聊|咨询|扫码)\\s*(?:微信|威信|vx|v信|qq|扣扣)");

    /** QQ 号：QQ/扣扣 + 5~11 位数字 */
    private static final Pattern QQ = Pattern.compile(
            "(?i)(?:qq|扣扣)\\s*[:：号]?\\s*[1-9]\\d{4,10}");

    private static final Pattern EMAIL = Pattern.compile(
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    /** 网址：http(s):// 或 www. 开头，或者常见后缀的裸域名（邮箱里的域名不算） */
    private static final Pattern URL = Pattern.compile(
            "(?i)(?:https?://|www\\.)\\S+|(?<![@\\w.-])[a-z0-9-]+\\.(?:com|cn|net|org|top|xyz|vip|cc|io|me)(?![a-z0-9])");

    private final WordTree wordTree = new WordTree();

    private final Map<String, String> wordCategory = new HashMap<>();

    @PostConstruct
    public void init() {
        ClassPathResource resource = new ClassPathResource(WORD_FILE);
        if (!resource.exists()) {
            log.warn("未找到敏感词文件 {}，敏感词检测不生效", WORD_FILE);
            return;
        }
        int count = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|", 2);
                if (parts.length < 2) {
                    continue;
                }
                String category = parts[0].trim();
                String word = normalize(parts[1]);
                if (word.isEmpty()) {
                    continue;
                }
                wordTree.addWord(word);
                wordCategory.put(word, category);
                count++;
            }
        } catch (Exception e) {
            log.error("加载敏感词库失败：{}", e.getMessage());
        }
        log.info("敏感词库加载完成，共 {} 个词", count);
    }

    /**
     * 敏感词检测：任一文本命中就直接拒绝投稿
     */
    public void checkSensitive(String... texts) {
        String joined = join(texts);
        if (StrUtil.isBlank(joined)) {
            return;
        }
        List<String> found = wordTree.matchAll(normalize(joined));
        if (found == null || found.isEmpty()) {
            return;
        }
        Set<String> unique = new LinkedHashSet<>(found);
        List<String> words = new ArrayList<>(unique);
        if (words.size() > 5) {
            words = words.subList(0, 5);
        }
        Set<String> categories = new LinkedHashSet<>();
        for (String w : words) {
            categories.add(wordCategory.getOrDefault(w, "敏感"));
        }
        throw new CustomException("500",
                "内容包含敏感词（" + String.join("/", categories) + "）：" + String.join("、", words) + "，请修改后再提交");
    }

    /**
     * 联系方式 / 外链检测：只提示不拦截，未命中返回 null
     */
    public String detectContact(String... texts) {
        String text = join(texts);
        if (StrUtil.isBlank(text)) {
            return null;
        }
        Set<String> hits = new LinkedHashSet<>();
        if (PHONE.matcher(text).find()) {
            hits.add("手机号");
        }
        if (WECHAT.matcher(text).find() || ADD_CONTACT.matcher(text).find()) {
            hits.add("微信号");
        }
        if (QQ.matcher(text).find()) {
            hits.add("QQ号");
        }
        if (EMAIL.matcher(text).find()) {
            hits.add("邮箱");
        }
        if (URL.matcher(text).find()) {
            hits.add("网址");
        }
        if (hits.isEmpty()) {
            return null;
        }
        return "内容中检测到疑似" + String.join("、", hits)
                + "，请确认不含联系方式或外部链接，管理员将重点审核";
    }

    private static String join(String... texts) {
        StringBuilder sb = new StringBuilder();
        if (texts != null) {
            for (String t : texts) {
                if (StrUtil.isNotBlank(t)) {
                    if (sb.length() > 0) {
                        sb.append('\n');
                    }
                    sb.append(t);
                }
            }
        }
        return sb.toString();
    }

    /** 与重复投稿检测同一套归一化：只保留文字和数字、转小写，去掉空格标点等干扰 */
    private static String normalize(String s) {
        return s == null ? "" : s.replaceAll("[^\\p{L}\\p{N}]", "").toLowerCase();
    }
}
