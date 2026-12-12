package com.campus.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.market.entity.Category;
import com.campus.market.vo.CategoryStatVO;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CategoryMapper extends BaseMapper<Category> {

    /** 分类销售统计 (视图 v_category_stat) */
    @Select("SELECT * FROM v_category_stat ORDER BY deal_amount DESC")
    List<CategoryStatVO> selectCategoryStat();
}
