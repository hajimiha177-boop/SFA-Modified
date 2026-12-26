package io.nekohasekai.sfa.compose.screen.dashboard

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sfa.compose.model.Group
import io.nekohasekai.sfa.compose.model.GroupItem
import io.nekohasekai.sfa.compose.screen.dashboard.groups.GroupsViewModel
import io.nekohasekai.sfa.constant.Status

private val CockpitBackground = Color(0xFF07131D)
private val CockpitPanel = Color(0xFF0D1D29)
private val CockpitWell = Color(0xFF102735)
private val CockpitLine = Color(0xFF274454)
private val CockpitCyan = Color(0xFF54D8F0)
private val CockpitGreen = Color(0xFF68E2AE)
private val CockpitAmber = Color(0xFFFFC66E)
private val CockpitMuted = Color(0xFF8DA8B7)
private val CockpitText = Color(0xFFE7F3F7)

@Composable
fun CockpitDashboard(
    serviceStatus: Status,
    dashboardState: DashboardUiState,
    onToggleService: () -> Unit,
    onModeSelected: (String) -> Unit,
    groupsViewModel: GroupsViewModel,
    serviceControlEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val groupState by groupsViewModel.uiState.collectAsState()
    LaunchedEffect(serviceStatus) {
        groupsViewModel.updateServiceStatus(serviceStatus)
    }

    val selectorGroup = groupState.groups.firstOrNull { it.selectable && it.items.isNotEmpty() }
    val selectedNode = selectorGroup?.items?.firstOrNull { it.tag == selectorGroup.selected }
    val options = listOf(
        CockpitModeOption("直连", "DIRECT", findClashMode(dashboardState.clashModes, "direct")),
        CockpitModeOption("规则", "RULE", findClashMode(dashboardState.clashModes, "rule")),
        CockpitModeOption("全局", "GLOBAL", findClashMode(dashboardState.clashModes, "global")),
    ).map { it.copy(mode = if (dashboardState.clashModeVisible) it.mode else null) }
    val active = serviceStatus == Status.Started || serviceStatus == Status.Starting || serviceStatus == Status.Stopping

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CockpitBackground,
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, CockpitLine),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            NetworkEnvironmentHeader()

            Row(
                modifier = Modifier.fillMaxWidth().height(284.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NodeSelectorRail(
                    group = selectorGroup,
                    onSelect = { item -> selectorGroup?.let { groupsViewModel.selectGroupItem(it.tag, item.tag) } },
                    modifier = Modifier.width(78.dp).fillMaxHeight(),
                )

                ModeInstrument(
                    options = options,
                    selectedMode = dashboardState.selectedClashMode,
                    onModeSelected = onModeSelected,
                    hasModeConfig = dashboardState.clashModeVisible,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )

                StartControlRail(
                    active = active,
                    status = serviceStatus,
                    enabled = serviceControlEnabled && serviceStatus != Status.Stopping,
                    onClick = onToggleService,
                    modifier = Modifier.width(60.dp).fillMaxHeight(),
                )
            }

            LatencyReadout(
                node = selectedNode,
                selectorGroup = selectorGroup,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun NetworkEnvironmentHeader() {
    val context = LocalContext.current
    val label = rememberNetworkEnvironment(context)
    Surface(
        modifier = Modifier.fillMaxWidth().height(56.dp),
        color = CockpitPanel,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CockpitLine),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "网络环境",
                color = CockpitMuted,
                fontSize = 10.sp,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                color = CockpitCyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun NodeSelectorRail(
    group: Group?,
    onSelect: (GroupItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CockpitPanel)
            .border(1.dp, CockpitLine, RoundedCornerShape(18.dp))
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("节点", color = CockpitText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(
            text = group?.tag ?: "SELECT",
            color = CockpitMuted,
            fontSize = 8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        if (group == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("启动后\n读取节点", color = CockpitMuted, fontSize = 10.sp, lineHeight = 14.sp)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                group.items.forEach { item ->
                    val isSelected = item.tag == group.selected
                    Surface(
                        onClick = { onSelect(item) },
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        shape = RoundedCornerShape(11.dp),
                        color = if (isSelected) Color(0xFF164251) else CockpitWell,
                        border = BorderStroke(1.dp, if (isSelected) CockpitCyan.copy(alpha = 0.75f) else CockpitLine.copy(alpha = 0.8f)),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 3.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = item.tag,
                                color = if (isSelected) CockpitCyan else CockpitText,
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeInstrument(
    options: List<CockpitModeOption>,
    selectedMode: String,
    onModeSelected: (String) -> Unit,
    hasModeConfig: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(CockpitPanel)
            .border(1.dp, CockpitLine, RoundedCornerShape(20.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("航路模式", color = CockpitText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("ROUTE CONTROL", color = CockpitMuted, fontSize = 8.sp, letterSpacing = 1.1.sp)
        Spacer(Modifier.height(14.dp))
        options.forEach { option ->
            val isSelected = option.mode != null && option.mode.equals(selectedMode, ignoreCase = true)
            Surface(
                onClick = { option.mode?.let(onModeSelected) },
                enabled = option.mode != null,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(15.dp),
                color = when {
                    isSelected -> Color(0xFF123F4D)
                    option.mode == null -> Color(0xFF0A1720)
                    else -> CockpitWell
                },
                border = BorderStroke(
                    1.dp,
                    when {
                        isSelected -> CockpitCyan
                        option.mode == null -> CockpitLine.copy(alpha = 0.55f)
                        else -> CockpitLine
                    },
                ),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            option.label,
                            color = if (isSelected) CockpitCyan else if (option.mode == null) CockpitMuted else CockpitText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(option.instrument, color = CockpitMuted, fontSize = 7.sp, letterSpacing = 0.7.sp)
                    }
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) CockpitGreen else CockpitLine),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        Text(
            text = if (hasModeConfig) "仅启用配置支持项" else "当前配置未提供可切换模式",
            color = CockpitMuted,
            fontSize = 8.sp,
            lineHeight = 10.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun StartControlRail(
    active: Boolean,
    status: Status,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusText = when (status) {
        Status.Starting -> "启动中"
        Status.Started -> "运行中"
        Status.Stopping -> "停止中"
        else -> if (enabled) "待命" else "远端"
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(CockpitPanel)
            .border(1.dp, CockpitLine, RoundedCornerShape(22.dp))
            .padding(vertical = 10.dp, horizontal = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text("电源", color = CockpitMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = if (active) Color(0xFF3D2B23) else Color(0xFF123A35),
            border = BorderStroke(1.dp, if (active) CockpitAmber else CockpitGreen),
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (active) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = if (active) "停止代理" else "启动代理",
                    tint = if (active) CockpitAmber else CockpitGreen,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (active) "断开" else "启动", color = CockpitText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(statusText, color = if (active) CockpitAmber else CockpitGreen, fontSize = 8.sp)
        }
        Box(
            Modifier
                .width(22.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(if (active) CockpitAmber else CockpitGreen),
        )
    }
}

@Composable
private fun LatencyReadout(
    node: GroupItem?,
    selectorGroup: Group?,
    modifier: Modifier = Modifier,
) {
    val delay = node?.urlTestDelay?.takeIf { it > 0 }?.let { "$it ms" } ?: "— ms"
    Surface(
        modifier = modifier.height(48.dp),
        color = CockpitPanel,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CockpitLine),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("节点延迟", color = CockpitMuted, fontSize = 9.sp, letterSpacing = 0.8.sp)
                Text(
                    text = node?.tag ?: selectorGroup?.selected?.ifBlank { "当前节点" } ?: "尚无活动节点",
                    color = CockpitText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = delay,
                color = if ((node?.urlTestDelay ?: 0) > 0) CockpitGreen else CockpitAmber,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

private data class CockpitModeOption(val label: String, val instrument: String, val mode: String?)

private fun findClashMode(modes: List<String>, requested: String): String? = modes.firstOrNull { raw ->
    val normalized = raw.trim().lowercase()
    when (requested) {
        "direct" -> normalized in setOf("direct", "直连", "direct mode")
        "rule" -> normalized in setOf("rule", "rules", "规则", "规则模式")
        "global" -> normalized in setOf("global", "全局", "global mode")
        else -> false
    }
}

@Composable
private fun rememberNetworkEnvironment(context: Context): String {
    var label by remember { mutableStateOf("正在检测网络…") }
    val manager = remember(context) {
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }

    fun refresh() {
        val candidates = runCatching {
            manager.allNetworks.mapNotNull { network -> manager.getNetworkCapabilities(network) }
        }.getOrDefault(emptyList())
        val physical = candidates
            .filter { !it.hasTransport(NetworkCapabilities.TRANSPORT_VPN) }
            .sortedBy {
                when {
                    it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> 0
                    it.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> 1
                    it.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> 2
                    else -> 3
                }
            }
            .firstOrNull()
        val capabilities = physical ?: runCatching { manager.activeNetwork?.let { manager.getNetworkCapabilities(it) } }.getOrNull()
        label = when {
            capabilities == null -> "未连接网络"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN 隧道已连接"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi · ${if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "网络可用" else "已连接"}"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "移动网络 · ${if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "网络可用" else "已连接"}"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "以太网 · 已连接"
            else -> "其他网络 · 已连接"
        }
    }

    DisposableEffect(manager) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) = refresh()
            override fun onLost(network: android.net.Network) = refresh()
            override fun onCapabilitiesChanged(network: android.net.Network, networkCapabilities: NetworkCapabilities) = refresh()
        }
        refresh()
        runCatching { manager.registerDefaultNetworkCallback(callback) }
        onDispose { runCatching { manager.unregisterNetworkCallback(callback) } }
    }
    return label
}
