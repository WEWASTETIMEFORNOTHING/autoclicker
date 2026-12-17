package com.minimal.autoclicker
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
class MainActivity : ComponentActivity() {
override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState)
enableEdgeToEdge()
setContent {
MinimalClickerTheme {
AutoClickerScreen()
}
}
}
}
@Composable
fun MinimalClickerTheme(content: @Composable () -> Unit) {
val darkTheme = isSystemInDarkTheme()
val context = LocalContext.current
val colorScheme = when {
Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}
darkTheme -> darkColorScheme()
else -> lightColorScheme()
}
MaterialTheme(colorScheme = colorScheme, content = content)
}
@Composable
fun AutoClickerScreen() {
val context = LocalContext.current
val lifecycleOwner = LocalLifecycleOwner.current
val state by ClickerState.state.collectAsState()
var hasOverlayPermission by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
val allReady = state.isServiceConnected && hasOverlayPermission
DisposableEffect(lifecycleOwner) {
val observer = LifecycleEventObserver { _, event ->
if (event == Lifecycle.Event.ON_RESUME) {
hasOverlayPermission = Settings.canDrawOverlays(context)
}
}
lifecycleOwner.lifecycle.addObserver(observer)
onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
}
Scaffold { innerPadding ->
Column(
modifier = Modifier
.fillMaxSize()
.padding(innerPadding)
.verticalScroll(rememberScrollState())
.padding(horizontal = 20.dp, vertical = 16.dp),
verticalArrangement = Arrangement.spacedBy(16.dp)
) {
Text(
text = "AutoClicker",
style = MaterialTheme.typography.headlineMedium,
fontWeight = FontWeight.SemiBold
)
Spacer(modifier = Modifier.height(4.dp))
Card(
shape = RoundedCornerShape(24.dp),
colors = CardDefaults.cardColors(
containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
)
) {
Row(
modifier = Modifier
.fillMaxWidth()
.padding(20.dp),
verticalAlignment = Alignment.CenterVertically,
horizontalArrangement = Arrangement.SpaceBetween
) {
Row(
verticalAlignment = Alignment.CenterVertically,
horizontalArrangement = Arrangement.spacedBy(12.dp)
) {
Icon(
imageVector = if (allReady) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
contentDescription = null,
tint = if (allReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
modifier = Modifier.size(28.dp)
)
Column {
Text(
text = if (allReady) "Готов к работе" else "Нужны разрешения",
style = MaterialTheme.typography.titleMedium,
fontWeight = FontWeight.Medium
)
Text(
text = if (state.isOverlayVisible) "Панель активна поверх окон" else "Включите плавающую панель",
style = MaterialTheme.typography.bodySmall,
color = MaterialTheme.colorScheme.onSurfaceVariant
)
}
}
Switch(
checked = state.isOverlayVisible,
enabled = allReady,
onCheckedChange = { enable ->
if (enable) AutoClickerService.instance?.showOverlay()
else AutoClickerService.instance?.hideOverlay()
}
)
}
}
AnimatedVisibility(visible = !allReady) {
Card(
shape = RoundedCornerShape(20.dp),
colors = CardDefaults.cardColors(
containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
)
) {
Column(
modifier = Modifier.padding(16.dp),
verticalArrangement = Arrangement.spacedBy(12.dp)
) {
Text(
text = "Шаг 1: Выдайте разрешения",
style = MaterialTheme.typography.titleSmall,
fontWeight = FontWeight.SemiBold
)
if (!hasOverlayPermission) {
FilledTonalButton(
onClick = {
val intent = Intent(
Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
Uri.parse("package:${context.packageName}")
)
context.startActivity(intent)
},
modifier = Modifier.fillMaxWidth(),
shape = RoundedCornerShape(16.dp)
) {
Icon(Icons.Outlined.Layers, contentDescription = null)
Spacer(Modifier.width(8.dp))
Text("Разрешить поверх других окон")
}
}
if (!state.isServiceConnected) {
Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
Button(
onClick = {
context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
},
modifier = Modifier.fillMaxWidth(),
shape = RoundedCornerShape(16.dp)
) {
Icon(Icons.Outlined.AccessibilityNew, contentDescription = null)
Spacer(Modifier.width(8.dp))
Text("Включить в спецвозможностях")
}
Text(
text = "Подсказка: в открывшемся списке найдите «Установленные приложения» → «AutoClicker» → включите тумблер.",
style = MaterialTheme.typography.bodySmall,
color = MaterialTheme.colorScheme.onSurfaceVariant
)
}
}
}
}
}
Card(
shape = RoundedCornerShape(20.dp),
colors = CardDefaults.cardColors(
containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
)
) {
Column(
modifier = Modifier.padding(20.dp),
verticalArrangement = Arrangement.spacedBy(12.dp)
) {
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Text(
text = "Интервал клика",
style = MaterialTheme.typography.titleMedium,
fontWeight = FontWeight.Medium
)
Text(
text = "${state.intervalMs} мс",
style = MaterialTheme.typography.titleMedium,
color = MaterialTheme.colorScheme.primary,
fontWeight = FontWeight.SemiBold
)
}
Slider(
value = state.intervalMs.toFloat(),
onValueChange = { value ->
ClickerState.update { it.copy(intervalMs = value.toLong()) }
},
valueRange = 10f..10000f
)
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween
) {
Text("10 мс", style = MaterialTheme.typography.labelSmall)
Text("10 000 мс", style = MaterialTheme.typography.labelSmall)
}
}
}
Card(
shape = RoundedCornerShape(20.dp),
colors = CardDefaults.cardColors(
containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
)
) {
Column(
modifier = Modifier.padding(20.dp),
verticalArrangement = Arrangement.spacedBy(12.dp)
) {
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
Column {
Text(
text = "Бесконечные клики",
style = MaterialTheme.typography.titleMedium,
fontWeight = FontWeight.Medium
)
Text(
text = "Выполнено: ${state.performedClicks}",
style = MaterialTheme.typography.bodySmall,
color = MaterialTheme.colorScheme.onSurfaceVariant
)
}
Row(verticalAlignment = Alignment.CenterVertically) {
IconButton(onClick = { ClickerState.resetCounter() }) {
Icon(Icons.Outlined.Refresh, contentDescription = "Сбросить счётчик")
}
Switch(
checked = state.isInfinite,
onCheckedChange = { inf ->
ClickerState.update { it.copy(isInfinite = inf) }
}
)
}
}
AnimatedVisibility(visible = !state.isInfinite) {
var text by remember(state.maxClicks) { mutableStateOf(state.maxClicks.toString()) }
OutlinedTextField(
value = text,
onValueChange = { input ->
val filtered = input.filter { it.isDigit() }
text = filtered
filtered.toIntOrNull()?.takeIf { it > 0 }?.let { limit ->
ClickerState.update { it.copy(maxClicks = limit) }
}
},
label = { Text("Количество кликов") },
keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
singleLine = true,
shape = RoundedCornerShape(16.dp),
modifier = Modifier.fillMaxWidth()
)
}
}
}
Button(
onClick = {
if (state.isOverlayVisible) AutoClickerService.instance?.hideOverlay()
else AutoClickerService.instance?.showOverlay()
},
enabled = allReady,
shape = RoundedCornerShape(20.dp),
modifier = Modifier
.fillMaxWidth()
.height(54.dp),
colors = ButtonDefaults.buttonColors(
containerColor = if (state.isOverlayVisible) MaterialTheme.colorScheme.error
else MaterialTheme.colorScheme.primary
)
) {
Text(
text = if (state.isOverlayVisible) "Скрыть панель управления" else "Показать панель управления",
style = MaterialTheme.typography.titleMedium
)
}
}
}
}
