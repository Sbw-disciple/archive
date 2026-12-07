package com.sias.brand.client;

import com.sias.brand.common.Result;
import com.sias.brand.entity.Brand;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 品牌服务的 Feign 客户端。
 * name 填的是提供者在 Eureka 上注册的服务名，不需要写 IP 和端口。
 * fallback 指定熔断后的降级实现。
 */
@FeignClient(name = "brand-service", fallback = BrandClientFallback.class)
public interface BrandClient {

    @GetMapping("/brand/list")
    Result<List<Brand>> list(@RequestParam(value = "brandname", required = false) String brandname);

    @GetMapping("/brand/{id}")
    Result<Brand> detail(@PathVariable("id") String id);

    /** 提供者内部故意睡眠 3 秒，用于演示熔断 */
    @GetMapping("/brand/slow/{id}")
    Result<Brand> slow(@PathVariable("id") String id);

    @PostMapping("/brand")
    Result<Void> save(@RequestBody Brand brand);

    @PutMapping("/brand")
    Result<Void> update(@RequestBody Brand brand);

    @DeleteMapping("/brand/{id}")
    Result<Void> delete(@PathVariable("id") String id);
}
