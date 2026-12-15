package com.mall.controller;

import com.mall.common.Result;
import com.mall.entity.Good;
import com.mall.service.GoodService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 商品接口：/good/list、/admin/good/list、/admin/good/add。
 * 方法名与 URL 冻结，见 docs/contract/02_api.md。
 */
@RestController
public class GoodController {

    private final GoodService goodService;

    public GoodController(GoodService goodService) {
        this.goodService = goodService;
    }

    @GetMapping({"/good/list", "/admin/good/list"})
    public Result<List<Good>> list() {
        return Result.ok(goodService.listAll());
    }

    @PostMapping("/admin/good/add")
    public Result<Map<String, Object>> add(@RequestParam("name") String name,
                                           @RequestParam("price") Double price,
                                           @RequestParam("pictureUrl") String pictureUrl) {
        Good good = goodService.add(name, price, pictureUrl);
        return Result.ok(Map.of("id", good.getId()));
    }
}
