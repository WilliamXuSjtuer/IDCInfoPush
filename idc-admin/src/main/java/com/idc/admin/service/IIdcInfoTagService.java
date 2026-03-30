package com.idc.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.idc.admin.entity.IdcInfoTag;

import java.util.List;

public interface IIdcInfoTagService extends IService<IdcInfoTag> {
    void bindTags(Long idcId, List<Long> tagIds);
    void unbindTags(Long idcId, List<Long> tagIds);
    List<Long> getTagIdsByIdcId(Long idcId);
    List<Long> getIdcIdsByTagId(Long tagId);
}
