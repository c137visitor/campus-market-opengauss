package com.campus.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.market.entity.Report;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface ReportMapper extends BaseMapper<Report> {

    /** 管理员处理举报: 0 待处理 -> 1 已处理 */
    @Update("UPDATE report SET status = 1 WHERE id = #{reportId} AND status = 0")
    int handle(@Param("reportId") Long reportId);

    /** 管理员驳回举报: 0 待处理 -> 2 已驳回 */
    @Update("UPDATE report SET status = 2 WHERE id = #{reportId} AND status = 0")
    int reject(@Param("reportId") Long reportId);

    /** 管理员下架商品 */
    @Update("UPDATE goods SET status = 0, updated_at = now() WHERE id = #{goodsId} AND status = 1")
    int offGoods(@Param("goodsId") Long goodsId);

    @Select("SELECT count(*) FROM report WHERE status = 0")
    long countPending();
}
