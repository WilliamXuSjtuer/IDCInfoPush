package com.idc.admin.service;

import com.idc.admin.entity.IdcInfo;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

public interface IIdcImportExportService {
    void exportIdcInfo(List<Long> ids, HttpServletResponse response);
    List<IdcInfo> importIdcInfo(MultipartFile file);
    void exportTemplate(HttpServletResponse response);
}
