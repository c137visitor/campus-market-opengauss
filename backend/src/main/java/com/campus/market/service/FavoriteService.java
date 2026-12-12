package com.campus.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.market.common.BizException;
import com.campus.market.entity.Favorite;
import com.campus.market.mapper.FavoriteMapper;
import com.campus.market.mapper.GoodsMapper;
import com.campus.market.util.UserContext;
import com.campus.market.vo.FavoriteDetailVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final GoodsMapper goodsMapper;

    public FavoriteService(FavoriteMapper favoriteMapper, GoodsMapper goodsMapper) {
        this.favoriteMapper = favoriteMapper;
        this.goodsMapper = goodsMapper;
    }

    /** 收藏 (唯一约束 (user_id, goods_id) 防止重复收藏) */
    public void add(Long goodsId) {
        if (goodsMapper.selectById(goodsId) == null) {
            throw new BizException("商品不存在");
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(UserContext.getUserId());
        favorite.setGoodsId(goodsId);
        try {
            favoriteMapper.insert(favorite);
        } catch (DuplicateKeyException e) {
            throw new BizException("已收藏过该商品");
        }
    }

    public void remove(Long goodsId) {
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, UserContext.getUserId())
                .eq(Favorite::getGoodsId, goodsId));
    }

    public Map<String, Object> mine(int page, int size) {
        long total = favoriteMapper.countByUser(UserContext.getUserId());
        long offset = (long) (page - 1) * size;
        List<FavoriteDetailVO> list =
                favoriteMapper.selectFavoritePage(UserContext.getUserId(), offset, size);
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", list);
        return result;
    }
}
