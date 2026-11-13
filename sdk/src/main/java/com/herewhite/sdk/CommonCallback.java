package com.herewhite.sdk;

import com.herewhite.sdk.domain.SDKError;
import com.herewhite.sdk.domain.BackgroundImageLoadEvent;
import com.herewhite.sdk.domain.ApplianceInitLoadingChangeEvent;

import org.json.JSONObject;

/**
 * `CommonCallback`，用于 SDK 向 app 发送回调事件通知。
 * <p>
 * 实时房间和回放房间都可以继承该接口下的回调方法。
 *
 * @since 2.9.13
 */
public interface CommonCallback {
    /** Initialization source events T1-T5; delivered on the main thread. */
    default void onRoomInitializationProgress(com.herewhite.sdk.domain.RoomInitializationProgressEvent event) {}

    /** Once per SDK preparation batch. Optional preload failures report warn and do not gate joinRoom. */
    default void onPreloadStateChange(com.herewhite.sdk.domain.WhitePreloadResult result) {}

    /**
     * SDK 出现未捕获的全局错误回调。
     *
     * @param args 错误信息。
     */
    default void throwError(Object args) {

    }

    /**
     * 拦截图片 URL 回调。
     *
     * @since 2.9.14
     *
     * 该回调默认禁用。你可以在初始化白板 SDK 时，通过 {@link WhiteSdkConfiguration#setEnableInterrupterAPI setEnableInterrupterAPI}(true) 方法开启。
     *
     * 开启后，在白板中插入图片时，SDK 会触发该回调，报告图片的原 URL 地址。你可以在该回调中将原 URL 地址替换成指定的 URL 地址。
     *
     * @note 开启后，SDK 会频繁触发该回调，因此 Agora 不推荐开启该回调；在 Android 平台，你可以使用 WebView 的拦截功能进行图片拦截。
     *
     * @param sourceUrl 原 URL 地址。
     *
     * @return 替换后的图片地址。请确保在返回值中进行传参。
     */
    default String urlInterrupter(String sourceUrl) {
        return sourceUrl;
    }

    /**
     * 播放动态 PPT 中的音视频回调。
     *
     * @since 2.9.13
     */
    default void onPPTMediaPlay() {

    }

    /**
     * 暂停播放动态 PPT 中的音视频回调。
     *
     * @since 2.9.13
     */
    default void onPPTMediaPause() {

    }

    /**
     * 接收到网页发送的消息回调。
     *
     * @since 2.11.4
     *
     * 当本地用户收到了网页（如 iframe 插件、动态 PPT）发送的消息时会触发该回调。
     *
     * @note 不保证所有用户都能接收到该回调。
     *
     * @param object JSON 格式的消息。只有当消息为 JSON 格式时，本地用户才能收到。
     */
    default void onMessage(JSONObject object) {

    }

    default void onBackgroundImageLoad(BackgroundImageLoadEvent event) {

    }

    /**
     * Appliance plugin initialization progress. The terminal ready event has
     * {@code loading == false}, {@code phase == "ready"}, and {@code status == "success"}.
     */
    default void onApplianceInitLoadingChange(ApplianceInitLoadingChangeEvent event) {

    }

    /**
     * SDK 初始化失败回调。
     *
     * @since 2.9.14
     *
     * 如果 SDK 初始化失败，调用加入实时房间或回放房间时会处于一直无响应状态，需要重新初始化 SDK。
     * SDK 初始化失败可能由以下原因导致：
     * - 初始化 SDK 时候，网络异常，导致获取配置信息失败。
     * - 传入了不合法的 App Identifier。
     *
     */
    default void sdkSetupFail(SDKError error) {

    }

    /**
     * SDK 日志回调
     *
     * @param object JSON 格式的消息，分类名 "funName"， 参数名 "params"
     */
    default void onLogger(JSONObject object) {

    }

    /**
     * WebView 内本地日志状态变化回调。
     *
     * @param state 本地日志运行状态。
     */
    default void onLocalLogStateChange(JSONObject state) {

    }
}
