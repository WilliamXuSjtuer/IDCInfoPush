package com.idc.admin.service.impl;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.idc.admin.service.ISmsService;
import com.idc.common.core.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SmsServiceImpl implements ISmsService {

    private static final Logger logger = LoggerFactory.getLogger(SmsServiceImpl.class);

    @Value("${aliyun.sms.accessKey:}")
    private String accessKey;

    @Value("${aliyun.sms.secretKey:}")
    private String secretKey;

    @Value("${aliyun.sms.signName:}")
    private String signName;

    @Value("${aliyun.sms.endpoint:dysmsapi.aliyuncs.com}")
    private String endpoint;

    @Value("${aliyun.sms.regionId:cn-hangzhou}")
    private String regionId;

    private Client getClient() throws Exception {
        if (accessKey == null || accessKey.isEmpty()) {
            throw new ServiceException("短信服务未配置，请联系管理员");
        }
        Config config = new Config();
        config.setAccessKeyId(accessKey);
        config.setAccessKeySecret(secretKey);
        config.setEndpoint(endpoint);
        config.setRegionId(regionId);
        return new Client(config);
    }

    @Override
    public void sendSms(String phoneNumber, String templateCode, String[] params) {
        try {
            Client client = getClient();
            
            SendSmsRequest sendSmsRequest = new SendSmsRequest();
            sendSmsRequest.setPhoneNumbers(phoneNumber);
            sendSmsRequest.setSignName(signName);
            sendSmsRequest.setTemplateCode(templateCode);
            
            if (params != null && params.length > 0) {
                StringBuilder paramStr = new StringBuilder("{");
                for (int i = 0; i < params.length; i++) {
                    paramStr.append("\"").append("code").append(i + 1).append("\":\"")
                            .append(params[i]).append("\"");
                    if (i < params.length - 1) {
                        paramStr.append(",");
                    }
                }
                paramStr.append("}");
                sendSmsRequest.setTemplateParam(paramStr.toString());
            }

            SendSmsResponse response = client.sendSms(sendSmsRequest);
            
            if (response != null && "OK".equals(response.getBody().getCode())) {
                logger.info("短信发送成功: phoneNumber={}, templateCode={}", phoneNumber, templateCode);
            } else {
                String message = response != null ? response.getBody().getMessage() : "未知错误";
                logger.error("短信发送失败: phoneNumber={}, message={}", phoneNumber, message);
                throw new ServiceException("短信发送失败: " + message);
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            logger.error("短信发送异常: phoneNumber={}", phoneNumber, e);
            throw new ServiceException("短信发送异常: " + e.getMessage());
        }
    }

    public void sendVerificationCode(String phoneNumber, String code) {
        sendSms(phoneNumber, "SMS_123456789", new String[]{code});
    }

    public void sendIdcUpdateNotification(String phoneNumber, String idcName, String updateType) {
        sendSms(phoneNumber, "SMS_123456790", new String[]{idcName, updateType});
    }
}
