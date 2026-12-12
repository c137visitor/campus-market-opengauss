package com.campus.market.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 我的收藏列表项 (收藏 + 商品 + 卖家昵称 + 分类名)
 */
@Data
public class FavoriteDetailVO {

    private Long id;

    private Long goodsId;

    private String title;

    private BigDecimal price;

    /** 商品状态: 0-下架 1-在售 2-已售出 */
    private Integer status;

    private String sellerNickname;

    private String categoryName;

    private LocalDateTime createdAt;
}
