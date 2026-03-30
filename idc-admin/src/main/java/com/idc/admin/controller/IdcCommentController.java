package com.idc.admin.controller;

import com.idc.admin.entity.IdcComment;
import com.idc.admin.service.IIdcCommentService;
import com.idc.common.core.domain.R;
import com.idc.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/idc/comment")
public class IdcCommentController {

    @Autowired
    private IIdcCommentService commentService;

    @GetMapping("/list/{idcId}")
    public R<List<IdcComment>> list(@PathVariable Long idcId) {
        List<IdcComment> comments = commentService.getCommentsByIdcId(idcId);
        return R.ok(comments);
    }

    @PostMapping("/{idcId}")
    public R<Long> add(@PathVariable Long idcId, @RequestBody String content) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return R.fail("用户未登录");
        }
        Long id = commentService.addComment(idcId, userId, content);
        return R.ok(id, "评论成功");
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return R.fail("用户未登录");
        }
        commentService.deleteComment(id, userId);
        return R.ok(null, "删除成功");
    }

    @PostMapping("/like/{id}")
    public R<Void> like(@PathVariable Long id) {
        commentService.likeComment(id);
        return R.ok(null, "点赞成功");
    }
}
