package com.campus.market.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 分类统计 (映射视图 v_category_stat)
 */
@Data
public class CategoryStatVO {

    private Long id;

    private String name;

    private Long onSaleCnt;

    private Long soldCnt;

    private Long dealCnt;

    private BigDecimal dealAmount;
}
