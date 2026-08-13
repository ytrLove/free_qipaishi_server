package com.qipaishi.dto;

import lombok.Data;

@Data
public class LoginDTO {

    private Long userId;
    private String accessToken;
    private Long id;
    private String nickname;
    private String avatar;
    private String mobile;
}
