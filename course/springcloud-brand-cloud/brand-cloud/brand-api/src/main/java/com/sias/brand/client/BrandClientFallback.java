package com.sias.brand.client;

import com.sias.brand.common.Result;
import com.sias.brand.entity.Brand;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * 品牌服务 Feign 客户端的降级实现。
 * 当 brand-service 不可用、或响应超过 Hystrix 超时时间时，由这里返回兜底数据，
 * 保证消费者自身的线程不被拖垮。
 */
@Component
public class BrandClientFallback implements BrandClient {

    private static final String TIP = "品牌服务暂时不可用，已触发熔断降级";

    @Override
    public Result<List<Brand>> list(String brandname) {
        return Result.fail(503, TIP + "（列表）");
    }

    @Override
    public Result<Brand> detail(String id) {
        return Result.fail(503, TIP + "（详情）");
    }

    @Override
    public Result<Brand> slow(String id) {
        return Result.fail(503, TIP + "（慢接口超时）");
    }

    @Override
    public Result<Void> save(Brand brand) {
        return Result.fail(503, TIP + "（新增）");
    }

    @Override
    public Result<Void> update(Brand brand) {
        return Result.fail(503, TIP + "（修改）");
    }

    @Override
    public Result<Void> delete(String id) {
        return Result.fail(503, TIP + "（删除）");
    }
}
