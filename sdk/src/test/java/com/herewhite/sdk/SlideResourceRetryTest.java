package com.herewhite.sdk;

import com.herewhite.sdk.internal.SdkJsInterfaceImpl;
import com.herewhite.sdk.window.SlideListener;

import junit.framework.TestCase;

import org.json.JSONObject;

import static org.mockito.Mockito.mock;

public class SlideResourceRetryTest extends TestCase {
    public void testContextAndLegacyCallbacks() throws Exception {
        SdkJsInterfaceImpl events = new SdkJsInterfaceImpl(null, mock(WhiteSdk.class));
        JSONObject payload = new JSONObject().put("url", "deck").put("message", "HTTP 503")
                .put("appId", "app").put("slideId", "slide").put("pageIndex", JSONObject.NULL).put("isPreload", false);
        int[] calls = {0, 0};
        events.setSlideListener(new SlideListener() {
            @Override public void onSlideResourceMaxRetries(String url, String message, String appId, String slideId,
                                                            Integer pageIndex, Boolean isPreload) {
                assertEquals("app", appId);
                assertEquals("slide", slideId);
                assertNull(pageIndex);
                assertEquals(Boolean.FALSE, isPreload);
                calls[0]++;
            }
        });
        events.slideResourceMaxRetries(payload.toString());
        events.setSlideListener(new SlideListener() {
            @Override public void onSlideResourceMaxRetries(String url, String message) {
                assertEquals("deck", url);
                assertEquals("HTTP 503", message);
                calls[1]++;
            }
        });
        events.slideResourceMaxRetries(payload.toString());
        assertEquals(1, calls[0]);
        assertEquals(1, calls[1]);
    }
}
