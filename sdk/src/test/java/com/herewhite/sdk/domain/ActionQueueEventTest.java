package com.herewhite.sdk.domain;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ActionQueueEventTest {
    private static JsonObject payload(String json) {
        return new JsonParser().parse(json).getAsJsonObject();
    }

    @Test public void keepsResetAndZeroLength() {
        ActionQueueEvent.Pressure event = new ActionQueueEvent.Pressure(
                payload("{\"status\":\"session-reset\",\"generation\":9,\"length\":0}"));
        assertEquals("session-reset", event.status);
        assertEquals(9, event.generation);
        assertEquals(0, event.length);
    }

    @Test public void preservesFrameIdentityAndOptionalFields() {
        ActionQueueEvent.FrameResult event = new ActionQueueEvent.FrameResult(payload(
                "{\"status\":\"destroyed\",\"delivery\":\"unknown\",\"generation\":9," +
                "\"timestamp\":1790000000000,\"taskId\":0,\"restored\":false}"));
        assertEquals(Long.valueOf(0), event.taskId);
        assertEquals(Boolean.FALSE, event.restored);
        assertEquals("unknown", event.delivery);
        assertNull(event.frameId);
    }

    @Test public void preservesNewReasonsAndRejectsMalformedOptionalIds() {
        ActionQueueEvent.Error event = new ActionQueueEvent.Error(payload(
                "{\"generation\":1,\"reason\":\"future-reason\",\"message\":\"\",\"frameId\":true}"));
        assertEquals("future-reason", event.reason);
        assertEquals("", event.message);
        assertNull(event.frameId);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMalformedRequiredLengths() {
        new ActionQueueEvent.Pressure(payload("{\"status\":\"warning\",\"generation\":1,\"length\":\"700\"}"));
    }
}
