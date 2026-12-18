package com.herewhite.sdk.internal;
import com.herewhite.sdk.LifecycleHost;

import android.webkit.JavascriptInterface;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.herewhite.sdk.CommonCallback;
import com.herewhite.sdk.domain.BackgroundImageLoadEvent;
import com.herewhite.sdk.domain.ApplianceInitLoadingChangeEvent;
import com.herewhite.sdk.WhiteSdk;
import com.herewhite.sdk.domain.SDKError;
import com.herewhite.sdk.domain.SlideErrorType;
import com.herewhite.sdk.domain.UnifiedPageStateChange;
import com.herewhite.sdk.domain.UrlInterrupter;
import com.herewhite.sdk.window.SlideListener;
import com.herewhite.sdk.window.UnifiedPageStateListener;
import com.google.gson.Gson;

import org.json.JSONObject;

import wendu.dsbridge.special.CompletionHandler;

public class SdkJsInterfaceImpl {
    private LifecycleHost lifecycle;

    private static final Gson gson = new Gson();

    @NonNull
    private WhiteSdk whiteSdk;
    @Nullable
    private CommonCallback commonCallback;
    @Nullable
    private UrlInterrupter urlInterrupter;
    @Nullable
    private SlideListener slideListener;
    @Nullable
    private UnifiedPageStateListener unifiedPageStateListener;

    @Nullable
    private PostMessageCallback postMessageCallback;

    public SdkJsInterfaceImpl(@Nullable CommonCallback commonCallback, @NonNull WhiteSdk whiteSdk) {
        this(commonCallback, whiteSdk, null);
    }

    public SdkJsInterfaceImpl(@Nullable CommonCallback commonCallback, @NonNull WhiteSdk whiteSdk, LifecycleHost lifecycle) {
        this.lifecycle = lifecycle;
        this.commonCallback = commonCallback;
        this.whiteSdk = whiteSdk;
    }

    public void setCommonCallbacks(@Nullable CommonCallback commonCallbacks) {
        this.commonCallback = commonCallbacks;
    }

    @Nullable
    public CommonCallback getCommonCallback() {
        return commonCallback;
    }

    public void setPostMessageCallback(@Nullable PostMessageCallback postMessageCallback) {
        this.postMessageCallback = postMessageCallback;
    }

    @Nullable
    public UrlInterrupter getUrlInterrupter() {
        return urlInterrupter;
    }

    public void setUrlInterrupter(@Nullable UrlInterrupter urlInterrupter) {
        this.urlInterrupter = urlInterrupter;
    }

    public void setSlideListener(SlideListener slideListener) {
        this.slideListener = slideListener;
    }

    public void setUnifiedPageStateListener(@Nullable UnifiedPageStateListener listener) {
        this.unifiedPageStateListener = listener;
    }

    @JavascriptInterface
    public void lifecycleState(Object args) { if (lifecycle != null) lifecycle.stateEvent(args); }

    @JavascriptInterface
    public void documentNavigating(Object args) { if (lifecycle != null) lifecycle.documentNavigating(args); }

