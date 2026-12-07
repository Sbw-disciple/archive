package com.sias.brand.entity;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Data;

/**
 * 品牌基本信息实体，对应 MySQL 中的 brand 表。
 * 字段与任务书《品牌基本信息表》一一对应。
 */
@Data
@Entity
@Table(name = "brand")
public class Brand implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 编号，主键 */
    @Id
    @Column(name = "id", length = 32)
    private String id;

    /** 品牌名称 */
    @Column(name = "brandname", length = 100)
    private String brandname;

    /** 企业名称 */
    @Column(name = "companyname", length = 100)
    private String companyname;

    /** 排序字段，数值越小越靠前 */
    @Column(name = "ordered")
    private Integer ordered;

    /** 描述信息 */
    @Column(name = "description", length = 500)
    private String description;

    /** 状态：0 禁用，1 启用 */
    @Column(name = "status")
    private Integer status;
}
