package com.brand.service;

import com.brand.dao.BrandDao;
import com.brand.pojo.Brand;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 品牌业务逻辑类
 * <p>
 * 查询走 Redis：先查缓存，命中直接返回；未命中查数据库，再把结果写回缓存（缓存 30 分钟）。
 * 增删改之后清掉相关缓存，避免读到旧数据。
 */
@Service
public class BrandService {

    /** 全部品牌缓存 key */
    private static final String KEY_ALL = "brand:all";
    /** 单个品牌缓存 key 前缀 */
    private static final String KEY_ONE = "brand:one:";
    /** 按名称模糊查询缓存 key 前缀 */
    private static final String KEY_NAME = "brand:name:";
    /** 缓存有效期（分钟） */
    private static final long CACHE_MINUTES = 30;

    @Autowired
    private BrandDao brandDao;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 查询全部品牌
     */
    @SuppressWarnings("unchecked")
    public List<Brand> findAll() {
        List<Brand> list = (List<Brand>) redisTemplate.opsForValue().get(KEY_ALL);
        if (list != null) {
            System.out.println(">>> [缓存命中] findAll");
            return list;
        }
        System.out.println(">>> [缓存未命中] findAll 查询数据库");
        list = brandDao.findAll();
        redisTemplate.opsForValue().set(KEY_ALL, list, CACHE_MINUTES, TimeUnit.MINUTES);
        return list;
    }

    /**
     * 根据 ID 查询品牌
     */
    public Brand findById(String id) {
        String key = KEY_ONE + id;
        Brand brand = (Brand) redisTemplate.opsForValue().get(key);
        if (brand != null) {
            System.out.println(">>> [缓存命中] findById = " + id);
            return brand;
        }
        System.out.println(">>> [缓存未命中] findById = " + id + " 查询数据库");
        brand = brandDao.findById(id).orElse(null);
        if (brand != null) {
            redisTemplate.opsForValue().set(key, brand, CACHE_MINUTES, TimeUnit.MINUTES);
        }
        return brand;
    }

    /**
     * 根据品牌名称模糊查询
     */
    @SuppressWarnings("unchecked")
    public List<Brand> findByBrandnameLike(String brandname) {
        String key = KEY_NAME + brandname;
        List<Brand> list = (List<Brand>) redisTemplate.opsForValue().get(key);
        if (list != null) {
            System.out.println(">>> [缓存命中] findByBrandnameLike = " + brandname);
            return list;
        }
        System.out.println(">>> [缓存未命中] findByBrandnameLike = " + brandname + " 查询数据库");
        list = brandDao.findByBrandnameLike("%" + brandname + "%");
        redisTemplate.opsForValue().set(key, list, CACHE_MINUTES, TimeUnit.MINUTES);
        return list;
    }

    /**
     * 新增品牌
     */
    public void add(Brand brand) {
        brand.setId(UUID.randomUUID().toString().replace("-", ""));
        brandDao.save(brand);
        clearCache();
    }

    /**
     * 修改品牌
     */
    public void update(Brand brand) {
        brandDao.save(brand);
        clearCache();
    }

    /**
     * 删除品牌
     */
    public void deleteById(String id) {
        brandDao.deleteById(id);
        clearCache();
    }

    /**
     * 清除品牌相关缓存
     * 数据一变，缓存必须失效，否则会读到旧数据
     */
    private void clearCache() {
        Set<String> keys = redisTemplate.keys("brand:*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            System.out.println(">>> [缓存清理] 清掉 " + keys.size() + " 个 key");
        }
    }
}
