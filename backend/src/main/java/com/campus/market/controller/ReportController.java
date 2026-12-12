package com.campus.market.controller;

import com.campus.market.common.Result;
import com.campus.market.dto.ReportDTO;
import com.campus.market.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /** 举报商品 (触发器: 同一商品举报数 >= 3 自动下架) */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody ReportDTO dto) {
        reportService.create(dto);
        return Result.ok();
    }
}
