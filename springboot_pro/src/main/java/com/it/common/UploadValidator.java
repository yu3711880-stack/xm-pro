package com.it.common;

import cn.hutool.core.util.StrUtil;
import com.it.exception.CustomException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * 上传文件校验：大小 + 真实文件类型。
 * <p>
 * 只看扩展名是不够的（把 virus.exe 改名成 a.png 就能过），
 * 这里读文件头来判断真实格式，扩展名一律以文件头为准。
 */
public class UploadValidator {

    /** 单文件最大 5MB */
    public static final long MAX_SIZE = 5 * 1024 * 1024L;

    private UploadValidator() {
    }

    /**
     * 校验通过返回规范化后的扩展名（按文件头判断，如 png/jpg），
     * 不通过则抛业务异常，由全局异常处理器转成 {code:"500", msg:"..."}。
     */
    public static String check(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CustomException("500", "请选择要上传的文件");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new CustomException("500", "图片大小不能超过 5MB");
        }
        String ext = detectImageType(file);
        if (ext == null) {
            throw new CustomException("500", "只支持 jpg / png / gif / bmp / webp 格式的图片");
        }
        return ext;
    }

    /**
     * 读文件头判断真实图片类型，识别不出返回 null。
     * 扩展名可以随便改，文件头改不了。
     */
    private static String detectImageType(MultipartFile file) {
        byte[] head = new byte[12];
        int len;
        try (InputStream in = file.getInputStream()) {
            len = in.read(head);
        } catch (IOException e) {
            throw new CustomException("500", "文件读取失败");
        }
        if (len < 4) {
            return null;
        }
        // PNG：89 50 4E 47 0D 0A 1A 0A
        if ((head[0] & 0xFF) == 0x89 && head[1] == 0x50 && head[2] == 0x4E && head[3] == 0x47) {
            return "png";
        }
        // JPEG：FF D8 FF
        if ((head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        // GIF：GIF87a / GIF89a
        if (head[0] == 'G' && head[1] == 'I' && head[2] == 'F' && head[3] == '8') {
            return "gif";
        }
        // BMP：42 4D
        if (head[0] == 'B' && head[1] == 'M') {
            return "bmp";
        }
        // WEBP：RIFF....WEBP
        if (len >= 12 && head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F'
                && head[8] == 'W' && head[9] == 'E' && head[10] == 'B' && head[11] == 'P') {
            return "webp";
        }
        return null;
    }

    /**
     * 生成安全的落盘文件名：
     * 1. 去掉浏览器可能带上的路径；
     * 2. 去掉原来（可能是伪造的）扩展名，统一换成真实类型；
     * 3. 过滤路径分隔符等特殊字符，防止拼出 ../ 这种路径。
     */
    public static String safeName(String originalFilename, String ext) {
        String name = StrUtil.blankToDefault(originalFilename, "file").trim();
        // 有些浏览器会把完整路径一起传上来，只取最后一段
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        // 去掉原有扩展名，以文件头识别出的类型为准
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            name = name.substring(0, dot);
        }
        // 过滤路径分隔符与控制字符
        name = name.replaceAll("[\\\\/:*?\"<>|\\r\\n\\t]", "_").trim();
        if (StrUtil.isBlank(name) || ".".equals(name) || "..".equals(name)) {
            name = "file";
        }
        if (name.length() > 80) {
            name = name.substring(0, 80);
        }
        return name + "." + ext;
    }
}
