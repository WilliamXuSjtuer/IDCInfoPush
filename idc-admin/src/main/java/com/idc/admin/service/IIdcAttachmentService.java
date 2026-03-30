package com.idc.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.admin.entity.IdcAttachment;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IIdcAttachmentService extends IService<IdcAttachment> {
    Page<IdcAttachment> selectPage(Page<IdcAttachment> page, String fileName, String fileType);
    List<IdcAttachment> getAttachmentsByIdcId(Long idcId);
    IdcAttachment getAttachmentById(Long id);
    Long uploadAttachment(MultipartFile file, Long idcId, String description);
    void deleteAttachment(Long id);
    String parseAttachment(Long id);
    String getParseResult(Long id);
}
