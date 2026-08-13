package com.qipaishi.service.hardware;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
public class MockHardwareService implements HardwareService {

    @Override
    public void openRoomDoor(Long roomId) {
        log.info("[Mock硬件] 打开房间门 roomId={}", roomId);
    }

    @Override
    public void openStoreDoor(Long storeId) {
        log.info("[Mock硬件] 打开门店大门 storeId={}", storeId);
    }

    @Override
    public String getLockPwd(Long roomId) {
        String pwd = String.valueOf(100000 + ThreadLocalRandom.current().nextInt(900000));
        log.info("[Mock硬件] 获取一次性开门密码 roomId={} pwd={}", roomId, pwd);
        return pwd;
    }

    @Override
    public void controlKT(Long roomId, Integer cmd) {
        log.info("[Mock硬件] 空调控制 roomId={} cmd={}", roomId, cmd);
    }
}
