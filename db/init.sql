-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS library 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE library;

-- 创建角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(255) COMMENT '角色描述',
    permissions TEXT COMMENT '权限列表'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 创建用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像URL',
    role_id INT NOT NULL DEFAULT 2 COMMENT '角色ID',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态(0禁用 1正常)',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 创建分类表
CREATE TABLE IF NOT EXISTS category (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称',
    description VARCHAR(255) COMMENT '分类描述',
    parent_id INT DEFAULT 0 COMMENT '父分类ID',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    INDEX idx_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书分类表';

-- 创建图书表
CREATE TABLE IF NOT EXISTS book (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图书ID',
    isbn VARCHAR(20) UNIQUE COMMENT 'ISBN编号',
    title VARCHAR(200) NOT NULL COMMENT '书名',
    author VARCHAR(100) COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    publish_date DATE COMMENT '出版日期',
    cover_image VARCHAR(255) COMMENT '封面图片URL',
    description TEXT COMMENT '图书简介',
    price DECIMAL(10,2) COMMENT '定价',
    category_id INT COMMENT '分类ID',
    total_stock INT NOT NULL DEFAULT 0 COMMENT '总库存',
    available_stock INT NOT NULL DEFAULT 0 COMMENT '可借数量',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态(0下架 1上架)',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_category (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';

-- 创建借阅记录表
CREATE TABLE IF NOT EXISTS borrow_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    borrow_date DATETIME NOT NULL COMMENT '借阅日期',
    due_date DATETIME NOT NULL COMMENT '应还日期',
    return_date DATETIME COMMENT '实际归还日期',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态(1借阅中 2已归还 3已逾期)',
    remark TEXT COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user (user_id),
    INDEX idx_book (book_id),
    INDEX idx_status (status),
    INDEX idx_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅记录表';

-- 插入初始角色数据
INSERT INTO sys_role (id, name, code, description, permissions) VALUES
(1, '管理员', 'ADMIN', '系统管理员，拥有所有权限', '["*"]'),
(2, '普通用户', 'USER', '普通用户，可借阅图书', '["borrow:read", "borrow:create", "book:read"]')
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- 插入初始用户数据 (密码: 123456, 使用BCrypt加密)
-- 注意: 这里使用占位符密码，应用启动时DataInitializer会自动修正
INSERT INTO sys_user (id, username, password, email, phone, role_id, status) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5XX', 'admin@library.com', '13800138000', 1, 1),
(2, 'user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5XX', 'user1@library.com', '13800138001', 2, 1),
(3, 'user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5XX', 'user2@library.com', '13800138002', 2, 1)
ON DUPLICATE KEY UPDATE username=VALUES(username);

-- 插入分类数据
INSERT INTO category (id, name, description, parent_id, sort_order) VALUES
(1, '文学', '文学类书籍', 0, 1),
(2, '科技', '科技类书籍', 0, 2),
(3, '历史', '历史类书籍', 0, 3),
(4, '经济', '经济管理类书籍', 0, 4),
(5, '计算机', '计算机技术类书籍', 2, 1),
(6, '小说', '小说类书籍', 1, 1),
(7, '诗歌', '诗歌类书籍', 1, 2),
(8, '编程语言', '编程语言类书籍', 5, 1),
(9, '数据库', '数据库技术类书籍', 5, 2),
(10, '人工智能', '人工智能类书籍', 5, 3)
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- 插入图书数据
INSERT INTO book (id, isbn, title, author, publisher, publish_date, description, price, category_id, total_stock, available_stock, status, cover_image) VALUES
(1, '978-7-111-42139-2', 'Java编程思想', 'Bruce Eckel', '机械工业出版社', '2018-06-01', 'Java编程经典教材，深入讲解Java语言特性和面向对象编程思想。', 108.00, 8, 10, 10, 1, '/covers/cover_1.png'),
(2, '978-7-115-42793-9', 'Python从入门到实践', 'Eric Matthes', '人民邮电出版社', '2020-03-01', 'Python入门经典教程，适合零基础学习者。', 89.00, 8, 8, 8, 1, '/covers/cover_2.png'),
(3, '978-7-111-61314-4', '深入理解Java虚拟机', '周志明', '机械工业出版社', '2019-12-01', '深入剖析JVM原理，Java进阶必读。', 129.00, 8, 5, 5, 1, '/covers/cover_3.png'),
(4, '978-7-111-63579-5', 'MySQL必知必会', 'Ben Forta', '机械工业出版社', '2020-01-01', 'MySQL入门经典，简洁易懂。', 59.00, 9, 6, 6, 1, '/covers/cover_4.png'),
(5, '978-7-115-48855-7', '高性能MySQL', 'Baron等', '人民邮电出版社', '2021-05-01', 'MySQL性能优化权威指南。', 149.00, 9, 4, 4, 1, '/covers/cover_5.png'),
(6, '978-7-111-63749-2', '机器学习实战', 'Peter Harrington', '机械工业出版社', '2020-06-01', '机器学习入门实践教程。', 79.00, 10, 7, 7, 1, '/covers/cover_6.png'),
(7, '978-7-111-66171-8', '深度学习', 'Ian Goodfellow', '机械工业出版社', '2021-03-01', '深度学习领域的圣经级教材。', 168.00, 10, 3, 3, 1, '/covers/cover_7.png'),
(8, '978-7-020-00242-1', '红楼梦', '曹雪芹', '人民文学出版社', '2018-01-01', '中国古典四大名著之一，文学瑰宝。', 59.80, 6, 12, 12, 1, '/covers/cover_8.png'),
(9, '978-7-020-00296-4', '三国演义', '罗贯中', '人民文学出版社', '2018-01-01', '中国古典四大名著之一，历史战争小说。', 49.80, 6, 10, 10, 1, '/covers/cover_9.png'),
(10, '978-7-020-00897-3', '水浒传', '施耐庵', '人民文学出版社', '2018-01-01', '中国古典四大名著之一，英雄传奇。', 45.00, 6, 8, 8, 1, '/covers/cover_10.png'),
(11, '978-7-020-01257-4', '西游记', '吴承恩', '人民文学出版社', '2018-01-01', '中国古典四大名著之一，神魔小说。', 48.00, 6, 9, 9, 1, '/covers/cover_11.png'),
(12, '978-7-010-01959-7', '史记', '司马迁', '中华书局', '2019-06-01', '中国第一部纪传体通史，二十四史之首。', 298.00, 3, 4, 4, 1, '/covers/cover_12.png'),
(13, '978-7-111-60231-5', 'Spring实战', 'Craig Walls', '机械工业出版社', '2020-08-01', 'Spring框架权威指南。', 99.00, 8, 6, 6, 1, '/covers/cover_13.png'),
(14, '978-7-115-51236-8', '算法导论', 'Thomas H.Cormen', '人民邮电出版社', '2019-09-01', '算法领域的经典教材。', 128.00, 5, 5, 5, 1, '/covers/cover_14.png'),
(15, '978-7-508-68421-5', '人类简史', 'Yuval Noah Harari', '中信出版社', '2017-02-01', '从动物到上帝的人类演化史。', 68.00, 3, 7, 7, 1, '/covers/cover_15.png')
ON DUPLICATE KEY UPDATE title=VALUES(title), cover_image=VALUES(cover_image);

-- 插入借阅记录数据
INSERT INTO borrow_record (id, user_id, book_id, borrow_date, due_date, return_date, status, remark) VALUES
(1, 2, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 20 DAY), NULL, 1, NULL),
(2, 2, 8, DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_ADD(NOW(), INTERVAL 15 DAY), NULL, 1, NULL),
(3, 3, 2, DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY), 2, NULL),
(4, 3, 4, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 25 DAY), NULL, 1, NULL)
ON DUPLICATE KEY UPDATE user_id=VALUES(user_id);

-- 更新图书可借数量
UPDATE book SET available_stock = available_stock - 1 WHERE id = 1;
UPDATE book SET available_stock = available_stock - 1 WHERE id = 8;
UPDATE book SET available_stock = available_stock - 1 WHERE id = 4;
