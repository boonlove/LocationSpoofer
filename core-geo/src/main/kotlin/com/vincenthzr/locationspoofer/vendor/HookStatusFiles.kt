package com.vincenthzr.locationspoofer.vendor

/**
 * 全局方案 Hook 运行状态报告的落盘位置，xposed 模块写、App 通过 root 读，两边共用这一份路径。
 * 键是 xposed 模块 `SystemProcess` 的枚举名；每个进程优先写 files 目录，不可写时退回应用数据目录本身
 * （两者都属于该进程自己的 uid，SELinux 上也是它本域可写的数据目录）。
 */
object HookStatusFiles {

    val PATHS: Map<String, List<String>> = linkedMapOf(
        "SYSTEM_SERVER" to listOf("/data/system/locationspoofer_fork_status.json"),
        "PHONE" to listOf(
            "/data/user_de/0/com.android.phone/files/locationspoofer_fork_status.json",
            "/data/user_de/0/com.android.phone/locationspoofer_fork_status.json",
        ),
        "BLUETOOTH" to listOf(
            "/data/user_de/0/com.android.bluetooth/files/locationspoofer_fork_status.json",
            "/data/user_de/0/com.android.bluetooth/locationspoofer_fork_status.json",
        ),
    )

    fun paths(process: String): List<String> = PATHS[process].orEmpty()
}
