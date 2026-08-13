package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.LoginDTO;
import com.qipaishi.service.AuthService;
import com.qipaishi.vo.PasswordLoginVO;
import com.qipaishi.vo.WxLoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/member/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/weixin-mini-app-login")
    public R<LoginDTO> wxLogin(@RequestBody WxLoginVO vo) {
        return R.ok(authService.wxMiniAppLogin(vo));
    }

    @PostMapping("/login")
    public R<LoginDTO> login(@RequestBody PasswordLoginVO vo) {
        return R.ok(authService.passwordLogin(vo));
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        return R.ok();
    }
}
