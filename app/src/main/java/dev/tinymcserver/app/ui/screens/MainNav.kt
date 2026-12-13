package dev.tinymcserver.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import dev.tinymcserver.app.core.i18n.I18n
import dev.tinymcserver.app.core.i18n.t
import dev.tinymcserver.app.ui.AppViewModel

private data class Tab(val route: String, val zh: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("list", "主页", Icons.Filled.Home),
    Tab("pick/console", "控制", Icons.Filled.Terminal),
    Tab("create", "添加", Icons.Filled.AddCircle),
    Tab("pick/files", "文件", Icons.Filled.Folder),
    Tab("account", "账号", Icons.Filled.Person),
)

private val topRoutes = setOf("list", "pick/{target}", "create", "account")

@Composable
fun MainBottomBar(nav: NavController) {
    I18n.revision
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: return
    if (route !in topRoutes) return
    val target = entry?.arguments?.getString("target")
    val current = if (route == "pick/{target}") "pick/$target" else route
    NavigationBar {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = current == tab.route,
                onClick = {
                    if (current != tab.route) nav.navigate(tab.route) {
                        popUpTo("list") { saveState = false }
                        launchSingleTop = true
                    }
                },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(arLabel(tab.zh)) },
            )
        }
    }
}

private fun arLabel(zh: String): String = when (I18n.current.code) {
    "ar" -> when (zh) {
        "主页" -> "الرئيسية"; "控制" -> "التحكم"; "添加" -> "إضافة"; "文件" -> "الملفات"; else -> "الحساب"
    }
    "en" -> when (zh) {
        "主页" -> "Home"; "控制" -> "Control"; "添加" -> "Add"; "文件" -> "Files"; else -> "Account"
    }
    else -> t(zh)
}

/** يعرض قائمة السيرفرات لاختيار واحد ثم يفتح الكونسول أو الملفات. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstancePickerScreen(vm: AppViewModel, nav: NavController, target: String) {
    val list by vm.instances.collectAsState()
    Scaffold(topBar = { TopAppBar(title = { Text(arLabel(if (target == "files") "文件" else "控制")) }) }) { pad ->
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text(if (I18n.current.code == "ar") "لا توجد سيرفرات بعد" else "No servers yet")
            }
        } else LazyColumn(Modifier.padding(pad)) {
            items(list, key = { it.id }) { inst ->
                ListItem(
                    headlineContent = { Text(inst.config.name) },
                    modifier = Modifier.clickable { nav.navigate("$target/${inst.id}") },
                )
                HorizontalDivider()
            }
        }
    }
}

/** قائمة الإضافة. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMenuScreen(nav: NavController) {
    val ar = I18n.current.code == "ar"
    Scaffold(topBar = { TopAppBar(title = { Text(if (ar) "إنشاء سيرفر" else "Create server") }) }) { pad ->
        Column(Modifier.padding(pad)) {
            ListItem(
                headlineContent = { Text(if (ar) "إعداد كامل" else "Full setup") },
                supportingContent = { Text(if (ar) "كل الخيارات: النوع، الإصدار، الرام، المنفذ…" else "All options: type, version, RAM, port…") },
                leadingContent = { Icon(Icons.Filled.Tune, null) },
                modifier = Modifier.clickable { nav.navigate("wizard") },
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text(if (ar) "الأنفاق (FRP)" else "Tunnels (FRP)") },
                leadingContent = { Icon(Icons.Filled.Public, null) },
                modifier = Modifier.clickable { nav.navigate("frp") },
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text(if (ar) "الإعدادات" else "Settings") },
                leadingContent = { Icon(Icons.Filled.Settings, null) },
                modifier = Modifier.clickable { nav.navigate("settings") },
            )
        }
    }
}

@Composable
fun AccountScreen() {
    Box(Modifier.fillMaxSize())
}
