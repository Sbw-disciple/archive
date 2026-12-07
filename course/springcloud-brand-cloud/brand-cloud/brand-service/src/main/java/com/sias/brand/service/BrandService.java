package com.sias.brand.service;

import com.sias.brand.entity.Brand;
import java.util.List;

/**
 * 品牌业务接口。
 */
public interface BrandService {

    List<Brand> list(String brandname);

    Brand getById(String id);

    void save(Brand brand);

    void update(Brand brand);

    void delete(String id);
}
