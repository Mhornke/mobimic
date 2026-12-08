package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.Borda
import com.example.myapplication.ui.theme.Branco
import com.example.myapplication.ui.theme.Cartao
import com.example.myapplication.ui.theme.CinzaClaro
import com.example.myapplication.ui.theme.Primario
import com.example.myapplication.ui.theme.PrimarioClaro

@Composable
fun MicCam(
    modifier: Modifier = Modifier
) {



        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 100.dp,),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // 1. ÁREA DE PREVIEW DA CÂMERA (simula o visor de vídeo)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.55f)
                    .background(color = Cartao, shape = RoundedCornerShape(20.dp))
                    .border(
                        width = 1.dp,
                        color = Borda.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.cam),
                        contentDescription = null,
                        tint = PrimarioClaro.copy(alpha = 0.7f),
                        modifier = Modifier.size(56.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Badge "Em breve"
                    Box(
                        modifier = Modifier
                            .background(
                                color = Primario.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = Primario.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Em breve",
                            color = PrimarioClaro,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Modo Webcam + Mic",
                        color = Branco,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "O preview de vídeo e os controles de câmera vão aparecer aqui.",
                        color = CinzaClaro,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 2. CONTROLES FUTUROS (opacidade reduzida para indicar que ainda não está ativo)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.15f)
                    .alpha(0.45f), // TODO: remover quando ativar a feature
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // TODO: você pode extrair esses 3 cards para um @Composable menor (ex: CamOptionCard)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Cartao, RoundedCornerShape(14.dp))
                        .border(1.dp, Borda.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "1080p", color = Branco, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Cartao, RoundedCornerShape(14.dp))
                        .border(1.dp, Borda.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "30 FPS", color = Branco, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Cartao, RoundedCornerShape(14.dp))
                        .border(1.dp, Borda.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Frontal", color = Branco, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            // 3. ESPAÇO PARA BOTÃO DE INICIAR TRANSMISSÃO (futuro)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.10f)
                    .alpha(0.4f),
                contentAlignment = Alignment.Center
            ) {
                // TODO: botão desabilitado ou aviso de status
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Cartao, RoundedCornerShape(16.dp))
                        .border(1.dp, Borda.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(vertical = 30.dp, horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Recurso em desenvolvimento",
                        color = CinzaClaro,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

    }

}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MicCamPreview() {
    MicCam()
}