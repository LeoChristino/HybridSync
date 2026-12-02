package com.hybridsync.view

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object Cores {
    val Primaria = Color(0xFF4B4780)
    val PrimariaMedia = Color(0xFF6A66A0)
    val PrimariaEscura = Color(0xFF3A3668)
    val PrimariaSuave = Color(0xFFECEAF8)
    val Menta = Color(0xFF9FE3E0)
    val TextoSobrePrimaria = Color(0xFFE4E2F5)
    val FaixaSobrePrimaria = Color(0xFF6A66A0)

    val Fundo = Color(0xFFF6F5FB)
    val Cartao = Color(0xFFFFFFFF)
    val Texto = Color(0xFF1B1A33)
    val TextoMedio = Color(0xFF3A385A)
    val TextoSuave = Color(0xFF5E5C7A)
    val Borda = Color(0xFFE6E4F1)
    val BordaCampo = Color(0xFFD9D6EA)
    val Divisor = Color(0xFFEEEDF6)
    val Desabilitado = Color(0xFFA3A1BC)
    val Segmento = Color(0xFFE8E6F4)

    val Verde = Color(0xFF1B7A4B)
    val VerdeEscuro = Color(0xFF14583A)
    val VerdeClaro = Color(0xFFE2F4EA)
    val Vermelho = Color(0xFFB3261E)
    val VermelhoEscuro = Color(0xFF8C1D18)
    val VermelhoClaro = Color(0xFFFCEBEA)
    val VermelhoBorda = Color(0xFFE8B4B0)
    val Amarelo = Color(0xFFC98A00)
    val AmareloEscuro = Color(0xFF6B4600)
    val AmareloClaro = Color(0xFFFFF3D6)
}

@Composable
fun TemaHybridSync(conteudo: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Cores.Primaria,
            onPrimary = Color.White,
            primaryContainer = Cores.PrimariaSuave,
            onPrimaryContainer = Cores.Primaria,
            secondaryContainer = Cores.PrimariaSuave,
            onSecondaryContainer = Cores.Primaria,
            background = Cores.Fundo,
            onBackground = Cores.Texto,
            surface = Cores.Cartao,
            onSurface = Cores.Texto,
            surfaceVariant = Cores.PrimariaSuave,
            onSurfaceVariant = Cores.TextoSuave,
            surfaceContainer = Cores.Cartao,
            surfaceContainerHigh = Cores.Cartao,
            surfaceContainerHighest = Cores.Cartao,
            outline = Cores.BordaCampo,
            error = Cores.Vermelho,
        ),
        content = conteudo,
    )
}
