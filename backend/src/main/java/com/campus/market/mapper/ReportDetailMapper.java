package com.campus.market.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.market.vo.ReportDetailVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 举报详情视图 v_report_detail 的查询 Mapper
 */
public interface ReportDetailMapper extends BaseMapper<ReportDetailVO> {

    @Select("SELECT * FROM v_report_detail ${ew.customSqlSegment}")
    IPage<ReportDetailVO> selectDetailPage(Page<?> page, @Param("ew") Wrapper<ReportDetailVO> wrapper);
}
