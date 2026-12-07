-- ============================================
-- SpringBoot 开发技术 · 课程设计
-- 品牌管理系统 数据库脚本
-- 数据库：brand_db    表：tb_brand
-- ============================================

CREATE DATABASE IF NOT EXISTS `brand_db` DEFAULT CHARACTER SET utf8;
USE `brand_db`;

DROP TABLE IF EXISTS `tb_brand`;

CREATE TABLE `tb_brand` (
  `id` varchar(50) NOT NULL COMMENT '编号',
  `brandname` varchar(100) DEFAULT NULL COMMENT '品牌名称',
  `companyname` varchar(100) DEFAULT NULL COMMENT '企业名称',
  `ordered` int(11) DEFAULT NULL COMMENT '排序字段',
  `description` varchar(500) DEFAULT NULL COMMENT '描述信息',
  `status` int(1) DEFAULT NULL COMMENT '状态 0禁用 1启用',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='品牌基本信息表';

INSERT INTO `tb_brand` (`id`, `brandname`, `companyname`, `ordered`, `description`, `status`) VALUES
('b1001', '华为', '华为技术有限公司', 1, '全球领先的ICT基础设施和智能终端提供商', 1),
('b1002', '小米', '北京小米科技有限责任公司', 2, '以手机、智能硬件和IoT平台为核心的互联网公司', 1),
('b1003', '苹果', '苹果电脑贸易（上海）有限公司', 3, '全球知名的消费电子与软件服务公司', 1),
('b1004', '李宁', '李宁（中国）体育用品有限公司', 4, '中国领先的体育运动品牌', 1),
('b1005', '安踏', '安踏体育用品有限公司', 5, '中国领先的体育用品企业', 0),
('b1006', '大疆', '深圳市大疆创新科技有限公司', 6, '全球领先的无人飞行器研发与制造商', 1);
