package com.campus.market.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReportDTO {

    @NotNull(message = "商品不能为空")
    private Long goodsId;

    @NotBlank(message = "请填写举报理由")
    @Size(max = 200, message = "理由最长 200 字")
    private String reason;
}
