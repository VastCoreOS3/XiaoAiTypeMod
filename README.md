# XiaoAiTypeUnblock（超级小爱输入法净化）

基于 **libxposed (API 102)** 的 Xposed 模块，仅保留超级小爱输入法的**净化 / 机型解锁**功能，原仓库中的键盘、外观、词库、剪贴板、手写、符号面板、主题商店与在线词库等功能及其源码均已移除。

**六项功能全部默认开启、恒定开启，模块没有任何界面**：没有设置页、没有开关、没有桥接 Provider、也不保存任何偏好。安装并在管理器里勾选作用域后即刻生效，不需要任何设置或交互。

## 功能

### 内容与隐私净化
- **解除 AI 表达拦截**：放行 AI 响应中的 `safety_blocked` 等表达拦截判定。
- **解除语音转写审查**：抑制语音转写/ASR 错误码 30002 对应的内容审查提示与回调。
- **拦截云端黑名单下发**：阻断云端黑名单附件/规则的下发。
- **拦截小米遥测与埋点**：拦截宿主进程向小米上报的遥测与埋点数据。

### 系统与机型解锁
- **解除澎湃 OS 4+ 限制**：绕过系统属性与版本校验，在低版本/第三方 ROM 上正常使用 AI 服务。
- **解除 AI 功能机型限制**：放开端侧 AI 能力的机型与服务校验。

## 作用范围

- `com.xiaomi.type`（超级小爱输入法）

六个净化 Hook 全部安装在输入法进程内，其余系统应用不注入：`com.miui.phrase` 与 `com.android.systemui` 只服务于原仓库的剪贴板、外观等功能，随这些功能一并移除。

## 生效边界

- **解除 AI 表达拦截**：只改写应答里**已有**的 `safety_blocked: true`（含被包在字符串字段里的转义形式 `\"safety_blocked\":true`）。服务端不下发该字段、或应答不经过被 hook 的解析器时不生效。
- **解除语音转写审查**：抑制的是**提示与回调**；被审查的音频内容不会因此恢复转写，错误码会被改写成 `-1` 让宿主走未知错误分支。
- **拦截云端黑名单**：`PinyinCloudAttachResult` 的读写已覆盖；`onPyCloudAttachUpdate` 清空参数 1/2 仍属**待验证假设**。
- **解除澎湃 OS 4+ 限制**：只作用于输入法进程。`AIVersion` 的版本号会被报告成 OS4 的值，若设备上的 AI 服务其实是旧版，表现为偶发失败而不是「直接不可用」。
- **解除 AI 功能机型限制**：只放开键盘侧的 gate，实际执行仍需 AI 服务同意。

## 源码结构

```
app/src/main/
├── AndroidManifest.xml      # 只有模块元信息，无 Activity、无 Provider
├── resources/META-INF/xposed/  # module.prop、scope.list、java_init.list
└── java/io/mo/xatype/
    ├── XiaoAiTypeModule.kt  # 模块入口，装载下列六项 Hook
    ├── hooks/               # 六项净化 Hook
    ├── compat/              # 宿主符号 / 指纹匹配基础设施
    ├── config/              # 开关常量：全部恒为开启
    └── util/                # Hook 生命周期与日志工具
```

## 构建

由仓库根目录的 Gradle Wrapper 构建：

```bash
./gradlew :app:assembleRelease
```

签名相关环境变量沿用原仓库的 Actions 配置（`ANDROID_KEYSTORE_PATH` 等）。
