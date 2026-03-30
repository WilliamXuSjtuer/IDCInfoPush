package com.idc.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.idc.admin.entity.IdcTag;
import com.idc.admin.service.IIdcInfoTagService;
import com.idc.admin.service.IIdcTagService;
import com.idc.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/idc/tag")
public class IdcTagController {

    @Autowired
    private IIdcTagService idcTagService;

    @Autowired
    private IIdcInfoTagService idcInfoTagService;

    @GetMapping("/list")
    public R<List<IdcTag>> list() {
                List<IdcTag> tags = idcTagService.list(new LambdaQueryWrapper<IdcTag>()
                .eq(IdcTag::getDeleted, 0)
                .orderByAsc(IdcTag::getSort));
                return R.ok(tags);
    }

    @GetMapping("/{id}")
    public R<IdcTag> getInfo(@PathVariable Long id) {
        return R.ok(idcTagService.getById(id));
    }

    @PostMapping
    public R<Void> add(@RequestBody IdcTag idcTag) {
        idcTag.setDeleted(0);
        return idcTagService.save(idcTag) ? R.ok() : R.fail();
    }

    @PutMapping
    public R<Void> edit(@RequestBody IdcTag idcTag) {
        return idcTagService.updateById(idcTag) ? R.ok() : R.fail();
    }

    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable Long[] ids) {
        for (Long id : ids) {
            IdcTag tag = new IdcTag();
            tag.setId(id);
            tag.setDeleted(1);
            idcTagService.updateById(tag);
        }
        return R.ok();
    }

    @GetMapping("/statistics")
    public R<List<Map<String, Object>>> statistics() {
        List<IdcTag> tags = idcTagService.list(new LambdaQueryWrapper<IdcTag>()
                .eq(IdcTag::getDeleted, 0));
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (IdcTag tag : tags) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("tagId", tag.getId());
            stat.put("tagName", tag.getTagName());
            stat.put("tagColor", tag.getTagColor());
            stat.put("idcCount", idcInfoTagService.getIdcIdsByTagId(tag.getId()).size());
            result.add(stat);
        }
        return R.ok(result);
    }

    @GetMapping("/idc/{idcId}")
    public R<List<IdcTag>> getTagsByIdc(@PathVariable Long idcId) {
        List<Long> tagIds = idcInfoTagService.getTagIdsByIdcId(idcId);
        if (tagIds.isEmpty()) {
            return R.ok(new java.util.ArrayList<>());
        }
        List<IdcTag> tags = idcTagService.listByIds(tagIds);
        return R.ok(tags);
    }
}
