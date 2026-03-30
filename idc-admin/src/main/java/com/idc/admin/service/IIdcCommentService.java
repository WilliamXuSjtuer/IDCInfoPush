package com.idc.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.admin.entity.IdcComment;

import java.util.List;

public interface IIdcCommentService extends IService<IdcComment> {
    List<IdcComment> getCommentsByIdcId(Long idcId);
    Long addComment(Long idcId, Long userId, String content);
    void deleteComment(Long id, Long userId);
    void likeComment(Long id);
}
