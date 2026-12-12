-- ============================================================================
-- 校园二手交易平台 数据库初始化脚本 (openGauss)
-- 数据库: campus_market    用户: market
-- 内容: 表结构 / 约束 / 索引 / 视图 / 触发器 / 存储过程 / 基础数据
-- 说明: 脚本幂等，可重复执行
-- ============================================================================

-- --------------------------- 1. 清理旧对象 ---------------------------
DROP VIEW IF EXISTS v_report_detail;
DROP VIEW IF EXISTS v_order_detail;
DROP VIEW IF EXISTS v_goods_detail;
DROP VIEW IF EXISTS v_category_stat;
DROP VIEW IF EXISTS v_seller_stat;
DROP VIEW IF EXISTS v_hot_goods;
DROP TRIGGER IF EXISTS trg_check_self_buy ON orders;
DROP TRIGGER IF EXISTS trg_report_auto_off ON report;
DROP FUNCTION IF EXISTS fn_check_self_buy();
DROP FUNCTION IF EXISTS fn_report_auto_off();
DROP FUNCTION IF EXISTS fn_create_order;
DROP FUNCTION IF EXISTS fn_cancel_order;
DROP PROCEDURE IF EXISTS proc_create_order;
DROP PROCEDURE IF EXISTS proc_cancel_order;
DROP TABLE IF EXISTS report;
DROP TABLE IF EXISTS favorite;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS goods;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS users;

-- --------------------------- 2. 建表 ---------------------------

-- 2.1 用户表
CREATE TABLE users (
    id          BIGSERIAL       PRIMARY KEY,
    username    VARCHAR(50)     NOT NULL,
    password    VARCHAR(100)    NOT NULL,
    nickname    VARCHAR(50)     NOT NULL,
    phone       VARCHAR(20),
    role        VARCHAR(10)     NOT NULL DEFAULT 'student',
    status      SMALLINT        NOT NULL DEFAULT 1,
    created_at  TIMESTAMP       NOT NULL DEFAULT now(),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_phone    UNIQUE (phone),
    CONSTRAINT ck_users_role     CHECK (role IN ('student', 'admin')),
    CONSTRAINT ck_users_status   CHECK (status IN (0, 1))
);
COMMENT ON TABLE users IS '用户表';
COMMENT ON COLUMN users.role IS '角色: student-学生, admin-管理员';
COMMENT ON COLUMN users.status IS '状态: 0-封禁, 1-正常';

-- 2.2 商品分类表
CREATE TABLE category (
    id   BIGSERIAL   PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    CONSTRAINT uk_category_name UNIQUE (name)
);
COMMENT ON TABLE category IS '商品分类表';

-- 2.3 商品表
CREATE TABLE goods (
    id             BIGSERIAL      PRIMARY KEY,
    seller_id      BIGINT         NOT NULL,
    category_id    BIGINT         NOT NULL,
    title          VARCHAR(100)   NOT NULL,
    description    TEXT,
    tags           JSON           DEFAULT '[]',
    price          NUMERIC(10,2)  NOT NULL,
    original_price NUMERIC(10,2),
    status         SMALLINT       NOT NULL DEFAULT 1,
    view_count     INTEGER        NOT NULL DEFAULT 0,
    created_at     TIMESTAMP      NOT NULL DEFAULT now(),
    updated_at     TIMESTAMP,
    CONSTRAINT fk_goods_seller       FOREIGN KEY (seller_id)   REFERENCES users(id),
    CONSTRAINT fk_goods_category     FOREIGN KEY (category_id) REFERENCES category(id),
    CONSTRAINT ck_goods_price        CHECK (price >= 0),
    CONSTRAINT ck_goods_original     CHECK (original_price IS NULL OR original_price >= 0),
    CONSTRAINT ck_goods_status       CHECK (status IN (0, 1, 2)),
    CONSTRAINT ck_goods_view_count   CHECK (view_count >= 0)
);
COMMENT ON TABLE goods IS '商品表';
COMMENT ON COLUMN goods.tags IS '标签数组, JSON 类型';
COMMENT ON COLUMN goods.status IS '状态: 0-下架, 1-在售, 2-已售出';

