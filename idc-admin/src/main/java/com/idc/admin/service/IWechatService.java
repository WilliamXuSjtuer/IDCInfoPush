package com.idc.admin.service;

public interface IWechatService {
    void sendWechatMessage(String openId, String templateId, String[] params);
}
