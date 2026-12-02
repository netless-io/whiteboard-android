package com.herewhite.sdk.domain;

/** Optional upload scheduling. Requires a Web SDK with actionQueue support. */
public class ActionQueueOptions extends WhiteObject {
    private final boolean enabled;
    private Integer windowBytes;
    private Double maxBatchDurationMs;
    private Double safetyFactor;
    private Double fixedAllowanceMs;
    private Double responseReserveMs;
    private Long drainTimeoutMs;

    public ActionQueueOptions(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled() { return enabled; }
    public void setWindowBytes(Integer value) { windowBytes = value; }
    public void setMaxBatchDurationMs(Double value) { maxBatchDurationMs = value; }
    public void setSafetyFactor(Double value) { safetyFactor = value; }
    public void setFixedAllowanceMs(Double value) { fixedAllowanceMs = value; }
    public void setResponseReserveMs(Double value) { responseReserveMs = value; }
    public void setDrainTimeoutMs(Long value) { drainTimeoutMs = value; }
}
