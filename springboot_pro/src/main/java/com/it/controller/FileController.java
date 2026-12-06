package com.it.controller;

import cn.hutool.core.io.FileUtil;
import com.it.common.Result;
import com.it.common.UploadValidator;
import com.it.exception.CustomException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件相关的接口
 */

@RestController
@RequestMapping("/files")
public class FileController {
    // System.getProperty("user.dir") 获取到当前这个项目的根路径
    //文件上传的目录路径
    private static final String filepath = System.getProperty("user.dir")+"/files/";

    /** 拼在图片地址前面的前缀，换端口/换域名时改配置就行，不用改代码 */
    @Value("${file.base-url:http://localhost:9090}")
    private String baseUrl;

    @PostMapping("/upload")
    public Result upload(MultipartFile file){  //以文件流的形式接收前端发送过来的文件
        String fileName = save(file);
        // 返回一个网络连接   http://localhost:9090/files/download/xxx.jpg
        return Result.success(baseUrl + "/files/download/" + fileName);
    }

    /**
     * 文件下载
     */
    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response){
        // 防止目录穿越：文件名里不允许出现路径分隔符和 ..
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            throw new CustomException("500", "非法的文件名");
        }
        File target = new File(filepath, fileName);
        if (!target.exists() || !target.isFile()) {
            throw new CustomException("500", "文件不存在");
        }
        try {
            response.addHeader("Content-Disposition","attachment;filename="+ URLEncoder.encode(fileName, StandardCharsets.UTF_8));
            response.setContentType("application/octet-stream");
            OutputStream os = response.getOutputStream();
            byte[] bytes =  FileUtil.readBytes(target);
            os.write(bytes);
            os.flush(); //刷新
            os.close();//关闭
        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException("500","文件下载失败");
        }

    }

    @PostMapping("/wang/upload")
    public Map<String,Object> wangEditorUpload(MultipartFile file){
        //wangEditor上传图片成功后，需要返回的参数
        Map<String,Object> resMap = new HashMap<>();
        try {
            String fileName = save(file);
            List<Map<String,Object>> list = new ArrayList<>();
            Map<String,Object> urlMap = new HashMap<>();
            urlMap.put("url", baseUrl + "/files/download/" + fileName);
            list.add(urlMap);
            resMap.put("errno",0);
            resMap.put("data",list);
        } catch (CustomException e) {
            // wangEditor 只认 errno != 0 表示失败，并把 message 提示给用户
            resMap.put("errno",1);
            resMap.put("message", e.getMsg());
        }
        return resMap;
    }

    /**
     * 校验 + 落盘，返回实际保存的文件名。两个上传接口共用这一段。
     */
    private String save(MultipartFile file){
        // 大小与真实类型校验，不通过直接抛业务异常
        String ext = UploadValidator.check(file);
        if(!FileUtil.isDirectory(filepath)){ //如果目录不存在，需要创建目录
            FileUtil.mkdir(filepath);
        }
        // 时间戳防重名；原始名已做安全过滤，扩展名以文件头识别结果为准
        String fileName = System.currentTimeMillis() +"_" + UploadValidator.safeName(file.getOriginalFilename(), ext);
        try {
            FileUtil.writeBytes(file.getBytes(), filepath + fileName);
        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException("500","文件上传失败");
        }
        return fileName;
    }
}
