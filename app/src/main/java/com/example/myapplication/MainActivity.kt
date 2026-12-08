package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import android.Manifest
import android.content.Context

import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.estimateAnimationDurationMillis
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface

import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import com.example.myapplication.ui.theme.Borda
import com.example.myapplication.ui.theme.Branco
import com.example.myapplication.ui.theme.Cartao
import com.example.myapplication.ui.theme.CartaoAlternativo
import com.example.myapplication.ui.theme.Cinza
import com.example.myapplication.ui.theme.CinzaClaro

import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.Primario
import com.example.myapplication.ui.theme.PrimarioClaro
import com.example.myapplication.ui.theme.Verde
import com.example.myapplication.ui.theme.Vermelho
import androidx.core.content.edit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Home()
                }
            }

        }
    }
}

@Composable
fun Header(isConnected: Boolean) {

    val status = if (isConnected) "Conectado" else "Desconectado"


    Row(
        modifier = Modifier
            .padding(14.dp)
            .fillMaxWidth()
            .statusBarsPadding(),

        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically


    ) {
        Text(
            text = "MobiMic",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .background(
                    color = Cartao,
                    shape = RoundedCornerShape(20.dp)
                )
                .border(
                    width = 1.dp,
                    color = Borda.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 13.dp, vertical = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(if (isConnected) Verde else Branco)
            )
            Text(
                text = status,
                color = Branco,
                fontSize = 12.sp

            )

        }


    }

}

