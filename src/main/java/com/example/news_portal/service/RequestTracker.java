package com.example.news_portal.service;

import java.util.UUID;

public class RequestTracker {
    private final String instanceId;

    public RequestTracker() {
        this.instanceId = UUID.randomUUID().toString().substring(0, 8);
    }

    public String getInstanceId() {
        return instanceId;
    }
}