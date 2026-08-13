package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qipaishi.common.BizException;
import com.qipaishi.common.Constants;
import com.qipaishi.common.MoneyUtil;
import com.qipaishi.common.TenantContext;
import com.qipaishi.common.UserContext;
import com.qipaishi.dto.DiscountRuleDTO;
import com.qipaishi.dto.KeyValueDTO;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.dto.RoomDTO;
import com.qipaishi.entity.ClearOrder;
import com.qipaishi.entity.Device;
import com.qipaishi.entity.DiscountRule;
import com.qipaishi.entity.FaceBlacklist;
import com.qipaishi.entity.FaceRecord;
import com.qipaishi.entity.Member;
import com.qipaishi.entity.Room;
import com.qipaishi.entity.RoomOrder;
import com.qipaishi.entity.Store;
import com.qipaishi.entity.StoreSound;
import com.qipaishi.mapper.ClearOrderMapper;
import com.qipaishi.mapper.DeviceMapper;
import com.qipaishi.mapper.DiscountRuleMapper;
import com.qipaishi.mapper.FaceBlacklistMapper;
import com.qipaishi.mapper.FaceRecordMapper;
import com.qipaishi.mapper.MemberMapper;
import com.qipaishi.mapper.RoomMapper;
import com.qipaishi.mapper.RoomOrderMapper;
import com.qipaishi.mapper.StoreMapper;
import com.qipaishi.mapper.StoreSoundMapper;
import com.qipaishi.service.hardware.HardwareService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StoreAdminService {

    private final StoreMapper storeMapper;
    private final RoomMapper roomMapper;
    private final RoomOrderMapper roomOrderMapper;
    private final DiscountRuleMapper discountRuleMapper;
    private final StoreSoundMapper storeSoundMapper;
    private final DeviceMapper deviceMapper;
    private final FaceBlacklistMapper faceBlacklistMapper;
    private final FaceRecordMapper faceRecordMapper;
    private final ClearOrderMapper clearOrderMapper;
    private final MemberMapper memberMapper;
    private final HardwareService hardwareService;
    private final AdminPermissionService permissionService;

    public List<KeyValueDTO> getMyStoreList() {
        permissionService.requireAdmin();
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<Store>().orderByAsc(Store::getId);
        List<Long> storeIds = permissionService.myStoreIds();
        if (storeIds != null) {
            wrapper.in(Store::getId, storeIds);
        }
        return storeMapper.selectList(wrapper).stream()
                .map(s -> new KeyValueDTO(s.getStoreName(), s.getId()))
                .collect(Collectors.toList());
    }

    public PageDTO<Store> getPageList(Integer pageNo, Integer pageSize, String name) {
        permissionService.requireAdmin();
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isBlank()) {
            wrapper.like(Store::getStoreName, name);
        }
        List<Long> storeIds = permissionService.myStoreIds();
        if (storeIds != null) {
            wrapper.in(Store::getId, storeIds);
        }
        wrapper.orderByDesc(Store::getId);
        Page<Store> page = storeMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        return new PageDTO<>(page.getRecords(), page.getTotal());
    }

    public Store getDetail(Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        Store store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new BizException("门店不存在");
        }
        return store;
    }

    @Transactional
    public void save(Store store) {
        permissionService.requireAdmin();
        if (store.getId() == null) {
            permissionService.requireSuperAdmin();
            store.setTenantId(TenantContext.get());
            if (store.getStatus() == null) {
                store.setStatus(1);
            }
            storeMapper.insert(store);
        } else {
            permissionService.checkStoreAccess(store.getId());
            storeMapper.updateById(store);
        }
    }

    public List<RoomDTO> getRoomInfoList(Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        List<Room> rooms = roomMapper.selectList(new LambdaQueryWrapper<Room>()
                .eq(Room::getStoreId, storeId).orderByAsc(Room::getSortId));
        List<Long> roomIds = rooms.stream().map(Room::getId).toList();
        Map<Long, List<RoomOrder>> byRoom = roomIds.isEmpty() ? Map.of()
                : roomOrderMapper.selectList(new LambdaQueryWrapper<RoomOrder>()
                        .in(RoomOrder::getRoomId, roomIds)
                        .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START, Constants.OrderStatus.USING)
                        .ge(RoomOrder::getEndTime, LocalDateTime.now())
                        .orderByAsc(RoomOrder::getStartTime))
                .stream().collect(Collectors.groupingBy(RoomOrder::getRoomId));
        return rooms.stream().map(r -> {
            RoomDTO dto = toRoomDTO(r);
            List<RoomOrder> orders = byRoom.getOrDefault(r.getId(), List.of());
            if (r.getStatus() == Constants.RoomStatus.DISABLED) {
                dto.setStatus(Constants.RoomStatus.DISABLED);
            } else if (!orders.isEmpty()) {
                RoomOrder first = orders.get(0);
                if (!first.getStartTime().isAfter(LocalDateTime.now())) {
                    dto.setStatus(Constants.RoomStatus.USING);
                } else {
                    dto.setStatus(Constants.RoomStatus.RESERVED);
                }
                dto.setStartTime(first.getStartTime());
                dto.setEndTime(first.getEndTime());
            }
            return dto;
        }).collect(Collectors.toList());
    }

    public List<KeyValueDTO> getRoomDropdown(Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        return roomMapper.selectList(new LambdaQueryWrapper<Room>()
                        .eq(Room::getStoreId, storeId).orderByAsc(Room::getSortId))
                .stream().map(r -> new KeyValueDTO(r.getRoomName(), r.getId()))
                .collect(Collectors.toList());
    }

    public RoomDTO getRoomDetail(Long roomId) {
        permissionService.requireAdmin();
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new BizException("房间不存在");
        }
        permissionService.checkStoreAccess(room.getStoreId());
        return toRoomDTO(room);
    }

    @Transactional
    public void saveRoomDetail(Room room) {
        permissionService.requireAdmin();
        if (room.getId() == null) {
            if (room.getStoreId() == null) {
                throw new BizException("请选择门店");
            }
            permissionService.checkStoreAccess(room.getStoreId());
            room.setTenantId(TenantContext.get());
            if (room.getStatus() == null) {
                room.setStatus(1);
            }
            roomMapper.insert(room);
        } else {
            Room old = roomMapper.selectById(room.getId());
            if (old == null) {
                throw new BizException("房间不存在");
            }
            permissionService.checkStoreAccess(old.getStoreId());
            roomMapper.updateById(room);
        }
    }

    @Transactional
    public void deleteRoomInfo(Long roomId) {
        permissionService.requireAdmin();
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new BizException("房间不存在");
        }
        permissionService.checkStoreAccess(room.getStoreId());
        Long count = roomOrderMapper.selectCount(new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getRoomId, roomId)
                .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START, Constants.OrderStatus.USING));
        if (count != null && count > 0) {
            throw new BizException("房间有未完成订单，无法删除");
        }
        roomMapper.deleteById(roomId);
    }

    public void openRoomDoor(Long roomId) {
        Room room = requireRoom(roomId);
        hardwareService.openRoomDoor(roomId);
    }

    public void closeRoomDoor(Long roomId) {
        Room room = requireRoom(roomId);
        log.info("[Mock硬件] 关闭房间门+电源 roomId={}", roomId);
    }

    public void openStoreDoor(Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        hardwareService.openStoreDoor(storeId);
    }

    public String getLockPwd(Long storeId, Long roomId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        return hardwareService.getLockPwd(roomId);
    }

    @Transactional
    public void disableRoom(Long roomId) {
        Room room = requireRoom(roomId);
        room.setStatus(room.getStatus() != null && room.getStatus() == Constants.RoomStatus.DISABLED
                ? Constants.RoomStatus.IDLE : Constants.RoomStatus.DISABLED);
        roomMapper.updateById(room);
    }

    public void runYunlaba(Long storeId, Long roomId) {
        permissionService.requireAdmin();
        if (storeId != null) {
            permissionService.checkStoreAccess(storeId);
        }
        log.info("[Mock硬件] 云喇叭播报 storeId={} roomId={}", storeId, roomId);
    }

    public void testYunlaba(Long roomId) {
        Room room = requireRoom(roomId);
        log.info("[Mock硬件] 测试房间喇叭 roomId={}", roomId);
    }

    @Transactional
    public void clearAndFinish(Long roomId) {
        Room room = requireRoom(roomId);
        finishActiveOrder(roomId, Constants.RoomStatus.IDLE);
        log.info("[Mock硬件] 房间转空闲+关电 roomId={}", roomId);
    }

    @Transactional
    public void finishRoomOrder(Long roomId) {
        Room room = requireRoom(roomId);
        RoomOrder finished = finishActiveOrder(roomId, Constants.RoomStatus.NEED_CLEAN);
        if (finished != null && !Boolean.TRUE.equals(room.getJumpClear())) {
            Store store = storeMapper.selectById(room.getStoreId());
            if (store != null && !Boolean.FALSE.equals(store.getClearOpen())) {
                ClearOrder clearOrder = new ClearOrder();
                clearOrder.setTenantId(TenantContext.get());
                clearOrder.setOrderNo(finished.getOrderNo());
                clearOrder.setStoreId(room.getStoreId());
                clearOrder.setRoomId(roomId);
                clearOrder.setStatus(0);
                clearOrderMapper.insert(clearOrder);
            }
        }
        log.info("[Mock硬件] 房间转待清洁+关电 roomId={}", roomId);
    }

    private RoomOrder finishActiveOrder(Long roomId, int roomStatus) {
        RoomOrder order = roomOrderMapper.selectOne(new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getRoomId, roomId)
                .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START, Constants.OrderStatus.USING)
                .orderByAsc(RoomOrder::getStartTime).last("limit 1"));
        if (order != null) {
            order.setStatus(Constants.OrderStatus.FINISHED);
            roomOrderMapper.updateById(order);
        }
        Room room = roomMapper.selectById(roomId);
        room.setStatus(roomStatus);
        roomMapper.updateById(room);
        return order;
    }

    public void controlKT(Long roomId, Integer cmd) {
        Room room = requireRoom(roomId);
        hardwareService.controlKT(roomId, cmd);
    }

    public Object addLock(String lockData, String upData, String deviceSn) {
        permissionService.requireAdmin();
        if ("query".equals(lockData)) {
            return Map.of("deviceSn", deviceSn, "lockName", "演示智能锁", "lockVersion", "v1.0", "exist", false);
        }
        return Map.of("result", true, "deviceSn", deviceSn);
    }

    public void addDevice(Device device) {
        permissionService.requireAdmin();
        if (device.getStoreId() != null) {
            permissionService.checkStoreAccess(device.getStoreId());
        }
        device.setTenantId(TenantContext.get());
        deviceMapper.insert(device);
    }

    public void delDevice(Long deviceId) {
        permissionService.requireSuperAdmin();
        deviceMapper.deleteById(deviceId);
    }

    public PageDTO<Device> getDevicePage(Integer pageNo, Integer pageSize, Integer type, Long storeId) {
        permissionService.requireAdmin();
        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(Device::getDeviceType, type);
        }
        if (storeId != null) {
            wrapper.eq(Device::getStoreId, storeId);
        }
        wrapper.orderByDesc(Device::getId);
        Page<Device> page = deviceMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        return new PageDTO<>(page.getRecords(), page.getTotal());
    }

    public String getGroupPayAuthUrl(Long storeId, Integer groupPayType) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        String platform = groupPayType != null && groupPayType == 2 ? "douyin" : "meituan";
        return "https://mock-auth.qipaishi.local/" + platform + "/auth?storeId=" + storeId;
    }

    public PageDTO<DiscountRuleDTO> getDiscountRulesPage(Integer pageNo, Integer pageSize, Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        Page<DiscountRule> page = discountRuleMapper.selectPage(new Page<>(pageNo, pageSize),
                new LambdaQueryWrapper<DiscountRule>().eq(DiscountRule::getStoreId, storeId).orderByAsc(DiscountRule::getId));
        List<DiscountRuleDTO> list = page.getRecords().stream().map(r -> {
            DiscountRuleDTO dto = new DiscountRuleDTO();
            dto.setDiscountId(r.getId());
            dto.setPayMoney(MoneyUtil.fenToYuan(r.getPayMoney()));
            dto.setGiftMoney(MoneyUtil.fenToYuan(r.getGiftMoney()));
            dto.setExpriceTime(r.getExpriceTime());
            dto.setStatus(r.getStatus());
            return dto;
        }).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    public void changeDiscountRulesStatus(Long discountId) {
        permissionService.requireAdmin();
        DiscountRule rule = discountRuleMapper.selectById(discountId);
        if (rule == null) {
            throw new BizException("规则不存在");
        }
        permissionService.checkStoreAccess(rule.getStoreId());
        rule.setStatus(rule.getStatus() != null && rule.getStatus() == 1 ? 0 : 1);
        discountRuleMapper.updateById(rule);
    }

    public DiscountRuleDTO getDiscountRuleDetail(Long discountId) {
        permissionService.requireAdmin();
        DiscountRule rule = discountRuleMapper.selectById(discountId);
        if (rule == null) {
            throw new BizException("规则不存在");
        }
        permissionService.checkStoreAccess(rule.getStoreId());
        DiscountRuleDTO dto = new DiscountRuleDTO();
        dto.setDiscountId(rule.getId());
        dto.setPayMoney(MoneyUtil.fenToYuan(rule.getPayMoney()));
        dto.setGiftMoney(MoneyUtil.fenToYuan(rule.getGiftMoney()));
        dto.setExpriceTime(rule.getExpriceTime());
        dto.setStatus(rule.getStatus());
        return dto;
    }

    public void saveDiscountRuleDetail(DiscountRuleDTO dto) {
        permissionService.requireAdmin();
        if (dto.getStoreId() == null) {
            throw new BizException("请选择门店");
        }
        permissionService.checkStoreAccess(dto.getStoreId());
        DiscountRule rule;
        if (dto.getDiscountId() == null) {
            rule = new DiscountRule();
            rule.setTenantId(TenantContext.get());
        } else {
            rule = discountRuleMapper.selectById(dto.getDiscountId());
            if (rule == null) {
                throw new BizException("规则不存在");
            }
        }
        rule.setStoreId(dto.getStoreId());
        rule.setPayMoney(MoneyUtil.yuanToFen(dto.getPayMoney()));
        rule.setGiftMoney(MoneyUtil.yuanToFen(dto.getGiftMoney()));
        rule.setExpriceTime(dto.getExpriceTime());
        rule.setStatus(1);
        if (dto.getDiscountId() == null) {
            discountRuleMapper.insert(rule);
        } else {
            discountRuleMapper.updateById(rule);
        }
    }

    public StoreSound getStoreSoundInfo(Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        return storeSoundMapper.selectOne(new LambdaQueryWrapper<StoreSound>().eq(StoreSound::getStoreId, storeId));
    }

    public void saveStoreSoundInfo(StoreSound sound) {
        permissionService.requireAdmin();
        if (sound.getStoreId() == null) {
            throw new BizException("请选择门店");
        }
        permissionService.checkStoreAccess(sound.getStoreId());
        StoreSound old = storeSoundMapper.selectOne(new LambdaQueryWrapper<StoreSound>()
                .eq(StoreSound::getStoreId, sound.getStoreId()));
        if (old == null) {
            sound.setTenantId(TenantContext.get());
            storeSoundMapper.insert(sound);
        } else {
            sound.setId(old.getId());
            storeSoundMapper.updateById(sound);
        }
    }

    public PageDTO<FaceBlacklist> getFaceBlacklistPage(Integer pageNo, Integer pageSize, Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        Page<FaceBlacklist> page = faceBlacklistMapper.selectPage(new Page<>(pageNo, pageSize),
                new LambdaQueryWrapper<FaceBlacklist>().eq(FaceBlacklist::getStoreId, storeId).orderByDesc(FaceBlacklist::getId));
        return new PageDTO<>(page.getRecords(), page.getTotal());
    }

    public void moveFaceById(Long id) {
        permissionService.requireAdmin();
        FaceBlacklist item = faceBlacklistMapper.selectById(id);
        if (item != null) {
            permissionService.checkStoreAccess(item.getStoreId());
            faceBlacklistMapper.deleteById(id);
        }
    }

    public PageDTO<FaceRecord> getFaceRecordPage(Integer pageNo, Integer pageSize, Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        Page<FaceRecord> page = faceRecordMapper.selectPage(new Page<>(pageNo, pageSize),
                new LambdaQueryWrapper<FaceRecord>().eq(FaceRecord::getStoreId, storeId).orderByDesc(FaceRecord::getId));
        return new PageDTO<>(page.getRecords(), page.getTotal());
    }

    public void moveFaceByRecord(Long id, String remark) {
        permissionService.requireAdmin();
        FaceRecord record = faceRecordMapper.selectById(id);
        if (record == null) {
            throw new BizException("记录不存在");
        }
        permissionService.checkStoreAccess(record.getStoreId());
        if (record.getType() != null && record.getType() == 1) {
            record.setType(0);
            faceRecordMapper.updateById(record);
        } else {
            record.setType(1);
            record.setRemark(remark);
            faceRecordMapper.updateById(record);
            FaceBlacklist black = new FaceBlacklist();
            black.setTenantId(TenantContext.get());
            black.setStoreId(record.getStoreId());
            black.setName(record.getName());
            black.setRemark(remark);
            faceBlacklistMapper.insert(black);
        }
    }

    public PageDTO<FaceBlacklist> getVipBlacklist(Long storeId, Integer pageNo, Integer pageSize) {
        return getFaceBlacklistPage(pageNo, pageSize, storeId);
    }

    public void addVipBlacklist(String phone, Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        FaceBlacklist black = new FaceBlacklist();
        black.setTenantId(TenantContext.get());
        black.setStoreId(storeId);
        black.setName(phone);
        black.setRemark("会员黑名单");
        faceBlacklistMapper.insert(black);
    }

    public void removeVipBlacklist(Long id) {
        permissionService.requireAdmin();
        FaceBlacklist item = faceBlacklistMapper.selectById(id);
        if (item != null) {
            permissionService.checkStoreAccess(item.getStoreId());
            faceBlacklistMapper.deleteById(id);
        }
    }

    private Room requireRoom(Long roomId) {
        permissionService.requireAdmin();
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new BizException("房间不存在");
        }
        permissionService.checkStoreAccess(room.getStoreId());
        return room;
    }

    private RoomDTO toRoomDTO(Room r) {
        RoomDTO dto = new RoomDTO();
        dto.setRoomId(r.getId());
        dto.setStoreId(r.getStoreId());
        dto.setRoomName(r.getRoomName());
        dto.setRoomCallName(r.getRoomCallName());
        dto.setRoomClass(r.getRoomClass());
        dto.setRoomType(r.getRoomType());
        dto.setLabel(r.getLabel());
        dto.setImageUrls(r.getImageUrls());
        dto.setPrice(MoneyUtil.fenToYuan(r.getPrice()));
        dto.setWorkPrice(MoneyUtil.fenToYuan(r.getWorkPrice()));
        dto.setEnableWorkPrice(r.getEnableWorkPrice());
        dto.setTongxiaoPrice(MoneyUtil.fenToYuan(r.getTongxiaoPrice()));
        dto.setDeposit(MoneyUtil.fenToYuan(r.getDeposit()));
        dto.setMinHour(r.getMinHour());
        dto.setLeadHour(r.getLeadHour());
        dto.setTxHour(r.getTxHour());
        dto.setTxStartHour(r.getTxStartHour());
        dto.setStatus(r.getStatus());
        dto.setSortId(r.getSortId());
        dto.setJumpClear(r.getJumpClear());
        dto.setReserve(r.getReserve());
        dto.setBanTimeStart(r.getBanTimeStart());
        dto.setBanTimeEnd(r.getBanTimeEnd());
        dto.setYunlabaSound(r.getYunlabaSound());
        dto.setKongtiaoCount(1);
        dto.setClearOpenDoor(true);
        dto.setLockData(true);
        return dto;
    }
}
