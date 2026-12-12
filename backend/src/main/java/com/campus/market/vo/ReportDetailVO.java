package com.campus.market.vo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 举报详情 (映射视图 v_report_detail)
 */
@Data
@TableName("v_report_detail")
public class ReportDetailVO {

    private Long id;

    private Long goodsId;

    private String goodsTitle;

    private Integer goodsStatus;

    private Long reporterId;

    private String reporterNickname;

    private String reason;

    private Integer status;

    private LocalDateTime createdAt;
}
