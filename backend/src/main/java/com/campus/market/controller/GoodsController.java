package com.campus.market.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.market.common.Result;
import com.campus.market.dto.GoodsDTO;
import com.campus.market.service.GoodsService;
import com.campus.market.vo.GoodsDetailVO;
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
@RequestMapping("/api/goods")
public class GoodsController {

    private final GoodsService goodsService;

    public GoodsController(GoodsService goodsService) {
        this.goodsService = goodsService;
    }

    /** 商品列表: 分页/搜索/分类/排序 (匿名可访问) */
    @GetMapping
    public Result<IPage<GoodsDetailVO>> page(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "12") int size,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Long categoryId,
                                             @RequestParam(defaultValue = "latest") String sort) {
        return Result.ok(goodsService.page(page, size, keyword, categoryId, sort));
    }

    /** 商品详情 (匿名可访问) */
    @GetMapping("/{id}")
    public Result<GoodsDetailVO> detail(@PathVariable Long id) {
        return Result.ok(goodsService.detail(id));
    }

    /** 发布商品 */
    @PostMapping
    public Result<Map<String, Long>> publish(@Valid @RequestBody GoodsDTO dto) {
        return Result.ok(Map.of("id", goodsService.publish(dto)));
    }

    /** 编辑商品 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody GoodsDTO dto) {
        goodsService.update(id, dto);
        return Result.ok();
    }

    /** 下架 */
    @PutMapping("/{id}/off")
    public Result<Void> off(@PathVariable Long id) {
        goodsService.off(id);
        return Result.ok();
    }

    /** 重新上架 */
    @PutMapping("/{id}/on")
    public Result<Void> on(@PathVariable Long id) {
        goodsService.on(id);
        return Result.ok();
    }

    /** 我发布的商品 */
    @GetMapping("/mine")
    public Result<IPage<GoodsDetailVO>> mine(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        return Result.ok(goodsService.mine(page, size));
    }
}
