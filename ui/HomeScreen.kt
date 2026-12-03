package ru.zipply.ios.ui

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import ru.zipply.ios.util.AppEntry
import ru.zipply.ios.util.Prefs
import ru.zipply.ios.util.launchApp
import ru.zipply.ios.util.loadApps
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val GlassShape = RoundedCornerShape(26.dp)
private val GlassBorder = RoundedCornerShape(26.dp)

private fun Modifier.glass(radius: Int = 26): Modifier {
    val shape = RoundedCornerShape(radius.dp)
    val base = if (Build.VERSION.SDK_INT >= 31) this.blur(18.dp) else this
    return base
        .background(Color.White.copy(alpha = 0.16f), shape)
        .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    ctx: Context,
    prefs: Prefs,
    onSettings: () -> Unit,
    onControlCenter: () -> Unit,
) {
    var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    val cols = prefs.cols.coerceIn(3, 6)
    val rows = prefs.rows.coerceIn(4, 8)
    var labels by remember { mutableStateOf(prefs.labels) }
    var dock by remember { mutableStateOf(prefs.dock) }
    var query by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<AppEntry?>(null) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000)
        }
    }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) {
            runCatching { loadApps(ctx, ctx.packageName) }.getOrDefault(emptyList())
        }
        if (dock.isEmpty()) {
            dock = apps.take(4).map { it.pkg }.toSet()
            prefs.dock = dock
        }
    }

    val wallpaper: ImageBitmap? = remember {
        runCatching {
            val d = WallpaperManager.getInstance(ctx).drawable ?: return@runCatching null
            val bmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
            d.setBounds(0, 0, 1080, 1920)
            d.draw(Canvas(bmp))
            bmp.asImageBitmap()
        }.getOrNull()
    }

    val perPage = (cols * rows).coerceAtLeast(1)
    val filtered = if (query.isBlank()) apps else apps.filter { it.label.contains(query, true) }
    val pages = filtered.chunked(perPage).ifEmpty { listOf(emptyList()) }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val dockApps = apps.filter { it.pkg in dock }.take(4)

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        wallpaper?.let {
            Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color.Black.copy(0.45f), Color.Transparent, Color.Black.copy(0.55f))
                )
            )
        )

        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Icon(Icons.Filled.SignalWifi4Bar, null, tint = Color.White, modifier = Modifier.size(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.BatteryFull, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(14.dp))
                    Icon(
                        Icons.Filled.Tune, null, tint = Color.White,
                        modifier = Modifier.size(22.dp).clickable { onControlCenter() }
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                now.format(DateTimeFormatter.ofPattern("HH:mm")),
                color = Color.White, fontSize = 62.sp, fontWeight = FontWeight.Light
            )
            Text(
                now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru")))
                    .replaceFirstChar { it.uppercase() },
                color = Color.White.copy(0.8f), fontSize = 14.sp
            )

            Spacer(Modifier.height(12.dp))

            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
                Column(Modifier.fillMaxSize().padding(top = 8.dp)) {
                    repeat(rows) { r ->
                        Row(
                            Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            repeat(cols) { c ->
                                val app = pages[page].getOrNull(r * cols + c)
                                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    if (app != null) {
                                        AppTile(
                                            entry = app,
                                            showLabel = labels,
                                            onClick = { launchApp(ctx, app.pkg) },
                                            onLongClick = { selected = app }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(pages.size) { i ->
                    Box(
                        Modifier.padding(horizontal = 3.dp).size(7.dp).clip(CircleShape)
                            .background(
                                if (i == pagerState.currentPage) Color.White
                                else Color.White.copy(0.4f)
                            )
                    )
                }
            }

            Box(
                Modifier.fillMaxWidth().height(38.dp).glass(19).clickable { searchOpen = true },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Search, null, tint = Color.White.copy(0.85f), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Поиск", color = Color.White.copy(0.85f), fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth().glass(28).padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                dockApps.forEach { app ->
                    AppTile(app, showLabel = false, onClick = { launchApp(ctx, app.pkg) }, onLongClick = { selected = app })
                }
            }
            Spacer(Modifier.height(16.dp).navigationBarsPadding())
        }

        if (searchOpen) {
            SearchSheet(query, { query = it }, filtered,
                onPick = { app ->
                    searchOpen = false; query = ""; launchApp(ctx, app.pkg)
                },
                onClose = {
                    searchOpen = false; query = ""
                }
            )
        }

        selected?.let { app ->
            AppMenu(
                app = app,
                inDock = app.pkg in dock,
                onDismiss = { selected = null },
                onOpen = { selected = null; launchApp(ctx, app.pkg) },
                onInfo = {
                    selected = null
                    runCatching {
                        ctx.startActivity(
                            android.content.Intent(
                                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                android.net.Uri.parse("package:${app.pkg}")
                            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                },
                onDock = {
                    dock = if (app.pkg in dock) dock - app.pkg else (dock + app.pkg).take(4).toSet()
                    prefs.dock = dock
                    selected = null
                },
                onLabels = {
                    labels = !labels
                    prefs.labels = labels
                    selected = null
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppTile(entry: AppEntry, showLabel: Boolean, onClick: () -> Unit, onLongClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(72.dp).combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Image(
            bitmap = entry.icon,
            contentDescription = entry.label,
            modifier = Modifier.size(58.dp).clip(RoundedCornerShape(14.dp))
        )
        if (showLabel) {
            Text(
                entry.label, color = Color.White, fontSize = 11.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun AppMenu(
    app: AppEntry, inDock: Boolean,
    onDismiss: () -> Unit, onOpen: () -> Unit, onInfo: () -> Unit,
    onDock: () -> Unit, onLabels: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(app.label) },
        text = {
            Column {
                TextButton(onOpen) { Text("Открыть") }
                TextButton(onInfo) { Text("О приложении") }
                TextButton(onDock) { Text(if (inDock) "Убрать из дока" else "Добавить в док") }
                TextButton(onLabels) { Text("Переключить подписи") }
            }
        },
        confirmButton = { TextButton(onDismiss) { Text("Закрыть") } }
    )
}

@Composable
private fun SearchSheet(
    query: String, onQuery: (String) -> Unit,
    results: List<AppEntry>, onPick: (AppEntry) -> Unit, onClose: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(0.75f)).clickable(onClick = onClose)) {
        Column(Modifier.fillMaxSize().padding(20.dp).statusBarsPadding()) {
            OutlinedTextField(
                value = query, onValueChange = onQuery,
                placeholder = { Text("Поиск приложений") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            LazyColumn {
                items(results.size) { i ->
                    val app = results[i]
                    Row(
                        Modifier.fillMaxWidth().clickable { onPick(app) }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(app.icon, null, Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)))
                        Spacer(Modifier.width(12.dp))
                        Text(app.label, color = Color.White)
                    }
                }
            }
        }
    }
}
