package com.herewhite.sdk.domain;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;
public class RoomInitializationProgressEventTest {
    private JSONObject wire() throws Exception { return new JSONObject("{\"roomUUID\":\"room\",\"stage\":\"slideInit\",\"status\":\"success\",\"timestamp\":1790000000123.5,\"elapsedMs\":123.125,\"nativeElapsedMs\":138.625,\"appId\":\"slide-1\",\"appGeneration\":2,\"setupCause\":\"rebuild\"}"); }
    @Test public void preservesSourceTimeDurationsAndOptionalIdentity() throws Exception {
        RoomInitializationProgressEvent event = new RoomInitializationProgressEvent(wire());
        assertEquals(1790000000123.5,event.timestamp,0);assertEquals(123.125,event.elapsedMs,0);assertEquals(138.625,event.nativeElapsedMs,0);
        assertEquals("room",event.roomUUID);assertEquals(Integer.valueOf(2),event.appGeneration);
        assertEquals("rebuild",event.setupCause);assertNull(event.page);assertNull(event.reasonCode);
    }
    @Test public void rejectsMissingWrongTypeAndNonfiniteTimes() throws Exception {
        for(String key:new String[]{"timestamp","elapsedMs","nativeElapsedMs"}) {
            JSONObject missing=wire();missing.remove(key);assertInvalid(missing);
            assertInvalid(wire().put(key,"123"));assertInvalid(wire().put(key,true));
        }
        assertInvalid(wire().put("elapsedMs",-1));assertInvalid(wire().put("nativeElapsedMs",1));
    }
    @Test public void rejectsUnknownStagesSkippedAndApplianceStart() throws Exception {
        assertInvalid(wire().put("stage","unknown"));assertInvalid(wire().put("status","skipped"));
        assertInvalid(wire().put("stage","appliancePluginInit").put("status","start"));
        assertInvalid(wire().put("roomUUID",""));
        RoomInitializationProgressEvent event=new RoomInitializationProgressEvent(wire().put("status","error").put("reasonCode","SlideInitFailed"));
        assertEquals("SlideInitFailed",event.reasonCode);
    }
    private void assertInvalid(JSONObject value) {
        try {new RoomInitializationProgressEvent(value);fail("invalid event accepted");}
        catch(IllegalArgumentException expected) {}
    }
}
