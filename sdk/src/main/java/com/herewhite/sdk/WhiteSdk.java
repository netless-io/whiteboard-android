package com.herewhite.sdk;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.media.AudioManager;
import android.os.Build;
import android.os.Looper;
import android.webkit.ConsoleMessage;
import android.webkit.WebView;

import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.herewhite.sdk.domain.ConnectionPrepareParam;
import com.herewhite.sdk.domain.FontFace;
import com.herewhite.sdk.domain.HasBackgroundImageParams;
import com.herewhite.sdk.domain.PlayerConfiguration;
import com.herewhite.sdk.domain.PlayerTimeInfo;
import com.herewhite.sdk.domain.Promise;
import com.herewhite.sdk.domain.ReloadBackgroundImageParams;
import com.herewhite.sdk.domain.ReloadBackgroundImageResult;
import com.herewhite.sdk.domain.SDKError;
import com.herewhite.sdk.domain.WhitePreloadResult;
import android.os.Handler;
import com.herewhite.sdk.domain.UrlInterrupter;
import com.herewhite.sdk.domain.WindowRegisterAppParams;
import com.herewhite.sdk.internal.Logger;
import com.herewhite.sdk.internal.PlayerJsInterfaceImpl;
import com.herewhite.sdk.internal.PostMessageCallback;
import com.herewhite.sdk.internal.RoomJsInterfaceImpl;
import com.herewhite.sdk.internal.RtcJsInterfaceImpl;
import com.herewhite.sdk.internal.SdkJsInterfaceImpl;
import com.herewhite.sdk.internal.StoreDelegate;
import com.herewhite.sdk.internal.StoreJsInterfaceImpl;
import com.herewhite.sdk.internal.WebViewJsHealthCheck;
import com.herewhite.sdk.window.SlideListener;
import com.herewhite.sdk.window.UnifiedPageStateListener;

import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import wendu.dsbridge.special.OnReturnValue;

/**
 * `WhiteSdk` 类。
 */
public class WhiteSdk {
    private final static String SDK_VERSION = "3.0.0-beta.0";

    private final static Gson gson = new Gson();
    private static AudioMixerBridge sAudioMixerBridge;
    private static AudioEffectBridge sAudioEffectBridge;
    private final JsBridgeInterface bridge;
    private final LifecycleHost lifecycle;
    private final RoomJsInterfaceImpl roomJsInterface;
    private final PlayerJsInterfaceImpl playerJsInterface;
    private final SdkJsInterfaceImpl sdkJsInterface;
    private final StoreJsInterfaceImpl storeJsInterface;
    private final int densityDpi;
    private final boolean onlyCallbackRemoteStateModify;
    private final WhiteSdkConfiguration initializationConfig;
    private final Handler preparationHandler = new Handler(Looper.getMainLooper());
    private WhitePreloadResult preloadResult;
    private Object preloadSetupToken;
    private boolean preloadObserved, preloadDelivered;
    private RtcJsInterfaceImpl rtcJsInterface;
    @Nullable
    private AudioMixerImplement audioMixerImplement;
    private AudioEffectImplement audioEffectImplement;
    private SlideListener slideListener;

    /**
     * 初始化白板 SDK 实例。
     * <p>
     * 请确保在调用其他 API 前先调用 `WhiteSdk` 创建并初始化白板 SDK 实例。
     *
     * @param bridge                白板界面，详见 {@link WhiteboardView WhiteboardView}。
     * @param context               安卓活动 (Android Activity) 的上下文。
     * @param whiteSdkConfiguration SDK 实例的配置，详见 {@link WhiteSdkConfiguration WhiteSdkConfiguration}。
     *
     */
    public WhiteSdk(JsBridgeInterface bridge, Context context, WhiteSdkConfiguration whiteSdkConfiguration) {
        this(bridge, context, whiteSdkConfiguration, (CommonCallback) null);
    }

    /**
     * 初始化白板 SDK 实例。
     * <p>
     * 请确保在调用其他 API 前先调用 `WhiteSdk` 创建并初始化白板 SDK 实例。
     *
     * @param bridge                白板界面，详见 {@link WhiteboardView WhiteboardView}。
     * @param context               安卓活动 (Android Activity) 的上下文。
     * @param whiteSdkConfiguration SDK 实例的配置，详见 {@link WhiteSdkConfiguration WhiteSdkConfiguration}。
     * @param commonCallback        通用事件回调，详见 {@link CommonCallback CommonCallback}。
     */
    public WhiteSdk(JsBridgeInterface bridge, Context context, WhiteSdkConfiguration whiteSdkConfiguration, @Nullable CommonCallback commonCallback) {
        this(bridge, context, whiteSdkConfiguration, commonCallback, null);
    }

    /**
     * 初始化白板 SDK 实例。
     * <p>
     * 请确保在调用其他 API 前先调用 `WhiteSdk` 创建并初始化白板 SDK 实例。
     *
     * @param bridge                白板界面，详见 {@link com.herewhite.sdk.WhiteboardView WhiteboardView}。
     * @param context               安卓活动 (Android Activity) 的上下文。
     * @param whiteSdkConfiguration SDK 实例的配置，详见 {@link com.herewhite.sdk.WhiteSdkConfiguration WhiteSdkConfiguration}。
     * @param urlInterrupter        图片 URL 拦截设置，详见 {@link com.herewhite.sdk.domain.UrlInterrupter UrlInterrupter}。@deprecated 该参数已废弃。请改用 `CommonCallbacks` 接口中的 {@link CommonCallbacks#urlInterrupter(String) urlInterrupter} 方法。
     */
    public WhiteSdk(JsBridgeInterface bridge, Context context, WhiteSdkConfiguration whiteSdkConfiguration, UrlInterrupter urlInterrupter) {
        this(bridge, context, whiteSdkConfiguration);
        sdkJsInterface.setUrlInterrupter(urlInterrupter);
    }

