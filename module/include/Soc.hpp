// Kin SoC 适配层 (HAL)
//
// 把所有"机型 / 平台相关"的 sysfs 路径与参考常量集中到这一个文件 —— 适配新平台
// (MTK / 其它骁龙)只需在这里增改候选项, 不必动 AutoMode / AutoFsm 里的算法逻辑。
//
// 设计约定:
//   - 路径一律给"候选列表"(nullptr 结尾), 运行时逐个探测、命中即用 —— 所以为不同平台多写
//     几个候选路径是安全的(读不到自动跳过)。新增 MTK 节点直接往对应数组里加即可。
//   - 默认值面向高通骁龙(8 Elite Gen5 / SM8650 系)。
//   - 遍历惯例: for (const char* const* pp = Soc::kXxx; *pp; ++pp) { const char* p = *pp; ... }
#pragma once

namespace Soc {

    // ── CPU 频率参考(asb_bounds_scale 缩放基准; 运行时再按本机 cpuinfo_max_freq 缩放) ──
    inline constexpr int REF_HWMAX_LITTLE = 2035200;   // 小核簇参考最大频(kHz, SM8650)
    inline constexpr int REF_HWMAX_BIG    = 3302400;   // 大核簇参考最大频(kHz, SM8650)

    // ── 帧源: measured_fps(高通 SDE CRTC 为主; MTK 可在此加对应节点) ──
    inline constexpr const char* const kMeasuredFps[] = {
        "/sys/class/drm/sde-crtc-0/measured_fps",
        "/sys/class/graphics/fb0/measured_fps",
        "/sys/class/drm/sde-crtc-1/measured_fps",
        "/sys/class/drm/card0-DSI-1/measured_fps",
        nullptr,
    };

    // ── GPU 占用% ──
    // MTK(Mali) 无 kgsl: 占用率在 GED 层, /sys/kernel/ged/hal/gpu_utilization 是 0..100 整数百分比
    // (MT6989/天玑9300+ 实测有效)。放在最前: 高通机型读不到该路径会顺延到 kgsl, 无副作用;
    // 反过来若把 kgsl 放前面, MTK 机型每次都要多 open 一次不存在的节点。
    inline constexpr const char* const kGpuBusy[] = {
        "/sys/kernel/ged/hal/gpu_utilization",
        "/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage",
        "/sys/class/kgsl/kgsl-3d0/devfreq/gpu_load",
        nullptr,
    };

    // ── GPU 当前频率(原始值, 由调用方做单位归一) ──
    // kgsl:*_gpuclk/devfreq 是 Hz; /sys/kernel/gpu/gpu_clock 多数机型是 MHz;
    // MTK: devfreq/<addr>.mali/cur_freq 是 Hz(GPU devfreq 由 GED 驱动, governor=dummy);
    //      /sys/kernel/ged/hal/current_freqency 是 "level freq" 两个整数;
    //      /sys/kernel/ged/hal/current_frequency 是单值(部分内核拼写不同)。
    inline constexpr const char* const kGpuCur[] = {
        "/sys/class/kgsl/kgsl-3d0/gpuclk",
        "/sys/class/kgsl/kgsl-3d0/devfreq/cur_freq",
        "/sys/class/devfreq/13000000.mali/cur_freq",
        "/sys/class/devfreq/13040000.mali/cur_freq",
        "/sys/kernel/gpu/gpu_clock",
        "/sys/kernel/ged/hal/current_frequency",
        "/sys/kernel/ged/hal/current_freqency",
        nullptr,
    };

    // ── MTK 专属调节节点(仅探测到才用; 高通机型天然跳过) ──
    // fpsgo = 联发科帧率感知调度(fbt/fstb)。force_onoff 的"原值"必须在接管前快照、退出时写回 ——
    // 直接写 0 会关掉整条帧感知链路(MTK 上表现为游戏掉帧 + 功耗反而上升), 见 scheduler.cpp applyFpsgo。
    inline constexpr const char* kMtkFpsgoForceOnoff = "/sys/kernel/fpsgo/common/force_onoff";
    inline constexpr const char* kMtkFpsgoFpsgoEnable = "/sys/kernel/fpsgo/common/fpsgo_enable";
    // EAS 目标余量(3 簇: C0=A720/C1=X4/C2=X4-prime)。数值越大越"保守"(更早升频)。
    // MTK 官方默认 20/20/20; 省电档可下探、性能档可上调。写失败即视为平台不支持, 全程不报错。
    inline constexpr const char* const kMtkSchedMargin[] = {
        "/sys/devices/system/cpu/sched_ctl/sched_target_margin",
        nullptr,
    };
    // DVFSRC(DDR/总线)频率上限节点, 仅作为可选省电手段(默认不启用: 压总线易掉帧)。
    inline constexpr const char* kMtkDvfsrcMaxFreq = "/sys/class/devfreq/mtk-dvfsrc-devfreq/max_freq";

