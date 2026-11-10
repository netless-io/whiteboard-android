package com.herewhite.sdk;

import androidx.test.platform.app.InstrumentationRegistry;
import com.herewhite.sdk.domain.InitializationStateChangeEvent;
import com.herewhite.sdk.internal.SdkJsInterfaceImpl;
import org.json.JSONObject;
import org.junit.Test;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

/** Actual Android Handler delivery and lifecycle filtering; synthetic wire payloads. */
public class InitializationStateChangeTest {
    void main(Runnable work) { InstrumentationRegistry.getInstrumentation().runOnMainSync(work); }
    JSONObject event() throws Exception {
        return new JSONObject("{\"schemaVersion\":1,\"attemptId\":\"join-1\",\"eventId\":\"join-1:5\",\"stage\":\"slideInit\",\"status\":\"success\",\"source\":\"slide\",\"clockDomain\":\"js:performance\",\"sourceEpochMs\":1790000000000.25,\"sourceMonoMs\":123.125,\"appId\":\"slide-1\",\"appGeneration\":2}");
    }
    @Test public void postsOnMainAndRejectsZeroStaleClosedAndReplacedListeners() throws Exception {
        LifecycleHost host = new LifecycleHost(new LifecycleHostTest.Raw());
        long[] generation = new long[1];
        main(() -> { host.claim(); generation[0] = host.admit(e -> fail(e.getMessage())); host.finish(generation[0], true); });
        AtomicInteger calls = new AtomicInteger(); CountDownLatch delivered = new CountDownLatch(1);
        CommonCallback listener = new CommonCallback() {
            public void onInitializationStateChange(InitializationStateChangeEvent event) {
                assertEquals(android.os.Looper.getMainLooper(), android.os.Looper.myLooper());
                assertEquals(123.125, event.sourceMonoMs, 0); assertTrue(event.nativeReceivedMonoMs > 0);
                calls.incrementAndGet(); delivered.countDown();
                throw new IllegalStateException("observer must not break SDK");
            }
        };
        SdkJsInterfaceImpl receiver = new SdkJsInterfaceImpl(listener, null, host);
        JSONObject value = event();
        receiver.initializationStateChange(LifecycleHostTest.envelope(generation[0], value));
        assertTrue(delivered.await(2, TimeUnit.SECONDS));
        receiver.initializationStateChange(LifecycleHostTest.envelope(0, value));
        receiver.initializationStateChange(LifecycleHostTest.envelope(generation[0] + 99, value));
        main(() -> {
            receiver.initializationStateChange(LifecycleHostTest.envelope(generation[0], value));
            receiver.setCommonCallbacks(new CommonCallback() {});
        });
        main(() -> { assertEquals(1, calls.get()); host.invalidate(); });
        receiver.initializationStateChange(LifecycleHostTest.envelope(generation[0], value));
        main(() -> assertEquals(1, calls.get()));
    }
}
