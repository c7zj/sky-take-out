package com.sky.controller.admin;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.properties.UploadProperties;
import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 管理端通用接口。
 *
 * <p>所在层次：Controller。当前提供图片上传能力，供菜品、套餐等表单使用。
 * 前端 el-upload 的 action 是 /api/common/upload，经 nginx 改写成
 * /admin/common/upload。</p>
 *
 * <p>上传流程：
 * <ol>
 *   <li>校验文件非空、大小不超过 2M、扩展名只能是 jpg/jpeg/png；</li>
 *   <li>用 UUID 生成新文件名，避免中文名和重名问题；</li>
 *   <li>写入 sky.upload.path 配置的本地目录；</li>
 *   <li>返回 sky.upload.base-url + /uploads/文件名，前端把该 URL 存入 image 字段。</li>
 * </ol>
 * </p>
 *
 * <p>注意：本地存储仅用于开发联调，生产环境应改用 OSS；
 * 上传接口位于 /admin/** 下，需要携带 token。</p>
 */
@RestController // @Controller + @ResponseBody：方法返回值自动序列化为 JSON
@RequestMapping("/admin/common") // 请求路径映射：类级别定义统一前缀
@Api(tags = "通用接口") // Swagger 文档分组（标注在 Controller 上）
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class CommonController {

    /** 前端限制 2M，后端保持一致 */
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;

    /** 只允许的图片扩展名 */
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png");

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private UploadProperties uploadProperties;

    /**
     * 上传图片，返回可以直接访问的图片 URL
     */
    @PostMapping("/upload") // POST 请求映射（@RequestMapping 的简写）
    @ApiOperation("文件上传") // Swagger 文档中的接口说明
    public Result<String> upload(@RequestParam("file") MultipartFile file) { // 从请求参数（查询串 / 表单）中提取参数
        if (file == null || file.isEmpty()) {
            throw new BaseException(MessageConstant.UPLOAD_FILE_EMPTY);
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BaseException(MessageConstant.UPLOAD_FILE_TOO_LARGE);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BaseException(MessageConstant.UPLOAD_FILE_TYPE_ERROR);
        }

        String filename = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path uploadDir = Paths.get(uploadProperties.getPath()).toAbsolutePath().normalize();
        Path target = uploadDir.resolve(filename).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new BaseException(MessageConstant.UPLOAD_FAILED);
        }

        try {
            Files.createDirectories(uploadDir);
            file.transferTo(target.toFile());
        } catch (IOException ex) {
            log.error("文件上传失败：{}", ex.getMessage(), ex);
            throw new BaseException(MessageConstant.UPLOAD_FAILED);
        }

        String url = uploadProperties.getBaseUrl() + "/uploads/" + filename;
        log.info("图片上传成功：{} -> {}", originalFilename, url);
        return Result.success(url);
    }

    /**
     * 取小写扩展名；没有扩展名时返回空字符串
     */
    private String getExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int index = filename.lastIndexOf('.');
        if (index < 0 || index == filename.length() - 1) {
            return "";
        }
        return filename.substring(index + 1).toLowerCase(Locale.ROOT);
    }
}
