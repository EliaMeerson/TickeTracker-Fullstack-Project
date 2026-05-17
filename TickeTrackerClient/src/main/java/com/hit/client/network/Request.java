package com.hit.client.network;

import java.util.HashMap;
import java.util.Map;

public class Request {
    private Map<String, String> headers;
    private Object body;

    public Request(String action, Object body) {
        this.headers = new HashMap<>();
        this.headers.put("action", action);
        this.body = body;
    }

    public String getAction() {
        return headers.get("action");
    }

    public Object getBody() {
        return body;
    }
}