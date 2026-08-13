package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qipaishi.common.DateUtil;
import com.qipaishi.common.MoneyUtil;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.dto.PkgDTO;
import com.qipaishi.entity.Pkg;
import com.qipaishi.entity.Room;
import com.qipaishi.mapper.PkgMapper;
import com.qipaishi.mapper.RoomMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PkgService {

    private final PkgMapper pkgMapper;
    private final RoomMapper roomMapper;

    public PageDTO<PkgDTO> getPkgPage(Long storeId, Long roomId) {
        LambdaQueryWrapper<Pkg> wrapper = new LambdaQueryWrapper<Pkg>()
                .eq(Pkg::getStoreId, storeId)
                .eq(Pkg::getStatus, 1)
                .orderByAsc(Pkg::getSortId);
        if (roomId != null) {
            Room room = roomMapper.selectById(roomId);
            if (room != null && room.getRoomType() != null) {
                wrapper.and(w -> w.isNull(Pkg::getRoomType)
                        .or().eq(Pkg::getRoomType, room.getRoomType())
                        .or().eq(Pkg::getRoomType, 0));
            }
        }
        List<Pkg> list = pkgMapper.selectList(wrapper);
        List<PkgDTO> dtoList = list.stream().map(this::toPkgDTO).collect(Collectors.toList());
        return new PageDTO<>(dtoList, (long) dtoList.size());
    }

    private PkgDTO toPkgDTO(Pkg pkg) {
        PkgDTO dto = new PkgDTO();
        dto.setPkgId(pkg.getId());
        dto.setPkgName(pkg.getPkgName());
        dto.setHours(pkg.getHours());
        dto.setPrice(MoneyUtil.fenToYuan(pkg.getPrice()));
        dto.setEnableWeek(DateUtil.toIntList(pkg.getEnableWeek()));
        dto.setEnableTime(DateUtil.toIntList(pkg.getEnableTime()));
        dto.setRoomType(pkg.getRoomType());
        dto.setBalanceBuy(pkg.getBalanceBuy());
        return dto;
    }

    public PageDTO<Map<String, Object>> getAdminPkgPage(Integer pageNo, Integer pageSize, Boolean enable, Long storeId) {
        LambdaQueryWrapper<Pkg> wrapper = new LambdaQueryWrapper<Pkg>().eq(Pkg::getStoreId, storeId);
        if (enable != null) {
            wrapper.eq(Pkg::getEnable, enable);
        }
        wrapper.orderByAsc(Pkg::getSortId);
        Page<Pkg> page = pkgMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<Map<String, Object>> list = page.getRecords().stream().map(p -> {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("pkgId", p.getId());
            m.put("pkgName", p.getPkgName());
            m.put("hours", p.getHours());
            m.put("storeId", p.getStoreId());
            m.put("roomType", p.getRoomType());
            m.put("enableTime", DateUtil.toIntList(p.getEnableTime()));
            m.put("enableWeek", DateUtil.toIntList(p.getEnableWeek()));
            m.put("enableHoliday", p.getEnableHoliday());
            m.put("balanceBuy", p.getBalanceBuy());
            m.put("price", MoneyUtil.fenToYuan(p.getPrice()));
            m.put("expireDay", p.getExpireDay());
            m.put("maxNum", p.getMaxNum());
            m.put("sortId", p.getSortId());
            m.put("mtId", p.getMtId());
            m.put("dyId", p.getDyId());
            m.put("ksId", p.getKsId());
            m.put("enableRoom", p.getEnableRoom());
            m.put("enable", p.getEnable());
            return m;
        }).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    public void saveAdminPkg(Map<String, Object> req) {
        Pkg pkg;
        Object idObj = req.get("pkgId");
        if (idObj != null && !String.valueOf(idObj).isBlank()) {
            pkg = pkgMapper.selectById(Long.parseLong(String.valueOf(idObj)));
            if (pkg == null) {
                throw new com.qipaishi.common.BizException("套餐不存在");
            }
        } else {
            pkg = new Pkg();
            pkg.setTenantId(com.qipaishi.common.TenantContext.get());
        }
        pkg.setStoreId(toLong(req.get("storeId")));
        pkg.setPkgName(String.valueOf(req.getOrDefault("pkgName", "")));
        pkg.setHours(req.get("hours") == null ? 1 : Integer.parseInt(String.valueOf(req.get("hours"))));
        pkg.setPrice(MoneyUtil.yuanToFen(toBigDecimal(req.get("price"))));
        pkg.setRoomType(toLong(req.get("roomType")) == null ? null : Integer.parseInt(String.valueOf(req.get("roomType"))));
        pkg.setEnableWeek(listToCsv(req.get("enableWeek")));
        pkg.setEnableTime(listToCsv(req.get("enableTime")));
        pkg.setEnableHoliday(Boolean.TRUE.equals(req.get("enableHoliday")));
        pkg.setBalanceBuy(Boolean.TRUE.equals(req.get("balanceBuy")));
        pkg.setExpireDay(req.get("expireDay") == null ? 0 : Integer.parseInt(String.valueOf(req.get("expireDay"))));
        pkg.setMaxNum(req.get("maxNum") == null ? 0 : Integer.parseInt(String.valueOf(req.get("maxNum"))));
        pkg.setSortId(req.get("sortId") == null ? 0 : Integer.parseInt(String.valueOf(req.get("sortId"))));
        pkg.setMtId(String.valueOf(req.getOrDefault("mtId", "")).isBlank() ? null : String.valueOf(req.get("mtId")));
        pkg.setDyId(String.valueOf(req.getOrDefault("dyId", "")).isBlank() ? null : String.valueOf(req.get("dyId")));
        pkg.setKsId(String.valueOf(req.getOrDefault("ksId", "")).isBlank() ? null : String.valueOf(req.get("ksId")));
        pkg.setEnableRoom(listToCsv(req.get("enableRoom")));
        pkg.setStatus(1);
        pkg.setEnable(true);
        if (idObj == null || String.valueOf(idObj).isBlank()) {
            pkgMapper.insert(pkg);
        } else {
            pkgMapper.updateById(pkg);
        }
    }

    public void enablePkg(Long pkgId) {
        Pkg pkg = pkgMapper.selectById(pkgId);
        if (pkg == null) {
            throw new com.qipaishi.common.BizException("套餐不存在");
        }
        pkg.setEnable(!Boolean.TRUE.equals(pkg.getEnable()));
        pkgMapper.updateById(pkg);
    }

    private String listToCsv(Object obj) {
        if (obj instanceof List<?> list) {
            return list.stream().map(String::valueOf).collect(Collectors.joining(","));
        }
        return null;
    }

    private Long toLong(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(obj).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private java.math.BigDecimal toBigDecimal(Object obj) {
        if (obj == null) {
            return java.math.BigDecimal.ZERO;
        }
        try {
            return new java.math.BigDecimal(String.valueOf(obj));
        } catch (NumberFormatException e) {
            return java.math.BigDecimal.ZERO;
        }
    }
}
