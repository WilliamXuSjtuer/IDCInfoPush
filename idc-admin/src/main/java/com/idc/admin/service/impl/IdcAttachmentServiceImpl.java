package com.idc.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.idc.admin.entity.IdcAttachment;
import com.idc.admin.mapper.IdcAttachmentMapper;
import com.idc.admin.parser.FileParserFactory;
import com.idc.admin.parser.FileParser;
import com.idc.admin.service.IIdcAttachmentService;
import com.idc.common.core.exception.ServiceException;
import com.idc.common.utils.UUIDUtils;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.GetObjectArgs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class IdcAttachmentServiceImpl extends ServiceImpl<IdcAttachmentMapper, IdcAttachment> implements IIdcAttachmentService {

    private static final String BUCKET_NAME = "idc-attachments";

    @Value("${minio.endpoint:http://localhost:9000}")
    private String endpoint;

    @Value("${minio.accessKey:minioadmin}")
    private String accessKey;

    @Value("${minio.secretKey:miniosecret}")
    private String secretKey;

    @Autowired
    private FileParserFactory fileParserFactory;

    @Autowired
    private MinioClient minioClient;

    @Override
    public Page<IdcAttachment> selectPage(Page<IdcAttachment> page, String fileName, String fileType) {
        LambdaQueryWrapper<IdcAttachment> wrapper = new LambdaQueryWrapper<IdcAttachment>()
                .eq(IdcAttachment::getDeleted, 0)
                .like(StringUtils.hasText(fileName), IdcAttachment::getFileName, fileName)
                .eq(StringUtils.hasText(fileType), IdcAttachment::getFileType, fileType)
                .orderByDesc(IdcAttachment::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public List<IdcAttachment> getAttachmentsByIdcId(Long idcId) {
        return list(new LambdaQueryWrapper<IdcAttachment>()
                .eq(IdcAttachment::getIdcId, idcId)
                .eq(IdcAttachment::getDeleted, 0)
                .orderByDesc(IdcAttachment::getCreateTime));
    }

    @Override
    public IdcAttachment getAttachmentById(Long id) {
        return getOne(new LambdaQueryWrapper<IdcAttachment>()
                .eq(IdcAttachment::getId, id)
                .eq(IdcAttachment::getDeleted, 0));
    }

    @Override
    public Long uploadAttachment(MultipartFile file, Long idcId, String description) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
            String newFileName = UUIDUtils.randomUUID() + "." + extension;
            String objectName = newFileName;

            InputStream inputStream = file.getInputStream();
            minioClient.putObject(
                    PutObjectArgs.builder()
                    .bucket(BUCKET_NAME)
                    .object(objectName)
                    .stream(inputStream, inputStream.available(), -1)
                    .build());

            String filePath = endpoint + "/" + BUCKET_NAME + "/" + objectName;

            IdcAttachment attachment = new IdcAttachment();
            attachment.setIdcId(idcId);
            attachment.setFileName(originalFilename);
            attachment.setFilePath(filePath);
            attachment.setFileType(extension);
            attachment.setFileSize(file.getSize());
            attachment.setDescription(description);
            attachment.setStatus(0);
            attachment.setDeleted(0);
            save(attachment);

            return attachment.getId();
        } catch (Exception e) {
            throw new ServiceException("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteAttachment(Long id) {
        IdcAttachment attachment = getAttachmentById(id);
        if (attachment == null) {
            throw new ServiceException("附件不存在");
        }
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                    .bucket(BUCKET_NAME)
                    .object(attachment.getFilePath().substring(1))
                    .build());
        } catch (Exception e) {
            throw new ServiceException("文件删除失败: " + e.getMessage());
        }
        attachment.setDeleted(1);
        updateById(attachment);
    }

    @Override
    public String parseAttachment(Long id) {
        IdcAttachment attachment = getAttachmentById(id);
        if (attachment == null) {
            throw new ServiceException("附件不存在");
        }
        try {
            FileParser parser = fileParserFactory.getParser(attachment.getFileType());
            if (parser == null) {
                throw new ServiceException("不支持的文件类型: " + attachment.getFileType());
            }
            InputStream inputStream = minioClient.getObject(
                    GetObjectArgs.builder()
                    .bucket(BUCKET_NAME)
                    .object(attachment.getFilePath().substring(1))
                    .build());
            return parser.parse(inputStream);
        } catch (Exception e) {
            throw new ServiceException("文件解析失败: " + e.getMessage());
        }
    }

    @Override
    public String getParseResult(Long id) {
        IdcAttachment attachment = getAttachmentById(id);
        if (attachment == null) {
            throw new ServiceException("附件不存在");
        }
        return attachment.getDescription();
    }
}
