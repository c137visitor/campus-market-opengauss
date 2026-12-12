package com.campus.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.market.entity.Goods;
import org.apache.ibatis.annotations.Select;

public interface GoodsMapper extends BaseMapper<Goods> {

    @Select("SELECT count(*) FROM goods WHERE status = 1")
    long countOnSale();

    @Select("SELECT count(*) FROM goods")
    long countAll();
}