@Composable
fun Home() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("MobiMic_pref", Context.MODE_PRIVATE) }


    var ipAddress by remember {mutableStateOf(prefs.getString("ip_pc", "") ?: "")}
    var isStreaming by remember { mutableStateOf(false) }
    var streamer by remember { mutableStateOf<MicStreamer?>(null) }
    var micLevel by remember { mutableStateOf(0f) }
    var latencyMs by remember { mutableStateOf<Long?>(null) }
    var isConnected by remember { mutableStateOf(false) }

    fun startStreaming() {
        streamer = MicStreamer(
            targetIp = ipAddress,
            onLevelChanged = { micLevel = it },
            onLatencyChanged = { latencyMs = it },
            onConnectionChanged = {isConnected = it}

        )
        isStreaming = true
        streamer?.start()
    }

    fun stopStreaming() {
        // Chame streamer?.stop(), zere `streamer = null`
        streamer?.stop()
        streamer = null
        micLevel = 0f
        isConnected = false
        latencyMs = null

        // e mude `isStreaming` para false

        isStreaming = false
    }


    // 3. Launcher de permissão do Android (abre o popup "Permitir gravar áudio?")
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startStreaming()
        }
    }


    var modoSelecionado by remember { mutableStateOf("mic") }
    Scaffold(

        containerColor = Color.Black,
        topBar = {
            Header(isConnected = isConnected)
        },

        bottomBar = {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 22.dp)
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center


            ) {
                Box(
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = Cinza.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(50.dp)
                        ).fillMaxWidth(0.95f)
                        .padding(5.dp)
                        .background(
                            Cartao,
                            shape = RoundedCornerShape(50.dp)

                        ),
                ) {
                    Menu(
                        modoAtual = modoSelecionado,
                        onSelecionadoModo = { modoSelecionado = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),


                        )
                }

            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)

        ) {
            if (modoSelecionado == "mic") {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    /* ----------------------------- CONTAINER DE IP -------------------------------------*/
                    Box(

                        modifier = Modifier
                            .fillMaxWidth()

                            .weight(0.15f),
                        contentAlignment = Alignment.Center
                    ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .background(
                                    color = CartaoAlternativo,
                                    shape = RoundedCornerShape(15.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = Borda.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(15.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 15.dp)
                                .fillMaxWidth(0.95f)

                        ) {

/* ICONE*/

                            Icon(
                                painter = painterResource(R.drawable.computador_pessoal),
                                contentDescription = null, tint = Primario,
                                modifier = Modifier.size(50.dp)
                            )
                            /*------------------------------------------------------------*/

                            Spacer(modifier = Modifier.height(10.dp))

                            Column(


                            ) {

                                Text(
                                    text = "IP do PC",
                                    color = PrimarioClaro
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                /* INPUT*/
                                BasicTextField(
                                    value = ipAddress,

                                    onValueChange = { novoValor ->
                                        ipAddress = novoValor
                                        prefs.edit { putString("ip_pc", novoValor) } },
                                    singleLine = true,

                                    textStyle = TextStyle(
                                        color = PrimarioClaro,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    ),

                                    cursorBrush = SolidColor(Primario),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp),
                                    decorationBox = { innerTextFild ->
                                        Box(
                                            contentAlignment = Alignment.CenterStart,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .border(
                                                    width = 1.dp,
                                                    color = Borda.copy(alpha = 0.3f),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .padding(horizontal = 10.dp)
                                        ) { innerTextFild() }
                                    }
                                    /* -------------------------------------------------------------------------------*/

                                )
                                /* -----------------------FINAL DO CONTAINER-----------------------------*/


                            }

                        }

                    }



                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.50f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier


                        ) {


                            val interactionSource = remember { MutableInteractionSource() }
                            val isProssed by interactionSource.collectIsPressedAsState()
                            val haptic = LocalHapticFeedback.current

                            val scale by animateFloatAsState(
                                targetValue = if (isProssed) 0.80f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),

                                )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(360.dp)

                                ) {
                                    val infiniteTransition =
                                        rememberInfiniteTransition(label = "ola")
                                    val passo = 500
                                    val duracaoTotal = passo * 5


                                    val scale1 by infiniteTransition.animateFloat(
                                        initialValue = 1f,
                                        targetValue = 1f,
                                        animationSpec = infiniteRepeatable(
                                            animation = keyframes {
                                                durationMillis = duracaoTotal
                                                1f at 0
                                                1.12f at passo using FastOutSlowInEasing
                                                1f at passo * 2
                                                1f at duracaoTotal
                                            },
                                            repeatMode = RepeatMode.Restart,

                                            )
                                    )

                                    val scale2 by infiniteTransition.animateFloat(
                                        initialValue = 1f,
                                        targetValue = 1f,
                                        animationSpec = infiniteRepeatable(
                                            animation = keyframes {
                                                durationMillis = duracaoTotal
                                                1f at 0
                                                1f at passo
                                                1.12f at passo * 2 using FastOutSlowInEasing
                                                1f at passo * 3
                                                1f at duracaoTotal
                                            },
                                            repeatMode = RepeatMode.Restart,

                                            )
                                    )
                                    val scale3 by infiniteTransition.animateFloat(
                                        initialValue = 1f,
                                        targetValue = 1f,
                                        animationSpec = infiniteRepeatable(
                                            animation = keyframes {
                                                durationMillis = duracaoTotal
                                                1f at 0
                                                1f at passo * 2
                                                1.12f at passo * 3 using FastOutSlowInEasing
                                                1f at passo * 4
                                                1f at duracaoTotal
                                            },
                                            repeatMode = RepeatMode.Restart,

                                            )
                                    )


                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                brush = Brush.radialGradient(
                                                    colorStops = arrayOf(
                                                        0.0f to Primario,
                                                        1.0f to Color.Black.copy(alpha = 0.95f),
                                                        0.80f to Primario.copy(alpha = 0.90f),
                                                        0.90f to Primario.copy(alpha = 0.80f),
                                                        1.0f to Color.Transparent
                                                    )
                                                )
                                            )
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(260.dp)
                                            .graphicsLayer {
                                                scaleX = if (isStreaming) scale3 else 1f
                                                scaleY = if (isStreaming) scale3 else 1f
                                            }
                                            .border(
                                                1.dp,
                                                PrimarioClaro.copy(alpha = 0.15f),
                                                CircleShape
                                            )
                                            .background(
                                                brush = Brush.radialGradient(
                                                    colorStops = arrayOf(
                                                        0.0f to Primario,
                                                        0.80f to Primario.copy(alpha = 0.70f),
                                                        0.90f to Primario.copy(alpha = 0.20f),
                                                        1.0f to Color.Transparent
                                                    )
                                                )
                                            )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(230.dp)
                                            .graphicsLayer {
                                                scaleX = if (isStreaming) scale2 else 1f
                                                scaleY = if (isStreaming) scale2 else 1f
                                            }
                                            .border(
                                                1.dp,
                                                PrimarioClaro.copy(alpha = 0.25f),
                                                CircleShape
                                            )
                                            .background(
                                                brush = Brush.radialGradient(
                                                    colorStops = arrayOf(
                                                        0.0f to Primario,
                                                        0.80f to Primario.copy(alpha = 0.40f),
                                                        0.90f to Primario.copy(alpha = 0.20f),
                                                        1.0f to Color.Transparent
                                                    )
                                                )
                                            )
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(190.dp)
                                            .graphicsLayer {
                                                scaleX = if (isStreaming) scale1 else 1f
                                                scaleY = if (isStreaming) scale1 else 1f
                                            }
                                            .border(
                                                1.dp,
                                                PrimarioClaro.copy(alpha = 0.35f),
                                                CircleShape
                                            )
                                            .background(
                                                brush = Brush.radialGradient(
                                                    colorStops = arrayOf(
                                                        0.0f to Primario,
                                                        0.80f to Primario.copy(alpha = 0.50f),
                                                        0.90f to Primario.copy(alpha = 0.40f),
                                                        1.0f to Color.Transparent
                                                    )
                                                )
                                            )
                                    )




                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            if (isStreaming) {
                                                stopStreaming()
                                            } else {
                                                val isPermission =
                                                    ContextCompat.checkSelfPermission(
                                                        context,
                                                        Manifest.permission.RECORD_AUDIO
                                                    ) == PackageManager.PERMISSION_GRANTED

                                                if (isPermission) {
                                                    startStreaming()
                                                } else {
                                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                }
                                            }

                                        },
                                        interactionSource = interactionSource,
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier
                                            .size(150.dp)
                                            .graphicsLayer(
                                                scaleX = scale,
                                                scaleY = scale
                                            )


                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.micicon),
                                            contentDescription = "iconButton",
                                            tint = Color.Unspecified,

                                            modifier = Modifier.size(150.dp)
                                        )
                                    }


                                }
                            }


                        }

                    }

                    val isStatus = if (isStreaming) "Para" else "Iniciar"
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = " Toque para ${isStatus}",
                        color = PrimarioClaro,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Box(

                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.15f),
                        contentAlignment = Alignment.Center
                    ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .background(
                                    color = CartaoAlternativo,
                                    shape = RoundedCornerShape(15.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = Borda.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(15.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 15.dp)
                                .fillMaxWidth(0.95f)
                        ) {

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.15f),
                                contentAlignment = Alignment.Center
                            ) {

                                Row(
                                    modifier = Modifier.fillMaxWidth().height(60.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    Column(

                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {

                                        Row(

                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isStreaming) Verde else PrimarioClaro)
                                            )

                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = if (isStreaming) "${latencyMs ?: "--"} ms" else "-- ms",
                                                color = PrimarioClaro,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Latência",
                                            color = CinzaClaro,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(30.dp)
                                            .background(Cinza)
                                    ) { Text(text = ".") }

                                    LinearProgressIndicator(
                                        progress = { micLevel },
                                        modifier = Modifier.width(200.dp)
                                    )
                                }

                            }

                        }
                    }


                }

            } else {
                MicCam()
            }
        }
    }


}

@Preview
@Composable
private fun HomePreview() {

    Home()
}