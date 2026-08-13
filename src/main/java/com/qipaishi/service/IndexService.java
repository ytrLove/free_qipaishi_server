package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qipaishi.common.BizException;
import com.qipaishi.common.Constants;
import com.qipaishi.common.MoneyUtil;
import com.qipaishi.common.UserContext;
import com.qipaishi.dto.BannerDTO;
import com.qipaishi.dto.GroupPayDTO;
import com.qipaishi.dto.KeyValueDTO;
import com.qipaishi.dto.OrderTimeItem;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.dto.RoomDTO;
import com.qipaishi.dto.StoreDTO;
import com.qipaishi.dto.TimeSlotItem;
import com.qipaishi.entity.Banner;
import com.qipaishi.entity.GroupPay;
import com.qipaishi.entity.Member;
import com.qipaishi.entity.Room;
import com.qipaishi.entity.RoomOrder;
import com.qipaishi.entity.Store;
import com.qipaishi.entity.SysInfo;
import com.qipaishi.mapper.BannerMapper;
import com.qipaishi.mapper.GroupPayMapper;
import com.qipaishi.mapper.MemberMapper;
import com.qipaishi.mapper.RoomMapper;
import com.qipaishi.mapper.RoomOrderMapper;
import com.qipaishi.mapper.StoreMapper;
import com.qipaishi.mapper.SysInfoMapper;
import com.qipaishi.vo.StoreListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IndexService {

    private static final int SLOT_DAYS = 5;

    private final StoreMapper storeMapper;
    private final RoomMapper roomMapper;
    private final RoomOrderMapper roomOrderMapper;
    private final BannerMapper bannerMapper;
    private final GroupPayMapper groupPayMapper;
    private final MemberMapper memberMapper;
    private final SysInfoMapper sysInfoMapper;

    public PageDTO<StoreDTO> getStoreList(StoreListVO vo) {
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(vo.getCityName())) {
            wrapper.like(Store::getCityName, vo.getCityName());
        }
        if (StringUtils.hasText(vo.getName())) {
            wrapper.like(Store::getStoreName, vo.getName());
        }
        wrapper.orderByAsc(Store::getId);
        Page<Store> page = storeMapper.selectPage(new Page<>(vo.getPageNo(), vo.getPageSize()), wrapper);
        List<StoreDTO> list = page.getRecords().stream().map(this::toStoreDTO).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    public List<KeyValueDTO> getStoreDropdown(String cityName) {
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(cityName)) {
            wrapper.like(Store::getCityName, cityName);
        }
        wrapper.orderByAsc(Store::getId);
        return storeMapper.selectList(wrapper).stream()
                .map(s -> new KeyValueDTO(s.getStoreName(), s.getId()))
                .collect(Collectors.toList());
    }

    public List<String> getCityList() {
        return storeMapper.selectList(new LambdaQueryWrapper<Store>().select(Store::getCityName))
                .stream().map(Store::getCityName).distinct().collect(Collectors.toList());
    }

    public StoreDTO getStoreInfo(Long storeId) {
        Store store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new BizException("门店不存在");
        }
        StoreDTO dto = toStoreDTO(store);
        List<Integer> classes = roomMapper.selectList(new LambdaQueryWrapper<Room>()
                        .eq(Room::getStoreId, storeId).ne(Room::getStatus, Constants.RoomStatus.DISABLED))
                .stream().map(Room::getRoomClass).distinct().collect(Collectors.toList());
        dto.setRoomClassList(classes);
        return dto;
    }

    public List<BannerDTO> getBannerList() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSortId))
                .stream().map(b -> {
                    BannerDTO dto = new BannerDTO();
                    dto.setId(b.getId());
                    dto.setImage(b.getImage());
                    dto.setTitle(b.getTitle());
                    return dto;
                }).collect(Collectors.toList());
    }

    public List<RoomDTO> getRoomInfoList(Long storeId, Integer roomClass) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<Room>()
                .eq(Room::getStoreId, storeId);
        if (roomClass != null && roomClass >= 0) {
            wrapper.eq(Room::getRoomClass, roomClass);
        }
        wrapper.orderByAsc(Room::getSortId);
        List<Room> rooms = roomMapper.selectList(wrapper);
        return buildRoomDTOs(rooms, storeId, true);
    }

    public RoomDTO getRoomInfo(Long roomId) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new BizException("房间不存在");
        }
        Store store = storeMapper.selectById(room.getStoreId());
        RoomDTO dto = toRoomDTO(room, store);
        fillOrderTimes(dto, room, true);
        return dto;
    }

    public List<KeyValueDTO> getRoomDropdown(Long storeId) {
        return roomMapper.selectList(new LambdaQueryWrapper<Room>()
                        .eq(Room::getStoreId, storeId).ne(Room::getStatus, Constants.RoomStatus.DISABLED)
                        .orderByAsc(Room::getSortId))
                .stream().map(r -> new KeyValueDTO(r.getRoomName(), r.getId()))
                .collect(Collectors.toList());
    }

    public String getSysInfo() {
        com.qipaishi.entity.SysInfo sysInfo = sysInfoMapper.selectOne(new LambdaQueryWrapper<com.qipaishi.entity.SysInfo>()
                .orderByDesc(com.qipaishi.entity.SysInfo::getId).last("limit 1"));
        return sysInfo == null ? "" : sysInfo.getContent();
    }

    public List<GroupPayDTO> getGroupPayListByPhone(Long storeId) {
        Long userId = UserContext.userId();
        Member member = memberMapper.selectById(userId);
        if (member == null) {
            return new ArrayList<>();
        }
        List<GroupPay> list = groupPayMapper.selectList(new LambdaQueryWrapper<GroupPay>()
                .eq(GroupPay::getStoreId, storeId)
                .eq(GroupPay::getPhone, member.getMobile())
                .eq(GroupPay::getStatus, 0));
        return list.stream().map(this::toGroupPayDTO).collect(Collectors.toList());
    }

    private GroupPayDTO toGroupPayDTO(GroupPay g) {
        GroupPayDTO dto = new GroupPayDTO();
        dto.setTicketNo(g.getTicketNo());
        dto.setStoreId(g.getStoreId());
        dto.setHours(g.getHours());
        dto.setStatus(g.getStatus());
        dto.setExpireTime(g.getExpireTime());
        return dto;
    }

    private StoreDTO toStoreDTO(Store s) {
        StoreDTO dto = new StoreDTO();
        dto.setStoreId(s.getId());
        dto.setStoreName(s.getStoreName());
        dto.setCityName(s.getCityName());
        dto.setAddress(s.getAddress());
        dto.setLat(s.getLat());
        dto.setLon(s.getLon());
        dto.setKefuPhone(s.getKefuPhone());
        dto.setHeadImg(s.getHeadImg());
        dto.setBannerImg(s.getBannerImg());
        dto.setStoreEnvImg(s.getStoreEnvImg());
        dto.setSimpleModel(s.getSimpleModel());
        dto.setWifiInfo(s.getWifiInfo());
        dto.setWifiPwd(s.getWifiPwd());
        dto.setClearTime(s.getClearTime());
        dto.setTxHour(s.getTxHour());
        dto.setTxStartHour(s.getTxStartHour());
        dto.setShowTxPrice(s.getShowTxPrice());
        return dto;
    }

    private List<RoomDTO> buildRoomDTOs(List<Room> rooms, Long storeId, boolean withSlots) {
        if (rooms.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> roomIds = rooms.stream().map(Room::getId).collect(Collectors.toList());
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime horizon = now.plusDays(SLOT_DAYS);
        List<RoomOrder> orders = roomOrderMapper.selectList(new LambdaQueryWrapper<RoomOrder>()
                .in(RoomOrder::getRoomId, roomIds)
                .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START, Constants.OrderStatus.USING)
                .ge(RoomOrder::getEndTime, now)
                .lt(RoomOrder::getStartTime, horizon)
                .orderByAsc(RoomOrder::getStartTime));
        Map<Long, List<RoomOrder>> byRoom = orders.stream()
                .collect(Collectors.groupingBy(RoomOrder::getRoomId));

        Store store = storeMapper.selectById(storeId);
        List<RoomDTO> result = new ArrayList<>();
        for (Room room : rooms) {
            List<RoomOrder> roomOrders = byRoom.getOrDefault(room.getId(), List.of());
            RoomDTO dto = toRoomDTO(room, store);
            RoomOrder current = roomOrders.stream()
                    .filter(o -> !o.getStartTime().isAfter(now))
                    .findFirst().orElse(null);
            RoomOrder next = roomOrders.stream()
                    .filter(o -> o.getStartTime().isAfter(now))
                    .findFirst().orElse(null);
            if (room.getStatus() == Constants.RoomStatus.DISABLED) {
                dto.setStatus(Constants.RoomStatus.DISABLED);
            } else if (current != null) {
                dto.setStatus(Constants.RoomStatus.USING);
                dto.setStartTime(current.getStartTime());
                dto.setEndTime(current.getEndTime());
            } else if (next != null) {
                dto.setStatus(Constants.RoomStatus.RESERVED);
                dto.setStartTime(next.getStartTime());
                dto.setEndTime(next.getEndTime());
            } else {
                dto.setStatus(Constants.RoomStatus.IDLE);
            }
            dto.setOrderTimeList(roomOrders.stream().map(o -> {
                OrderTimeItem item = new OrderTimeItem();
                item.setStartTime(o.getStartTime());
                item.setEndTime(o.getEndTime());
                return item;
            }).collect(Collectors.toList()));
            if (withSlots) {
                dto.setTimeSlot(buildTimeSlot(roomOrders));
                dto.setDisabledTimeSlot(buildDisabledTimeSlot(roomOrders));
            }
            result.add(dto);
        }
        return result;
    }

    private void fillOrderTimes(RoomDTO dto, Room room, boolean withSlots) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime horizon = now.plusDays(SLOT_DAYS);
        List<RoomOrder> orders = roomOrderMapper.selectList(new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getRoomId, room.getId())
                .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START, Constants.OrderStatus.USING)
                .ge(RoomOrder::getEndTime, now)
                .lt(RoomOrder::getStartTime, horizon)
                .orderByAsc(RoomOrder::getStartTime));
        if (withSlots) {
            dto.setTimeSlot(buildTimeSlot(orders));
            dto.setDisabledTimeSlot(buildDisabledTimeSlot(orders));
        }
    }

    private List<TimeSlotItem> buildTimeSlot(List<RoomOrder> orders) {
        LocalDate today = LocalDate.now();
        List<TimeSlotItem> slots = new ArrayList<>();
        for (int day = 0; day < SLOT_DAYS; day++) {
            LocalDate date = today.plusDays(day);
            for (int hour = 0; hour < 24; hour++) {
                LocalDateTime hourStart = date.atTime(hour, 0);
                LocalDateTime hourEnd = hourStart.plusHours(1);
                boolean disable = orders.stream().anyMatch(o ->
                        o.getStartTime().isBefore(hourEnd) && o.getEndTime().isAfter(hourStart));
                slots.add(new TimeSlotItem(String.format("%02d", hour), disable));
            }
        }
        return slots;
    }

    private Map<String, List<List<OrderTimeItem>>> buildDisabledTimeSlot(List<RoomOrder> orders) {
        LocalDate today = LocalDate.now();
        Map<String, List<List<OrderTimeItem>>> result = new LinkedHashMap<>();
        for (int day = 0; day < SLOT_DAYS; day++) {
            LocalDate date = today.plusDays(day);
            String key = date.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            List<List<OrderTimeItem>> dayGroups = new ArrayList<>();
            for (int i = 0; i < SLOT_DAYS; i++) {
                List<OrderTimeItem> dayOrders = new ArrayList<>();
                for (RoomOrder o : orders) {
                    LocalDate orderDate = o.getStartTime().toLocalDate();
                    if (orderDate.equals(date) && i == 0) {
                        OrderTimeItem item = new OrderTimeItem();
                        item.setStartTime(o.getStartTime());
                        item.setEndTime(o.getEndTime());
                        dayOrders.add(item);
                    }
                }
                dayGroups.add(dayOrders);
            }
            result.put(key, dayGroups);
        }
        return result;
    }

    private RoomDTO toRoomDTO(Room r, Store store) {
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
        dto.setTxHour(r.getTxHour() != null ? r.getTxHour() : store == null ? null : store.getTxHour());
        dto.setTxStartHour(r.getTxStartHour() != null ? r.getTxStartHour() : store == null ? null : store.getTxStartHour());
        dto.setClearTime(store == null ? null : store.getClearTime());
        dto.setStatus(r.getStatus());
        dto.setSortId(r.getSortId());
        return dto;
    }
}
