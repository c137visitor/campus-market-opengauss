package com.campus.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.market.common.BizException;
import com.campus.market.entity.Goods;
import com.campus.market.entity.Report;
import com.campus.market.entity.User;
import com.campus.market.mapper.CategoryMapper;
import com.campus.market.mapper.GoodsDetailMapper;
import com.campus.market.mapper.GoodsMapper;
import com.campus.market.mapper.OrderDetailMapper;
import com.campus.market.mapper.OrdersMapper;
import com.campus.market.mapper.ReportDetailMapper;
import com.campus.market.mapper.ReportMapper;
import com.campus.market.mapper.UserMapper;
import com.campus.market.vo.GoodsDetailVO;
import com.campus.market.vo.OrderDetailVO;
import com.campus.market.vo.ReportDetailVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AdminService {

    private final UserMapper userMapper;
    private final GoodsMapper goodsMapper;
    private final GoodsDetailMapper goodsDetailMapper;
    private final OrdersMapper ordersMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final ReportMapper reportMapper;
    private final ReportDetailMapper reportDetailMapper;
    private final CategoryMapper categoryMapper;

    public AdminService(UserMapper userMapper, GoodsMapper goodsMapper,
                        GoodsDetailMapper goodsDetailMapper,
                        OrdersMapper ordersMapper, OrderDetailMapper orderDetailMapper,
                        ReportMapper reportMapper, ReportDetailMapper reportDetailMapper,
                        CategoryMapper categoryMapper) {
        this.userMapper = userMapper;
        this.goodsMapper = goodsMapper;
        this.goodsDetailMapper = goodsDetailMapper;
        this.ordersMapper = ordersMapper;
        this.orderDetailMapper = orderDetailMapper;
        this.reportMapper = reportMapper;
        this.reportDetailMapper = reportDetailMapper;
        this.categoryMapper = categoryMapper;
    }

    /** 统计看板: 各项统计来自视图与聚合查询 */
    public Map<String, Object> stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("studentCount", userMapper.countStudents());
        stats.put("bannedCount", userMapper.countBanned());
        stats.put("goodsCount", goodsMapper.countAll());
        stats.put("onSaleCount", goodsMapper.countOnSale());
        stats.put("orderCount", ordersMapper.countAll());
        stats.put("dealAmount", ordersMapper.sumDealAmount());
        stats.put("pendingReportCount", reportMapper.countPending());
        stats.put("categoryStat", categoryMapper.selectCategoryStat());
        return stats;
    }

    public IPage<User> users(int page, int size, String keyword) {
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword));
        }
        qw.orderByAsc(User::getId);
        IPage<User> result = userMapper.selectPage(new Page<>(page, size), qw);
        result.getRecords().forEach(u -> u.setPassword(null));
        return result;
    }

    public void ban(Long userId) {
        setUserStatus(userId, 0);
    }

    public void unban(Long userId) {
        setUserStatus(userId, 1);
    }

    private void setUserStatus(Long userId, int status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if ("admin".equals(user.getRole())) {
            throw new BizException("不能操作管理员账号");
        }
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .set(User::getStatus, status)
                .eq(User::getId, userId));
    }

    /** 全部商品 (含下架/已售) */
    public IPage<GoodsDetailVO> goods(int page, int size, Integer status, String keyword) {
        LambdaQueryWrapper<GoodsDetailVO> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(GoodsDetailVO::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(GoodsDetailVO::getTitle, keyword)
                    .or().like(GoodsDetailVO::getSellerNickname, keyword));
        }
        qw.orderByDesc(GoodsDetailVO::getCreatedAt);
        return goodsDetailMapper.selectDetailPage(new Page<>(page, size), qw);
    }

    public void offGoods(Long goodsId) {
        int rows = goodsMapper.update(null, new LambdaUpdateWrapper<Goods>()
                .set(Goods::getStatus, 0)
                .set(Goods::getUpdatedAt, LocalDateTime.now())
                .eq(Goods::getId, goodsId)
                .eq(Goods::getStatus, 1));
        if (rows == 0) {
            throw new BizException("商品不存在或不在售");
        }
    }

    public void onGoods(Long goodsId) {
        int rows = goodsMapper.update(null, new LambdaUpdateWrapper<Goods>()
                .set(Goods::getStatus, 1)
                .set(Goods::getUpdatedAt, LocalDateTime.now())
                .eq(Goods::getId, goodsId)
                .eq(Goods::getStatus, 0));
        if (rows == 0) {
            throw new BizException("商品不存在或不是下架状态");
        }
    }

    public IPage<OrderDetailVO> orders(int page, int size, Integer status) {
        LambdaQueryWrapper<OrderDetailVO> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(OrderDetailVO::getStatus, status);
        }
        qw.orderByDesc(OrderDetailVO::getCreatedAt);
        return orderDetailMapper.selectDetailPage(new Page<>(page, size), qw);
    }

    public IPage<ReportDetailVO> reports(int page, int size, Integer status) {
        LambdaQueryWrapper<ReportDetailVO> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(ReportDetailVO::getStatus, status);
        }
        qw.orderByDesc(ReportDetailVO::getCreatedAt);
        return reportDetailMapper.selectDetailPage(new Page<>(page, size), qw);
    }

    /** 处理举报: 举报置为已处理, 商品强制下架 */
    public void handleReport(Long reportId) {
        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new BizException("举报不存在");
        }
        int rows = reportMapper.handle(reportId);
        if (rows == 0) {
            throw new BizException("该举报已处理过");
        }
        reportMapper.offGoods(report.getGoodsId());
    }

    public void rejectReport(Long reportId) {
        int rows = reportMapper.reject(reportId);
        if (rows == 0) {
            throw new BizException("该举报已处理过");
        }
    }
}
