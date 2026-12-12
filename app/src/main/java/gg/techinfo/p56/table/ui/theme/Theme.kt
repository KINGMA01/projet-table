package gg.techinfo.p56.table.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Terracotta = Color(0xFFB85C38)
private val Sauge = Color(0xFF3D6B58)
private val Creme = Color(0xFFFBF6F1)
private val Encre = Color(0xFF2C2416)

private val Couleurs = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    secondary = Sauge,
    onSecondary = Color.White,
    background = Creme,
    surface = Color.White,
    onBackground = Encre,
    onSurface = Encre
)

private val Typo = Typography(
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 20.sp)
)

@Composable
fun TableTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Couleurs, typography = Typo, content = content)
}