-- 2.4 收藏表
CREATE TABLE favorite (
    id         BIGSERIAL  PRIMARY KEY,
    user_id    BIGINT     NOT NULL,
    goods_id   BIGINT     NOT NULL,
    created_at TIMESTAMP  NOT NULL DEFAULT now(),
    CONSTRAINT fk_favorite_user  FOREIGN KEY (user_id)  REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_favorite_goods FOREIGN KEY (goods_id) REFERENCES goods(id) ON DELETE CASCADE,
    CONSTRAINT uk_favorite UNIQUE (user_id, goods_id)
);
COMMENT ON TABLE favorite IS '收藏表, 唯一约束防止重复收藏';

-- 2.5 订单表
CREATE TABLE orders (
    id         BIGSERIAL     PRIMARY KEY,
    order_no   VARCHAR(32)   NOT NULL,
    goods_id   BIGINT        NOT NULL,
    buyer_id   BIGINT        NOT NULL,
    seller_id  BIGINT        NOT NULL,
    price      NUMERIC(10,2) NOT NULL,
    status     SMALLINT      NOT NULL DEFAULT 0,
    created_at TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at TIMESTAMP,
    CONSTRAINT fk_orders_goods  FOREIGN KEY (goods_id)  REFERENCES goods(id),
    CONSTRAINT fk_orders_buyer  FOREIGN KEY (buyer_id)  REFERENCES users(id),
    CONSTRAINT fk_orders_seller FOREIGN KEY (seller_id) REFERENCES users(id),
    CONSTRAINT uk_orders_no     UNIQUE (order_no),
    CONSTRAINT ck_orders_price  CHECK (price >= 0),
    CONSTRAINT ck_orders_status CHECK (status IN (0, 1, 2, 3))
);
COMMENT ON TABLE orders IS '订单表, 成交价 price 为下单时价格快照';
COMMENT ON COLUMN orders.status IS '状态: 0-待确认, 1-已确认(交易中), 2-已完成, 3-已取消';

-- 2.6 举报表
CREATE TABLE report (
    id          BIGSERIAL     PRIMARY KEY,
    goods_id    BIGINT        NOT NULL,
    reporter_id BIGINT        NOT NULL,
    reason      VARCHAR(200)  NOT NULL,
    status      SMALLINT      NOT NULL DEFAULT 0,
    created_at  TIMESTAMP     NOT NULL DEFAULT now(),
    CONSTRAINT fk_report_goods    FOREIGN KEY (goods_id)    REFERENCES goods(id)    ON DELETE CASCADE,
    CONSTRAINT fk_report_reporter FOREIGN KEY (reporter_id) REFERENCES users(id)    ON DELETE CASCADE,
    CONSTRAINT uk_report UNIQUE (goods_id, reporter_id),
    CONSTRAINT ck_report_status CHECK (status IN (0, 1, 2))
);
COMMENT ON TABLE report IS '举报表, 唯一约束防止同一用户重复举报同一商品';
COMMENT ON COLUMN report.status IS '状态: 0-待处理, 1-已处理, 2-已驳回';

-- --------------------------- 3. 索引 ---------------------------
CREATE INDEX idx_goods_seller   ON goods(seller_id);
CREATE INDEX idx_goods_category ON goods(category_id);
CREATE INDEX idx_goods_status   ON goods(status);
CREATE INDEX idx_goods_price    ON goods(price);
CREATE INDEX idx_goods_created  ON goods(created_at);
CREATE INDEX idx_orders_buyer   ON orders(buyer_id);
CREATE INDEX idx_orders_seller  ON orders(seller_id);
CREATE INDEX idx_report_goods   ON report(goods_id);

-- --------------------------- 4. 视图 ---------------------------

-- 4.1 商品详情视图 (商品 + 卖家昵称 + 分类名)
CREATE OR REPLACE VIEW v_goods_detail AS
SELECT g.id, g.seller_id, u.nickname AS seller_nickname,
       g.category_id, c.name AS category_name,
       g.title, g.description, g.tags, g.price, g.original_price,
       g.status, g.view_count, g.created_at, g.updated_at
