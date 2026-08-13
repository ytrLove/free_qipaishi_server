package com.qipaishi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class WechatService {

    @Value("${qipaishi.wechat.mock:true}")
    private boolean mock;

    @Value("${qipaishi.wechat.appid:}")
    private String appid;

    @Value("${qipaishi.wechat.secret:}")
    private String secret;

    public String resolveMobile(String phoneCode, String loginCode) {
        if (mock) {
            return "13700000001";
        }
        throw new com.qipaishi.common.BizException("真实微信手机号解密尚未配置，请在 application.yml 中关闭 wechat.mock 并接入微信服务端接口");
    }

    public String resolveOpenid(String loginCode) {
        if (mock) {
            String seed = loginCode == null ? "default" : loginCode;
            return "mock-openid-" + seed.hashCode();
        }
        throw new com.qipaishi.common.BizException("真实微信登录尚未配置，请接入微信 code2session 接口");
    }
}
