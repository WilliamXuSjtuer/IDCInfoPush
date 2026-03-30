package com.idc.admin.controller;

import com.idc.admin.service.IIdcUserFavoriteService;
import com.idc.common.core.domain.R;
import com.idc.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/idc/favorite")
public class IdcUserFavoriteController {

    @Autowired
    private IIdcUserFavoriteService favoriteService;

    @GetMapping("/check/{idcId}")
    public R<Boolean> checkFavorite(@PathVariable Long idcId, @RequestParam("type") Integer type) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return R.ok(false);
        }
        boolean isFavorited = favoriteService.isFavorited(userId, idcId, type);
        return R.ok(isFavorited);
    }

    @PostMapping("/{idcId}")
    public R<Void> addFavorite(@PathVariable Long idcId, @RequestParam("type") Integer type) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return R.fail("用户未登录");
        }
        favoriteService.addFavorite(userId, idcId, type);
        return R.ok(null, "操作成功");
    }

    @DeleteMapping("/{idcId}")
    public R<Void> removeFavorite(@PathVariable Long idcId, @RequestParam("type") Integer type) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return R.fail("用户未登录");
        }
        favoriteService.removeFavorite(userId, idcId, type);
        return R.ok(null, "取消成功");
    }

    @GetMapping("/list")
    public R<List<Long>> listFavorites(@RequestParam("type") Integer type) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return R.ok(List.of());
        }
        List<Long> idcIds = favoriteService.getFavoriteIdcIds(userId, type);
        return R.ok(idcIds);
    }

    @GetMapping("/count/{idcId}")
    public R<Long> countFavorites(@PathVariable Long idcId, @RequestParam("type") Integer type) {
        long count = favoriteService.getFavoriteCount(idcId, type);
        return R.ok(count);
    }
}
