package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.admin.entity.IdcTag;
import com.idc.admin.mapper.IdcTagMapper;
import com.idc.admin.service.IIdcTagService;
import org.springframework.stereotype.Service;

@Service
public class IdcTagServiceImpl extends ServiceImpl<IdcTagMapper, IdcTag> implements IIdcTagService {
}
