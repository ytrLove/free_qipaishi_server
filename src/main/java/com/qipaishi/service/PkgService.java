package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
}
