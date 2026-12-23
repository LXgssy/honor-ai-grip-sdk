package sample

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.themekit.grip.SmartGripController

@Composable
fun GripSample() {
    val context = LocalContext.current
    val grip = remember { SmartGripController(context) }
    DisposableEffect(grip) {
        grip.start()
        onDispose { grip.stop() }
    }

    // 在 Composable 中直接读取状态即可触发重组：
    val code = grip.gripCode
    val support = grip.supportState
    val label = grip.gripLabel(code)
    val supportText = grip.supportLabel()
    // 侧边栏位置：code == 2 时靠右，否则靠左（code == 3 可自行按双手策略处理）
    // val onRight = code == 2

    // UI 中使用 label / supportText / grip.error
}