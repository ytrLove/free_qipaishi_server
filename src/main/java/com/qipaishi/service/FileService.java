package com.qipaishi.service;

import cn.hutool.core.util.IdUtil;
import com.qipaishi.common.BizException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    private static final Set<String> IMAGE_TYPES = Set.of("jpg", "jpeg", "png", "gif", "webp", "bmp");

    @Value("${qipaishi.upload-dir}")
    private String uploadDir;

    public String uploadImage(MultipartFile file, HttpServletRequest request) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要上传的图片");
        }
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf(".") + 1).toLowerCase();
        }
        if (!IMAGE_TYPES.contains(ext)) {
            throw new BizException("仅支持图片格式上传");
        }
        String name = IdUtil.fastSimpleUUID() + "." + ext;
        String dir = uploadDir.endsWith("/") || uploadDir.endsWith("\\") ? uploadDir : uploadDir + File.separator;
        File target = new File(dir + name);
        if (!target.getParentFile().exists() && !target.getParentFile().mkdirs()) {
            throw new BizException("上传目录创建失败");
        }
        try {
            file.transferTo(target.getAbsoluteFile());
        } catch (IOException e) {
            log.error("图片保存失败", e);
            throw new BizException("图片保存失败");
        }
        String scheme = request.getScheme();
        String host = request.getServerName();
        int port = request.getServerPort();
        String base = scheme + "://" + host + (port == 80 || port == 443 ? "" : ":" + port);
        return base + "/upload/" + name;
    }
}
