package com.herewhite.sdk.domain;

import org.json.JSONObject;

/** Source-timed initialization progress. Register CommonCallback before joinRoom. */
public final class InitializationStateChangeEvent {
    public final int schemaVersion;
    public final String attemptId;
    public final String eventId;
    public final String stage;
    public final String status;
    public final String source;
    public final String clockDomain;
    public final String roomUUID;
    public final String sdkVersion;
    public final String appId;
    public final String setupCause;
    public final String initialSnapshotId;
    public final String reasonCode;
    public final double sourceEpochMs, sourceMonoMs, nativeReceivedMonoMs;
    public final Integer appGeneration, page;
    private static boolean isFinite(double value) { return !Double.isNaN(value) && !Double.isInfinite(value); }
    public InitializationStateChangeEvent(JSONObject json, double receivedMonoMs) {
        if (!(json.opt("schemaVersion") instanceof Number) || json.optDouble("schemaVersion") != 1 || json.optString("attemptId").isEmpty() ||
            json.optString("eventId").isEmpty() || json.optString("clockDomain").isEmpty() ||
            !(json.opt("sourceEpochMs") instanceof Number) || !(json.opt("sourceMonoMs") instanceof Number) ||
            !isFinite(json.optDouble("sourceEpochMs")) || !isFinite(json.optDouble("sourceMonoMs")))
            throw new IllegalArgumentException("InvalidInitializationStateChangeEvent");
        schemaVersion = 1;
        attemptId = json.optString("attemptId", null);
        eventId = json.optString("eventId", null);
        stage = json.optString("stage", null);
        status = json.optString("status", null);
        source = json.optString("source", null);
        clockDomain = json.optString("clockDomain", null);
        roomUUID = json.optString("roomUUID", null);
        sdkVersion = json.optString("sdkVersion", null);
        appId = json.optString("appId", null);
        setupCause = json.optString("setupCause", null);
        initialSnapshotId = json.optString("initialSnapshotId", null);
        reasonCode = json.optString("reasonCode", null);
        sourceEpochMs = json.optDouble("sourceEpochMs"); sourceMonoMs = json.optDouble("sourceMonoMs");
        nativeReceivedMonoMs = receivedMonoMs;
        appGeneration = json.has("appGeneration") ? json.optInt("appGeneration") : null;
        page = json.has("page") ? json.optInt("page") : null;
    }
}
