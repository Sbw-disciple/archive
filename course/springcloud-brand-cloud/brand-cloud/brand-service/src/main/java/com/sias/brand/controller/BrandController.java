package com.sias.brand.controller;

import com.sias.brand.common.Result;
import com.sias.brand.entity.Brand;
import com.sias.brand.service.BrandService;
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
 * 品牌服务提供者接口，端口 8081。
 */
@RestController
@RequestMapping("/brand")
public class BrandController {

    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    /** 查询列表，brandname 可选，传了按名称模糊查 */
    @GetMapping("/list")
    public Result<List<Brand>> list(@RequestParam(required = false) String brandname) {
        return Result.ok(brandService.list(brandname));
    }

    /** 按主键查询详情 */
    @GetMapping("/{id}")
    public Result<Brand> detail(@PathVariable String id) {
        Brand brand = brandService.getById(id);
        if (brand == null) {
            return Result.fail(404, "品牌不存在：" + id);
        }
        return Result.ok(brand);
    }

    /** 新增 */
    @PostMapping
    public Result<Void> save(@RequestBody Brand brand) {
        brandService.save(brand);
        return Result.ok();
    }

    /** 修改 */
    @PutMapping
    public Result<Void> update(@RequestBody Brand brand) {
        if (brandService.getById(brand.getId()) == null) {
            return Result.fail(404, "品牌不存在：" + brand.getId());
        }
        brandService.update(brand);
        return Result.ok();
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        brandService.delete(id);
        return Result.ok();
    }

    /**
     * 慢接口：故意睡眠 3 秒。
     * 消费者的 Hystrix 超时时间设置为 2 秒，调用这里必然超时并走降级逻辑，
     * 用于 PostMan 中演示熔断效果。
     */
    @GetMapping("/slow/{id}")
    public Result<Brand> slow(@PathVariable String id) throws InterruptedException {
        Thread.sleep(3000L);
        return Result.ok(brandService.getById(id));
    }
}
