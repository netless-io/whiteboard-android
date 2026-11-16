package com.herewhite.sdk;

import com.herewhite.sdk.domain.SlideErrorType;
import com.herewhite.sdk.internal.SdkJsInterfaceImpl;
import com.herewhite.sdk.window.SlideListener;
import org.json.JSONObject;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;

public class SlideErrorContractTest {
    private SdkJsInterfaceImpl receiver(AtomicInteger index, AtomicReference<SlideErrorType> type) {
        SdkJsInterfaceImpl receiver = new SdkJsInterfaceImpl(null, mock(WhiteSdk.class));
        receiver.setSlideListener(new SlideListener() {
            @Override public void onSlideError(SlideErrorType value, String message, String id, int position) {
                type.set(value); index.set(position);
                assertEquals("render failed", message); assertEquals("slide-id", id);
            }
        });
        return receiver;
    }

    private JSONObject error() throws Exception {
        return new JSONObject().put("type", "@slide/_error_").put("errorType", "RESOURCE_ERROR")
                .put("errorMsg", "render failed").put("slideId", "slide-id");
    }

    private void emit(SdkJsInterfaceImpl receiver, JSONObject payload) throws Exception {
        // Exercise the production decoder without android.util.Log, which is a
        // throwing SDK stub on the host JVM. JSON parsing remains real.
        java.lang.reflect.Method method = SdkJsInterfaceImpl.class.getDeclaredMethod("handleSlideEvent", JSONObject.class);
        method.setAccessible(true);
        method.invoke(receiver, new JSONObject(payload.toString()));
    }

    @Test public void missingAndInvalidIndicesAreUnknownAcrossRealJson() throws Exception {
        AtomicInteger index = new AtomicInteger(); AtomicReference<SlideErrorType> type = new AtomicReference<>();
        SdkJsInterfaceImpl receiver = receiver(index, type);
        emit(receiver, error()); assertEquals(-1, index.get());
        for (Object value : new Object[]{JSONObject.NULL, true, false, "0", "2", 1.5, -1, -2, 2147483648L}) {
            emit(receiver, error().put("slideIndex", value));
            assertEquals("input " + value, -1, index.get());
        }
        for (int value : new int[]{0, 1, 2, Integer.MAX_VALUE}) {
            emit(receiver, error().put("slideIndex", value)); assertEquals(value, index.get());
        }
    }

    @Test public void unknownTypesNormalizeAndKnownTypesSurviveJson() throws Exception {
        AtomicInteger index = new AtomicInteger(); AtomicReference<SlideErrorType> type = new AtomicReference<>();
        SdkJsInterfaceImpl receiver = receiver(index, type);
        for (SlideErrorType value : SlideErrorType.values()) {
            emit(receiver, error().put("errorType", value.name())); assertEquals(value, type.get());
        }
        for (Object value : new Object[]{JSONObject.NULL, "NEW_ERROR", "", true, 123}) {
            emit(receiver, error().put("errorType", value)); assertEquals(SlideErrorType.UNKNOWN, type.get());
        }
        JSONObject missing = error(); missing.remove("errorType"); emit(receiver, missing);
        assertEquals(SlideErrorType.UNKNOWN, type.get());
    }
}
