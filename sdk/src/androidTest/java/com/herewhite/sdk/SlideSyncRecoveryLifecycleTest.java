package com.herewhite.sdk;

import androidx.test.platform.app.InstrumentationRegistry;
import com.herewhite.sdk.domain.Promise;
import com.herewhite.sdk.domain.SDKError;
import org.json.JSONObject;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import wendu.dsbridge.special.OnReturnValue;
import static org.junit.Assert.*;

/** Real Native lifecycle and Room API with a controlled Bridge; no server credentials. */
public class SlideSyncRecoveryLifecycleTest {
    static class Raw extends LifecycleHostTest.Raw {
        final List<Runnable> replies = new ArrayList<>();
        boolean throwRecovery, inlineSuccess;
        Runnable beforeThrow;
        int recoveryCalls;

        @SuppressWarnings("unchecked")
        @Override public <T> void callHandler(String method, Object[] args, OnReturnValue<T> callback) {
            if (!method.equals("room.recoverSlideSync")) {
                super.callHandler(method, args, callback);
                return;
            }
            recoveryCalls++;
            assertEquals("app", args[1]);
            assertEquals("slide", args[2]);
            if (throwRecovery) {
                if (beforeThrow != null) beforeThrow.run();
                throw new IllegalStateException("RecoveryDispatchFailure");
            }
            try {
                long generation = ((JSONObject) args[0]).getJSONObject("__whiteScope").getLong("generation");
                String source = document;
                Runnable reply = () -> callback.onValue((T) wrapped(source, generation, "{}"));
                replies.add(reply);
                if (inlineSuccess) reply.run();
            } catch (RuntimeException error) { throw error; }
            catch (Exception error) { throw new AssertionError(error); }
        }
    }
    static class Result implements Promise<Void> {
        final CountDownLatch done = new CountDownLatch(1);
        final AtomicInteger calls = new AtomicInteger();
        final AtomicReference<SDKError> error = new AtomicReference<>();
        @Override public void then(Void ignored) { calls.incrementAndGet(); done.countDown(); }
        @Override public void catchEx(SDKError value) { error.set(value); calls.incrementAndGet(); done.countDown(); }
        void await(String code) throws Exception {
            assertTrue("recovery completion", done.await(5, TimeUnit.SECONDS));
            assertEquals(1, calls.get());
            if (code == null) assertNull(error.get());
            else { assertNotNull(error.get()); assertEquals(code, error.get().getCode()); }
        }
    }
    void main(Runnable work) { InstrumentationRegistry.getInstrumentation().runOnMainSync(work); }
    LifecycleHost active(Raw raw) throws Exception {
        LifecycleHost host = new LifecycleHost(raw);
        main(host::claim);
        new LifecycleHostTest().activate(host, "slide-recovery-" + System.nanoTime());
        return host;
    }
    Room room(LifecycleHost host) { return new Room("fixture", host.bridge(1), 160, false); }

    @Test public void rendererExitEndsRecoveryOnceAndIgnoresLateSuccess() throws Exception {
        Raw raw = new Raw(); LifecycleHost host = active(raw); Result result = new Result();
        main(() -> {
            room(host).recoverSlideSync("app", "slide", result);
            assertEquals(0, result.calls.get());
            host.destroy();
            raw.replies.get(0).run();
            assertEquals("notify after teardown", 0, result.calls.get());
        });
        result.await("SLIDE_SYNC_RECOVERY_INSTANCE_INVALIDATED");
        main(() -> { raw.replies.get(0).run(); host.destroy(); });
        assertEquals(1, result.calls.get());
    }

