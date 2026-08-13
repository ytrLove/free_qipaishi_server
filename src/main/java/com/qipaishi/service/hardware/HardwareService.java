package com.qipaishi.service.hardware;

public interface HardwareService {

    void openRoomDoor(Long roomId);

    void openStoreDoor(Long storeId);

    String getLockPwd(Long roomId);

    void controlKT(Long roomId, Integer cmd);
}
