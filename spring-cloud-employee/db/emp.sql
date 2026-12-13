-- =============================================================
-- 员工管理系统 数据库脚本
-- 学号：2024140040142  姓名：苏博文
-- 执行方式：mysql -u root -p < emp.sql
-- =============================================================

DROP DATABASE IF EXISTS emp;
CREATE DATABASE emp DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE emp;

DROP TABLE IF EXISTS employee;
CREATE TABLE employee (
    empno    VARCHAR(20)  NOT NULL COMMENT '员工编号(主键)',
    ename    VARCHAR(20)  DEFAULT NULL COMMENT '员工姓名',
    job      VARCHAR(20)  DEFAULT NULL COMMENT '职位',
    deptname VARCHAR(20)  DEFAULT NULL COMMENT '部门名称',
    address  VARCHAR(60)  DEFAULT NULL COMMENT '住址',
    sal      DOUBLE       DEFAULT NULL COMMENT '基本薪资',
    hiredate VARCHAR(20)  DEFAULT NULL COMMENT '雇佣日期',
    PRIMARY KEY (empno)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '员工基本信息表';

INSERT INTO employee (empno, ename, job, deptname, address, sal, hiredate) VALUES
('1001', '张三', '开发工程师', '技术部',   '河南省郑州市金水区经三路 12 号',   9800.00, '2021-03-01'),
('1002', '李四', '测试工程师', '技术部',   '河南省郑州市中原区建设路 88 号',   8600.00, '2021-07-15'),
('1003', '王五', '产品经理',   '产品部',   '河南省郑州市二七区大学路 6 号',   11200.00, '2020-05-20'),
('1004', '赵六', '人事专员',   '人事部',   '河南省新郑市人民路 305 号',       7200.00, '2022-02-14'),
('1005', '孙七', '财务主管',   '财务部',   '河南省郑州市管城区商城路 21 号', 10500.00, '2019-11-01'),
('1006', '周八', '运维工程师', '技术部',   '河南省郑州市高新区科学大道 100 号', 9100.00, '2022-09-05'),
('1007', '吴九', '销售经理',   '销售部',   '河南省郑州市郑东新区商务外环 8 号', 13800.00, '2018-04-18'),
('1008', '郑十', '行政助理',   '行政部',   '河南省新郑市西亚斯学院路 1 号',   6800.00, '2023-03-27');

SELECT COUNT(*) AS total FROM employee;
SELECT * FROM employee;
