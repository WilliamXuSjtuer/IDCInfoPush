package com.idc.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.idc.admin.entity.IdcInfo;
import com.idc.admin.service.IIdcInfoService;
import com.idc.admin.service.IIdcInfoTagService;
import com.idc.common.core.domain.PageResult;
import com.idc.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/idc/info")
public class IdcInfoController {

    @Autowired
    private IIdcInfoService idcInfoService;

    @Autowired
    private IIdcInfoTagService idcInfoTagService;

    @GetMapping("/list")
    public R<PageResult<IdcInfo>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            String keyword, String province, String city,
            @RequestParam(value = "tagIds", required = false) List<Long> tagIds) {
        Page<IdcInfo> page = new Page<>(pageNum, pageSize);
        Page<IdcInfo> result = idcInfoService.selectPage(page, keyword, province, city, tagIds);
        return R.ok(new PageResult<>(result.getRecords(), result.getTotal(), pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public R<IdcInfo> getInfo(@PathVariable Long id) {
        return R.ok(idcInfoService.getById(id));
    }

    @PostMapping
    public R<Void> add(@RequestBody IdcInfo idcInfo) {
        idcInfo.setReliabilityScore(50);
        return idcInfoService.save(idcInfo) ? R.ok() : R.fail();
    }

    @PutMapping
    public R<Void> edit(@RequestBody IdcInfo idcInfo) {
        return idcInfoService.updateById(idcInfo) ? R.ok() : R.fail();
    }

    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable Long[] ids) {
        for (Long id : ids) {
            idcInfoService.removeById(id);
        }
        return R.ok();
    }

    @GetMapping("/search")
    public R<List<IdcInfo>> search(@RequestParam String keyword) {
        return R.ok(idcInfoService.searchByKeyword(keyword));
    }

    @PutMapping("/score/{id}/{score}")
    public R<Void> updateScore(@PathVariable Long id, @PathVariable Integer score) {
        idcInfoService.updateReliabilityScore(id, score);
        return R.ok();
    }

    @PostMapping("/{idcId}/tags")
    public R<Void> bindTags(@PathVariable Long idcId, @RequestBody List<Long> tagIds) {
        idcInfoTagService.unbindTags(idcId, idcInfoTagService.getTagIdsByIdcId(idcId));
        idcInfoTagService.bindTags(idcId, tagIds);
        return R.ok();
    }

    @GetMapping("/{idcId}/tags")
    public R<List<Long>> getTagIds(@PathVariable Long idcId) {
        return R.ok(idcInfoTagService.getTagIdsByIdcId(idcId));
    }
}
