package com.campus.market.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.market.vo.OrderDetailVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 订单详情视图 v_order_detail 的查询 Mapper
 */
public interface OrderDetailMapper extends BaseMapper<OrderDetailVO> {

    @Select("SELECT * FROM v_order_detail ${ew.customSqlSegment}")
    IPage<OrderDetailVO> selectDetailPage(Page<?> page, @Param("ew") Wrapper<OrderDetailVO> wrapper);
}
