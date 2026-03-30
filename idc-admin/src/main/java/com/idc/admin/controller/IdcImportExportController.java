package com.idc.admin.controller;

import com.idc.admin.entity.IdcInfo;
import com.idc.admin.service.IIdcImportExportService;
import com.idc.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping("/idc/io")
public class IdcImportExportController {

    @Autowired
    private IIdcImportExportService importExportService;

    @GetMapping("/export")
    public void export(@RequestParam(value = "ids", required = false) List<Long> ids, HttpServletResponse response) {
        importExportService.exportIdcInfo(ids, response);
    }

    @PostMapping("/import")
    public R<List<IdcInfo>> importData(@RequestParam("file") MultipartFile file) {
        List<IdcInfo> list = importExportService.importIdcInfo(file);
        return R.ok(list, "导入成功，共" + list.size() + "条数据");
    }

    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) {
        importExportService.exportTemplate(response);
    }
}
