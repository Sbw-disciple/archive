package com.brand.pojo;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

/**
 * 品牌实体类
 * 对应数据库表 tb_brand
 */
@Entity
@Table(name = "tb_brand")
public class Brand implements Serializable {

    @Id
    private String id;            // 编号
    private String brandname;     // 品牌名称
    private String companyname;   // 企业名称
    private Integer ordered;      // 排序字段
    private String description;   // 描述信息
    private Integer status;       // 状态 0禁用 1启用

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBrandname() {
        return brandname;
    }

    public void setBrandname(String brandname) {
        this.brandname = brandname;
    }

    public String getCompanyname() {
        return companyname;
    }

    public void setCompanyname(String companyname) {
        this.companyname = companyname;
    }

    public Integer getOrdered() {
        return ordered;
    }

    public void setOrdered(Integer ordered) {
        this.ordered = ordered;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
