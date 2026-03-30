package com.idc.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.idc.admin.entity.IdcAttachment;
import com.idc.admin.service.IIdcAttachmentService;
import com.idc.common.core.domain.PageResult;
import com.idc.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/idc/attachment")
public class AttachmentController {

    @Autowired
    private IIdcAttachmentService attachmentService;

    @GetMapping("/list")
    public R<PageResult<IdcAttachment>> getAttachmentList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "fileName", required = false) String fileName,
            @RequestParam(value = "fileType", required = false) String fileType) {
        Page<IdcAttachment> page = new Page<>(pageNum, pageSize);
        Page<IdcAttachment> result = attachmentService.selectPage(page, fileName, fileType);
        return R.ok(new PageResult<>(result.getRecords(), result.getTotal(), pageNum, pageSize));
    }

    @GetMapping("/list/{idcId}")
    public R<List<IdcAttachment>> getAttachmentListByIdcId(@PathVariable Long idcId) {
        List<IdcAttachment> attachments = attachmentService.getAttachmentsByIdcId(idcId);
        return R.ok(attachments);
    }

    @PostMapping("/upload")
    public R<Long> uploadAttachment(
            @RequestParam("file") MultipartFile file,
            @RequestParam("idcId") Long idcId,
            @RequestParam(value = "description", required = false) String description) {
        Long attachmentId = attachmentService.uploadAttachment(file, idcId, description);
        return R.ok(attachmentId, "上传成功");
    }

    @GetMapping("/download/{id}")
    public R<IdcAttachment> downloadAttachment(@PathVariable Long id) {
        IdcAttachment attachment = attachmentService.getAttachmentById(id);
        return R.ok(attachment);
    }

    @DeleteMapping("/{id}")
    public R<Void> deleteAttachment(@PathVariable Long id) {
        attachmentService.deleteAttachment(id);
        return R.ok(null, "删除成功");
    }

    @PostMapping("/parse/{id}")
    public R<String> parseAttachment(@PathVariable Long id) {
        String content = attachmentService.parseAttachment(id);
        return R.ok(content, "解析成功");
    }

    @GetMapping("/parse/{id}/result")
    public R<String> getParseResult(@PathVariable Long id) {
        String result = attachmentService.getParseResult(id);
        return R.ok(result);
    }
}
