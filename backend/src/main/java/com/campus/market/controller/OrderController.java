package com.campus.market.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.market.common.Result;
import com.campus.market.dto.OrderCreateDTO;
import com.campus.market.service.OrderService;
import com.campus.market.vo.OrderDetailVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** 下单 (存储过程 proc_create_order: 行锁 + 事务) */
    @PostMapping
    public Result<Map<String, String>> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.ok(Map.of("orderNo", orderService.create(dto.getGoodsId())));
    }

    /** 取消订单 (存储过程 proc_cancel_order: 商品自动重新上架) */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return Result.ok();
    }

    /** 卖家确认 */
    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        orderService.confirm(id);
        return Result.ok();
    }

    /** 买家确认完成 */
    @PutMapping("/{id}/finish")
    public Result<Void> finish(@PathVariable Long id) {
        orderService.finish(id);
        return Result.ok();
    }

    /** 我买到的 */
    @GetMapping("/bought")
    public Result<IPage<OrderDetailVO>> bought(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return Result.ok(orderService.bought(page, size));
    }

    /** 我卖出的 */
    @GetMapping("/sold")
    public Result<IPage<OrderDetailVO>> sold(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        return Result.ok(orderService.sold(page, size));
    }
}
