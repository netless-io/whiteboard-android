package com.herewhite.sdk.domain;

import org.json.JSONObject;

/** Source-timed room initialization progress. Register CommonCallback before joinRoom. */
public final class RoomInitializationProgressEvent {
    public final String roomUUID, stage, status;
    /** Unix milliseconds at the source milestone. */
    public final double timestamp;
    /** Milliseconds since this join's Web T1 / Native dispatch T0, respectively. */
    public final double elapsedMs, nativeElapsedMs;
    public final String appId, setupCause, initialSnapshotId, reasonCode;
    public final Integer appGeneration, page;

    private static boolean finiteNumber(JSONObject json, String key) {
        double value = json.optDouble(key, Double.NaN);
        return json.opt(key) instanceof Number && !Double.isNaN(value) && !Double.isInfinite(value);
    }

    public RoomInitializationProgressEvent(JSONObject json) {
        if (json == null || !(json.opt("roomUUID") instanceof String) || json.optString("roomUUID").isEmpty() ||
            !(json.opt("stage") instanceof String) || !(json.opt("status") instanceof String) ||
            !finiteNumber(json, "timestamp") || !finiteNumber(json, "elapsedMs") || !finiteNumber(json, "nativeElapsedMs") ||
            json.optDouble("elapsedMs") < 0 || json.optDouble("nativeElapsedMs") < json.optDouble("elapsedMs"))
            throw new IllegalArgumentException("InvalidRoomInitializationProgressEvent");
        roomUUID = json.optString("roomUUID"); stage = json.optString("stage"); status = json.optString("status");
        if (!(stage.equals("joinRoom") || stage.equals("windowManagerMount") || stage.equals("appliancePluginInit") || stage.equals("slideInit")) ||
            !(status.equals("success") || status.equals("error") || (status.equals("start") && stage.equals("joinRoom"))))
            throw new IllegalArgumentException("InvalidRoomInitializationProgressEvent");
        timestamp = json.optDouble("timestamp"); elapsedMs = json.optDouble("elapsedMs"); nativeElapsedMs = json.optDouble("nativeElapsedMs");
        appId = json.optString("appId", null); setupCause = json.optString("setupCause", null);
        initialSnapshotId = json.optString("initialSnapshotId", null); reasonCode = json.optString("reasonCode", null);
        appGeneration = json.has("appGeneration") ? json.optInt("appGeneration") : null;
        page = json.has("page") ? json.optInt("page") : null;
    }
}
