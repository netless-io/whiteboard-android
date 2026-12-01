package com.herewhite.sdk;

import androidx.test.platform.app.InstrumentationRegistry;
import android.os.Handler;
import android.os.Looper;
import com.herewhite.sdk.domain.Promise;
import com.herewhite.sdk.domain.SDKError;
import org.json.JSONObject;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import wendu.dsbridge.special.OnReturnValue;
import static org.junit.Assert.*;

/** Actual public join entry with delayed Native setup; no room credentials or server. */
public class JoinInitializationStartTest {
    void main(Runnable work) { InstrumentationRegistry.getInstrumentation().runOnMainSync(work); }

    @Test public void includesSetupWaitAndRefreshesEachCallWithoutMutatingCaller() throws Exception {
        List<Long> starts = new ArrayList<>(), dispatches = new ArrayList<>();
        LifecycleHostTest.Raw raw = new LifecycleHostTest.Raw() {
            @SuppressWarnings("unchecked") @Override public <T> void callHandler(String method, Object[] args, OnReturnValue<T> callback) {
                if (!method.equals("sdk.joinRoom")) { super.callHandler(method, args, callback); return; }
                try {
                    starts.add(new JSONObject(Utils.toJson(args[1])).getJSONObject("__nativeTags").getLong("initializationStartMs"));
                    dispatches.add(System.currentTimeMillis());
                    long generation = ((JSONObject)args[0]).getJSONObject("__whiteScope").getLong("generation");
                    callback.onValue((T)wrapped(document, generation, "{\"__error\":{\"message\":\"SyntheticStop\"}}"));
                } catch (Exception error) { throw new AssertionError(error); }
            }
        };
        raw.holdSetup = true;
        WhiteSdk[] sdk = new WhiteSdk[1];
        RoomParams params = new RoomParams("timing-room", "synthetic-token", "timing-user");
        main(() -> sdk[0] = new WhiteSdk(raw, InstrumentationRegistry.getInstrumentation().getTargetContext(), new WhiteSdkConfiguration("test-app")));
        for (int i = 0; i < 2; i++) {
            CountDownLatch dispatched = new CountDownLatch(1);
            long[] bounds = new long[2];
            main(() -> {
                bounds[0] = System.currentTimeMillis();
                sdk[0].joinRoom(params, new Promise<Room>() {
                    public void then(Room room) { fail("synthetic transport must stop join"); }
                    public void catchEx(SDKError error) { assertEquals("SyntheticStop", error.getMessage()); dispatched.countDown(); }
                });
                bounds[1] = System.currentTimeMillis();
                new Handler(Looper.getMainLooper()).postDelayed(raw::completeSetup, 200);
            });
            assertTrue("join dispatch", dispatched.await(3, TimeUnit.SECONDS));
            assertTrue("start must be captured at public join entry", starts.get(i) >= bounds[0] && starts.get(i) <= bounds[1]);
            if (i == 0) assertTrue("setup wait must be included", dispatches.get(i) - starts.get(i) >= 180);
            JSONObject source = new JSONObject(Utils.toJson(params));
            assertTrue("caller params must remain unchanged", !source.has("__nativeTags") || !source.getJSONObject("__nativeTags").has("initializationStartMs"));
        }
        assertTrue("each call gets a fresh start", starts.get(1) > starts.get(0));
    }
}
