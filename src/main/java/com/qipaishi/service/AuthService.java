package com.qipaishi.service;

import cn.hutool.crypto.digest.MD5;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qipaishi.common.BizException;
import com.qipaishi.common.JwtUtil;
import com.qipaishi.common.TenantContext;
import com.qipaishi.dto.LoginDTO;
import com.qipaishi.entity.Member;
import com.qipaishi.mapper.MemberMapper;
import com.qipaishi.vo.PasswordLoginVO;
import com.qipaishi.vo.WxLoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final MemberMapper memberMapper;
    private final JwtUtil jwtUtil;
    private final WechatService wechatService;

    public LoginDTO wxMiniAppLogin(WxLoginVO vo) {
        String openid = wechatService.resolveOpenid(vo.getLoginCode());
        String mobile = wechatService.resolveMobile(vo.getPhoneCode(), vo.getLoginCode());
        Member member = memberMapper.selectOne(new LambdaQueryWrapper<Member>()
                .eq(Member::getOpenid, openid));
        if (member == null) {
            member = memberMapper.selectOne(new LambdaQueryWrapper<Member>()
                    .eq(Member::getMobile, mobile));
            if (member != null) {
                member.setOpenid(openid);
                memberMapper.updateById(member);
            }
        }
        if (member == null) {
            member = new Member();
            member.setTenantId(TenantContext.get());
            member.setOpenid(openid);
            member.setMobile(mobile);
            member.setNickname("微信用户" + mobile.substring(7));
            member.setStatus(1);
            memberMapper.insert(member);
        }
        return buildLoginDTO(member);
    }

    public LoginDTO passwordLogin(PasswordLoginVO vo) {
        Member member = memberMapper.selectOne(new LambdaQueryWrapper<Member>()
                .eq(Member::getMobile, vo.getMobile()));
        if (member == null || !MD5.create().digestHex(vo.getPassword()).equalsIgnoreCase(member.getPassword())) {
            throw new BizException("手机号或密码错误");
        }
        return buildLoginDTO(member);
    }

    private LoginDTO buildLoginDTO(Member member) {
        LoginDTO dto = new LoginDTO();
        dto.setUserId(member.getId());
        dto.setId(member.getId());
        int userType = member.getUserType() == null ? 11 : member.getUserType();
        dto.setAccessToken(jwtUtil.createToken(member.getId(), member.getTenantId(), userType));
        dto.setNickname(member.getNickname());
        dto.setAvatar(member.getAvatar());
        dto.setMobile(member.getMobile());
        return dto;
    }
}