FROM goods g
JOIN users u    ON g.seller_id = u.id
JOIN category c ON g.category_id = c.id;

-- 4.2 订单详情视图 (订单 + 商品标题 + 买卖双方昵称)
CREATE OR REPLACE VIEW v_order_detail AS
SELECT o.id, o.order_no, o.goods_id, g.title AS goods_title,
       o.price, o.status, o.created_at, o.updated_at,
       o.buyer_id,  bu.nickname AS buyer_nickname,
       o.seller_id, su.nickname AS seller_nickname
FROM orders o
JOIN goods g ON o.goods_id = g.id
JOIN users bu ON o.buyer_id = bu.id
JOIN users su ON o.seller_id = su.id;

-- 4.3 举报详情视图 (举报 + 商品标题 + 举报人昵称)
CREATE OR REPLACE VIEW v_report_detail AS
SELECT r.id, r.goods_id, g.title AS goods_title, g.status AS goods_status,
       r.reporter_id, u.nickname AS reporter_nickname,
       r.reason, r.status, r.created_at
FROM report r
JOIN goods g ON r.goods_id = g.id
JOIN users u ON r.reporter_id = u.id;

-- 4.4 分类销售统计视图
CREATE OR REPLACE VIEW v_category_stat AS
SELECT c.id, c.name,
       count(CASE WHEN g.status = 1 THEN 1 END)               AS on_sale_cnt,
       count(CASE WHEN g.status = 2 THEN 1 END)               AS sold_cnt,
       count(CASE WHEN o.status = 2 THEN 1 END)               AS deal_cnt,
       COALESCE(sum(CASE WHEN o.status = 2 THEN o.price END), 0) AS deal_amount
FROM category c
LEFT JOIN goods g  ON g.category_id = c.id
LEFT JOIN orders o ON o.goods_id = g.id
GROUP BY c.id, c.name;

-- 4.5 卖家销售统计视图
CREATE OR REPLACE VIEW v_seller_stat AS
SELECT u.id, u.nickname,
       count(DISTINCT g.id)                                     AS published_cnt,
       count(DISTINCT CASE WHEN g.status = 2 THEN g.id END)     AS sold_cnt,
       COALESCE(sum(CASE WHEN o.status = 2 THEN o.price END), 0) AS deal_amount
FROM users u
LEFT JOIN goods g  ON g.seller_id = u.id
LEFT JOIN orders o ON o.goods_id = g.id
GROUP BY u.id, u.nickname;

-- 4.6 热门商品视图 (按浏览量排序的在售商品)
CREATE OR REPLACE VIEW v_hot_goods AS
SELECT g.id, g.title, g.price, g.view_count, g.created_at,
       u.nickname AS seller_nickname, c.name AS category_name
FROM goods g
JOIN users u    ON g.seller_id = u.id
JOIN category c ON g.category_id = c.id
WHERE g.status = 1
ORDER BY g.view_count DESC, g.created_at DESC;

-- --------------------------- 5. 触发器 ---------------------------

-- 5.1 举报自动下架: 同一商品待处理举报数 >= 3 时自动下架
CREATE OR REPLACE FUNCTION fn_report_auto_off() RETURNS TRIGGER AS $$
DECLARE
    v_cnt INTEGER;
BEGIN
    SELECT count(*) INTO v_cnt
    FROM report
    WHERE goods_id = NEW.goods_id AND status = 0;

    IF v_cnt >= 3 THEN
        UPDATE goods
        SET status = 0, updated_at = now()
        WHERE id = NEW.goods_id AND status = 1;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_report_auto_off
AFTER INSERT ON report
FOR EACH ROW EXECUTE PROCEDURE fn_report_auto_off();

-- 5.2 禁止购买自己发布的商品 (数据库层兜底校验)
CREATE OR REPLACE FUNCTION fn_check_self_buy() RETURNS TRIGGER AS $$
BEGIN
    IF NEW.buyer_id = NEW.seller_id THEN
        RAISE EXCEPTION '不能购买自己发布的商品';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_check_self_buy
