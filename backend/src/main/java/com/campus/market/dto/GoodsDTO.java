package com.campus.market.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GoodsDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题最长 100 字")
    private String title;

    @Size(max = 2000, message = "描述最长 2000 字")
    private String description;

    /** 标签列表, 转为 JSON 存储 */
    private List<String> tags;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0", message = "价格不能为负")
    private BigDecimal price;

    @DecimalMin(value = "0", message = "原价不能为负")
    private BigDecimal originalPrice;

    @NotNull(message = "请选择分类")
    private Long categoryId;
}
