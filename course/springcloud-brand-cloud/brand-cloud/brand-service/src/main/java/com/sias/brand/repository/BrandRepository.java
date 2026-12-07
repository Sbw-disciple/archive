package com.sias.brand.repository;

import com.sias.brand.entity.Brand;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 品牌数据访问层。继承 JpaRepository 后自动拥有增删改查与分页能力，
 * 这里只补充两个按排序字段升序返回的查询方法，方法名即查询语义。
 */
public interface BrandRepository extends JpaRepository<Brand, String> {

    /** 全部品牌，按 ordered 升序 */
    List<Brand> findAllByOrderByOrderedAsc();

    /** 按品牌名称模糊查询，按 ordered 升序 */
    List<Brand> findByBrandnameContainingOrderByOrderedAsc(String brandname);
}
