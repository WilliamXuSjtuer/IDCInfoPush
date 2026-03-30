package com.idc.admin.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.idc.admin.service.IWechatService;
import com.idc.common.core.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WechatServiceImpl implements IWechatService {

    private static final Logger logger = LoggerFactory.getLogger(WechatServiceImpl.class);

    @Value("${wechat.corpId:}")
    private String corpId;

    @Value("${wechat.corpSecret:}")
    private String corpSecret;

    @Value("${wechat.agentId:}")
    private String agentId;

    @Value("${wechat.appId:}")
    private String appId;

    @Value("${wechat.appSecret:}")
    private String appSecret;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private String accessToken;
    private long tokenExpireTime;

    private String getAccessToken() {
        if (corpId == null || corpId.isEmpty()) {
            throw new ServiceException("微信服务未配置，请联系管理员");
        }
        
        if (accessToken != null && System.currentTimeMillis() < tokenExpireTime) {
            return accessToken;
        }
        
        try {
            String url = String.format(
                    "https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpid=%s&corpsecret=%s",
                    corpId, corpSecret);
            
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            Map<String, Object> body = response.getBody();
            
            if (body != null && Integer.valueOf(0).equals(body.get("errcode"))) {
                accessToken = (String) body.get("access_token");
                Integer expiresIn = (Integer) body.get("expires_in");
                tokenExpireTime = System.currentTimeMillis() + (expiresIn - 300) * 1000L;
                return accessToken;
            } else {
                String errmsg = body != null ? (String) body.get("errmsg") : "未知错误";
                throw new ServiceException("获取微信access_token失败: " + errmsg);
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            logger.error("获取微信access_token异常", e);
            throw new ServiceException("获取微信access_token异常: " + e.getMessage());
        }
    }

    @Override
    public void sendWechatMessage(String openId, String templateId, String[] params) {
        try {
            String token = getAccessToken();
            String url = String.format(
                    "https://qyapi.weixin.qq.com/cgi-bin/message/send?access_token=%s", token);
            
            Map<String, Object> message = new HashMap<>();
            message.put("touser", openId);
            message.put("msgtype", "text");
            message.put("agentid", agentId);
            
            Map<String, String> text = new HashMap<>();
            StringBuilder content = new StringBuilder();
            if (params != null) {
                for (String param : params) {
                    content.append(param).append("\n");
                }
            }
            text.put("content", content.toString());
            message.put("text", text);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(message, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            Map<String, Object> body = response.getBody();
            
            if (body != null && Integer.valueOf(0).equals(body.get("errcode"))) {
                logger.info("微信消息发送成功: openId={}", openId);
            } else {
                String errmsg = body != null ? (String) body.get("errmsg") : "未知错误";
                logger.error("微信消息发送失败: openId={}, message={}", openId, errmsg);
                throw new ServiceException("微信消息发送失败: " + errmsg);
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            logger.error("微信消息发送异常: openId={}", openId, e);
            throw new ServiceException("微信消息发送异常: " + e.getMessage());
        }
    }

    public void sendTemplateMessage(String openId, String templateId, String url, Map<String, String> data) {
        try {
            String token = getAccessToken();
            String apiUrl = String.format(
                    "https://qyapi.weixin.qq.com/cgi-bin/message/template/send?access_token=%s", token);
            
            Map<String, Object> message = new HashMap<>();
            message.put("touser", openId);
            message.put("template_id", templateId);
            message.put("url", url);
            
            Map<String, Map<String, String>> templateData = new HashMap<>();
            for (Map.Entry<String, String> entry : data.entrySet()) {
                Map<String, String> item = new HashMap<>();
                item.put("value", entry.getValue());
                templateData.put(entry.getKey(), item);
            }
            message.put("data", templateData);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(message, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, request, Map.class);
            Map<String, Object> body = response.getBody();
            
            if (body != null && Integer.valueOf(0).equals(body.get("errcode"))) {
                logger.info("微信模板消息发送成功: openId={}", openId);
            } else {
                String errmsg = body != null ? (String) body.get("errmsg") : "未知错误";
                logger.error("微信模板消息发送失败: openId={}, message={}", openId, errmsg);
                throw new ServiceException("微信模板消息发送失败: " + errmsg);
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            logger.error("微信模板消息发送异常: openId={}", openId, e);
            throw new ServiceException("微信模板消息发送异常: " + e.getMessage());
        }
    }

    public void sendIdcUpdateNotification(String openId, String idcName, String updateType) {
        Map<String, String> data = new HashMap<>();
        data.put("first", "IDC信息更新通知");
        data.put("keyword1", idcName);
        data.put("keyword2", updateType);
        data.put("remark", "请及时查看详情");
        
        sendTemplateMessage(openId, "TEMPLATE_ID_IDC_UPDATE", "", data);
    }

    public void sendToUsers(List<String> openIds, String content) {
        for (String openId : openIds) {
            try {
                sendWechatMessage(openId, null, new String[]{content});
            } catch (Exception e) {
                logger.error("发送微信消息给用户失败: openId={}", openId, e);
            }
        }
    }
}
