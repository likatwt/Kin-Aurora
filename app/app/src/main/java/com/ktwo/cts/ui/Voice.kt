// Kin 文案层 —— 全 App 的"说话方式"集中在这里。
//
// 设计参考(均为开源/公开的写作规范):
//   · Google Material Design 3 — Voice and tone: 直接、有用、把人当人, 不堆术语;
//   · Linear / Vercel 的界面文案: 一句话说明状态, 不写"正在进行中…"这类空话;
//   · Duolingo / Telegram 中文档的亲和笔法: 允许一点点性格, 但绝不用卖萌稀释信息;
//   · 中文技术写作通例(阮一峰/少数派风格): 中英混排加空格, 数字与单位不拆行。
//
// 四条硬规则:
//   1) 一条文案只表达一个意思; 状态句先说结论, 再说影响;
//   2) 出错时说「发生了什么 + 你能做什么」, 不甩术语、不指责用户;
//   3) 同一功能在不同场景换句式(首启 / 常态 / 异常), 避免复读机;
//   4) 语气随档位变化: 省电档克制、均衡档平实、性能/游戏档干脆。

package com.ktwo.cts.ui

internal object Voice {

    /** 从候选里按种子稳定挑一条(同一 seed 恒定, 避免每次重组都换文案闪屏)。 */
    fun pick(seed: Int, vararg options: String): String =
        if (options.isEmpty()) "" else options[Math.floorMod(seed, options.size)]

    // ───────────────────────── 首页 / 身份 ─────────────────────────
    const val APP_NAME = "Kin · Aurora"
    val HOME_TAGLINES = arrayOf(
        "调度不是把频率拉满, 是知道什么时候该快。",
        "该快的时候快, 该省的时候一声不响。",
        "把功耗花在你看得见的那一帧上。",
        "三簇八核, 每一瓦都要有去处。",
    )

    // ───────────────────────── 智能模式 ─────────────────────────
    const val SMART_TITLE = "智能调度"
    const val SMART_SUB_ON = "正在按前台应用与机身温度自动选档"
    const val SMART_SUB_OFF = "关闭后由你手动决定每一档, 守护只负责执行"
    const val SMART_FIRST_HINT = "先跑一天。它会记住你的常用应用和最热的那段时间。"
    const val SMART_LEARNING = "学习中 · 已完成 %d%%"
    const val SMART_CONVERGED = "已收敛 · 最近 24 小时未再调整"
    const val SMART_NEED_PRO = "智能调度属于增强功能 · 已在本机直接解锁"

    // ───────────────────────── 检查页(诊断) ─────────────────────────
    const val DIAG_TITLE = "环境自检"
    const val DIAG_INTRO = "四项前置条件, 缺一项就说明这条链路还没接好。"
    const val DIAG_ITEM_ROOT = "Root 权限"
    const val DIAG_ITEM_ROOT_DESC = "调度策略要靠它写进内核节点"
    const val DIAG_ITEM_MODULE = "调度模块"
    const val DIAG_ITEM_MODULE_DESC = "Kinetic 守护进程 + 天玑配置"
    const val DIAG_ITEM_DAEMON = "守护在线"
    const val DIAG_ITEM_DAEMON_DESC = "能读到状态文件说明它正在跑"
    const val DIAG_ITEM_TEMP = "温度通道"
    const val DIAG_ITEM_TEMP_DESC = "小核 / 中核 / 超大核三路必须都能读到"
    const val DIAG_OK = "正常"
    const val DIAG_FAIL = "缺失"
    const val DIAG_UNKNOWN = "待检查"
    const val DIAG_RETEST = "重新检查"
    const val DIAG_REPORT = "导出报告"
    const val DIAG_REPORT_DONE = "报告已写入 Download/Kin"
    const val DIAG_ALL_OK = "四项齐全。剩下的事交给它自己调。"
    const val DIAG_NOT_ROOT = "没有 Root 权限 —— 守护写不了频率节点。请确认模块已在 KernelSU / Magisk 里启用。"
    const val DIAG_NO_MODULE = "模块没装上 —— 先刷入 Kin 模块包, 再回来看这一页。"
    const val DIAG_NO_DAEMON = "模块在, 但守护没跑 —— 重刷模块或重启一次即可。"

    // ───────────────────────── 更新 ─────────────────────────
    const val UPDATE_CHECKING = "正在对比版本…"
    const val UPDATE_LATEST = "已是最新版本"
    const val UPDATE_NEW = "有新版本可用"
    const val UPDATE_APP_SYNC = "App 与模块同包发布, 刷模块时会一并更新"

    // ───────────────────────── 空态 / 加载 / 错误 ─────────────────────────
    const val EMPTY_RECORDS = "还没有记录。跑一局游戏, 数据就会从这里长出来。"
    const val EMPTY_APPS = "暂无应用画像。打开一个应用后它会自动登记。"
    const val EMPTY_LOGS = "日志是空的 —— 说明最近没有任何异常值得写。"
    const val LOADING = "读取中…"
    const val ERROR_READ = "读不到这项数据。多半是节点缺失或权限被收回, 刷新一次再看。"
    const val ERROR_WRITE = "写入被内核拒绝。当前档位保持不变, 不会把设备带到不可恢复的状态。"

    // ───────────────────────── 档位描述 ─────────────────────────
    fun modeBlurb(mode: String): String = when (mode) {
        "powersave"  -> "把上限压到够用为止, 屏幕亮着也不浪费一瓦。"
        "balance"    -> "日常默认。该升就升, 不该升就待在低频。"
        "performance"-> "放开上限, 代价是温度和电量的可见上升。"
        "fast"       -> "把响应放在第一位, 前台一有动作就抬频。"
        "game_heavy" -> "重载游戏: 三簇全开, 帧优先于一切。"
        "game_lite"  -> "轻载游戏: 只给够用的核, 别把整机烤热。"
        "video"      -> "视频 playback: 解码在前, 频率在后。"
        "social"     -> "刷信息流: 中簇兜底, 超大核不参与。"
        "reading"    -> "阅读与静态页面: 上限压低, 翻页才抬。"
        "music"      -> "息屏听歌: 只留能效核, 其余休眠。"
        else         -> "按当前策略执行。"
    }

    // ───────────────────────── 关于页 ─────────────────────────
    const val ABOUT_HERO_TITLE = "Kin · 让调度有呼吸感"
    const val ABOUT_HERO_SUB = "天玑 9300+ / 9400 适配 · 三簇八核 · 温度与功耗双闭环"
}
