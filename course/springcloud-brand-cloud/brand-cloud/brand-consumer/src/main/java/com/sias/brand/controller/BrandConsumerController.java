package com.sias.brand.controller;

import com.sias.brand.client.BrandClient;
import com.sias.brand.common.Result;
import com.sias.brand.entity.Brand;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消费者对外接口，端口 8082。
 * 自身不连数据库，全部通过 Feign 调用 brand-service 完成。
 * PostMan 中直接测这一组地址，即可验证 Feign 远程调用与熔断效果。
 */
@RestController
@RequestMapping("/api/brand")
public class BrandConsumerController {

    private final BrandClient brandClient;

    public BrandConsumerController(BrandClient brandClient) {
        this.brandClient = brandClient;
    }

    @GetMapping("/list")
    public Result<List<Brand>> list(@RequestParam(required = false) String brandname) {
        return brandClient.list(brandname);
    }

    @GetMapping("/{id}")
    public Result<Brand> detail(@PathVariable String id) {
        return brandClient.detail(id);
    }

    /** 慢接口，用于验证 Hystrix 超时熔断 */
    @GetMapping("/slow/{id}")
    public Result<Brand> slow(@PathVariable String id) {
        return brandClient.slow(id);
    }

    @PostMapping
    public Result<Void> save(@RequestBody Brand brand) {
        return brandClient.save(brand);
    }

    @PutMapping
    public Result<Void> update(@RequestBody Brand brand) {
        return brandClient.update(brand);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        return brandClient.delete(id);
    }
}
