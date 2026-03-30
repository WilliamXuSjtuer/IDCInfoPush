package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.idc.admin.entity.IdcComment;
import com.idc.admin.entity.IdcInfo;
import com.idc.admin.entity.IdcUserFavorite;
import com.idc.admin.mapper.IdcCommentMapper;
import com.idc.admin.mapper.IdcInfoMapper;
import com.idc.admin.mapper.IdcUserFavoriteMapper;
import com.idc.admin.service.IScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class ScoreServiceImpl implements IScoreService {

    private static final int BASE_SCORE = 50;
    private static final int MAX_COMPLETENESS_SCORE = 20;
    private static final int MAX_FEEDBACK_SCORE = 20;
    private static final int MAX_TIMELINESS_SCORE = 10;

    @Autowired
    private IdcInfoMapper idcInfoMapper;

    @Autowired
    private IdcCommentMapper commentMapper;

    @Autowired
    private IdcUserFavoriteMapper favoriteMapper;

    @Override
    public int calculateScore(IdcInfo idcInfo) {
        int completenessScore = calculateCompleteness(idcInfo);
        int feedbackScore = calculateFeedbackScore(idcInfo.getId());
        int timelinessScore = calculateTimelinessScore(idcInfo);
        return BASE_SCORE + completenessScore + feedbackScore + timelinessScore;
    }

    @Override
    public int calculateCompleteness(IdcInfo idcInfo) {
        int score = 0;
        if (idcInfo.getName() != null && !idcInfo.getName().isEmpty()) score += 2;
        if (idcInfo.getAddress() != null && !idcInfo.getAddress().isEmpty()) score += 3;
        if (idcInfo.getProvince() != null && !idcInfo.getProvince().isEmpty()) score += 2;
        if (idcInfo.getCity() != null && !idcInfo.getCity().isEmpty()) score += 2;
        if (idcInfo.getContactName() != null && !idcInfo.getContactName().isEmpty()) score += 2;
        if (idcInfo.getContactPhone() != null && !idcInfo.getContactPhone().isEmpty()) score += 2;
        if (idcInfo.getContactEmail() != null && !idcInfo.getContactEmail().isEmpty()) score += 2;
        if (idcInfo.getDescription() != null && !idcInfo.getDescription().isEmpty()) score += 3;
        if (idcInfo.getPowerInfo() != null && !idcInfo.getPowerInfo().isEmpty()) score += 2;
        return Math.min(score, MAX_COMPLETENESS_SCORE);
    }

    @Override
    public int calculateFeedbackScore(Long idcId) {
        long likeCount = favoriteMapper.selectCount(new LambdaQueryWrapper<IdcUserFavorite>()
                .eq(IdcUserFavorite::getIdcId, idcId)
                .eq(IdcUserFavorite::getType, 1));
        long collectCount = favoriteMapper.selectCount(new LambdaQueryWrapper<IdcUserFavorite>()
                .eq(IdcUserFavorite::getIdcId, idcId)
                .eq(IdcUserFavorite::getType, 2));
        long commentCount = commentMapper.selectCount(new LambdaQueryWrapper<IdcComment>()
                .eq(IdcComment::getIdcId, idcId)
                .eq(IdcComment::getDeleted, 0));
        int score = (int) ((likeCount * 2) + (collectCount * 3) + (commentCount * 1));
        return Math.min(score, MAX_FEEDBACK_SCORE);
    }

    private int calculateTimelinessScore(IdcInfo idcInfo) {
        if (idcInfo.getUpdateTime() == null) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(idcInfo.getUpdateTime(), LocalDateTime.now());
        if (days <= 30) return MAX_TIMELINESS_SCORE;
        if (days <= 90) return 7;
        if (days <= 180) return 5;
        if (days <= 365) return 3;
        return 0;
    }

    @Override
    public void updateIdcScore(Long idcId) {
        IdcInfo idcInfo = idcInfoMapper.selectById(idcId);
        if (idcInfo != null) {
            int score = calculateScore(idcInfo);
            IdcInfo updateInfo = new IdcInfo();
            updateInfo.setId(idcId);
            updateInfo.setReliabilityScore(score);
            idcInfoMapper.updateById(updateInfo);
        }
    }
}
