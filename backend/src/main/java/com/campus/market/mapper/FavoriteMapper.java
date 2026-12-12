package com.campus.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.market.entity.Favorite;
import com.campus.market.vo.FavoriteDetailVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface FavoriteMapper extends BaseMapper<Favorite> {

    @Select("SELECT f.id, f.goods_id, g.title, g.price, g.status, " +
            "u.nickname AS seller_nickname, c.name AS category_name, f.created_at " +
            "FROM favorite f " +
            "JOIN goods g ON f.goods_id = g.id " +
            "JOIN users u ON g.seller_id = u.id " +
            "JOIN category c ON g.category_id = c.id " +
            "WHERE f.user_id = #{userId} " +
            "ORDER BY f.created_at DESC LIMIT #{size} OFFSET #{offset}")
    List<FavoriteDetailVO> selectFavoritePage(@Param("userId") Long userId,
                                              @Param("offset") long offset,
                                              @Param("size") long size);

    @Select("SELECT count(*) FROM favorite WHERE user_id = #{userId}")
    long countByUser(@Param("userId") Long userId);
}
