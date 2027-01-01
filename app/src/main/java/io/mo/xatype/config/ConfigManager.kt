package io.mo.xatype.config

/**
 * 净化/机型解锁相关开关。
 *
 * 模块不提供设置界面、不提供桥接 Provider、也不保存任何偏好：六项功能全部默认开启且
 * 不可关闭，因此这里不再向进程外读取配置，直接返回开启状态。
 *
 * 保留原有方法签名，是为了让各 Hook 中的开关判断保持原样；日后若需要恢复可配置，
 * 只需在这一层重新接上配置来源即可。
 */
object ConfigManager {

    /**
     * 配置就绪回调。
     *
     * 历史实现里它等的是「首次从设置页读到配置」，用于在 Application 创建之前安装、
     * 却必须等配置才能执行的 Hook。现在功能恒为开启，回调可以立即执行。
     */
    fun onLoaded(listener: () -> Unit) = listener()

    fun isAiSafetyEnabled() = true
    fun isVoiceModerationEnabled() = true
    fun isCloudBlacklistEnabled() = true
    fun isOsVersionUnblockEnabled() = true
    fun isAiAbilityUnlockEnabled() = true
    fun isTelemetryBlockEnabled() = true
}
