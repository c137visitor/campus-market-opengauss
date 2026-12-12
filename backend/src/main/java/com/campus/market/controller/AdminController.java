package com.campus.market.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.market.common.Result;
import com.campus.market.entity.User;
import com.campus.market.service.AdminService;
import com.campus.market.service.OrderService;
import com.campus.market.vo.GoodsDetailVO;
import com.campus.market.vo.OrderDetailVO;
import com.campus.market.vo.ReportDetailVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final OrderService orderService;

    public AdminController(AdminService adminService, OrderService orderService) {
        this.adminService = adminService;
        this.orderService = orderService;
    }

    /** 统计看板 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(adminService.stats());
    }

    /** 用户列表 */
    @GetMapping("/users")
    public Result<IPage<User>> users(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String keyword) {
        return Result.ok(adminService.users(page, size, keyword));
    }

    @PutMapping("/users/{id}/ban")
    public Result<Void> ban(@PathVariable Long id) {
        adminService.ban(id);
        return Result.ok();
    }

    @PutMapping("/users/{id}/unban")
    public Result<Void> unban(@PathVariable Long id) {
        adminService.unban(id);
        return Result.ok();
    }

    /** 商品管理 (全部状态) */
    @GetMapping("/goods")
    public Result<IPage<GoodsDetailVO>> goods(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) String keyword) {
        return Result.ok(adminService.goods(page, size, status, keyword));
    }

    @PutMapping("/goods/{id}/off")
    public Result<Void> offGoods(@PathVariable Long id) {
        adminService.offGoods(id);
        return Result.ok();
    }

    @PutMapping("/goods/{id}/on")
    public Result<Void> onGoods(@PathVariable Long id) {
        adminService.onGoods(id);
        return Result.ok();
    }

    /** 订单管理 */
    @GetMapping("/orders")
    public Result<IPage<OrderDetailVO>> orders(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size,
                                               @RequestParam(required = false) Integer status) {
        return Result.ok(orderService.all(page, size, status));
    }

    /** 举报管理 */
    @GetMapping("/reports")
    public Result<IPage<ReportDetailVO>> reports(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 @RequestParam(required = false) Integer status) {
        return Result.ok(adminService.reports(page, size, status));
    }

    @PutMapping("/reports/{id}/handle")
    public Result<Void> handleReport(@PathVariable Long id) {
        adminService.handleReport(id);
        return Result.ok();
    }

    @PutMapping("/reports/{id}/reject")
    public Result<Void> rejectReport(@PathVariable Long id) {
        adminService.rejectReport(id);
        return Result.ok();
    }
}
