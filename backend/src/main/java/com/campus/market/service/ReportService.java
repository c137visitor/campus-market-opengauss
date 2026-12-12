package com.campus.market.service;

import com.campus.market.common.BizException;
import com.campus.market.dto.ReportDTO;
import com.campus.market.entity.Goods;
import com.campus.market.entity.Report;
import com.campus.market.mapper.GoodsMapper;
import com.campus.market.mapper.ReportMapper;
import com.campus.market.util.UserContext;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final ReportMapper reportMapper;
    private final GoodsMapper goodsMapper;

    public ReportService(ReportMapper reportMapper, GoodsMapper goodsMapper) {
        this.reportMapper = reportMapper;
        this.goodsMapper = goodsMapper;
    }

    /**
     * 举报商品: 数据库触发器 trg_report_auto_off
     * 会在同一商品待处理举报数 >= 3 时自动下架该商品
     */
    public void create(ReportDTO dto) {
        Goods goods = goodsMapper.selectById(dto.getGoodsId());
        if (goods == null) {
            throw new BizException("商品不存在");
        }
        if (goods.getSellerId().equals(UserContext.getUserId())) {
            throw new BizException("不能举报自己发布的商品");
        }
        Report report = new Report();
        report.setGoodsId(dto.getGoodsId());
        report.setReporterId(UserContext.getUserId());
        report.setReason(dto.getReason());
        report.setStatus(0);
        try {
            reportMapper.insert(report);
        } catch (DuplicateKeyException e) {
            throw new BizException("已举报过该商品，请等待管理员处理");
        }
    }
}
