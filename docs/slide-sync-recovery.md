# PPT 资源失败后的同步恢复

内嵌 Bridge `1731d818d13430e27b30e1fbd0681b90302ce4f6`，使用 `@netless/app-slide@0.2.113`。资源目录和 `carrot.yml` 对应同一提交。

## 监听本端渲染进度

入房前通过`WhiteSdk.setSlideListener` 注册 `SlideListener`，以便收到首屏通知。`onSlideRenderStart` 和 `onSlideRenderEnd` 依次传入窗口 ID `appId` 和从 1 开始的页码 `pageIndex`。开始时可启动加载计时，成功完成时按窗口和页码收起提示。

渲染失败时可能没有完成通知，请一并处理 `onSlideError`。原有四参数的 `onSlideError` 仍然可用。重写五参数版本可读取末尾的 `appId`，无法确定时为 `null`。恢复仍使用资源重试耗尽通知中的 `appId` 和 `slideId`。

## 接收失败通知

通过 `WhiteSdk.setSlideListener` 注册 `SlideListener`，重写扩展回调：

```java
@Override
public void onSlideResourceMaxRetries(String url, String message,
        String appId, String slideId, Integer pageIndex, Boolean isPreload) {
    if (!Boolean.FALSE.equals(isPreload) || appId == null || slideId == null) {
        return;
    }
    // 业务展示提示框，并为这个提示保存同一次通知中的 appId、slideId。
}
```

- `appId` 是 PPT 窗口 ID，不是白板应用的 App Identifier。
- `slideId` 是该窗口中的 Slide 实例 ID。
- `pageIndex` 从 1 开始；没有关联页面时可以为 `null`。
- `isPreload=true` 表示预加载失败；当前页失败使用 `false`。
- 上下文不可用时允许为空。已有两个参数的回调仍能通过默认重载收到通知。

## 从业务提示框恢复

用户确认恢复后，用原房间的 `Room` 和保存的两个 ID 调用：

```java
room.recoverSlideSync(appId, slideId, new Promise<Void>() {
    @Override
    public void then(Void ignored) {
        // 本次同步恢复已完成。
    }

    @Override
    public void catchEx(SDKError error) {
        String code = error.getCode();
        // 按返回码处理当前提示框或稍后重试。
    }
});
```

业务拥有提示框和确认时机。恢复调用可以发生在通知回调结束以后；SDK 根据当前有效同步目标处理恢复期间收到的翻页。只读学生恢复时保持只读。

常见返回码：

| code | 业务处理 |
| --- | --- |
| `SLIDE_SYNC_RECOVERY_INVALID_ARGUMENT` | `appId` 或 `slideId` 为空。使用同一次失败通知中的两个非空 ID。 |
| `SLIDE_SYNC_RECOVERY_NOT_READY` | 房间、窗口或 Slide 尚未完成初始化。等待入房或初始化完成后，由业务再次请求；SDK 不会自动补发这次调用。 |
| `SLIDE_SYNC_RECOVERY_UNAVAILABLE` | 当前没有可用的待补记录，例如记录已过期或操作缓存达到上限。停止对这次记录反复重试，等待有效同步状态或新的失败通知。 |
| `SLIDE_SYNC_RECOVERY_INSTANCE_INVALIDATED` | 原窗口、原实例或该次初始化已失效，结束这个实例的恢复提示。 |
| `SLIDE_SYNC_RECOVERY_CANCELLED` | 本次恢复已取消，可能因目标更新、连接状态变化或实例销毁。按当前房间状态处理；该码不代表恢复成功。 |
| `RESOURCE_ERROR` | 恢复过程中资源再次失败，业务可继续提供手动重试。 |

待补记录从失败时起保留 120 秒，最多缓存 256 条页内操作；记录过期或再接收操作时已达到上限会清掉记录。因此，即使房间保持连接、两个 ID 仍有效，长时间后点击恢复也可能返回 `UNAVAILABLE`。若目标页已经渲染成功，调用仍可能直接成功，不会仅因超过 120 秒而失败。

完整结果以 `SDKError.getCode()` 返回的 Bridge 字符串错误码为准。

## 验证

本次固定 Native 源码和实际安装包的验证记录见 [真机验收记录](validation/slide-sync-recovery-3b2290d.json)。

2026-12-14 补齐 Android 恢复请求的生命周期收尾。恢复在正常回包、投递异常、离房或宿主失效时只结束一次；宿主失效通知在清理完成后交付，迟到回包不会再次通知。197 项单测通过、1 项跳过，Release AAR 和测试 APK 构建通过；本地 API 27 模拟器上的 8 项原生恢复测试通过，包括销毁、投递异常及业务回调自身抛错。测试使用生产 `Room`、`LifecycleHost` 和受控 Bridge，无服务器依赖；不代表当前源码已通过真机渲染进程退出验收。详见[本轮验证记录](validation/slide-sync-recovery-lifecycle-20261214.json)。
