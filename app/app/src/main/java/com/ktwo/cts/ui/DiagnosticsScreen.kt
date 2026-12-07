package com.ktwo.cts.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ktwo.cts.R
import com.ktwo.cts.root.RootShell
import com.ktwo.cts.updater.BetaReporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticsScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var rooted by remember { mutableStateOf<Boolean?>(null) }
    var module by remember { mutableStateOf<Boolean?>(null) }
    var daemon by remember { mutableStateOf<Boolean?>(null) }
    var tempOk by remember { mutableStateOf<Boolean?>(null) }
    var tempCount by remember { mutableStateOf(0) }
    var report by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    fun check() = scope.launch {
        val r = withContext(Dispatchers.IO) {
            val root = RootShell.isRooted()
            val mod = RootShell.moduleInstalled()
            // 守护是否在线: 只看 pidof 结果(只读, 绝不碰进程)
            val dm = runCatching { RootShell.exec("pidof Kinetic").trim().isNotEmpty() }.getOrDefault(false)
            // 温度通道: 统计 /sys/class/thermal 里名字带 cpu 的 zone 数(天玑要 >= 8 才算齐)
            val tn = runCatching {
                RootShell.exec("cat /sys/class/thermal/thermal_zone*/type 2>/dev/null | grep -c cpu")
                    .trim().toIntOrNull() ?: 0
            }.getOrDefault(0)
            listOf(root, mod, dm, tn >= 8, tn)
        }
        rooted = r[0] as Boolean; module = r[1] as Boolean
        daemon = r[2] as Boolean; tempOk = r[3] as Boolean; tempCount = r[4] as Int
    }
    LaunchedEffect(Unit) { check() }

    Scaffold(containerColor = Color.Transparent, topBar = {
        TopAppBar(
            title = { Text(Voice.DIAG_TITLE) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "返回") } },
        )
    }) { inner ->
        Column(
            Modifier.fillMaxSize().padding(inner).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 顶部大图: 等比裁剪(不拉伸), 标题压在图上
            Box {
                KinHero(R.drawable.kin_hero_tech, ratio = 2.9f, scrim = 0.34f)
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text(
                        Voice.DIAG_TITLE,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        Voice.DIAG_INTRO,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                    )
                }
            }

            DiagnosticCard(Voice.DIAG_ITEM_ROOT, rooted, Voice.DIAG_ITEM_ROOT_DESC)
            DiagnosticCard(Voice.DIAG_ITEM_MODULE, module, Voice.DIAG_ITEM_MODULE_DESC)
            DiagnosticCard(Voice.DIAG_ITEM_DAEMON, daemon, Voice.DIAG_ITEM_DAEMON_DESC)
            DiagnosticCard(
                Voice.DIAG_ITEM_TEMP, tempOk,
                if (tempCount > 0) "${Voice.DIAG_ITEM_TEMP_DESC} · 已识别 $tempCount 路" else Voice.DIAG_ITEM_TEMP_DESC,
            )

            if (rooted == false) HintText(Voice.DIAG_NOT_ROOT)
            if (module == false) HintText(Voice.DIAG_NO_MODULE)
            if (daemon == false && module == true) HintText(Voice.DIAG_NO_DAEMON)
            if (rooted == true && module == true && daemon == true && tempOk == true) HintText(Voice.DIAG_ALL_OK)

            Button(onClick = { check() }, modifier = Modifier.fillMaxWidth()) { Text(Voice.DIAG_RETEST) }
            HorizontalDivider()
            Text("真机采样", fontWeight = FontWeight.SemiBold)
            Text(
                "生成脱敏的只读设备能力报告, 再决定是否上传。它只包含节点存在性与频点表, 不含任何个人信息。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = {
                busy = true; message = ""
                scope.launch {
                    report = withContext(Dispatchers.IO) { RootShell.runDeviceValidation() }
                    busy = false
                }
            }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text(if (busy) Voice.LOADING else "运行采样")
            }
            if (report.isNotBlank()) {
                Text(report, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = {
                    busy = true
                    scope.launch {
                        val result = BetaReporter.uploadValidationReport()
                        message = result.message; busy = false
                    }
                }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (busy) "上传中…" else "上传采样数据")
                }
            }
            if (message.isNotBlank()) {
                Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun HintText(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun DiagnosticCard(title: String, ok: Boolean?, description: String) {
    val icon = when (ok) {
        true -> Icons.Outlined.CheckCircle
        false -> Icons.Outlined.ErrorOutline
        null -> Icons.Outlined.Info
    }
    val tint = when (ok) {
        true -> MaterialTheme.colorScheme.primary
        false -> MaterialTheme.colorScheme.error
        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val badge = when (ok) { true -> Voice.DIAG_OK; false -> Voice.DIAG_FAIL; null -> Voice.DIAG_UNKNOWN }
    TonalCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = tint)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(badge, style = MaterialTheme.typography.labelMedium, color = tint)
        }
    }
}
