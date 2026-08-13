package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qipaishi.common.DateUtil;
import com.qipaishi.common.MoneyUtil;
import com.qipaishi.common.UserContext;
import com.qipaishi.dto.CardDTO;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.entity.Card;
import com.qipaishi.entity.UserCard;
import com.qipaishi.mapper.CardMapper;
import com.qipaishi.mapper.UserCardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardMapper cardMapper;
    private final UserCardMapper userCardMapper;

    public PageDTO<CardDTO> getSaleCardPage(Integer pageNo, Integer pageSize, Long storeId) {
        LambdaQueryWrapper<Card> wrapper = new LambdaQueryWrapper<Card>()
                .eq(Card::getStoreId, storeId)
                .eq(Card::getStatus, 1)
                .orderByAsc(Card::getId);
        Page<Card> page = cardMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<CardDTO> list = page.getRecords().stream().map(this::toCardDTO).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    public PageDTO<CardDTO> getMyCardPage(Integer pageNo, Integer pageSize) {
        LambdaQueryWrapper<UserCard> wrapper = new LambdaQueryWrapper<UserCard>()
                .eq(UserCard::getUserId, UserContext.userId())
                .orderByDesc(UserCard::getId);
        Page<UserCard> page = userCardMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<CardDTO> list = page.getRecords().stream().map(uc -> {
            Card card = cardMapper.selectById(uc.getCardId());
            if (card == null) {
                return null;
            }
            CardDTO dto = toCardDTO(card);
            dto.setCardId(uc.getId());
            dto.setStatus(uc.getStatus());
            dto.setExpireTime(uc.getExpireTime());
            return dto;
        }).filter(java.util.Objects::nonNull).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    private CardDTO toCardDTO(Card card) {
        CardDTO dto = new CardDTO();
        dto.setCardId(card.getId());
        dto.setCardName(card.getCardName());
        dto.setHours(card.getHours());
        dto.setPrice(MoneyUtil.fenToYuan(card.getPrice()));
        dto.setEnableWeek(DateUtil.toIntList(card.getEnableWeek()));
        dto.setEnableTime(DateUtil.toIntList(card.getEnableTime()));
        dto.setStatus(card.getStatus());
        dto.setStoreId(card.getStoreId());
        return dto;
    }
}
