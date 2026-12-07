package com.sias.brand.service.impl;

import com.sias.brand.entity.Brand;
import com.sias.brand.repository.BrandRepository;
import com.sias.brand.service.BrandService;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 品牌业务实现，缓存策略按任务书要求：
 * 1. 查询：先查 Redis，命中直接返回；未命中查 MySQL，再把结果写回 Redis。
 * 2. 增删改：先删除缓存，再操作数据库。
 */
@Slf4j
@Service
public class BrandServiceImpl implements BrandService {

    /** 详情缓存键前缀：brand:detail:{id} */
    private static final String KEY_DETAIL = "brand:detail:";

    /** 列表缓存键：brand:list */
    private static final String KEY_LIST = "brand:list";

    /** 缓存有效期 30 分钟 */
    private static final long CACHE_MINUTES = 30L;

    private final BrandRepository brandRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public BrandServiceImpl(BrandRepository brandRepository, RedisTemplate<String, Object> redisTemplate) {
        this.brandRepository = brandRepository;
        this.redisTemplate = redisTemplate;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Brand> list(String brandname) {
        // 带名称的模糊查询结果变化频繁，不写缓存，避免缓存键膨胀
        if (StringUtils.hasText(brandname)) {
            return brandRepository.findByBrandnameContainingOrderByOrderedAsc(brandname);
        }
        Object cached = redisTemplate.opsForValue().get(KEY_LIST);
        if (cached != null) {
            log.info("[缓存命中] key={}", KEY_LIST);
            return (List<Brand>) cached;
        }
        List<Brand> brands = brandRepository.findAllByOrderByOrderedAsc();
        redisTemplate.opsForValue().set(KEY_LIST, brands, CACHE_MINUTES, TimeUnit.MINUTES);
        log.info("[缓存未命中] 已从 MySQL 查询并回写 Redis，key={}，条数={}", KEY_LIST, brands.size());
        return brands;
    }

    @Override
    public Brand getById(String id) {
        String key = KEY_DETAIL + id;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            log.info("[缓存命中] key={}", key);
            return (Brand) cached;
        }
        Brand brand = brandRepository.findById(id).orElse(null);
        if (brand != null) {
            redisTemplate.opsForValue().set(key, brand, CACHE_MINUTES, TimeUnit.MINUTES);
            log.info("[缓存未命中] 已从 MySQL 查询并回写 Redis，key={}", key);
        }
        return brand;
    }

    @Override
    @Transactional
    public void save(Brand brand) {
        if (!StringUtils.hasText(brand.getId())) {
            brand.setId(UUID.randomUUID().toString().replace("-", ""));
        }
        if (brand.getOrdered() == null) {
            brand.setOrdered(0);
        }
        if (brand.getStatus() == null) {
            brand.setStatus(1);
        }
        clearCache(brand.getId());
        brandRepository.save(brand);
        log.info("[新增] id={}，已先删除缓存再写库", brand.getId());
    }

    @Override
    @Transactional
    public void update(Brand brand) {
        clearCache(brand.getId());
        brandRepository.save(brand);
        log.info("[修改] id={}，已先删除缓存再写库", brand.getId());
    }

    @Override
    @Transactional
    public void delete(String id) {
        clearCache(id);
        brandRepository.deleteById(id);
        log.info("[删除] id={}，已先删除缓存再写库", id);
    }

    /** 删除该品牌详情缓存与列表缓存 */
    private void clearCache(String id) {
        redisTemplate.delete(KEY_LIST);
        if (StringUtils.hasText(id)) {
            redisTemplate.delete(KEY_DETAIL + id);
        }
    }
}
