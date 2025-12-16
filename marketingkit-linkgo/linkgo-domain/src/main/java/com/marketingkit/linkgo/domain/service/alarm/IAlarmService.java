package com.marketingkit.linkgo.domain.service.alarm;

public interface IAlarmService {
    void sendAlarm(String content, String title, String exceptionCode);
}
