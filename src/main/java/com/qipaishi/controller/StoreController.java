package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.service.FileService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/member/store")
@RequiredArgsConstructor
public class StoreController {

    private final FileService fileService;

    @PostMapping("/uploadImg")
    public R<String> uploadImg(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        return R.ok(fileService.uploadImage(file, request));
    }
}
