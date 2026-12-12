package com.campus.market.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.market.vo.GoodsDetailVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 商品详情视图 v_goods_detail 的查询 Mapper
 * (独立 BaseMapper 使 MyBatis-Plus 为视图 VO 构建 lambda 缓存)
 */
public interface GoodsDetailMapper extends BaseMapper<GoodsDetailVO> {

    @Select("SELECT * FROM v_goods_detail ${ew.customSqlSegment}")
    IPage<GoodsDetailVO> selectDetailPage(Page<?> page, @Param("ew") Wrapper<GoodsDetailVO> wrapper);

    @Select("SELECT * FROM v_goods_detail WHERE id = #{id}")
    GoodsDetailVO selectDetailById(@Param("id") Long id);
}
