package com.idc.admin.service;

public interface ISmsService {
    void sendSms(String phoneNumber, String templateCode, String[] params);
}
