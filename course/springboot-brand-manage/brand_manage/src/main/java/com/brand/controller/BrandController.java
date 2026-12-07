package com.brand.controller;

import com.brand.entity.Result;
import com.brand.pojo.Brand;
import com.brand.service.BrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 品牌控制层
 */
@RestController
@CrossOrigin
@RequestMapping("/brand")
public class BrandController {

    @Autowired
    private BrandService brandService;

    /**
     * 查询全部品牌
     */
    @RequestMapping(method = RequestMethod.GET)
    public Result<List> findAll() {
        return new Result<>(true, Result.OK, "查询成功", brandService.findAll());
    }

    /**
     * 根据 ID 查询品牌
     */
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result<Brand> findById(@PathVariable String id) {
        return new Result<>(true, Result.OK, "查询成功", brandService.findById(id));
    }

    /**
     * 根据品牌名称模糊查询
     */
    @RequestMapping(value = "/search/{brandname}", method = RequestMethod.GET)
    public Result<List> findByBrandnameLike(@PathVariable String brandname) {
        return new Result<>(true, Result.OK, "查询成功", brandService.findByBrandnameLike(brandname));
    }

    /**
     * 新增品牌
     */
    @RequestMapping(method = RequestMethod.POST)
    public Result add(@RequestBody Brand brand) {
        brandService.add(brand);
        return new Result(true, Result.OK, "新增成功");
    }

    /**
     * 修改品牌
     */
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Result update(@RequestBody Brand brand, @PathVariable String id) {
        brand.setId(id);
        brandService.update(brand);
        return new Result(true, Result.OK, "修改成功");
    }

    /**
     * 删除品牌
     */
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result deleteById(@PathVariable String id) {
        brandService.deleteById(id);
        return new Result(true, Result.OK, "删除成功");
    }
}
