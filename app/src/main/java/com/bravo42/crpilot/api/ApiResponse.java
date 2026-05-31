package com.bravo42.crpilot.api;

import com.google.gson.annotations.SerializedName;

public class ApiResponse<T> {
    @SerializedName("ok")
    private boolean ok;

    @SerializedName("success")
    private boolean success;

    private String message;
    private T data;

    public ApiResponse() {}

    public boolean isSuccess() { return ok || success; }
    public boolean isOk() { return ok || success; }
    public void setOk(boolean ok) { this.ok = ok; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
