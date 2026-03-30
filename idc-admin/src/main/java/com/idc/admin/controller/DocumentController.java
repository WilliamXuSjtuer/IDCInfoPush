package com.idc.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.idc.admin.entity.SysDocument;
import com.idc.admin.service.ISysDocumentService;
import com.idc.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/document")
public class DocumentController {

    @Autowired
    private ISysDocumentService documentService;

    @GetMapping("/list")
    public R<List<SysDocument>> list(@RequestParam(value = "docType", required = false) String docType) {
        LambdaQueryWrapper<SysDocument> wrapper = new LambdaQueryWrapper<SysDocument>()
                .eq(SysDocument::getDeleted, 0)
                .eq(docType != null && !docType.isEmpty(), SysDocument::getDocType, docType)
                .eq(SysDocument::getStatus, 1)
                .orderByAsc(SysDocument::getSort);
        return R.ok(documentService.list(wrapper));
    }

    @GetMapping("/{id}")
    public R<SysDocument> getInfo(@PathVariable Long id) {
        return R.ok(documentService.getById(id));
    }

    @PostMapping
    public R<Void> add(@RequestBody SysDocument document) {
        document.setDeleted(0);
        if (document.getStatus() == null) {
            document.setStatus(1);
        }
        if (document.getSort() == null) {
            document.setSort(0);
        }
        return documentService.save(document) ? R.ok() : R.fail();
    }

    @PutMapping
    public R<Void> edit(@RequestBody SysDocument document) {
        return documentService.updateById(document) ? R.ok() : R.fail();
    }

    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable Long[] ids) {
        for (Long id : ids) {
            SysDocument doc = new SysDocument();
            doc.setId(id);
            doc.setDeleted(1);
            documentService.updateById(doc);
        }
        return R.ok();
    }

    @GetMapping("/manual")
    public R<List<SysDocument>> getManualList() {
        LambdaQueryWrapper<SysDocument> wrapper = new LambdaQueryWrapper<SysDocument>()
                .eq(SysDocument::getDeleted, 0)
                .eq(SysDocument::getDocType, "manual")
                .eq(SysDocument::getStatus, 1)
                .orderByAsc(SysDocument::getSort);
        return R.ok(documentService.list(wrapper));
    }

    @GetMapping("/api-doc")
    public R<List<SysDocument>> getApiDocList() {
        LambdaQueryWrapper<SysDocument> wrapper = new LambdaQueryWrapper<SysDocument>()
                .eq(SysDocument::getDeleted, 0)
                .eq(SysDocument::getDocType, "api")
                .eq(SysDocument::getStatus, 1)
                .orderByAsc(SysDocument::getSort);
        return R.ok(documentService.list(wrapper));
    }
}
