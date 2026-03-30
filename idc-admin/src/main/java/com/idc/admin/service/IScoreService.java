package com.idc.admin.service;

import com.idc.admin.entity.IdcInfo;

public interface IScoreService {
    int calculateScore(IdcInfo idcInfo);
    int calculateCompleteness(IdcInfo idcInfo);
    int calculateFeedbackScore(Long idcId);
    void updateIdcScore(Long idcId);
}
