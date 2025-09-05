package com.example.id_face_app.presentation.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.id_face_app.R
import com.example.id_face_app.presentation.viewmodels.StaticsViewModel
import com.example.id_face_app.presentation.viewmodels.WorkData
import com.example.id_face_app.util.TokenManager

@Composable
fun AverangeWokingHours(
    navController: NavController,
    viewModel: StaticsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val token = tokenManager.getToken() ?: ""

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadWorkingHours(token)
    }

    val workingHours = uiState.workingHours
    val averageHours = if (workingHours.isNotEmpty()) {
        workingHours.map { it.hours }.average().toFloat()
    } else 0f

    Column(
        modifier = Modifier
            .padding(top = 40.dp, bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "backHome",
                    tint = Color(0xFF777778),
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Average Working Hours",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.weight(1f))

            IconButton(onClick = { navController.navigate("Home_Opening") }) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFF777778),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .height(750.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(color = Color(0xFFEFEFF0)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Your Summary",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(top = 30.dp, bottom = 20.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp, vertical = 10.dp)
                    .height(350.dp)
                    .border(1.2.dp, Color(0xFF777778), shape = RoundedCornerShape(0.dp)),
            ) {
                ChartScreen(data = workingHours)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Average Working Hours",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 30.dp)
                )

                Text(
                    text = "${String.format("%.2f", averageHours)} hours / day",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 30.dp)
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Thanh tiến trình
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
                    .height(15.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFBDBDBD))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth((averageHours / 8f).coerceAtMost(1f))
                        .background(Color(0xFF808080)),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(Color.Black)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Row(
                modifier = Modifier
                    .padding(horizontal = 35.dp, vertical = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .clickable { }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.avatar),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "You’re includes in ${String.format("%.2f", (averageHours / 8) * 100)}% the most productive among employees! Keep it up!",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Justify
                )
            }
        }
    }
}

@Composable
fun CanvasBarChart(
    modifier: Modifier = Modifier,
    data: List<WorkData>
) {
    val maxValue = data.maxOfOrNull { it.hours } ?: 0f

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val barWidth = canvasWidth / (data.size * 2)
            val spaceBetweenBars = barWidth

            data.forEachIndexed { index, work ->
                val barHeight = if (maxValue > 0) (work.hours / maxValue) * canvasHeight else 0f
                val left = (index * (barWidth + spaceBetweenBars)) + spaceBetweenBars / 2
                val top = canvasHeight - barHeight

                val barColor = if (work.hours >= 8f) Color.LightGray else Color.DarkGray

                drawRect(
                    color = barColor,
                    topLeft = Offset(x = left, y = top),
                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(Color.LightGray)
            )
            Text(text = " ≥ 8 giờ", modifier = Modifier.padding(start = 8.dp))

            Spacer(modifier = Modifier.width(56.dp))

            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(Color.DarkGray)
            )
            Text(text = " < 8 giờ", modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
fun ChartScreen(data: List<WorkData>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Biểu đồ số giờ làm",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(36.dp))

        CanvasBarChart(
            modifier = Modifier.fillMaxWidth(),
            data = data
        )
    }
}





/*

package com.example.id_face_app.presentation.screens


import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.id_face_app.R


val fakeData = listOf(7f, 8f, 6f, 9f, 5f, 10f,8f, 8f, 8.5f, 9f, 5f, 6f,8.7f, 8f, 3f, 6f, 8f, 5f,8f, 4f, 3f, 9f, 2f, 10f) // Dữ liệu giả
val averageHours = if (fakeData.isNotEmpty()) fakeData.sum() / fakeData.size else 0f


@Composable
fun AverangeWokingHours(navController : NavController) {

    var workedHours = 7f // Giới hạn từ 0 -> 1

    Column(
        modifier = Modifier
            .padding(top = 40.dp, bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar placeholder
            IconButton(onClick = {navController.popBackStack()}) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "backHome",
                    tint = Color(0xFF777778),
                    modifier = Modifier
                        .size(24.dp)
                        .padding(0.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))


            Text(
                text = "Average Working Hours",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.weight(1f))

            IconButton(onClick = {navController.navigate("Home_Opening")}) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFF777778),
                    modifier = Modifier.size(24.dp)
                )
            }

        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .height(750.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(color = Color(0xFFEFEFF0)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Your Summary",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(top = 30.dp, bottom = 20.dp)
            )

            Box(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp, vertical = 10.dp)
                    .height(350.dp)
                    .border(1.2.dp, Color(0xFF777778), shape = RoundedCornerShape(0.dp)),
            ){
                ChartScreen()
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Average Working Hours",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 30.dp)
                )

                Text(
                    text = "${String.format("%.2f", averageHours)} hours / day",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 30.dp)
                )

            }
            Spacer(modifier = Modifier.height(5.dp))

            //Tao thanh tien trinh
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
                    .height(15.dp)
                    .clip(RoundedCornerShape(50)) // Bo tròn 2 đầu
                    .background(Color(0xFFBDBDBD)) // Nền xám tieu chuan
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(averageHours / 8f) // Tỷ lệ so với 8h
                        .background(Color(0xFF808080)), // Màu xam dat duoc
                    // Viền dich đen đậm
                    contentAlignment = Alignment.CenterEnd
                ){
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(Color.Black)
                    )
                }
            }

            Spacer(modifier= Modifier.height(30.dp))
            Row(

                modifier = Modifier
                    .padding(horizontal = 35.dp, vertical = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .clickable {  }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.avatar),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "You’re includes in ${String.format("%.2f", (averageHours/8)*100)}% the most productive among employees! Keep it up!",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Justify
                )
            }
        }
    }
}

@Composable
fun CanvasBarChart(
    modifier: Modifier = Modifier,
    data: List<Float>
) {
    val maxValue = data.maxOrNull() ?: 0f

    Column(
        modifier = modifier
    ) {
        // Vẽ biểu đồ
        Canvas(modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val barWidth = canvasWidth / (data.size * 2)
            val spaceBetweenBars = barWidth

            data.forEachIndexed { index, value ->
                val barHeight = (value / maxValue) * canvasHeight
                val left = (index * (barWidth + spaceBetweenBars)) + spaceBetweenBars / 2
                val top = canvasHeight - barHeight

                val barColor = if (value >= 8f) Color.LightGray else Color.DarkGray

                drawRect(
                    color = barColor,
                    topLeft = Offset(x = left, y = top),
                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Chú thích màu
        Row(
            modifier= Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(Color.LightGray)
            )
            Text(text = " ≥ 8 giờ", modifier = Modifier.padding(start = 8.dp))

            Spacer(modifier = Modifier.width(56.dp))

            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(Color.DarkGray)
            )
            Text(text = " < 8 giờ", modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
fun ChartScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
Text(
            text = "Biểu đồ số giờ làm",
            style = MaterialTheme.typography.titleMedium
        )


        Spacer(modifier = Modifier.height(36.dp))

        CanvasBarChart(
            modifier = Modifier.fillMaxWidth(),
            data = fakeData
        )
    }
}
*/
