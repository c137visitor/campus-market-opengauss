package com.campus.market.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Orders {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long goodsId;

    private Long buyerId;

    private Long sellerId;

    /** 成交价快照 */
    private BigDecimal price;

    /** 0-待确认 1-已确认(交易中) 2-已完成 3-已取消 */
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
