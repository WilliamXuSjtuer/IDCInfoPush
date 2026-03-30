package com.idc.admin.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.idc.admin.entity.IdcInfo;
import com.idc.admin.mapper.IdcInfoMapper;
import com.idc.admin.service.IIdcImportExportService;
import com.idc.common.core.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Service
public class IdcImportExportServiceImpl implements IIdcImportExportService {

    @Autowired
    private IdcInfoMapper idcInfoMapper;

    @Override
    public void exportIdcInfo(List<Long> ids, HttpServletResponse response) {
        try {
            List<IdcInfo> dataList;
            if (ids == null || ids.isEmpty()) {
                dataList = idcInfoMapper.selectList(null);
            } else {
                dataList = idcInfoMapper.selectBatchIds(ids);
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("IDC信息数据", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), IdcInfo.class)
                    .sheet("IDC信息")
                    .doWrite(dataList);
        } catch (IOException e) {
            throw new ServiceException("导出失败: " + e.getMessage());
        }
    }

    @Override
    public List<IdcInfo> importIdcInfo(MultipartFile file) {
        try {
            List<IdcInfo> resultList = new ArrayList<>();
            EasyExcel.read(file.getInputStream(), IdcInfo.class, new AnalysisEventListener<IdcInfo>() {
                @Override
                public void invoke(IdcInfo data, AnalysisContext context) {
                    data.setReliabilityScore(50);
                    idcInfoMapper.insert(data);
                    resultList.add(data);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                }
            }).sheet().doRead();
            return resultList;
        } catch (IOException e) {
            throw new ServiceException("导入失败: " + e.getMessage());
        }
    }

    @Override
    public void exportTemplate(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("IDC信息导入模板", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), IdcInfo.class)
                    .sheet("IDC信息")
                    .doWrite(new ArrayList<>());
        } catch (IOException e) {
            throw new ServiceException("导出模板失败: " + e.getMessage());
        }
    }
}
