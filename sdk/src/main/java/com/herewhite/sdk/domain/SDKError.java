package com.herewhite.sdk.domain;

import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

/**
 * Created by buhe on 2018/8/18.
 */

/**
 * 文档中隐藏。
 */
public class SDKError extends Exception {

    static Gson gson = new Gson();
    private final String jsStack;
    @Nullable private final String code;

    public SDKError(String message) {
        this(message, "Native Error");
    }

    public SDKError(String message, String jsStack) {
        this(message, jsStack, null);
    }

    public SDKError(String message, String jsStack, @Nullable String code) {
        super(message);
        this.jsStack = jsStack;
        this.code = code;
    }

    /** Bridge 返回的字符串错误码。 */
    @Nullable
    public String getCode() {
        return code;
    }

    public static @Nullable
    SDKError parseError(JSONObject object) {
        try {
            String msg = object.getString("message");
            String jsStack = object.getString("jsStack");
            return new SDKError(msg, jsStack);
        } catch (org.json.JSONException e) {
            return null;
        }
    }

    public static @Nullable
    SDKError promiseError(String str) {
        JsonObject jsonObject = gson.fromJson(str, JsonObject.class);
        return SDKError.promiseError(jsonObject);
    }

    public static @Nullable
    SDKError promiseError(JsonObject jsonObject) {
        if (jsonObject.has("__error")) {
            String msg = "Unknow exception";
            String jsStack = "Unknow stack";
            if (jsonObject.getAsJsonObject("__error").has("message")) {
                msg = jsonObject.getAsJsonObject("__error").get("message").getAsString();
            }
            if (jsonObject.getAsJsonObject("__error").has("jsStack")) {
                jsStack = jsonObject.getAsJsonObject("__error").get("jsStack").getAsString();
            }
            JsonObject payload = jsonObject.getAsJsonObject("__error");
            String code = null;
            if (payload.has("code") && payload.get("code").isJsonPrimitive()
                    && payload.getAsJsonPrimitive("code").isString()) {
                code = payload.get("code").getAsString();
            } else if ("StaleScope".equals(msg)) {
                code = msg;
            }
            return new SDKError(msg, jsStack, code);
        } else {
            return null;
        }
    }

    @Override
    public String toString() {
        return super.toString() + " jsStack: " + getJsStack();
    }

    public String getJsStack() {
        return jsStack;
    }
}
