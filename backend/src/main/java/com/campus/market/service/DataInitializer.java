package com.campus.market.service;

import com.campus.market.entity.Category;
import com.campus.market.entity.Goods;
import com.campus.market.entity.User;
import com.campus.market.mapper.CategoryMapper;
import com.campus.market.mapper.GoodsMapper;
import com.campus.market.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 首次启动时自动初始化演示数据 (分类在 init.sql 中预置, 此处做兜底)
 * 演示账号: admin/admin123 (管理员), zhangsan~zhaoliu/123456 (学生)
 */
@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final GoodsMapper goodsMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DataInitializer(CategoryMapper categoryMapper, UserMapper userMapper,
                           GoodsMapper goodsMapper) {
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
        this.goodsMapper = goodsMapper;
    }

    @Override
    public void run(String... args) {
        initCategories();
        initUsers();
        initGoods();
    }

    private void initCategories() {
        if (categoryMapper.selectCount(null) > 0) {
            return;
        }
        List.of("图书教材", "数码电子", "生活用品", "运动户外", "服饰鞋包", "其他")
                .forEach(name -> {
                    Category c = new Category();
                    c.setName(name);
                    categoryMapper.insert(c);
                });
        log.info("已初始化商品分类");
    }

    private void initUsers() {
        if (userMapper.selectCount(null) > 0) {
            return;
        }
        // 管理员
        insertUser("admin", "admin123", "管理员", "13800000000", "admin");
        // 学生
        insertUser("zhangsan", "123456", "张三", "13800000001", "student");
        insertUser("lisi", "123456", "李四", "13800000002", "student");
        insertUser("wangwu", "123456", "王五", "13800000003", "student");
        insertUser("zhaoliu", "123456", "赵六", "13800000004", "student");
        log.info("已初始化演示账号: admin/admin123, zhangsan~zhaoliu/123456");
    }

    private void insertUser(String username, String rawPassword, String nickname,
                            String phone, String role) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(encoder.encode(rawPassword));
        u.setNickname(nickname);
        u.setPhone(phone);
        u.setRole(role);
        u.setStatus(1);
        userMapper.insert(u);
    }

    private void initGoods() {
        if (goodsMapper.selectCount(null) > 0) {
            return;
        }
        // 分类: 1-图书教材 2-数码电子 3-生活用品 4-运动户外 5-服饰鞋包 6-其他
        // 卖家: 2-张三 3-李四 4-王五 5-赵六
        insertGoods(2L, 1L, "《数据库系统概论》第五版教材", "考研上岸，教材九成新，无笔记无折痕，附期末复习资料。", "[\"教材\",\"九成新\"]", "35.00", "49.80", 156);
        insertGoods(2L, 2L, "罗技 G610 机械键盘 青轴", "自用一年，键帽无打油，送拔键器，宿舍自提。", "[\"外设\",\"青轴\"]", "150.00", "499.00", 342);
        insertGoods(3L, 2L, "AirPods 二代 蓝牙耳机", "考研上岸出，续航正常，配充电盒，可当场试听。", "[\"耳机\",\"正品\"]", "299.00", "999.00", 521);
        insertGoods(3L, 1L, "考研数学复习全书 张宇", "只划了前两章，其余全新，送错题本。", "[\"考研\",\"数学\"]", "20.00", "66.00", 98);
        insertGoods(4L, 3L, "宿舍小冰箱 45L", "毕业出，制冷正常，静音省电，适合宿舍放饮料水果。", "[\"毕业甩卖\"]", "120.00", "299.00", 410);
        insertGoods(4L, 4L, "山地自行车 26寸", "骑了一年，变速灵敏，轮胎新换，送车锁。", "[\"山地车\",\"可小刀\"]", "450.00", "1299.00", 287);
        insertGoods(5L, 2L, "27 寸 AOC 显示器", "2K 分辨率，IPS 屏，无坏点，宿舍组双屏利器。", "[\"显示器\",\"2K\"]", "500.00", "1099.00", 233);
        insertGoods(5L, 1L, "大学英语四六级真题集 全套", "真题+解析全套，答案页无书写，附听力音频网盘。", "[\"英语\",\"四六级\"]", "15.00", "39.80", 76);
        insertGoods(2L, 3L, "加湿器 小米", "静音加湿，宿舍冬季必备，带夜灯功能。", "[\"加湿器\",\"静音\"]", "30.00", "89.00", 64);
        insertGoods(3L, 4L, "斯伯丁篮球 7号", "正品斯伯丁，气压正常，训练用无变形。", "[\"篮球\",\"正品\"]", "60.00", "199.00", 121);
        insertGoods(4L, 5L, "双肩包 全新未拆吊牌", "参加活动送的，全新没用过，可装 15.6 寸电脑。", "[\"全新\"]", "50.00", "199.00", 45);
        insertGoods(5L, 4L, "瑜伽垫 加厚防滑", "八成新，已消毒，附收纳袋。", "[\"瑜伽\",\"加厚\"]", "20.00", "59.00", 33);
        insertGoods(2L, 6L, "民谣吉他 41寸", "入门琴，音色不错，弦已换新，送吉他包和拨片。", "[\"吉他\",\"入门\"]", "280.00", "780.00", 178);
        insertGoods(3L, 3L, "收纳箱三件套", "毕业出，可折叠收纳箱，规格 60/45/30L。", "[\"收纳\",\"毕业甩卖\"]", "25.00", "79.00", 52);
        insertGoods(4L, 5L, "帆布鞋 43 码", "买大了没穿过几次，鞋底无磨损，可试穿。", "[\"帆布鞋\",\"43码\"]", "40.00", "159.00", 29);
        log.info("已初始化演示商品 15 件");
    }

    private void insertGoods(Long sellerId, Long categoryId, String title, String description,
                             String tags, String price, String originalPrice, int views) {
        Goods g = new Goods();
        g.setSellerId(sellerId);
        g.setCategoryId(categoryId);
        g.setTitle(title);
        g.setDescription(description);
        g.setTags(tags);
        g.setPrice(new BigDecimal(price));
        g.setOriginalPrice(new BigDecimal(originalPrice));
        g.setStatus(1);
        g.setViewCount(views);
        goodsMapper.insert(g);
    }
}
