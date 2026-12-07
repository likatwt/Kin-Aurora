# Kin · Aurora

天玑 9300+ 深度调优分支。**低功耗、高稳帧、与厂商调度共存**。

本仓库是 [Kin](https://github.com/kktwo2923-creator/Kin) 的改造分支，重心在天玑 9300 / 9400，
同时对高通平台保持通用支持。

---

## 目录结构

| 路径 | 内容 |
|---|---|
| `module/` | 调度守护（C++）+ Magisk 模块脚本与配置。这是模块本体的全部源码 |
| `module/src/` | 守护进程入口 |
| `module/include/` | 核心逻辑：FSM 状态机、FAS 帧控、自动模式、调度器 |
| `module/magisk/` | 刷入脚本（`customize.sh` / `service.sh` / `uninstall.sh`）与各平台配置 |
| `module/tests/` | 单元测试 |
| `app/` | Android 界面 App（Kotlin / Jetpack Compose），`applicationId = com.ktwo.kin` |

---

## 构建

### 守护进程（C++ / NDK）

```sh
export ANDROID_NDK=/path/to/ndk
cmake -S module -B module/build/arm64 \
  -DCMAKE_TOOLCHAIN_FILE=$ANDROID_NDK/build/cmake/android.toolchain.cmake \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-29 \
  -DCMAKE_BUILD_TYPE=Release -DNO_LICENSE=ON
cmake --build module/build/arm64 -j$(nproc)
```

产出 `module/build/arm64/bin/Kinetic`（ARM aarch64 静态可执行）。

### App（Gradle）

```sh
cd app
./gradlew assembleRelease
```

需要 **Android SDK Platform 37**（`miuix-blur 0.9.2` 的编译要求）。
若本机没有该平台包，从官方下载 `platform-37.0_r02.zip` 解包到 `platforms/android-37.0`，
并补齐 `package.xml`（SDK 靠它识别平台）。

---

## 设计要点

### 与厂商调度共存，而不是抢控制权

这是本分支最重要的改动。多数调优模块会让功耗失控，根因不是频率设太高，而是
**与厂商自带调度互相覆盖**：我们写 3.4G → 厂商压回 1.8G → 我们再写回 → 无限拉锯，
频率抖动的同时功耗爆炸。

本分支的处理：

- 写入频率上限后**回读校验**，若被外部压低超过 10%（排除 OPP 频点取整误差），
  判定该簇的调度权在厂商手里，**本拍停写让位**；每 8 拍放行一次探测，厂商松手即自动恢复接管。
- GPU 上限漂移只做**单向**纠正：回读高于目标（ROM 放飞性能）才压回；
  低于目标视为厂商省电/温控意图，让位不纠正。
- 诊断输出 `policy{N}_yield_ticks` 累计让位拍数，用于判断调度权实际归属。

### 低功耗 + 高稳帧

- 基于电池实测电流的功率闭环（`powerW = currentMa × voltageMv / 1e6`），
  而非开环猜频率。
- MTK **FPSGO** 帧感知引擎默认开启：帧稳自动降频省电、掉帧立刻升频保帧。
  非 MTK 机型自动探测跳过。
- 未分类应用默认给 65% 上限（原为 100%，等于完全不设限）。

### 默认值写进代码，不依赖配置文件

升级时保留用户的 `config.json`（`/sdcard/Android/Kin`，在模块目录之外）。
因此新增优化项的默认值必须写在 `include/Config.hpp` 里 —— 老用户即使配置文件是旧的，
新优化也照样生效；用户显式写了则以用户为准。

### 临时 root 安全边界

本模块只写 `/data/adb/modules/Kin` 与 `/sdcard/Android/Kin`。
**不触碰任何系统分区**，不重启 zygote / system_server，不做软重启。
所有改动在重启后自然失效，不存在砖机风险。

---

## 平台配置

`module/magisk/config/` 下按 SoC 分文件：

`config_D9300.json`（天玑 9300+，主战场）、`config_D9400.json`、以及高通 `8E` / `8E5` / `8G1` / `8G2` / `8G3` / `8G5` / `7P3` 等。

刷入时由 `customize.sh` 按 `ro.board.platform` 自动选择。频率数值是**平台相关**的，
通用优化项（`util_clamp`、未分类应用上限、FPSGO）跨平台共享，频率档位各平台独立。

---

## 授权

本项目基于 Kin 分支改造。原项目许可见上游仓库。