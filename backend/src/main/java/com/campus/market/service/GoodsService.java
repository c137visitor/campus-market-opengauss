package com.campus.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.market.common.BizException;
import com.campus.market.dto.GoodsDTO;
import com.campus.market.entity.Goods;
import com.campus.market.mapper.CategoryMapper;
import com.campus.market.mapper.GoodsDetailMapper;
import com.campus.market.mapper.GoodsMapper;
import com.campus.market.util.UserContext;
import com.campus.market.vo.GoodsDetailVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GoodsService {

    private final GoodsMapper goodsMapper;
    private final GoodsDetailMapper goodsDetailMapper;
    private final CategoryMapper categoryMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public GoodsService(GoodsMapper goodsMapper, GoodsDetailMapper goodsDetailMapper,
                        CategoryMapper categoryMapper) {
        this.goodsMapper = goodsMapper;
        this.goodsDetailMapper = goodsDetailMapper;
        this.categoryMapper = categoryMapper;
    }

    /** 商品列表: 分页 + 关键词搜索 + 分类筛选 + 排序 (查视图 v_goods_detail) */
    public IPage<GoodsDetailVO> page(int page, int size, String keyword, Long categoryId, String sort) {
        LambdaQueryWrapper<GoodsDetailVO> qw = new LambdaQueryWrapper<>();
        qw.eq(GoodsDetailVO::getStatus, 1);
        if (categoryId != null) {
            qw.eq(GoodsDetailVO::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(GoodsDetailVO::getTitle, keyword)
                    .or().like(GoodsDetailVO::getDescription, keyword));
        }
        switch (sort == null ? "latest" : sort) {
            case "price_asc" -> qw.orderByAsc(GoodsDetailVO::getPrice);
            case "price_desc" -> qw.orderByDesc(GoodsDetailVO::getPrice);
            case "hot" -> qw.orderByDesc(GoodsDetailVO::getViewCount);
            default -> qw.orderByDesc(GoodsDetailVO::getCreatedAt);
        }
        return goodsDetailMapper.selectDetailPage(new Page<>(page, size), qw);
    }

    /** 商品详情: 浏览量 +1 */
    public GoodsDetailVO detail(Long id) {
        GoodsDetailVO vo = goodsDetailMapper.selectDetailById(id);
        if (vo == null) {
            throw new BizException("商品不存在");
        }
        goodsMapper.update(null, Wrappers.<Goods>lambdaUpdate()
                .setSql("view_count = view_count + 1")
                .eq(Goods::getId, id));
        vo.setViewCount(vo.getViewCount() == null ? 1 : vo.getViewCount() + 1);
        return vo;
    }

    public Long publish(GoodsDTO dto) {
        if (categoryMapper.selectById(dto.getCategoryId()) == null) {
            throw new BizException("分类不存在");
        }
        Goods goods = new Goods();
        goods.setSellerId(UserContext.getUserId());
        goods.setCategoryId(dto.getCategoryId());
        goods.setTitle(dto.getTitle());
        goods.setDescription(dto.getDescription());
        goods.setTags(toJson(dto.getTags()));
        goods.setPrice(dto.getPrice());
        goods.setOriginalPrice(dto.getOriginalPrice());
        goods.setStatus(1);
        goods.setViewCount(0);
        goodsMapper.insert(goods);
        return goods.getId();
    }

    public void update(Long id, GoodsDTO dto) {
        Goods goods = requireOwn(id);
        if (goods.getStatus() == 2) {
            throw new BizException("已售出的商品不可编辑");
        }
        if (categoryMapper.selectById(dto.getCategoryId()) == null) {
            throw new BizException("分类不存在");
        }
        Goods update = new Goods();
        update.setId(id);
        update.setCategoryId(dto.getCategoryId());
        update.setTitle(dto.getTitle());
        update.setDescription(dto.getDescription());
        update.setTags(toJson(dto.getTags()));
        update.setPrice(dto.getPrice());
        update.setOriginalPrice(dto.getOriginalPrice());
        update.setUpdatedAt(LocalDateTime.now());
        goodsMapper.updateById(update);
    }

    /** 下架自己的商品: 1 在售 -> 0 下架 */
    public void off(Long id) {
        Goods goods = requireOwn(id);
        if (goods.getStatus() != 1) {
            throw new BizException("仅可下架在售商品");
        }
        changeStatus(id, 0, 1);
    }

    /** 重新上架: 0 下架 -> 1 在售 */
    public void on(Long id) {
        requireOwn(id);
        changeStatus(id, 1, 0);
    }

    /** 我发布的商品 */
    public IPage<GoodsDetailVO> mine(int page, int size) {
        LambdaQueryWrapper<GoodsDetailVO> qw = new LambdaQueryWrapper<>();
        qw.eq(GoodsDetailVO::getSellerId, UserContext.getUserId())
                .orderByDesc(GoodsDetailVO::getCreatedAt);
        return goodsDetailMapper.selectDetailPage(new Page<>(page, size), qw);
    }

    private Goods requireOwn(Long id) {
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) {
            throw new BizException("商品不存在");
        }
        if (!goods.getSellerId().equals(UserContext.getUserId())) {
            throw new BizException("无权操作他人的商品");
        }
        return goods;
    }

    private int changeStatus(Long id, int to, int from) {
        return goodsMapper.update(null, new LambdaUpdateWrapper<Goods>()
                .set(Goods::getStatus, to)
                .set(Goods::getUpdatedAt, LocalDateTime.now())
                .eq(Goods::getId, id)
                .eq(Goods::getStatus, from));
    }

    private String toJson(List<String> tags) {
        try {
            return objectMapper.writeValueAsString(tags == null ? List.of() : tags);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }
}