    public WhiteSdk(JsBridgeInterface bridge,
             Context context,
             WhiteSdkConfiguration whiteSdkConfiguration,
             CommonCallback commonCallback,
             AudioMixerBridge audioMixerBridge) {
        this(bridge, context, whiteSdkConfiguration, commonCallback, audioMixerBridge, null);
    }

    /**
     * 初始化白板 SDK 实例。
     * <p>
     * 请确保在调用其他 API 前先调用 `WhiteSdk` 创建并初始化白板 SDK 实例。
     *
     * @param bridge                白板界面，详见 {@link com.herewhite.sdk.WhiteboardView WhiteboardView}。
     * @param context               安卓活动 (Android Activity) 的上下文。
     * @param whiteSdkConfiguration SDK 实例的配置，详见 {@link com.herewhite.sdk.WhiteSdkConfiguration WhiteSdkConfiguration}。
     * @param commonCallback        通用事件回调，详见 {@link com.herewhite.sdk.CommonCallback CommonCallback}。
     * @param audioMixerBridge      混音设置，详见 {@link com.herewhite.sdk.AudioMixerBridge AudioMixerBridge}。当你同时使用 Agora RTC SDK 和互动白板 SDK, 且白板中展示的动态 PPT 中包含音频文件时，你可以调用 `AudioMixerBridge` 接口，将动态 PPT 中的所有音频交给 Agora RTC SDK 进行混音播放。
     */
    public WhiteSdk(JsBridgeInterface bridge,
                    Context context,
                    WhiteSdkConfiguration whiteSdkConfiguration,
                    @Nullable CommonCallback commonCallback,
                    @Nullable AudioMixerBridge audioMixerBridge,
                    @Nullable AudioEffectBridge audioEffectBridge) {
        this.bridge = bridge;
        lifecycle = bridge instanceof WhiteboardView ? ((WhiteboardView) bridge).lifecycle : new LifecycleHost(bridge);
        lifecycle.claim();
        densityDpi = Utils.getDensityDpi(context);
        roomJsInterface = new RoomJsInterfaceImpl(lifecycle);
        playerJsInterface = new PlayerJsInterfaceImpl(lifecycle);
        sdkJsInterface = new SdkJsInterfaceImpl(commonCallback, this, lifecycle);
        storeJsInterface = new StoreJsInterfaceImpl(lifecycle);
        onlyCallbackRemoteStateModify = whiteSdkConfiguration.isOnlyCallbackRemoteStateModify();

        if (audioMixerBridge == null) {
            audioMixerBridge = sAudioMixerBridge;
        }

        if (audioEffectBridge == null) {
            audioEffectBridge = sAudioEffectBridge;
        }

        if (audioMixerBridge != null) {
            audioMixerImplement = new AudioMixerImplement(bridge);
            whiteSdkConfiguration.setEnableRtcIntercept(true);
        }

        if (audioEffectBridge != null) {
            audioEffectImplement = new AudioEffectImplement(bridge);
            whiteSdkConfiguration.setEnableRtcAudioEffectIntercept(true);
        }

        if (audioMixerBridge != null || audioEffectBridge != null) {
            rtcJsInterface = new RtcJsInterfaceImpl(audioMixerBridge, audioEffectBridge);

        }



        // JavaScript 必须将所有 state 变化回调提供给 native。
        // 该属性的实现在 native 代码中体现。
        WhiteSdkConfiguration copyConfig = Utils.deepCopy(whiteSdkConfiguration, WhiteSdkConfiguration.class);
        copyConfig.setOnlyCallbackRemoteStateModify(false);

        addWebViewTag(bridge, copyConfig);
        addVolumeTag(context, copyConfig);
        initializationConfig = copyConfig;

        lifecycle.configure(new Object[]{copyConfig}, this::bindCallbacks, error -> {
            if (error == null) observePreload();
        });
    }

    /** Wait for Bridge handshake and JS SDK construction; optional preload tasks are not awaited. */
    public void prepareCompletion(Promise<Void> completion) { prepareCompletion(15000, completion); }

    /** Explicit readiness wait in milliseconds. Does not change constructor or joinRoom timeouts. */
    public void prepareCompletion(long timeoutMs, Promise<Void> completion) {
        lifecycle.prepare(new Object[]{initializationConfig}, this::bindCallbacks, timeoutMs, completion);
    }

    public void cancelPreparation() { lifecycle.cancelPreparation(); }

    private void observePreload() {
        if (!initializationConfig.hasOptionalPreload()) return;
        preparationHandler.post(() -> {
            if (preloadObserved) return;
            preloadObserved = true;
            preloadSetupToken = lifecycle.setupToken();
            lifecycle.observePreload(new Object[]{initializationConfig}, value -> preparationHandler.post(() -> {
                if (!lifecycle.isSetupCurrent(preloadSetupToken) || SDKError.promiseError(value) != null) return;
                try {
                    WhitePreloadResult result = new WhitePreloadResult(new JSONObject(value));
                    if (result.isValid()) { preloadResult = result; deliverPreloadResult(); }
                } catch (Exception ignored) {}
            }));
        });
    }

