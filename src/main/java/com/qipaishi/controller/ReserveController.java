package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.entity.ReserveRule;
import com.qipaishi.service.ReserveRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reserve")
@RequiredArgsConstructor
public class ReserveController {

    private final ReserveRuleService reserveRuleService;

    @PostMapping("/push/rule")
    public R<ReserveRule> pushRule(@RequestBody ReserveRule rule) {
        return R.ok(reserveRuleService.saveRule(rule));
    }
}