BEFORE INSERT ON orders
FOR EACH ROW EXECUTE PROCEDURE fn_check_self_buy();

-- --------------------------- 6. 存储过程 ---------------------------

-- 6.1 下单: 事务内行锁锁定商品, 校验后插入订单并将商品置为已售出
CREATE OR REPLACE PROCEDURE proc_create_order(
    IN  p_goods_id  BIGINT,
    IN  p_buyer_id  BIGINT,
    OUT p_order_no  VARCHAR(32),
    OUT p_result    INTEGER,
    OUT p_msg       VARCHAR(200)
) AS
DECLARE
    v_goods goods%ROWTYPE;
    v_cnt   INTEGER;
BEGIN
    -- 先校验商品是否存在 (openGauss 的 SELECT INTO 查无行会直接抛异常, 与 PG 行为不同)
    SELECT count(*) INTO v_cnt FROM goods WHERE id = p_goods_id;
    IF v_cnt = 0 THEN
        p_result := 1; p_msg := '商品不存在'; RETURN;
    END IF;

    -- 行级锁锁定商品记录, 防止并发下单导致一物多卖
    SELECT * INTO v_goods FROM goods WHERE id = p_goods_id FOR UPDATE;

    IF v_goods.status <> 1 THEN
        p_result := 2; p_msg := '商品当前不可购买'; RETURN;
    END IF;
    IF v_goods.seller_id = p_buyer_id THEN
        p_result := 3; p_msg := '不能购买自己发布的商品'; RETURN;
    END IF;

    p_order_no := 'O' || to_char(now(), 'YYYYMMDDHH24MISS') ||
                  lpad((floor(random() * 100000))::text, 5, '0');

    INSERT INTO orders(order_no, goods_id, buyer_id, seller_id, price)
    VALUES (p_order_no, p_goods_id, p_buyer_id, v_goods.seller_id, v_goods.price);

    UPDATE goods SET status = 2, updated_at = now() WHERE id = p_goods_id;

    p_result := 0; p_msg := '下单成功';
END;
/

-- 6.2 取消订单: 校验权限后订单置为已取消, 商品自动重新上架
CREATE OR REPLACE PROCEDURE proc_cancel_order(
    IN  p_order_id BIGINT,
    IN  p_user_id  BIGINT,
    OUT p_result   INTEGER,
    OUT p_msg      VARCHAR(200)
) AS
DECLARE
    v_ord orders%ROWTYPE;
    v_cnt INTEGER;
BEGIN
    -- 先校验订单是否存在
    SELECT count(*) INTO v_cnt FROM orders WHERE id = p_order_id;
    IF v_cnt = 0 THEN
        p_result := 1; p_msg := '订单不存在'; RETURN;
    END IF;

    SELECT * INTO v_ord FROM orders WHERE id = p_order_id FOR UPDATE;

    IF v_ord.status NOT IN (0, 1) THEN
        p_result := 2; p_msg := '当前订单状态不可取消'; RETURN;
    END IF;
    IF p_user_id <> v_ord.buyer_id AND p_user_id <> v_ord.seller_id THEN
        p_result := 3; p_msg := '无权操作该订单'; RETURN;
    END IF;

    UPDATE orders SET status = 3, updated_at = now() WHERE id = p_order_id;

    -- 商品重新上架
    UPDATE goods SET status = 1, updated_at = now()
    WHERE id = v_ord.goods_id AND status = 2;

    p_result := 0; p_msg := '订单已取消, 商品已重新上架';
END;
/

-- --------------------------- 7. 存储函数 (供 JDBC 调用) ---------------------------
-- openGauss JDBC 驱动对带 OUT 参数存储过程的 CallableStatement 支持有限,
-- 且 openGauss plpgsql 中 CALL 带 OUT 参数的存储过程会返回结果行无法接收,
-- 故实现同逻辑的存储函数供后端通过 SELECT * FROM fn_xxx(...) 调用。
-- 事务与行锁语义与直接 CALL 存储过程完全一致 (两者均为一个隐式事务)。