    @Test public void invalidationEndsEveryPendingRecovery() throws Exception {
        Raw raw = new Raw(); LifecycleHost host = active(raw); Result a = new Result(), b = new Result();
        main(() -> {
            Room room = room(host);
            room.recoverSlideSync("app", "slide", a); room.recoverSlideSync("app", "slide", b);
            host.invalidate(); host.invalidate();
        });
        a.await("SLIDE_SYNC_RECOVERY_INSTANCE_INVALIDATED"); b.await("SLIDE_SYNC_RECOVERY_INSTANCE_INVALIDATED");
        main(() -> { for (Runnable reply : raw.replies) reply.run(); host.destroy(); });
        assertEquals(1, a.calls.get()); assertEquals(1, b.calls.get());
    }

    @Test public void dispatchFailureRejectsOnceAndAllowsAnotherRecovery() throws Exception {
        Raw raw = new Raw(); LifecycleHost host = active(raw); Result failure = new Result(), retry = new Result();
        main(() -> { raw.throwRecovery = true; room(host).recoverSlideSync("app", "slide", failure); });
        failure.await("SLIDE_SYNC_RECOVERY_FAILED");
        main(() -> {
            raw.throwRecovery = false;
            room(host).recoverSlideSync("app", "slide", retry);
            raw.replies.get(0).run(); raw.replies.get(0).run(); host.destroy();
        });
        retry.await(null); assertEquals(1, failure.calls.get());
    }

    @Test public void successIsNotCompletedAgainOnDestroy() throws Exception {
        Raw raw = new Raw(); LifecycleHost host = active(raw); Result result = new Result();
        main(() -> {
            room(host).recoverSlideSync("app", "slide", result);
            raw.replies.get(0).run(); raw.replies.get(0).run(); host.destroy();
        });
        result.await(null);
    }

    @Test public void businessCallbackExceptionIsNotReportedAsDispatchFailure() throws Exception {
        Raw raw = new Raw(); LifecycleHost host = active(raw);
        IllegalStateException expected = new IllegalStateException("BusinessCallbackFailure");
        AtomicInteger successes = new AtomicInteger(), failures = new AtomicInteger();
        main(() -> {
            raw.inlineSuccess = true;
            try {
                room(host).recoverSlideSync("app", "slide", new Promise<Void>() {
                    public void then(Void value) { successes.incrementAndGet(); throw expected; }
                    public void catchEx(SDKError value) { failures.incrementAndGet(); }
                });
                fail("business exception must remain observable");
            } catch (IllegalStateException actual) { assertSame(expected, actual); }
            host.destroy();
        });
        assertEquals(1, successes.get()); assertEquals(0, failures.get());
    }

    @Test public void invalidationBeforeHandshakeEndsQueuedRecovery() throws Exception {
        Raw raw = new Raw(); raw.dropHandshake = true;
        LifecycleHost host = new LifecycleHost(raw); Result result = new Result();
        main(() -> {
            host.claim(); assertEquals(1, host.admit(error -> {}));
            room(host).recoverSlideSync("app", "slide", result);
            host.destroy(); raw.ready();
        });
        result.await("SLIDE_SYNC_RECOVERY_INSTANCE_INVALIDATED");
        assertEquals(0, raw.recoveryCalls);
    }

    @Test public void leavingEndsRecoveryAndLateReplyCannotCompleteItAgain() throws Exception {
        Raw raw = new Raw(); LifecycleHost host = active(raw); Result result = new Result();
        main(() -> {
            room(host).recoverSlideSync("app", "slide", result);
            host.leave(1, value -> assertNull(SDKError.promiseError(value)));
            raw.replies.get(0).run();
        });
        result.await("SLIDE_SYNC_RECOVERY_CANCELLED");
        main(host::destroy); assertEquals(1, result.calls.get());
    }

    @Test public void invalidationWinsOverSubsequentDispatchFailure() throws Exception {
        Raw raw = new Raw(); LifecycleHost host = active(raw); Result result = new Result();
        main(() -> {
            raw.throwRecovery = true; raw.beforeThrow = host::destroy;
            room(host).recoverSlideSync("app", "slide", result);
        });
        result.await("SLIDE_SYNC_RECOVERY_INSTANCE_INVALIDATED");
    }
}
