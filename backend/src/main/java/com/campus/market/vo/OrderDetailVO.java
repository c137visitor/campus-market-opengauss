package com.campus.market.vo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单详情 (映射视图 v_order_detail)
 */
@Data
@TableName("v_order_detail")
public class OrderDetailVO {

    private Long id;

    private String orderNo;

    private Long goodsId;

    private String goodsTitle;

    private BigDecimal price;

    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Long buyerId;

    private String buyerNickname;

    private Long sellerId;

    private String sellerNickname;
}
