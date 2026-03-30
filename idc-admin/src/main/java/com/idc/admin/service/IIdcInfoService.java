package com.idc.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.admin.entity.IdcInfo;

import java.util.List;

public interface IIdcInfoService extends IService<IdcInfo> {
    Page<IdcInfo> selectPage(Page<IdcInfo> page, String keyword, String province, String city, List<Long> tagIds);
    List<IdcInfo> searchByKeyword(String keyword);
    void updateReliabilityScore(Long idcId, Integer score);
}
