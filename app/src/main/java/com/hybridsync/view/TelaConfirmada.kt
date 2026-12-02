package com.hybridsync.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hybridsync.connected.ESCRITORIO_PADRAO
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun diaDaSemanaConfirmada(data: LocalDate): String =
    data.format(DateTimeFormatter.ofPattern("EEEE", Locale.forLanguageTag("pt-BR"))).substringBefore("-")

@Composable
fun TelaConfirmada(app: AppState, nav: Navegador, data: LocalDate, mesa: String, alterada: Boolean) {
    app.usuario ?: return
    BackHandler(true) { nav.voltarAoCalendario() }
    BarraStatus(iconesClaros = true)

    var colegas by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(data) {
        colegas = app.presencas.listarPresentes(data, null, "").size
    }

    Column(Modifier.fillMaxSize().background(Cores.Fundo)) {

        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(Cores.Primaria)
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 40.dp, bottom = 72.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Box(
                Modifier.size(84.dp).clip(CircleShape).background(Cores.VerdeClaro),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Check, contentDescription = null, tint = Cores.Verde, modifier = Modifier.size(44.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (alterada) "Reserva alterada!" else "Reserva confirmada!",
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                Text(
                    "Mesa $mesa para ${diaDaSemanaConfirmada(data)}.",
                    fontSize = 16.sp,
                    color = Cores.TextoSobrePrimaria,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Column(
            Modifier.weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Cartao(modifier = Modifier.offset(y = (-40).dp), espacamento = 0) {
                LinhaResumoConfirmada("Data", "${diaDaSemanaConfirmada(data).replaceFirstChar { it.uppercase() }}, ${dataCompleta(data)}", divisor = true)
                LinhaResumoConfirmada("Mesa", mesa, divisor = true)
                LinhaResumoConfirmada("Escritório", ESCRITORIO_PADRAO, divisor = true)
                LinhaResumoConfirmada("Colegas no dia", colegas?.let { "$it pessoas" } ?: "...", divisor = false)
            }

            Row(
                Modifier.fillMaxWidth()
                    .background(Cores.PrimariaSuave, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = Cores.PrimariaEscura, modifier = Modifier.size(20.dp))
                Text(
                    "Sua presença neste dia também foi marcada.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Cores.PrimariaEscura,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.weight(1f))

            BotaoPrimario("Voltar ao calendário", onClick = { nav.voltarAoCalendario() })
            BotaoSecundario("Ver minhas reservas", onClick = { nav.irAba(Tela.MinhasReservas) })
        }
    }
}

@Composable
private fun LinhaResumoConfirmada(rotulo: String, valor: String, divisor: Boolean) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(rotulo, fontSize = 14.sp, color = Cores.TextoSuave)
            Text(valor, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Cores.Texto)
        }
        if (divisor) Box(Modifier.fillMaxWidth().height(1.dp).background(Cores.Divisor))
    }
}
