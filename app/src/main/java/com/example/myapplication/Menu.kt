package com.example.myapplication

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.Borda
import com.example.myapplication.ui.theme.Branco
import com.example.myapplication.ui.theme.Cartao
import com.example.myapplication.ui.theme.CartaoAlternativo
import com.example.myapplication.ui.theme.Cinza
import com.example.myapplication.ui.theme.CinzaClaro

import com.example.myapplication.ui.theme.Primario


@Composable
fun Menu(
    modoAtual: String,
    onSelecionadoModo: (String) -> Unit,
    modifier: Modifier = Modifier
){
   val isMic = modoAtual == "mic"

    val micBgColor = if (isMic) Primario else Color.Transparent
    val micContentColor = if (isMic) Branco else CinzaClaro

    val camBgColor = if(!isMic) Primario else Color.Transparent
    val camContentColor = if (!isMic) Branco else CinzaClaro


    Row(
modifier = Modifier
    .border(width = 1.dp, color = Cinza.copy(alpha = 0.3f), shape = RoundedCornerShape(50.dp))
    .background(color = CartaoAlternativo, shape = RoundedCornerShape(50.dp))
    .height(70.dp)


    ) {

        Row(
            modifier = Modifier
                .weight(0.50f)
                .fillMaxSize()
                .clip(CircleShape)
                .background(micBgColor)
                .clickable{onSelecionadoModo("mic")},
            verticalAlignment = Alignment.CenterVertically,
           horizontalArrangement = Arrangement.Center


            ) {
            Icon(
                painter = painterResource(R.drawable.mic),
                contentDescription = null, tint = micContentColor,
                modifier = Modifier.size(35.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(text = "Mic",
                fontWeight = FontWeight.Bold,
                color = micContentColor

            )
        }

        Row(
            modifier = Modifier
                .weight(0.50f)
                .fillMaxSize()
                .clip(CircleShape)
                .background(camBgColor)
                .clickable{onSelecionadoModo("mic + cam")},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center


            ) {
            Icon(
                painter = painterResource(R.drawable.cam),
                contentDescription = null, tint = camContentColor,
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Text(text = "Mic + Câmera",
                    fontWeight = FontWeight.Bold,
                    color = camContentColor

                )
                Spacer(modifier = Modifier.height(5.dp))

                Box(

                    modifier = Modifier
                        .background(if (!isMic) Borda else  camContentColor.copy(alpha = 0.25f) ,
                            shape = RoundedCornerShape(9.dp)
                        )

                        .padding(horizontal = 9.dp,  ),
                    contentAlignment = Alignment.Center,


                    ) {
                    Text(text = "Em breve",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = camContentColor


                    )


                }
            }

        }

    }






}
@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun MenuPreview(){
    Menu(
        modoAtual = "mic",
        onSelecionadoModo = {}
    )
}