package com.campus.market.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.market.config.JsonTypeHandler;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName(value = "goods", autoResultMap = true)
public class Goods {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sellerId;

    private Long categoryId;

    private String title;

    private String description;

    /** JSON 数组字符串 (openGauss JSON 列, 写入时用 JsonTypeHandler 声明类型) */
    @TableField(typeHandler = JsonTypeHandler.class)
    private String tags;

    private BigDecimal price;

    private BigDecimal originalPrice;

    /** 0-下架 1-在售 2-已售出 */
    private Integer status;

    private Integer viewCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
