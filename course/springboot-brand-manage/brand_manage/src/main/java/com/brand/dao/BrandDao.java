package com.brand.dao;

import com.brand.pojo.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * 品牌数据访问接口
 * <p>
 * JpaRepository 提供增删改查，JpaSpecificationExecutor 用于条件查询；
 * findByBrandnameLike 是方法名派生查询，JPA 会自动生成 like 语句
 */
public interface BrandDao extends JpaRepository<Brand, String>, JpaSpecificationExecutor<Brand> {

    /**
     * 根据品牌名称模糊查询
     */
    List<Brand> findByBrandnameLike(String brandname);
}
