package com.campus.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.market.entity.Orders;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Map;

public interface OrdersMapper extends BaseMapper<Orders> {

    /** 下单: 存储函数 fn_create_order 封装存储过程 proc_create_order (行锁 + 事务, 防止一物多卖) */
    @Select("SELECT * FROM fn_create_order(#{goodsId}, #{buyerId})")
    Map<String, Object> callCreateOrder(@Param("goodsId") Long goodsId,
                                        @Param("buyerId") Long buyerId);

    /** 取消订单: 存储函数 fn_cancel_order 封装存储过程 proc_cancel_order (商品自动重新上架) */
    @Select("SELECT * FROM fn_cancel_order(#{orderId}, #{userId})")
    Map<String, Object> callCancelOrder(@Param("orderId") Long orderId,
                                        @Param("userId") Long userId);

    /** 卖家确认订单: 0 待确认 -> 1 交易中 */
    @Update("UPDATE orders SET status = 1, updated_at = now() " +
            "WHERE id = #{orderId} AND seller_id = #{userId} AND status = 0")
    int confirmBySeller(@Param("orderId") Long orderId, @Param("userId") Long userId);

    /** 买家确认完成: 1 交易中 -> 2 已完成 */
    @Update("UPDATE orders SET status = 2, updated_at = now() " +
            "WHERE id = #{orderId} AND buyer_id = #{userId} AND status = 1")
    int finishByBuyer(@Param("orderId") Long orderId, @Param("userId") Long userId);

    @Select("SELECT count(*) FROM orders")
    long countAll();

    @Select("SELECT COALESCE(sum(price), 0) FROM orders WHERE status = 2")
    java.math.BigDecimal sumDealAmount();
}
