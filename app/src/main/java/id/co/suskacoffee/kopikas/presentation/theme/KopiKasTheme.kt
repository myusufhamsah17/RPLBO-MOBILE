package id.co.suskacoffee.kopikas.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val PrimaryTeal = Color(0xFF0E91A3)
val LightTeal = Color(0xFF26B8B8)
val DarkTeal = Color(0xFF0B6C7E)

val HeaderGradient = Brush.horizontalGradient(
    colors = listOf(DarkTeal, Color(0xFF0D8295), PrimaryTeal, LightTeal)
)
val MainGradient = Brush.horizontalGradient(
    colors = listOf(DarkTeal, Color(0xFF0D8295), PrimaryTeal, LightTeal)
)

val BackgroundLight = Color(0xFFF2F7F8)
val CardWhite = Color(0xFFFFFFFF)

val TextDeepBlue = Color(0xFF213F50)
val TextLightGray = Color(0xFF536B75)

val LabelDemoBg = Color(0xFFEAE4F7)
val LabelDemoText = Color(0xFF75649B)
val LabelSuccessBg = Color(0xFFDDF2EB)
val LabelSuccessText = Color(0xFF147C6C)
val LabelInfoBg = Color(0xFFE4F1F7)
val LabelInfoText = Color(0xFF137990)
val WarningBg = Color(0xFFFFF3E2)
val WarningText = Color(0xFFA56623)

val KopiKasTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 48.sp, color = TextDeepBlue),
    headlineLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = TextDeepBlue),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextDeepBlue),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextDeepBlue),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = TextDeepBlue),
    bodyLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, color = TextDeepBlue),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, color = TextDeepBlue),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, color = TextLightGray),
    labelSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp)
)

val KopiKasShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun KopiKasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PrimaryTeal,
            onPrimary = Color.White,
            secondary = Color(0xFFE4F1F7),
            onSecondary = TextDeepBlue,
            tertiary = LightTeal,
            background = BackgroundLight,
            onBackground = TextDeepBlue,
            surface = CardWhite,
            onSurface = TextDeepBlue,
            surfaceVariant = Color(0xFFE8F2F5),
            onSurfaceVariant = TextLightGray,
            outline = Color(0xFFDCE8EB),
            error = Color(0xFFB54747)
        ),
        typography = KopiKasTypography,
        shapes = KopiKasShapes,
        content = content
    )
}
