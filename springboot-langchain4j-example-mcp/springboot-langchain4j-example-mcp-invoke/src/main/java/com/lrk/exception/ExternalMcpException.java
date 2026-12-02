package com.lrk.exception;

import lombok.Getter;

/**
 * 外部 MCP 服务不可用或调用失败时抛出的异常，Controller 层统一转成 503。
 */
@Getter
public class ExternalMcpException extends RuntimeException {

    private final String transport;
    private final String url;

    public ExternalMcpException(String transport, String url, String message, Throwable cause) {
        super(message, cause);
        this.transport = transport;
        this.url = url;
    }

}