    private void deliverPreloadResult() {
        CommonCallback callback = sdkJsInterface.getCommonCallback();
        if (preloadDelivered || preloadResult == null || callback == null || !lifecycle.isSetupCurrent(preloadSetupToken) ||
                (bridge instanceof WhiteboardView && !((WhiteboardView) bridge).ownsSdk(this))) return;
        preloadDelivered = true;
        try { callback.onPreloadStateChange(preloadResult); }
        catch (RuntimeException error) { Logger.error("onPreloadStateChange callback failed", error); }
    }

    private void bindCallbacks() {
        bridge.addJavascriptObject(sdkJsInterface, "sdk");
        bridge.addJavascriptObject(roomJsInterface, "room");
        bridge.addJavascriptObject(playerJsInterface, "player");
        bridge.addJavascriptObject(storeJsInterface, "store");
        if (rtcJsInterface != null) bridge.addJavascriptObject(rtcJsInterface, "rtc");
        if (bridge instanceof WhiteboardView) ((WhiteboardView) bridge).attachSdk(this);
    }

    private void addWebViewTag(JsBridgeInterface bridge, WhiteSdkConfiguration config) {
        try {
            if (bridge instanceof WebView) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    PackageInfo info = WebView.getCurrentWebViewPackage();
                    if (info != null) {
                        config.addNativeTag("webviewPackage", info.packageName);
                        config.addNativeTag("webviewVersion", info.versionName);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void addVolumeTag(Context context, WhiteSdkConfiguration config) {
        // AudioManager uses synchronous Binder calls. A stalled audio service must not block SDK setup.
        if (!shouldCollectVolumeTag(Looper.myLooper() == Looper.getMainLooper())) {
            return;
        }
        try {
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (audioManager == null) {
                return;
            }

            HashMap<String, String> volumeMap = new HashMap<>();
            volumeMap.put("m", getVolumePercent(audioManager, AudioManager.STREAM_MUSIC));
            volumeMap.put("ss", getVolumePercent(audioManager, AudioManager.STREAM_SYSTEM));
            volumeMap.put("vc", getVolumePercent(audioManager, AudioManager.STREAM_VOICE_CALL));

            config.addNativeTag("streamVolume", Utils.toJson(volumeMap));
        } catch (Exception ignored) {
        }
    }

    static boolean shouldCollectVolumeTag(boolean mainThread) {
        return !mainThread;
    }

    private String getVolumePercent(AudioManager audioManager, int streamType) {
        int volume = audioManager.getStreamVolume(streamType);
        int maxVolume = audioManager.getStreamMaxVolume(streamType);
        if (maxVolume <= 0) {
            return "0";
        }
        return Integer.toString(volume * 100 / maxVolume);
    }

    /**
     * 查询 SDK 版本号。
     *
     * @return 当前的 SDK 版本号，格式为字符串，如 `"2.12.28"`。
     */
    public static String Version() {
        return SDK_VERSION;
    }

    public static void setAudioMixerBridge(AudioMixerBridge audioMixerBridge) {
        sAudioMixerBridge = audioMixerBridge;
    }

    public static void setAudioEffectBridge(AudioEffectBridge audioEffectBridge) {
        sAudioEffectBridge = audioEffectBridge;
    }

    /**
     * 设置通用事件回调。
     * <p>
     * SDK 通过 `CommonCallbacks` 类向 app 报告 SDK 运行时的各项事件。
     *
     * @param commonCallback 通用回调事件，详见 {@link CommonCallback CommonCallback}
     */
    public void setCommonCallbacks(CommonCallback commonCallback) {
        sdkJsInterface.setCommonCallbacks(commonCallback);
        preparationHandler.post(this::deliverPreloadResult);
    }

    /**
     * 获取 {@link AudioMixerImplement} 实例。
     *
     * @return {@link AudioMixerImplement} 实例。
     */
    public AudioMixerImplement getAudioMixerImplement() {
        return audioMixerImplement;
    }

    /**
     * 获取 {@link AudioEffectImplement} 实例。
     * 此实例用于接收音效相关的回调。
     *
     * @since 2.16.73
     * @return
     */
    public AudioEffectImplement getAudioEffectImplement() {
        return audioEffectImplement;
    }

    /**
     * 加入互动白板实时房间。
     *
     * @param roomParams  互动白板实时房间的参数配置，详见 {@link RoomParams RoomParams}。
     * @param roomPromise `Promise<Room>` 接口实例，详见 {@link com.herewhite.sdk.domain.Promise Promise}。你可以通过该接口获取 `joinRoom` 的调用结果：
     * - 如果方法调用成功，将返回房间对象，详见 {@link Room}。
     * - 如果方法调用失败，将返回错误信息。
     */
    public void joinRoom(final RoomParams roomParams, final Promise<Room> roomPromise) {
        this.joinRoom(roomParams, null, roomPromise);
    }

    /**
     * 加入互动白板实时房间。
     *
     * @param roomParams   互动白板实时房间的参数配置，详见 {@link RoomParams RoomParams}。
     * @param roomListener 房间事件回调，详见 {@link RoomListener RoomListener}。在重连时，如果不传 `roomListener` 参数，则会使用上一次设置的 `roomListener`。如果要释放 `roomListener`，可以调用 {@link #releaseRoom(String) releaseRoom}。
     * @param roomPromise  `Promise<Room>` 接口实例，详见 {@link com.herewhite.sdk.domain.Promise Promise}。你可以通过该接口获取 `joinRoom` 的调用结果：
     * - 如果方法调用成功，则返回房间对象，详见 {@link Room}。
     * - 如果方法调用失败，则返回错误信息。
     */
    public void joinRoom(final RoomParams roomParams, final RoomListener roomListener, final Promise<Room> roomPromise) {
        final long initializationStartMs = System.currentTimeMillis();
        if (roomParams == null || roomParams.getUuid() == null || roomParams.getUuid().isEmpty() || roomParams.getRoomToken() == null || roomParams.getRoomToken().isEmpty() || gson.toJsonTree(roomParams).getAsJsonObject().get("uid") == null || gson.toJsonTree(roomParams).getAsJsonObject().get("uid").getAsString().isEmpty()) {
            roomPromise.catchEx(new SDKError("InvalidJoinParameters")); return;
        }
        final RoomParams parameters = Utils.deepCopy(roomParams, RoomParams.class);
        // Retain this call's start across asynchronous document/setup and owner waits.
        addNativeTags(parameters, initializationStartMs);
        String identity = gson.toJson(new Object[]{gson.toJsonTree(initializationConfig).getAsJsonObject().get("appIdentifier"), parameters.getUuid(), gson.toJsonTree(parameters).getAsJsonObject().get("uid")});
        lifecycle.replace(identity, new Object[]{initializationConfig}, gson.toJsonTree(parameters).getAsJsonObject().get("timeout").getAsLong(), this::bindCallbacks,
                generation -> joinRoomAfterReplacement(parameters, roomListener, roomPromise, generation), roomPromise::catchEx);
    }

    private void joinRoomAfterReplacement(final RoomParams roomParams, final RoomListener roomListener, final Promise<Room> roomPromise, final long generation) {
        if (!lifecycle.continueJoin(generation, roomPromise::catchEx)) return;
        observePreload();
        JsBridgeInterface scopedBridge = lifecycle.bridge(generation);
        Room room = new Room(roomParams.getUuid(), scopedBridge, densityDpi, onlyCallbackRemoteStateModify);
        room.setRoomListener(roomListener);
        roomJsInterface.setRoom(room.getRoomDelegate());
        storeJsInterface.setStore(new StoreDelegate() {
            @Override
            public void fireSyncedStoreUpdate(String value) {
                room.getSyncedStore().fireStorageStateUpdate(value);
            }
        });

        checkJsBridgeHealth();

        try {
            scopedBridge.callHandler("sdk.joinRoom", new Object[]{roomParams}, (OnReturnValue<String>) roomString -> {
                JsonObject jsonObject = gson.fromJson(roomString, JsonObject.class);
                SDKError promiseError = SDKError.promiseError(jsonObject);
                if (!lifecycle.finish(generation, promiseError == null)) return;
                if (promiseError != null) {
                    Logger.error("WhiteSDK joinRoom bridge error: " + promiseError, null);
                    roomPromise.catchEx(promiseError);
                } else {
                    JsonObject jsonState = jsonObject.getAsJsonObject("state");
                    Long observerId = jsonObject.get("observerId").getAsLong();
                    Boolean isWritable = jsonObject.get("isWritable").getAsBoolean();

                    room.setSyncRoomState(jsonState.toString(), !roomParams.isDisableInitialStateCallback());
                    room.setObserverId(observerId);
                    room.setWritable(isWritable);

                    roomPromise.then(room);
                }
            });
        } catch (AssertionError a) {
            throw a;
        } catch (Exception e) {
            if (lifecycle.finish(generation, false)) roomPromise.catchEx(new SDKError(e.getMessage()));
        }
    }

    /**
     * Wait for this host's pending/active Room or Player to leave.
     * A later join closes the old Room before creating a new one. An uncertain/failed leave keeps the host blocked;
     * releaseRoom only releases callbacks and does not replace this operation.
     */
    public void leaveRoom(Promise<Object> promise) { lifecycle.leave(promise); }

    private void addNativeTags(RoomParams roomParams, long initializationStartMs) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

            roomParams.addNativeTag("traceId", UUID.randomUUID().toString());
            roomParams.addNativeTag("time", sdf.format(new Date()));
            roomParams.addNativeTag("initializationStartMs", Long.toString(initializationStartMs));
        } catch (Exception ignored) {}
    }

    private void checkJsBridgeHealth() {
        WebViewJsHealthCheck.checkOnce(bridge, sdkJsInterface.getCommonCallback());
    }

    /**
     * 创建互动白板回放房间。
     *
     * @param playerConfiguration 白板回放的参数配置，详见 {@link com.herewhite.sdk.domain.PlayerConfiguration PlayerConfiguration}。
     * @param playerPromise       `Promise<Player>` 接口实例，详见 {@link com.herewhite.sdk.domain.Promise Promise}。你可以通过该接口获取 `createPlayer` 的调用结果：
     * - 如果方法调用成功，将返回新创建的回放房间对象，详见 {@link com.herewhite.sdk.Player Player}。
     * - 如果方法调用失败，将返回错误信息。
     */
    public void createPlayer(final PlayerConfiguration playerConfiguration, final Promise<Player> playerPromise) {
        createPlayer(playerConfiguration, null, playerPromise);
    }

    /**
     * 创建互动白板回放房间。
     *
     * @param playerConfiguration 白板回放的参数配置，详见 {@link com.herewhite.sdk.domain.PlayerConfiguration PlayerConfiguration}。
     * @param listener            白板回放事件的回调，详见 {@link com.herewhite.sdk.PlayerEventListener PlayerEventListener}。
     * @param playerPromise       `Promise<Player>` 接口实例，详见 {@link com.herewhite.sdk.domain.Promise Promise}。你可以通过该接口获取 `createPlayer` 的调用结果：
     *  - 如果方法调用成功，将返回新创建的回放房间对象，详见 {@link com.herewhite.sdk.Player Player}。
     *  - 如果方法调用失败，将返回错误信息。
     */
    public void createPlayer(final PlayerConfiguration playerConfiguration, final PlayerListener listener, final Promise<Player> playerPromise) {
        if (playerConfiguration == null || playerConfiguration.getRoom() == null || playerConfiguration.getRoom().isEmpty() || playerConfiguration.getRoomToken() == null || playerConfiguration.getRoomToken().isEmpty()) {
            playerPromise.catchEx(new SDKError("InvalidReplayParameters")); return;
        }
        final PlayerConfiguration parameters = Utils.deepCopy(playerConfiguration, PlayerConfiguration.class);
        final long generation = lifecycle.admit(playerPromise::catchEx);
        if (generation < 0) { playerPromise.catchEx(new SDKError(lifecycle.rejection())); return; }
        bindCallbacks();
        JsBridgeInterface scopedBridge = lifecycle.bridge(generation);
        Player player = new Player(parameters.getRoom(), scopedBridge, densityDpi);
        if (listener != null) {
            player.addPlayerListener(listener);
        }
        playerJsInterface.setPlayer(player.getDelegate());
        storeJsInterface.setStore(new StoreDelegate() {
            @Override
            public void fireSyncedStoreUpdate(String value) {
                player.getSyncedStore().fireStorageStateUpdate(value);
            }
        });

        OnReturnValue<String> replayResult = playString -> {
                JsonObject jsonObject = gson.fromJson(playString, JsonObject.class);
                SDKError promiseError = SDKError.promiseError(jsonObject);
                if (!lifecycle.finish(generation, promiseError == null)) return;
                if (promiseError != null) {
                    playerPromise.catchEx(promiseError);
                } else {
                    JsonObject timeInfo = jsonObject.getAsJsonObject("timeInfo");
                    PlayerTimeInfo playerTimeInfo = gson.fromJson(timeInfo.toString(), PlayerTimeInfo.class);

                    player.setPlayerTimeInfo(playerTimeInfo);
                    playerPromise.then(player);
                }
        };
        try {
            scopedBridge.callHandler("sdk.newWhiteSdk", new Object[]{initializationConfig}, (OnReturnValue<String>) setup -> {
                if (!lifecycle.current(generation)) return;
                try {
                    SDKError setupError = setup == null || "null".equals(setup) ? new SDKError("InvalidSetupResult") : SDKError.promiseError(setup);
                    if (setupError != null) {
                        if (lifecycle.finish(generation, false)) playerPromise.catchEx(setupError);
                        return;
                    }
                    scopedBridge.callHandler("sdk.replayRoom", new Object[]{parameters}, replayResult);
                } catch (Exception e) {
                    if (lifecycle.finish(generation, false)) playerPromise.catchEx(new SDKError(e.getMessage()));
                }
            });
        } catch (AssertionError a) {
            throw a;
        } catch (Exception e) {
            if (lifecycle.finish(generation, false)) playerPromise.catchEx(new SDKError(e.getMessage()));
        }
    }

    /**
     * 查看房间是否有回放数据。
     *
     * @since 2.11.0
     *
     * @param playerConfiguration 白板回放的参数配置，详见 {@link com.herewhite.sdk.domain.PlayerConfiguration PlayerConfiguration}。
     * @param playablePromise     `Promise<Boolean>` 接口实例，详见 {@link com.herewhite.sdk.domain.Promise Promise}。你可以通过该接口获取 `isPlayable` 的调用结果：
     *                            - 如果方法调用成功，则返回 `true`。
     *                            - 如果方法调用失败，则返回 `false`。
     */
    public void isPlayable(final PlayerConfiguration playerConfiguration, final Promise<Boolean> playablePromise) {
        bridge.callHandler("sdk.isPlayable", new Object[]{playerConfiguration}, new OnReturnValue<Boolean>() {
            @Override
            public void onValue(Boolean retValue) {
                playablePromise.then(retValue);
            }
        });
    }

    /**
     * 声明在本地白板中可用的字体。
     *
     * @since 2.11.2
     *
     * <p>
     * 调用该方法声明的字体可用于显示 PPT 中的文字和白板工具输入的文字。
     * <p>
     * 该方法和 {@link #loadFontFaces loadFontFaces} 都可以声明在本地白板中可用的字体，区别是 `setupFontFaces` 没有回调，因为无法判断字体声明是否正确；`loadFontFaces` 会触发回调，报告每一种的预加载结果。
     *
     * @note - 该方法只对本地白板生效，不影响远端白板的字体显示。
     * - 通过该方法声明的字体，只有当被使用时，才会触发下载。
     * - 不同的字体在不同设备上的渲染可能不同，例如，在某些设备上，要等字体加载完成后，才会渲染文字；而在另外一些设备上，会先使用默认的字体渲染文字，等指定的字体加载完毕后，再整体刷新。
     * - 每次调用该方法都会覆盖原来的字体声明。
     * - 请勿同时调用该方法和 `loadFontFaces` 方法。否则，无法预期行为。
     *
     * @param fontFaces `FontFace` 实例，详见 {@link com.herewhite.sdk.domain.FontFace FontFace}。
     */
    public void setupFontFaces(FontFace[] fontFaces) {
        bridge.callHandler("sdk.updateNativeFontFaceCSS", new Object[]{fontFaces});
    }

    /**
     * 声明并预加载在本地白板中可用的字体。
     *
     * @since 2.11.2
     *
     * <p>
     * 调用该方法预加载的字体可以用于显示 PPT 中的文字和白板工具输入的文字。
     * <p>
     * 该方法和 {@link #setupFontFaces(FontFace[] fontFaces) setupFontFaces} 都可以声明在本地白板中可用的字体，区别是 `setupFontFaces` 没有回调，因为无法判断字体声明是否正确；`loadFontFaces` 会触发回调，报告每一种的预加载结果。
     *
     * @note
     * - 该方法只对本地白板生效，不影响远端白板的字体显示。
     * - 使用该方法预加载的字体，只有当该字体被使用时，才会触发下载。
     * - 不同的字体在不同设备上的渲染可能不同，例如，在某些设备上，要等字体加载完成后，才会渲染文字；而在另外一些设备上，会先使用默认的字体渲染文字，等指定的字体加载完毕后，再整体刷新。
     * - 通过该方法预加载的字体无法删除，每次调用都会在原来的基础上新增。
     * - 请勿同时调用该方法和 `setupFontFaces` 方法。否则，无法预期行为。
     *
     * @param fontFaces   指定的字体，详见 {@link com.herewhite.sdk.domain.FontFace FontFace}。
     * @param loadPromise `Promise<JSONObject>` 接口实例，详见 {@link com.herewhite.sdk.domain.Promise Promise}。你可以通过该接口获取 `loadFontFaces` 的调用结果：
     *                    - 如果方法调用成功，则返回 `FontFace` 对象。
     *                    - 如果方法调用失败，则返回错误信息。
     */
    public void loadFontFaces(FontFace[] fontFaces, final Promise<JSONObject> loadPromise) {
        bridge.callHandler("sdk.asyncInsertFontFaces", new Object[]{fontFaces}, new OnReturnValue<JSONObject>() {
            @Override
            public void onValue(JSONObject retValue) {
                loadPromise.then(retValue);
            }
        });
    }

    public void registerApp(WindowRegisterAppParams params, final Promise<Boolean> registerPromise) {
        bridge.callHandler("sdk.registerApp", new Object[]{params}, (OnReturnValue<String>) retValue -> {
            if (registerPromise == null) {
                return;
            }

            if (retValue == null) {
                registerPromise.then(true);
            } else {
                registerPromise.catchEx(SDKError.promiseError(retValue));
            }
        });
    }

    /**
     * 获取 WebView 内本地日志状态。
     *
     * @param promise 成功返回状态信息，失败返回错误信息。
     */
    public void getLocalLogState(final Promise<JSONObject> promise) {
        callSdkJsonMethod("sdk.getLocalLogState", promise);
    }

    /**
     * 收集 WebView 内本地日志。该接口主要用于诊断。
     *
     * @param promise 成功返回收集结果，失败返回错误信息。
     */
    public void collectLocalLogs(final Promise<JSONObject> promise) {
        callSdkJsonMethod("sdk.collectLocalLogs", promise);
    }

    /**
     * 将 WebView 内本地日志刷新到持久化存储。
     *
     * @param promise 成功返回刷新结果，失败返回错误信息。
     */
    public void flushLocalLogs(final Promise<JSONObject> promise) {
        callSdkJsonMethod("sdk.flushLocalLogs", promise);
    }

    /**
     * 触发 WebView 内本地日志上传。
     *
     * @param promise 成功返回上传结果，失败返回错误信息。
     */
    public void uploadLocalLogs(final Promise<JSONObject> promise) {
        callSdkJsonMethod("sdk.uploadLocalLogs", promise);
    }

    /** 重新加载当前聚焦场景中此前加载失败的背景图片。 */
    public void reloadBackgroundImage(
            ReloadBackgroundImageParams params,
            final Promise<ReloadBackgroundImageResult> promise) {
        bridge.callHandler("sdk.reloadBackgroundImage", new Object[]{params},
                (OnReturnValue<Object>) retValue -> {
                    JSONObject jsonObject = convertReturnValueToJsonObject(retValue);
                    if (jsonObject == null) {
                        promise.catchEx(new SDKError("Invalid reloadBackgroundImage response"));
                        return;
                    }
                    SDKError sdkError = SDKError.promiseError(jsonObject.toString());
                    if (sdkError != null) {
                        promise.catchEx(sdkError);
                    } else {
                        promise.then(new ReloadBackgroundImageResult(jsonObject));
                    }
                });
    }

    /** 查询指定白板、场景和 URL 是否已有任一来源的背景图。 */
    public void hasBackgroundImage(
            HasBackgroundImageParams params,
            final Promise<Boolean> promise) {
        bridge.callHandler("sdk.hasBackgroundImage", new Object[]{params},
                (OnReturnValue<Object>) retValue -> {
                    if (retValue instanceof Boolean) {
                        promise.then((Boolean) retValue);
                        return;
                    }
                    JSONObject jsonObject = convertReturnValueToJsonObject(retValue);
                    SDKError sdkError = jsonObject == null
                            ? null
                            : SDKError.promiseError(jsonObject.toString());
                    if (sdkError != null) {
                        promise.catchEx(sdkError);
                    } else {
                        promise.catchEx(new SDKError("Invalid hasBackgroundImage response"));
                    }
                });
    }

    private void callSdkJsonMethod(String method, final Promise<JSONObject> promise) {
        bridge.callHandler(method, new Object[]{}, (OnReturnValue<Object>) retValue -> {
            if (promise == null) {
                return;
            }
            JSONObject jsonObject = convertReturnValueToJsonObject(retValue);
            if (jsonObject == null) {
                promise.catchEx(new SDKError("Invalid response from " + method));
                return;
            }
            SDKError sdkError = SDKError.promiseError(jsonObject.toString());
            if (sdkError != null) {
                promise.catchEx(sdkError);
            } else {
                promise.then(jsonObject);
            }
        });
    }

    private JSONObject convertReturnValueToJsonObject(Object retValue) {
        if (retValue instanceof JSONObject) {
            return (JSONObject) retValue;
        }
        if (retValue == null) {
            return new JSONObject();
        }
        try {
            return new JSONObject(String.valueOf(retValue));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 设置文字白板工具在本地白板中使用的字体。
     *
     * @since 2.11.2
     *
     * @note
     * - 该方法只对本地白板生效，不影响远端白板的字体显示。
     * - 该方法只能设置文字白板工具使用的字体，不能用于 PPT 中的文字显示。
     *
     * @param names 字体名称。如果用户系统中不存在该字体，则文字白板工具无法使用该字体。请确保你已经调用 `setupFontFaces` 或 `loadFontFaces` 将指定字体加载到本地白板中。
     *
     */
    public void updateTextFont(String[] names) {
        bridge.callHandler("sdk.updateNativeTextareaFont", new Object[]{names});
    }

    /**
     * 释放互动白板实时房间实例并删除 `RoomListener` 回调。
     *
     * @since 2.4.12
     */
    public void releaseRoom() {
        roomJsInterface.setRoom(null);
        storeJsInterface.setStore(null);
    }

    /**
     * 释放互动白板实时房间实例并删除 `RoomListener` 回调。
     *
     * @deprecated 该方法已废弃。请改用 {@link #releaseRoom() releaseRoom}。
     *
     * @param uuid 房间 UUID。该参数无实际意义，因为一个 `WhiteSdk` 实例只能对应一个实时房间，不需要使用 UUID 指定房间。
     *
     */
    @Deprecated
    public void releaseRoom(String uuid) {
        releaseRoom();
    }

    /**
     * 释放回放房间实例并删除 `PlayerListener` 回调。
     *
     * @since 2.4.12
     */
    public void releasePlayer() {
        playerJsInterface.setPlayer(null);
        storeJsInterface.setStore(null);
    }

    /**
     * 释放回放房间实例并删除 `PlayerEventListener` 回调。
     *
     * @deprecated 该方法已废弃。请改用 {@link #releasePlayer() releasePlayer}。
     *
     * @param uuid 回放房间的 UUID。该参数无实际意义，由于一个 `WhiteSdk` 实例只能对应一个回放房间，不需要使用 UUID 指定回放房间。
     *
     */
    @Deprecated
    public void releasePlayer(String uuid) {
        releasePlayer();
    }

    private static final AtomicInteger sSessionId = new AtomicInteger(1);

    /**
     * 请求 Slide 的日志
     *
     * @param logFile 用于存储 slide 日志的日志文件
     * @param promise 请求调用回调结果
     */
    public void requestSlideLog(File logFile, final Promise<Boolean> promise) {
        try {
            RequestSlideLogHandler handler = new RequestSlideLogHandler(logFile, promise);
            handler.request();
        } catch (Exception e) {
            promise.catchEx(new SDKError(e.getMessage()));
        }
    }

    class RequestSlideLogHandler implements PostMessageCallback {
        private static final String SLIDE_REPORT_LOG_KEY = "@slide/_report_log_";

        private final Promise<Boolean> promise;
        private final PrintWriter writer;
        private final int sessionId;
        private final TreeMap<Integer, String> chunks = new TreeMap<>();
        private int expectedChunks;

        public RequestSlideLogHandler(File logFile, final Promise<Boolean> promise) throws Exception {
            this.promise = promise;
            writer = new PrintWriter(new FileWriter(logFile, true));
            sessionId = sSessionId.getAndIncrement();
        }

        @Override
        public void onMessage(JSONObject jsonObject) {
            try {
                String type = jsonObject.optString("type");
                int id = jsonObject.optInt("sessionId");
                if (SLIDE_REPORT_LOG_KEY.equals(type) && id == sessionId) {
                    String log = jsonObject.getString("log");
                    int total = jsonObject.getInt("total");
                    int index = jsonObject.getInt("index");
                    if (total <= 0 || index < 0 || (expectedChunks != 0 && expectedChunks != total)) {
                        throw new IllegalArgumentException("InvalidSlideLogChunk");
                    }
                    expectedChunks = total;
                    String previous = chunks.put(index, log);
                    if (previous != null && !previous.equals(log)) {
                        throw new IllegalArgumentException("ConflictingSlideLogChunk");
                    }
                    // The upstream index is a storage key, not a sequence ending at total.
                    if (chunks.size() == expectedChunks) {
                        for (String chunk : chunks.values()) writer.write(chunk);
                        if (writer.checkError()) throw new IOException("SlideLogWriteFailed");
                        success();
                    }
                }
            } catch (Exception e) {
                failure(e);
            }
        }

        private void success() {
            writer.close();
            sdkJsInterface.setPostMessageCallback(null);
            promise.then(true);
        }

        private void failure(Exception e) {
            writer.close();
            sdkJsInterface.setPostMessageCallback(null);
            promise.catchEx(new SDKError(e.getMessage()));
        }

        public void request() {
            sdkJsInterface.setPostMessageCallback(this);
            WhiteboardView whiteboardView = (WhiteboardView) bridge;
            whiteboardView.evaluateJavascript("window.postMessage({'type': \"@slide/_request_log_\",'sessionId': " + sessionId + "}, '*');");
        }
    }

    /**
     * 更新当前 Slide 音量
     * @param volume
     */
    public void updateSlideVolume(float volume) {
        bridge.evaluateJavascript("window.postMessage({'type': \"@slide/_update_volume_\",'volume': " + volume + "}, '*');");
    }

    /**
     * 获取当前 Slide 音量
     *
     * @param promise 成功返回音量信息，失败返回错误信息
     */
    public void getSlideVolume(Promise<Double> promise) {
        callSdkJsonMethod("sdk.getSlideVolume", new Promise<JSONObject>() {
            @Override
            public void then(JSONObject reply) {
                Object value = reply.opt("volume");
                if (value instanceof Number) {
                    double volume = ((Number) value).doubleValue();
                    if (volume >= 0 && volume <= 1) {
                        promise.then(volume);
                        return;
                    }
                }
                promise.catchEx(new SDKError("InvalidSlideVolume"));
            }

            @Override
            public void catchEx(SDKError error) { promise.catchEx(error); }
        });
    }

    /**
     * 设置 SlideApp 回调。
     * <p>
     * SlideApp 通过 `SlideListener` 类向 app 报告内部运行时的各项事件。
     *
     * @param slideListener 通用回调事件，详见 {@link SlideListener SlideListener}
     */
    public void setSlideListener(SlideListener slideListener) {
        sdkJsInterface.setSlideListener(slideListener);
    }

    /** Sets the unified page and scale state observation callback. */
    public void setUnifiedPageStateListener(@Nullable UnifiedPageStateListener listener) {
        sdkJsInterface.setUnifiedPageStateListener(listener);
    }

    /**
     * 恢复 Slide
     *
     * @param slideId 使用错误消息里告知的 slideId
     * @param slideIndex 指定要跳转到哪一页, 如果想要跳转到下一页可以使用错误消息里告知的报错页码 + 1
     */
    public void recoverSlide(String slideId, int slideIndex) {
        bridge.evaluateJavascript("window.postMessage({'type': \"@slide/_recover_\",'recoverBy': \"renderOtherPage\",'slideId': "
                + JSONObject.quote(slideId) + ", 'payload': { 'slideIndex': " + slideIndex + "}}, '*');");
    }

    /**
     * 恢复 Slide
     *
     * @param slideId 使用错误消息里告知的 slideId
     */
    public void recoverSlide(String slideId) {
        bridge.evaluateJavascript("window.postMessage({'type': \"@slide/_recover_\",'recoverBy': \"reloadCurrentPage\",'slideId': "
                + JSONObject.quote(slideId) + ", 'payload': {}}, '*');");
    }

    public static void prepareWhiteConnection(Context context, ConnectionPrepareParam param) {
        WhiteboardView whiteboardView = new WhiteboardView(context);
        whiteboardView.callHandler("sdk.prepareWhiteConnection", new Object[]{param}, (OnReturnValue<String>) value -> {
            whiteboardView.removeAllViews();
            whiteboardView.destroy();
        });
    }

    public static class Builder {
        private JsBridgeInterface bridge;
        private Context context;
        private WhiteSdkConfiguration whiteSdkConfiguration;
        private CommonCallback commonCallback;
        private AudioMixerBridge audioMixerBridge;
        private AudioEffectBridge audioEffectBridge;

        public Builder(WhiteboardView whiteboardView, WhiteSdkConfiguration whiteSdkConfiguration) {
            this.bridge = whiteboardView;
            this.context = whiteboardView.getContext();
            this.whiteSdkConfiguration = whiteSdkConfiguration;
        }

        public Builder setCommonCallback(CommonCallback commonCallback) {
            this.commonCallback = commonCallback;
            return this;
        }

        public Builder setAudioMixerBridge(AudioMixerBridge audioMixerBridge) {
            this.audioMixerBridge = audioMixerBridge;
            return this;
        }

        public Builder setAudioEffectBridge(AudioEffectBridge audioEffectBridge) {
            this.audioEffectBridge = audioEffectBridge;
            return this;
        }

        public WhiteSdk build() {
            return new WhiteSdk(bridge, context, whiteSdkConfiguration, commonCallback, audioMixerBridge, audioEffectBridge);
        }
    }

    private static final String CORS_POLICY_ERROR = "has been blocked by CORS policy";

    public void reportNativeLog(String[] logs) {
        bridge.callHandler("sdk.nativeLog", new Object[]{logs});
    }

    // reportNativeLog 会再次触发 handleConsoleMessage，导致死循环, 所以需要过滤掉
    void handleConsoleMessage(ConsoleMessage consoleMessage) {
        if (consoleMessage.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
            if (consoleMessage.message().contains(CORS_POLICY_ERROR)) {
                String sanitizedMessage = consoleMessage.message().replace(CORS_POLICY_ERROR, "").trim();
                reportNativeLog(new String[]{"CORS policy error", sanitizedMessage});
            }
        }
    }
}
