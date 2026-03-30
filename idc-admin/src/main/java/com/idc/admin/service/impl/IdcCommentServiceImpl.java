package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.admin.entity.IdcComment;
import com.idc.admin.mapper.IdcCommentMapper;
import com.idc.admin.service.IIdcCommentService;
import com.idc.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IdcCommentServiceImpl extends ServiceImpl<IdcCommentMapper, IdcComment> implements IIdcCommentService {

    @Override
    public List<IdcComment> getCommentsByIdcId(Long idcId) {
        return list(new LambdaQueryWrapper<IdcComment>()
                .eq(IdcComment::getIdcId, idcId)
                .eq(IdcComment::getStatus, 0)
                .eq(IdcComment::getDeleted, 0)
                .orderByDesc(IdcComment::getCreateTime));
    }

    @Override
    public Long addComment(Long idcId, Long userId, String content) {
        IdcComment comment = new IdcComment();
        comment.setIdcId(idcId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setLikeCount(0);
        comment.setStatus(0);
        comment.setDeleted(0);
        save(comment);
        return comment.getId();
    }

    @Override
    public void deleteComment(Long id, Long userId) {
        IdcComment comment = getById(id);
        if (comment == null) {
            throw new ServiceException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new ServiceException("无权删除此评论");
        }
        IdcComment updateComment = new IdcComment();
        updateComment.setId(id);
        updateComment.setDeleted(1);
        updateById(updateComment);
    }

    @Override
    public void likeComment(Long id) {
        IdcComment comment = getById(id);
        if (comment != null) {
            IdcComment updateComment = new IdcComment();
            updateComment.setId(id);
            updateComment.setLikeCount(comment.getLikeCount() + 1);
            updateById(updateComment);
        }
    }
}
