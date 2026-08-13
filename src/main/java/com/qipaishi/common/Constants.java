package com.qipaishi.common;

public interface Constants {

    interface OrderStatus {
        int PAID_NOT_START = 0;
        int USING = 1;
        int FINISHED = 2;
        int CANCELED = 3;
        int WAIT_PAY = 4;
        int REFUNDED = 5;
    }

    interface PayType {
        int WX = 1;
        int BALANCE = 2;
        int GROUP = 3;
        int PKG = 4;
        int CARD = 5;
    }

    interface RoomStatus {
        int DISABLED = 0;
        int IDLE = 1;
        int NEED_CLEAN = 2;
        int USING = 3;
        int RESERVED = 4;
    }

    interface RoomClass {
        int QIPAI = 0;
        int TAIQIU = 1;
        int ZIXI = 2;
    }

    interface BillType {
        int RECHARGE = 1;
        int CONSUME = 2;
        int GIFT = 3;
        int REFUND = 4;
    }
}
