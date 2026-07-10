package com.jobqueue.api.dto;

import lombok.Data;

@Data
public class Response<T> {
    private int status;
    private String message;
    private T data;

    public Response() {
    }

    public Response(int status, String message, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public static <T> Response<T> success(T data) {
        return new Response<>(200, "Success", data);
    }

    public static <T> Response<T> failure(int status, String message, T data) {
        return new Response<>(status, message, data);
    }
}
