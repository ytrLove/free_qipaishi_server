package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qipaishi.common.BizException;
import com.qipaishi.common.Constants;
import com.qipaishi.common.UserContext;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.entity.ClearBill;
import com.qipaishi.entity.ClearOrder;
import com.qipaishi.entity.Member;
import com.qipaishi.entity.Room;
import com.qipaishi.entity.Store;
import com.qipaishi.mapper.ClearBillMapper;
import com.qipaishi.mapper.ClearOrderMapper;
import com.qipaishi.mapper.MemberMapper;
import com.qipaishi.mapper.RoomMapper;
import com.qipaishi.mapper.StoreMapper;
import com.qipaishi.service.hardware.HardwareService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClearService {

    private final ClearOrderMapper clearOrderMapper;
    private final ClearBillMapper clearBillMapper;
    private final StoreMapper storeMapper;
    private final RoomMapper roomMapper;
    private final MemberMapper memberMapper;
    private final HardwareService hardwareService;
    private final AdminPermissionService permissionService;

    public PageDTO<Map<String, Object>> getClearPage(Integer pageNo, Integer pageSize, Long storeId,
                                                     Integer status, String startTime, String endTime) {
        permissionService.requireCleaner();
        LambdaQueryWrapper<ClearOrder> wrapper = new LambdaQueryWrapper<>();
        List<Long> storeIds = permissionService.myStoreIds();
        if (storeId != null) {
            wrapper.eq(ClearOrder::getStoreId, storeId);
        } else if (storeIds != null) {
            wrapper.in(ClearOrder::getStoreId, storeIds);
        }
        if (status != null && status >= 0) {
            wrapper.eq(ClearOrder::getStatus, status);
        }
        if (StringUtils.hasText(startTime)) {
            wrapper.ge(ClearOrder::getCreateTime, com.qipaishi.common.DateUtil.parse(startTime));
        }
        if (StringUtils.hasText(endTime)) {
            wrapper.le(ClearOrder::getCreateTime, com.qipaishi.common.DateUtil.parse(endTime));
        }
        wrapper.orderByDesc(ClearOrder::getId);
        Page<ClearOrder> page = clearOrderMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<Map<String, Object>> list = page.getRecords().stream().map(this::toClearMap).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    public Map<String, Object> getDetail(Long clearId) {
        permissionService.requireCleaner();
        ClearOrder clearOrder = clearOrderMapper.selectById(clearId);
        if (clearOrder == null) {
            throw new BizException("任务不存在");
        }
        Map<String, Object> map = toClearMap(clearOrder);
        Room room = roomMapper.selectById(clearOrder.getRoomId());
        if (room != null) {
            map.put("roomName", room.getRoomName());
        }
        Store store = storeMapper.selectById(clearOrder.getStoreId());
        if (store != null) {
            map.put("storeName", store.getStoreName());
        }
        if (clearOrder.getUserId() != null) {
            Member member = memberMapper.selectById(clearOrder.getUserId());
            map.put("userName", member == null ? null : member.getNickname());
        }
        map.put("imgs", clearOrder.getImgs());
        map.put("complaintDesc", clearOrder.getComplaintDesc());
        map.put("finishTime", com.qipaishi.common.DateUtil.display(clearOrder.getFinishTime()));
        map.put("settlementTime", com.qipaishi.common.DateUtil.display(clearOrder.getSettlementTime()));
        map.put("createTime", com.qipaishi.common.DateUtil.display(clearOrder.getCreateTime()));
        return map;
    }

    @Transactional
    public void jiedan(Long id) {
        permissionService.requireCleaner();
        ClearOrder clearOrder = requireTask(id);
        if (clearOrder.getStatus() != 0) {
            throw new BizException("任务已被接单");
        }
        clearOrder.setUserId(UserContext.userId());
        clearOrder.setStatus(1);
        clearOrderMapper.updateById(clearOrder);
    }

    @Transactional
    public void cancel(Long id) {
        permissionService.requireCleaner();
        ClearOrder clearOrder = requireTask(id);
        if (clearOrder.getStatus() != 1) {
            throw new BizException("当前状态不可取消");
        }
        clearOrder.setUserId(null);
        clearOrder.setStatus(0);
        clearOrderMapper.updateById(clearOrder);
    }

    @Transactional
    public void start(Long id) {
        permissionService.requireCleaner();
        ClearOrder clearOrder = requireTask(id);
        checkAssignee(clearOrder);
        if (clearOrder.getStatus() != 1) {
            throw new BizException("当前状态不可开始");
        }
        clearOrder.setStatus(2);
        clearOrderMapper.updateById(clearOrder);
    }

    public void openStoreDoor(Long id) {
        permissionService.requireCleaner();
        ClearOrder clearOrder = requireTask(id);
        checkAssignee(clearOrder);
        hardwareService.openStoreDoor(clearOrder.getStoreId());
    }

    public void openRoomDoor(Long id) {
        permissionService.requireCleaner();
        ClearOrder clearOrder = requireTask(id);
        checkAssignee(clearOrder);
        hardwareService.openRoomDoor(clearOrder.getRoomId());
    }

    @Transactional
    public void finish(Long id, java.math.BigDecimal lat, java.math.BigDecimal lon, String imgs) {
        permissionService.requireCleaner();
        ClearOrder clearOrder = requireTask(id);
        checkAssignee(clearOrder);
        if (clearOrder.getStatus() != 2 && clearOrder.getStatus() != 5) {
            throw new BizException("当前状态不可完成");
        }
        if (lat == null || lon == null) {
            throw new BizException("请开启定位后打卡");
        }
        if (!StringUtils.hasText(imgs)) {
            throw new BizException("请至少上传一张照片");
        }
        clearOrder.setStatus(3);
        clearOrder.setLat(lat);
        clearOrder.setLon(lon);
        clearOrder.setImgs(imgs);
        clearOrder.setComplaint(false);
        clearOrder.setComplaintDesc(null);
        clearOrder.setFinishTime(LocalDateTime.now());
        clearOrderMapper.updateById(clearOrder);
    }

    public Map<String, Object> getChartData() {
        permissionService.requireCleaner();
        Long userId = UserContext.userId();
        Map<String, Object> result = new HashMap<>();
        List<ClearOrder> all = clearOrderMapper.selectList(new LambdaQueryWrapper<ClearOrder>()
                .eq(ClearOrder::getUserId, userId));
        long total = all.size();
        long finished = all.stream().filter(o -> o.getStatus() == 3 || o.getStatus() == 6).count();
        long settled = all.stream().filter(o -> o.getStatus() == 6).count();
        result.put("total", total);
        result.put("finished", finished);
        result.put("settled", settled);
        return result;
    }

    public PageDTO<Map<String, Object>> getClearBillPage(Integer pageNo, Integer pageSize) {
        permissionService.requireCleaner();
        Long userId = UserContext.userId();
        Page<ClearBill> page = clearBillMapper.selectPage(new Page<>(pageNo, pageSize),
                new LambdaQueryWrapper<ClearBill>().eq(ClearBill::getUserId, userId).orderByDesc(ClearBill::getId));
        List<Map<String, Object>> list = page.getRecords().stream().map(b -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", b.getId());
            m.put("money", com.qipaishi.common.MoneyUtil.fenToYuan(b.getMoney()));
            m.put("taskCount", b.getTaskCount());
            m.put("startTime", com.qipaishi.common.DateUtil.display(b.getStartTime()));
            m.put("endTime", com.qipaishi.common.DateUtil.display(b.getEndTime()));
            m.put("createTime", com.qipaishi.common.DateUtil.display(b.getCreateTime()));
            Store store = storeMapper.selectById(b.getStoreId());
            m.put("storeName", store == null ? null : store.getStoreName());
            return m;
        }).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    private Map<String, Object> toClearMap(ClearOrder c) {
        Map<String, Object> map = new HashMap<>();
        map.put("clearId", c.getId());
        map.put("id", c.getId());
        map.put("orderNo", c.getOrderNo());
        map.put("storeId", c.getStoreId());
        map.put("roomId", c.getRoomId());
        map.put("status", c.getStatus());
        map.put("lat", c.getLat());
        map.put("lon", c.getLon());
        map.put("imgs", c.getImgs());
        map.put("complaint", c.getComplaint());
        map.put("complaintDesc", c.getComplaintDesc());
        map.put("createTime", com.qipaishi.common.DateUtil.display(c.getCreateTime()));
        map.put("finishTime", com.qipaishi.common.DateUtil.display(c.getFinishTime()));
        map.put("settlementTime", com.qipaishi.common.DateUtil.display(c.getSettlementTime()));
        map.put("orderEndTime", com.qipaishi.common.DateUtil.display(c.getCreateTime()));
        Room room = roomMapper.selectById(c.getRoomId());
        map.put("roomName", room == null ? null : room.getRoomName());
        Store store = storeMapper.selectById(c.getStoreId());
        map.put("storeName", store == null ? null : store.getStoreName());
        return map;
    }

    private ClearOrder requireTask(Long id) {
        ClearOrder clearOrder = clearOrderMapper.selectById(id);
        if (clearOrder == null) {
            throw new BizException("任务不存在");
        }
        List<Long> storeIds = permissionService.myStoreIds();
        if (storeIds != null && !storeIds.contains(clearOrder.getStoreId())) {
            throw new BizException(403, "无权限");
        }
        return clearOrder;
    }

    private void checkAssignee(ClearOrder clearOrder) {
        Long userId = UserContext.userId();
        if (!userId.equals(clearOrder.getUserId())) {
            throw new BizException("您未接该任务");
        }
    }
}