    // ── 电池放电电流(绝对值, 单位运行时自适配 µA/mA) ──
    inline constexpr const char* const kCurrentNow[] = {
        "/sys/class/power_supply/battery/current_now",
        "/sys/class/power_supply/bms/current_now",
        nullptr,
    };

    // ── 屏幕背光(判亮/灭) ──
    // 注意: 折叠屏内外两块面板各有独立 backlight 设备, 不能只取第一个可读节点并缓存 ——
    // 详见 include/ScreenState.hpp 的说明。这里只列"单个候选面板"的目录, 由 ScreenState
    // 的多面板汇总逻辑决定最终亮/灭。
    // panel0/panel1/panel2 = 折叠屏的内屏/外屏/副屏(按 OEM 命名习惯);
    // lcd-backlight / backlight = 传统单面板机型; dpms 由 ScreenState 兜底。
    inline constexpr const char* const kScreenBacklightDirs[] = {
        "/sys/class/backlight/panel0-backlight",
        "/sys/class/backlight/panel1-backlight",
        "/sys/class/backlight/panel2-backlight",
        "/sys/class/leds/lcd-backlight",
        "/sys/class/backlight/backlight",
        nullptr,
    };

    // DRM 连接器的 dpms 节点(某些机型没有 backlight 设备, 只有 DRM):
    // 读到的文本是 "On"/"Off"。
    inline constexpr const char* const kScreenDpms[] = {
        "/sys/class/drm/card0-DSI-1/dpms",
        "/sys/class/drm/card0-DSI-0/dpms",
        "/sys/class/drm/card0-DSI-2/dpms",
        nullptr,
    };

    // 兼容旧名(仍被其它代码引用时的编译期别名)。首项保持与原语义一致。
    inline constexpr const char* const kScreenBacklight[] = {
        "/sys/class/backlight/panel0-backlight/brightness",
        "/sys/class/leds/lcd-backlight/brightness",
        "/sys/class/backlight/backlight/brightness",
        nullptr,
    };

    // ── 厂商强制频率上限(headroom / anti-clamp 用); 高通 msm_performance ──
    // 单一节点(非候选列表); 不可用时 headroom 信号自动旁路。MTK 暂无等价节点。
    inline constexpr const char* kVendorFreqCap =
        "/sys/kernel/msm_performance/parameters/cpu_max_freq";

    // ── CPU 温度传感器类型关键字(匹配 /sys/class/thermal/*/type, 小写) ──
    // "cpu" 同时覆盖高通(cpu-0-0/cpu-1-0 style 部分内核)与 MTK 的整套命名:
    //   MT6989/天玑9300+ 实测 16 个: cpu-little-core0..3 / cpu-medium-core4-0..1 /
    //   cpu-medium-core5-0..1 / cpu-medium-core6-0..1 / cpu-big-core7-0..1 / cpu-dsu0..3
    // 注意: 这些 zone 在 MTK soctherm 里编号是 zone8..zone23 —— 采集槽位必须够容纳全部,
    // 否则会在 little/medium4/medium5 处截断而漏掉最热的 cpu-big-core7(见 AutoMode::kThermalMax)。
    inline constexpr const char* const kThermalKeywords[] = {
        "cpu", "apc", "silver", "gold", "prime", "cpuss", nullptr,
    };

    // CPU 温度采集槽位上限。必须 >= 全平台命中 zone 数(MTK 16 个, 高通 8Gen 系 4-6 个)。
    // 之前硬编码 8 在 MTK 上少采一半, 最热的 prime 簇结构性漏采 —— 热保护/热否决全部滞后。
    inline constexpr int kThermalMaxSlots = 24;

    // ── 皮肤/外壳温度传感器优先级(忠实 ASB v59 asb_metrics.h 的五级梯) ──
    // 返回 >0 表示是皮肤类传感器, 数值越小越优先(择一最佳物理外壳 zone); 0=非皮肤。
    // 关键: 物理外壳 shell_*(prio 1-3)优先于功率模型算出的【虚拟】皮肤 skin-virt/skin-msm(prio 4);
    // 虚拟皮肤常跟随结温、不可信, 仅在无物理外壳时兜底。不与 CPU 结温关键字(上)重叠。
    inline int skinThermalPriority(const char* type_lc) {
        if (!type_lc || !*type_lc) return 0;
        if (strcmp(type_lc, "shell_frame") == 0) return 1;
        if (strcmp(type_lc, "shell_front") == 0 || strcmp(type_lc, "shell_back") == 0) return 2;
        if (strstr(type_lc, "shell_")) return 3;
        if (strstr(type_lc, "skin-virt") || strstr(type_lc, "skin-msm")) return 4;
        if (strcmp(type_lc, "skin") == 0 || strstr(type_lc, "back-therm")) return 5;
        return 0;
    }

}  // namespace Soc
