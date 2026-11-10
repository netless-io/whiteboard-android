package com.herewhite.sdk.domain;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;
public class InitializationStateChangeEventTest {
    private JSONObject wire() throws Exception { return new JSONObject("{\"schemaVersion\":1,\"attemptId\":\"attempt-1\",\"eventId\":\"attempt-1:5\",\"stage\":\"slideInit\",\"status\":\"success\",\"clockDomain\":\"js:performance\",\"sourceEpochMs\":1790000000123.5,\"sourceMonoMs\":123.125,\"appId\":\"slide-1\",\"appGeneration\":2,\"setupCause\":\"rebuild\"}"); }
    @Test public void preservesSourceClockAndOptionalIdentity() throws Exception {
        InitializationStateChangeEvent event = new InitializationStateChangeEvent(wire(), 456.75);
        assertEquals(123.125, event.sourceMonoMs, 0); assertEquals(456.75, event.nativeReceivedMonoMs, 0);
        assertEquals("attempt-1", event.attemptId); assertEquals(Integer.valueOf(2), event.appGeneration);
        assertEquals("rebuild", event.setupCause); assertNull(event.page); assertNull(event.reasonCode);
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsUnknownSchema() throws Exception {
        new InitializationStateChangeEvent(wire().put("schemaVersion", 2), 1);
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsMissingSourceClock() throws Exception {
        JSONObject wire = wire(); wire.remove("sourceMonoMs"); new InitializationStateChangeEvent(wire, 1);
    }
}
