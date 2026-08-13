package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qipaishi.common.BizException;
import com.qipaishi.common.DateUtil;
import com.qipaishi.common.TenantContext;
import com.qipaishi.common.UserContext;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.entity.Game;
import com.qipaishi.entity.GameUser;
import com.qipaishi.entity.Member;
import com.qipaishi.entity.Room;
import com.qipaishi.entity.Store;
import com.qipaishi.mapper.GameMapper;
import com.qipaishi.mapper.GameUserMapper;
import com.qipaishi.mapper.MemberMapper;
import com.qipaishi.mapper.RoomMapper;
import com.qipaishi.mapper.StoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GameService {

    private final GameMapper gameMapper;
    private final GameUserMapper gameUserMapper;
    private final MemberMapper memberMapper;
    private final StoreMapper storeMapper;
    private final RoomMapper roomMapper;

    public PageDTO<Map<String, Object>> getGamePage(Integer pageNo, Integer pageSize, Long storeId, Integer status) {
        LambdaQueryWrapper<Game> wrapper = new LambdaQueryWrapper<>();
        if (storeId != null) {
            wrapper.eq(Game::getStoreId, storeId);
        }
        if (status != null && status >= 0) {
            wrapper.eq(Game::getStatus, status);
        }
        wrapper.orderByDesc(Game::getId);
        Page<Game> page = gameMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<Map<String, Object>> list = page.getRecords().stream().map(this::toGameMap).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    @Transactional
    public void save(Long storeId, Long roomId, String ruleDesc, Integer userNum, String startTime, String endTime) {
        Long userId = UserContext.userId();
        Game game = new Game();
        game.setTenantId(TenantContext.get());
        game.setUserId(userId);
        game.setStoreId(storeId);
        game.setRoomId(roomId);
        game.setRuleDesc(ruleDesc);
        game.setUserNum(userNum == null ? 4 : userNum);
        game.setStartTime(DateUtil.parse(startTime));
        game.setEndTime(DateUtil.parse(endTime));
        game.setStatus(0);
        gameMapper.insert(game);
        GameUser gameUser = new GameUser();
        gameUser.setTenantId(TenantContext.get());
        gameUser.setGameId(game.getId());
        gameUser.setUserId(userId);
        gameUserMapper.insert(gameUser);
    }

    @Transactional
    public void join(Long gameId) {
        Long userId = UserContext.userId();
        Game game = gameMapper.selectById(gameId);
        if (game == null) {
            throw new BizException("组局不存在");
        }
        if (game.getStatus() != 0) {
            throw new BizException("组局已开始或已结束");
        }
        GameUser exist = gameUserMapper.selectOne(new LambdaQueryWrapper<GameUser>()
                .eq(GameUser::getGameId, gameId).eq(GameUser::getUserId, userId));
        if (exist == null) {
            Long count = gameUserMapper.selectCount(new LambdaQueryWrapper<GameUser>().eq(GameUser::getGameId, gameId));
            if (count != null && game.getUserNum() != null && count >= game.getUserNum()) {
                throw new BizException("组局人数已满");
            }
            GameUser gameUser = new GameUser();
            gameUser.setTenantId(TenantContext.get());
            gameUser.setGameId(gameId);
            gameUser.setUserId(userId);
            gameUserMapper.insert(gameUser);
        } else {
            if (userId.equals(game.getUserId())) {
                game.setStatus(2);
                gameMapper.updateById(game);
            }
            gameUserMapper.deleteById(exist.getId());
        }
    }

    @Transactional
    public void deleteUser(Long gameId, Long userId) {
        Long hostId = UserContext.userId();
        Game game = gameMapper.selectById(gameId);
        if (game == null) {
            throw new BizException("组局不存在");
        }
        if (!hostId.equals(game.getUserId())) {
            throw new BizException("仅房主可操作");
        }
        gameUserMapper.delete(new LambdaQueryWrapper<GameUser>()
                .eq(GameUser::getGameId, gameId).eq(GameUser::getUserId, userId));
    }

    private Map<String, Object> toGameMap(Game game) {
        Map<String, Object> map = new HashMap<>();
        map.put("gameId", game.getId());
        map.put("userId", game.getUserId());
        map.put("storeId", game.getStoreId());
        map.put("roomId", game.getRoomId());
        map.put("ruleDesc", game.getRuleDesc());
        map.put("userNum", game.getUserNum());
        map.put("startTime", DateUtil.display(game.getStartTime()));
        map.put("endTime", DateUtil.display(game.getEndTime()));
        map.put("status", game.getStatus());
        List<Long> playUserIds = gameUserMapper.selectList(new LambdaQueryWrapper<GameUser>()
                        .eq(GameUser::getGameId, game.getId()))
                .stream().map(GameUser::getUserId).collect(Collectors.toList());
        map.put("playUserIds", playUserIds);
        List<Map<String, Object>> players = new ArrayList<>();
        for (Long uid : playUserIds) {
            Member member = memberMapper.selectById(uid);
            Map<String, Object> p = new HashMap<>();
            p.put("userId", uid);
            p.put("nickname", member == null ? null : member.getNickname());
            p.put("avatar", member == null ? null : member.getAvatar());
            players.add(p);
        }
        map.put("players", players);
        Store store = storeMapper.selectById(game.getStoreId());
        map.put("storeName", store == null ? null : store.getStoreName());
        Room room = game.getRoomId() == null ? null : roomMapper.selectById(game.getRoomId());
        map.put("roomName", room == null ? null : room.getRoomName());
        Member host = memberMapper.selectById(game.getUserId());
        map.put("hostName", host == null ? null : host.getNickname());
        return map;
    }
}
