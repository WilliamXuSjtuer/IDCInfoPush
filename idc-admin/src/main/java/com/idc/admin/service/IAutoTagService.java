package com.idc.admin.service;

import com.idc.admin.entity.IdcInfo;
import java.util.List;

public interface IAutoTagService {
    List<String> recommendTags(IdcInfo idcInfo);
    void autoTagIdc(Long idcId);
    void autoTagAll();
}
