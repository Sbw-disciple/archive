-- ============================================================
--  SpringCloud 品牌管理系统  建表脚本
--  数据库：MySQL 8.x    字符集：utf8mb4
--  执行方式：mysql -uroot -p < brand.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS brand_db
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE brand_db;

DROP TABLE IF EXISTS brand;

CREATE TABLE brand
(
    id          VARCHAR(32)  NOT NULL COMMENT '编号',
    brandname   VARCHAR(100) DEFAULT NULL COMMENT '品牌名称',
    companyname VARCHAR(100) DEFAULT NULL COMMENT '企业名称',
    `ordered`   INT          DEFAULT 0 COMMENT '排序字段，数值越小越靠前',
    description VARCHAR(500) DEFAULT NULL COMMENT '描述信息',
    status      INT          DEFAULT 1 COMMENT '状态：0 禁用，1 启用',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT = '品牌基本信息表';

INSERT INTO brand (id, brandname, companyname, `ordered`, description, status)
VALUES ('b1001', '华为', '华为技术有限公司', 1, '全球领先的 ICT 基础设施和智能终端提供商', 1),
       ('b1002', '小米', '小米科技有限责任公司', 2, '以手机、智能硬件和 IoT 平台为核心的科技公司', 1),
       ('b1003', '格力', '珠海格力电器股份有限公司', 3, '集研发、生产、销售、服务于一体的家电企业', 1),
       ('b1004', '比亚迪', '比亚迪股份有限公司', 4, '新能源汽车与动力电池制造商', 1),
       ('b1005', '李宁', '李宁（中国）体育用品有限公司', 5, '专业运动用品品牌', 1),
       ('b1006', '农夫山泉', '农夫山泉股份有限公司', 6, '包装饮用水及饮料生产企业', 0);

SELECT id, brandname, companyname, `ordered`, status FROM brand ORDER BY `ordered`;
