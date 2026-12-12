package com.campus.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.market.common.BizException;
import com.campus.market.mapper.OrderDetailMapper;
import com.campus.market.mapper.OrdersMapper;
import com.campus.market.util.UserContext;
import com.campus.market.vo.OrderDetailVO;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OrderService {

    private final OrdersMapper ordersMapper;
    private final OrderDetailMapper orderDetailMapper;

    public OrderService(OrdersMapper ordersMapper, OrderDetailMapper orderDetailMapper) {
        this.ordersMapper = ordersMapper;
        this.orderDetailMapper = orderDetailMapper;
    }

    /**
     * 下单: 调用存储函数 fn_create_order (内部封装存储过程 proc_create_order),
     * 事务内 SELECT ... FOR UPDATE 锁商品行, 防止并发下一物多卖
     */
    public String create(Long goodsId) {
        Map<String, Object> result = ordersMapper.callCreateOrder(goodsId, UserContext.getUserId());
        int code = ((Number) result.get("result")).intValue();
        if (code != 0) {
            throw new BizException((String) result.get("msg"));
        }
        return (String) result.get("order_no");
    }

    /** 取消订单: 调用存储函数 fn_cancel_order (内部封装存储过程), 商品自动重新上架 */
    public void cancel(Long orderId) {
        Map<String, Object> result = ordersMapper.callCancelOrder(orderId, UserContext.getUserId());
        int code = ((Number) result.get("result")).intValue();
        if (code != 0) {
            throw new BizException((String) result.get("msg"));
        }
    }

    /** 卖家确认: 0 待确认 -> 1 交易中 */
    public void confirm(Long orderId) {
        int rows = ordersMapper.confirmBySeller(orderId, UserContext.getUserId());
        if (rows == 0) {
            throw new BizException("订单不存在、非卖家本人或状态不允许确认");
        }
    }

    /** 买家确认完成: 1 交易中 -> 2 已完成 */
    public void finish(Long orderId) {
        int rows = ordersMapper.finishByBuyer(orderId, UserContext.getUserId());
        if (rows == 0) {
            throw new BizException("订单不存在、非买家本人或状态不允许完成");
        }
    }

    /** 我买到的 */
    public IPage<OrderDetailVO> bought(int page, int size) {
        return pageBy(page, size, new LambdaQueryWrapper<OrderDetailVO>()
                .eq(OrderDetailVO::getBuyerId, UserContext.getUserId()));
    }

    /** 我卖出的 */
    public IPage<OrderDetailVO> sold(int page, int size) {
        return pageBy(page, size, new LambdaQueryWrapper<OrderDetailVO>()
                .eq(OrderDetailVO::getSellerId, UserContext.getUserId()));
    }

    /** 全部订单 (管理员) */
    public IPage<OrderDetailVO> all(int page, int size, Integer status) {
        LambdaQueryWrapper<OrderDetailVO> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(OrderDetailVO::getStatus, status);
        }
        return pageBy(page, size, qw);
    }

    private IPage<OrderDetailVO> pageBy(int page, int size, LambdaQueryWrapper<OrderDetailVO> qw) {
        qw.orderByDesc(OrderDetailVO::getCreatedAt);
        return orderDetailMapper.selectDetailPage(new Page<>(page, size), qw);
    }
}
