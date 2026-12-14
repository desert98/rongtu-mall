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
 * 骨架占位：由 zhengyv 实现，方法名与路径冻结。见 docs/roles/good.md。
 */
@RestController
public class GoodController {

    private final GoodService goodService;

    public GoodController(GoodService goodService) {
        this.goodService = goodService;
    }

    @GetMapping({"/good/list", "/admin/good/list"})
    public Result<List<Good>> list() {
        return Result.of(501, "TODO(zhengyv): GoodController.list", null);
    }

    @PostMapping("/admin/good/add")
    public Result<Map<String, Object>> add(@RequestParam("name") String name,
                                           @RequestParam("price") Double price,
                                           @RequestParam("pictureUrl") String pictureUrl) {
        return Result.of(501, "TODO(zhengyv): GoodController.add", null);
    }
}
