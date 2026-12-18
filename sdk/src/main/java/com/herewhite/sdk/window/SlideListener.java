package com.herewhite.sdk.window;

import androidx.annotation.Nullable;

import com.herewhite.sdk.ResultCaller;
import com.herewhite.sdk.WhiteSdkConfiguration;
import com.herewhite.sdk.domain.SlideErrorType;

public interface SlideListener {
    /**
     * 拦截 Slide 资源 URL 回调。
     *
     * @since 2.16.52
     *
     * 该回调默认禁用。你可以在初始化白板 SDK 时，通过 {@link WhiteSdkConfiguration#setEnableSlideInterrupterAPI} setEnableSlideInterrupterAPI}(true) 方法开启。
     *
     * 开启后，在 Slide 资源加载时，SDK 会触发该回调，报告资源的原 URL 地址。你需要将替换后的 URL 通过 resultCaller 回调到 SDK。
     *
     * @note 不要在此方法中作过多耗时操作。
     *
     * @param sourceUrl 原 URL 地址。
     * @param resultCaller 回调替换后的 url。
     */
    default void slideUrlInterrupter(String sourceUrl, ResultCaller<String> resultCaller) {
        resultCaller.call(sourceUrl);
    }

    /**
     * Slide 加载错误回调。
     *
     * @since 2.16.93
     *
     * @param errorType 错误类型；未识别的类型为 UNKNOWN。
     * @param errorMsg  错误信息。
     * @param slideId   Slide ID。
     * @param slideIndex 底层 Slide 索引，保留 0；缺失或无效时为 -1。
     */
    default void onSlideError(SlideErrorType errorType, String errorMsg, String slideId, int slideIndex) {
    }

    /** Slide 错误回调，appId 为出错的课件窗口 ID，无法确定窗口时为 null。 */
    default void onSlideError(SlideErrorType errorType, String errorMsg, String slideId, int slideIndex,
                              @Nullable String appId) {
        onSlideError(errorType, errorMsg, slideId, slideIndex);
    }

    /** 本端开始渲染指定课件页，pageIndex 从 1 开始。 */
    default void onSlideRenderStart(String appId, int pageIndex) {
    }

    /** 本端成功渲染指定课件页，pageIndex 从 1 开始。 */
    default void onSlideRenderEnd(String appId, int pageIndex) {
    }

    default void slideOpenUrl(String url) {

    }

    /**
     * Slide 资源加载重试次数耗尽回调。
     *
     * <p>当 Slide 资源加载失败并且重试次数耗尽时，SDK 会触发该回调。
     *
     * @param url      加载失败的资源 URL。
     * @param message  错误信息。
     */
    default void onSlideResourceMaxRetries(String url, String message) {
    }

    /**
     * Slide 资源加载重试耗尽时的课件上下文。页码从 1 开始，缺失或不关联页面时为 null。
     * 当 isPreload 为 false 且两个 ID 齐全时，可用 Room.recoverSlideSync 恢复该课件。
     */
    default void onSlideResourceMaxRetries(String url, String message, @Nullable String appId,
                                            @Nullable String slideId, @Nullable Integer pageIndex,
                                            @Nullable Boolean isPreload) {
        onSlideResourceMaxRetries(url, message);
    }

    /**
     * Slide 页面状态变化回调。
     *
     * <p>当多窗口 SlideApp 页面索引或页面数量变化时触发。页码从 1 开始。
     *
     * @param appId SlideApp 的窗口 ID。
     * @param page 当前页码，从 1 开始。
     * @param pageCount 页面总数。
     */
    default void onSlidePageStateChanged(String appId, int page, int pageCount) {
    }
}
