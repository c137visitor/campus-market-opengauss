package com.campus.market.vo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品详情 (映射视图 v_goods_detail)
 */
@Data
@TableName("v_goods_detail")
public class GoodsDetailVO {

    private Long id;

    private Long sellerId;

    private String sellerNickname;

    private Long categoryId;

    private String categoryName;

    private String title;

    private String description;

    private String tags;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer status;

    private Integer viewCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
