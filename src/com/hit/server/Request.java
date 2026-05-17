package com.hit.server;

import java.util.Map;

public class Request {
    private Map<String, String> headers;
    private Map<String, Object> body;

    public Request(Map<String, String> headers, Map<String, Object> body) {
        this.headers = headers;
        this.body = body;
    }

    public Map<String, String> getHeaders() { return headers; }

    public Map<String, Object> getBody() { return body; }

    public String getAction() {
        if (headers != null) {
            return headers.get("action");
        }
        return null;
    }
}