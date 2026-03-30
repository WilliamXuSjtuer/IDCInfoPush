package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.admin.entity.SysDocument;
import com.idc.admin.mapper.SysDocumentMapper;
import com.idc.admin.service.ISysDocumentService;
import org.springframework.stereotype.Service;

@Service
public class SysDocumentServiceImpl extends ServiceImpl<SysDocumentMapper, SysDocument> implements ISysDocumentService {
}