    @JavascriptInterface
    public String urlInterrupter(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return null; } }
        final Object args = scopedArgs;
        if (commonCallback != null) {
            return commonCallback.urlInterrupter(String.valueOf(args));
        } else if (urlInterrupter == null) {
            return String.valueOf(args);
        }
        return urlInterrupter.urlInterrupter(String.valueOf(args));
    }

    @JavascriptInterface
    public void slideUrlInterrupter(Object input, CompletionHandler<String> handler) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { handler.complete(""); return; } }
        final Object args = scopedArgs;
        String url = String.valueOf(args);
        if (slideListener != null) {
            slideListener.slideUrlInterrupter(url, handler::complete);
        } else {
            handler.complete(url);
        }
    }

    @JavascriptInterface
    public void slideOpenUrl(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        String url = String.valueOf(args);
        if (slideListener != null) {
            slideListener.slideOpenUrl(url);
        }
    }

    @JavascriptInterface
    public void slideResourceMaxRetries(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (slideListener != null) {
            JSONObject jsonObject = convertToJsonOrNull(args);
            if (jsonObject != null) {
                String url = jsonObject.optString("url");
                String message = jsonObject.optString("message");
                Object appId = jsonObject.opt("appId");
                Object slideId = jsonObject.opt("slideId");
                Object rawPage = jsonObject.opt("pageIndex");
                Object preload = jsonObject.opt("isPreload");
                Integer pageIndex = null;
                if (rawPage instanceof Number) {
                    double page = ((Number) rawPage).doubleValue();
                    if (page >= 1 && page <= Integer.MAX_VALUE && page == Math.floor(page)) {
                        pageIndex = (int) page;
                    }
                }
                slideListener.onSlideResourceMaxRetries(url, message,
                        appId instanceof String ? (String) appId : null,
                        slideId instanceof String ? (String) slideId : null,
                        pageIndex, preload instanceof Boolean ? (Boolean) preload : null);
            }
        }
    }

    @JavascriptInterface
    public void slidePageStateChanged(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (slideListener != null) {
            JSONObject jsonObject = convertToJsonOrNull(args);
            if (jsonObject != null) {
                String appId = jsonObject.optString("appId");
                int page = jsonObject.optInt("page");
                int pageCount = jsonObject.optInt("pageCount");
                slideListener.onSlidePageStateChanged(appId, page, pageCount);
            }
        }
    }

    @JavascriptInterface
    public void slideRenderStart(Object input) {
        dispatchSlideRender(input, true);
    }

    @JavascriptInterface
    public void slideRenderEnd(Object input) {
        dispatchSlideRender(input, false);
    }

    private void dispatchSlideRender(Object input, boolean started) {
        final SlideListener listener = slideListener;
        if (listener == null) return;
        if (lifecycle != null && !lifecycle.acceptsInitializationEvent(input)) return;
        JSONObject payload = convertToJsonOrNull(lifecycle == null ? input : lifecycle.unwrapRoomEvent(input));
        if (payload == null) return;
        String appId = readSlideAppId(payload);
        int pageIndex = readSlideIndex(payload.opt("pageIndex"));
        if (appId == null || pageIndex < 1) return;
        if (started) {
            listener.onSlideRenderStart(appId, pageIndex);
        } else {
            listener.onSlideRenderEnd(appId, pageIndex);
        }
    }

    @JavascriptInterface
    public void unifiedPageStateChange(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        JSONObject jsonObject = convertToJsonOrNull(args);
        if (jsonObject != null && unifiedPageStateListener != null) {
            unifiedPageStateListener.onUnifiedPageStateChange(
                    gson.fromJson(jsonObject.toString(), UnifiedPageStateChange.class));
        }
    }

    @JavascriptInterface
    public void throwError(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        Logger.info("WhiteSDK throwError: " + args);
        if (commonCallback != null) {
            commonCallback.throwError(args);
        }
    }

    @JavascriptInterface
    public void roomInitializationProgress(Object input) {
        if (lifecycle == null || !lifecycle.acceptsInitializationEvent(input)) return;
        final Object value = lifecycle.unwrap(input, true);
        final JSONObject json = convertToJsonOrNull(value);
        final CommonCallback listener = commonCallback;
        if (json == null || listener == null) return;
        final com.herewhite.sdk.domain.RoomInitializationProgressEvent event;
        try { event = new com.herewhite.sdk.domain.RoomInitializationProgressEvent(json); }
        catch (IllegalArgumentException error) { return; }
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            if (commonCallback != listener || !lifecycle.acceptsInitializationEvent(input)) return;
            try { listener.onRoomInitializationProgress(event); }
            catch (RuntimeException error) { Logger.error("WhiteSDK initialization callback failed", error); }
        });
    }

    @JavascriptInterface
    public void logger(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        Logger.info("WhiteSDK logger: " + args);
        JSONObject jsonObject = convertToJsonOrNull(args);
        if (commonCallback != null && jsonObject != null) {
            commonCallback.onLogger(jsonObject);
        }
    }

    @JavascriptInterface
    public void localLogStateChange(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        Logger.info("WhiteSDK localLogStateChange: " + args);
        JSONObject jsonObject = convertToJsonOrNull(args);
        if (commonCallback != null && jsonObject != null) {
            commonCallback.onLocalLogStateChange(jsonObject);
        }
    }

    @JavascriptInterface
    public void postMessage(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        Logger.info("WhiteSDK postMessage: " + args);
        JSONObject jsonObject = convertToJsonOrNull(args);
        if (jsonObject == null) {
            return;
        }
        if (commonCallback != null) {
            if ("backgroundImageLoad".equals(jsonObject.optString("name"))) {
                try {
                    commonCallback.onBackgroundImageLoad(new BackgroundImageLoadEvent(jsonObject));
                } catch (RuntimeException exception) {
                    Logger.error("WhiteSDK onBackgroundImageLoad callback failed", exception);
                }
            }
            if ("applianceInitLoadingChange".equals(jsonObject.optString("name"))) {
                try {
                    commonCallback.onApplianceInitLoadingChange(
                            new ApplianceInitLoadingChangeEvent(jsonObject));
                } catch (RuntimeException exception) {
                    Logger.error("WhiteSDK onApplianceInitLoadingChange callback failed", exception);
                }
            }
            commonCallback.onMessage(jsonObject);
        }

        if (postMessageCallback != null) {
            postMessageCallback.onMessage(jsonObject);
        }

        if (slideListener != null) {
            handleSlideEvent(jsonObject);
        }

        handleSpecialNativeLog(jsonObject);
    }

    private void handleSlideEvent(JSONObject jsonObject) {
        String type = jsonObject.optString("type");
        if ("@slide/_error_".equals(type)) {
            String errorType = jsonObject.optString("errorType");
            String errorMsg = jsonObject.optString("errorMsg");
            String slideId = jsonObject.optString("slideId");
            int slideIndex = readSlideIndex(jsonObject.opt("slideIndex"));
            if (slideListener != null) {
                slideListener.onSlideError(convertToSlideErrorType(errorType), errorMsg, slideId, slideIndex,
                        readSlideAppId(jsonObject));
            }
        }
    }

    @Nullable
    private static String readSlideAppId(JSONObject payload) {
        Object value = payload.opt("appId");
        return value instanceof String && !((String) value).trim().isEmpty() ? (String) value : null;
    }

    private static int readSlideIndex(Object value) {
        double index = value instanceof Number ? ((Number) value).doubleValue() : -1;
        return index >= 0 && index <= Integer.MAX_VALUE && index == Math.floor(index) ? (int) index : -1;
    }

    private void handleSpecialNativeLog(JSONObject jsonObject) {
        String name = jsonObject.optString("name");
        if ("imageLoadError".equals(name)) {
            String src = jsonObject.optString("src", "");
            whiteSdk.reportNativeLog(new String[]{name, src});
        }
    }

    private SlideErrorType convertToSlideErrorType(String errorType) {
        if ("RESOURCE_ERROR".equals(errorType)) {
            return SlideErrorType.RESOURCE_ERROR;
        } else if ("RUNTIME_ERROR".equals(errorType)) {
            return SlideErrorType.RUNTIME_ERROR;
        } else if ("RUNTIME_WARN".equals(errorType)) {
            return SlideErrorType.RUNTIME_WARN;
        } else if ("CANVAS_CRASH".equals(errorType)) {
            return SlideErrorType.CANVAS_CRASH;
        }
        return SlideErrorType.UNKNOWN;
    }

    @JavascriptInterface
    public void onPPTMediaPlay(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (commonCallback != null) {
            commonCallback.onPPTMediaPlay();
        }
    }

    @JavascriptInterface
    public void onPPTMediaPause(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        if (commonCallback != null) {
            commonCallback.onPPTMediaPause();
        }
    }

    @JavascriptInterface
    public void setupFail(Object input) {
        Object scopedArgs = input;
        if (lifecycle != null) { scopedArgs = lifecycle.unwrap(input, true); if (scopedArgs == LifecycleHost.REJECTED) { return; } }
        final Object args = scopedArgs;
        JSONObject jsonObject = convertToJsonOrNull(args);
        if (commonCallback != null && jsonObject != null) {
            SDKError sdkError = SDKError.parseError(jsonObject);
            commonCallback.sdkSetupFail(sdkError);
        }
    }

    private JSONObject convertToJsonOrNull(Object args) {
        JSONObject result = null;
        try {
            result = new JSONObject(String.valueOf(args));
        } catch (Exception e) {
            Logger.error("convertToJson exception", e);
        }
        return result;
    }
}