-- 7.1 下单函数: 行锁 + 校验 + 插订单 + 商品置为已售
CREATE OR REPLACE FUNCTION fn_create_order(p_goods_id BIGINT, p_buyer_id BIGINT)
RETURNS TABLE(order_no TEXT, result INTEGER, msg TEXT)
AS $$
DECLARE
    v_goods goods%ROWTYPE;
    v_cnt   INTEGER;
    v_no    VARCHAR(32);
BEGIN
    -- 先校验商品是否存在 (openGauss 的 SELECT INTO 查无行会直接抛异常, 与 PG 行为不同)
    SELECT count(*) INTO v_cnt FROM goods WHERE id = p_goods_id;
    IF v_cnt = 0 THEN
        RETURN QUERY SELECT NULL::TEXT, 1, '商品不存在';
        RETURN;
    END IF;

    -- 行级锁锁定商品记录, 防止并发下单导致一物多卖
    SELECT * INTO v_goods FROM goods WHERE id = p_goods_id FOR UPDATE;

    IF v_goods.status <> 1 THEN
        RETURN QUERY SELECT NULL::TEXT, 2, '商品当前不可购买';
        RETURN;
    END IF;
    IF v_goods.seller_id = p_buyer_id THEN
        RETURN QUERY SELECT NULL::TEXT, 3, '不能购买自己发布的商品';
        RETURN;
    END IF;

    v_no := 'O' || to_char(now(), 'YYYYMMDDHH24MISS') ||
            lpad((floor(random() * 100000))::text, 5, '0');

    INSERT INTO orders(order_no, goods_id, buyer_id, seller_id, price)
    VALUES (v_no, p_goods_id, p_buyer_id, v_goods.seller_id, v_goods.price);

    UPDATE goods SET status = 2, updated_at = now() WHERE id = p_goods_id;

    RETURN QUERY SELECT v_no::TEXT, 0, '下单成功';
END;
$$ LANGUAGE plpgsql;

-- 7.2 取消订单函数: 校验权限 + 订单置为已取消 + 商品重新上架
CREATE OR REPLACE FUNCTION fn_cancel_order(p_order_id BIGINT, p_user_id BIGINT)
RETURNS TABLE(result INTEGER, msg TEXT)
AS $$
DECLARE
    v_ord orders%ROWTYPE;
    v_cnt INTEGER;
BEGIN
    -- 先校验订单是否存在
    SELECT count(*) INTO v_cnt FROM orders WHERE id = p_order_id;
    IF v_cnt = 0 THEN
        RETURN QUERY SELECT 1, '订单不存在';
        RETURN;
    END IF;

    SELECT * INTO v_ord FROM orders WHERE id = p_order_id FOR UPDATE;

    IF v_ord.status NOT IN (0, 1) THEN
        RETURN QUERY SELECT 2, '当前订单状态不可取消';
        RETURN;
    END IF;
    IF p_user_id <> v_ord.buyer_id AND p_user_id <> v_ord.seller_id THEN
        RETURN QUERY SELECT 3, '无权操作该订单';
        RETURN;
    END IF;

    UPDATE orders SET status = 3, updated_at = now() WHERE id = p_order_id;

    -- 商品重新上架
    UPDATE goods SET status = 1, updated_at = now()
    WHERE id = v_ord.goods_id AND status = 2;

    RETURN QUERY SELECT 0, '订单已取消, 商品已重新上架';
END;
$$ LANGUAGE plpgsql;

-- --------------------------- 8. 基础数据 ---------------------------
INSERT INTO category(name) SELECT '图书教材' WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = '图书教材');
INSERT INTO category(name) SELECT '数码电子' WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = '数码电子');
INSERT INTO category(name) SELECT '生活用品' WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = '生活用品');
INSERT INTO category(name) SELECT '运动户外' WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = '运动户外');
INSERT INTO category(name) SELECT '服饰鞋包' WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = '服饰鞋包');
INSERT INTO category(name) SELECT '其他'     WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = '其他');
