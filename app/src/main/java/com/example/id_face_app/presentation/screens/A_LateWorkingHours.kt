package com.example.id_face_app.presentation.screens

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Start
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.id_face_app.data.remote.dto.AttendanceRecordDto
import com.example.id_face_app.presentation.viewmodels.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.collections.forEachIndexed

data class WorkData(val day: String, val minutes: Float)

@Composable
fun LateWorkingHours(navController: NavController, viewModel: HistoryViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadLateRecords()
    }

    val lateRecords = uiState.attendanceRecords
    val chartData = remember(lateRecords) {
        lateRecords.mapNotNull { record ->
            val checkIn = record.checkInTime?.let {
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
            }
            val checkOut = record.checkOutTime?.let {
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
            }

            if (checkIn != null && checkOut != null) {
                // Tính số giờ làm việc (checkOut - checkIn)
                val workMinutes = (checkOut.time - checkIn.time) / (1000 * 60)
                val workHours = workMinutes / 60f

                val date = SimpleDateFormat("d MMM", Locale.getDefault()).format(checkIn)
                WorkData(date, workHours) // ⚡ Lưu giờ (h) thay vì phút trễ
            } else null
        }
    }



    val lateCount = lateRecords.size

    Column(
        modifier = Modifier
            .padding(top = 40.dp, bottom = 16.dp)
            .fillMaxSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    contentDescription = "backHome",
                    tint = Color(0xFF777778),
                    modifier = Modifier.size(24.dp).padding(0.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Late Summary",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { navController.navigate("Home_Opening") }) {
                Icon(
                    imageVector = Icons.Default.Start,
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
                .weight(1f) // Thay đổi ở đây: Dùng weight để linh hoạt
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

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp, vertical = 10.dp)
                        .height(350.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (chartData.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp, vertical = 10.dp)
                        .height(350.dp)
                        .border(1.2.dp, Color(0xFF777778), shape = RoundedCornerShape(0.dp)),
                ) {
                    CanvasBarChart(
                        modifier = Modifier.fillMaxSize(),
                        data = chartData
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp, vertical = 10.dp)
                        .height(350.dp)
                        .border(1.2.dp, Color(0xFF777778), shape = RoundedCornerShape(0.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Không có ngày nào đi trễ.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
                    .height(100.dp)
                    .background(color = Color(0xFFBDBDBD), shape = RoundedCornerShape(10.dp))
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(Color.Black)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .height(80.dp)
                ) {
                    Text(
                        text = "Late",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(color = Color.Black)) { append("Bạn đã đi trễ ") }
                            withStyle(style = SpanStyle(color = Color.Black, fontWeight = FontWeight.Bold)) { append("$lateCount ") }
                            withStyle(style = SpanStyle(color = Color.Gray)) { append("lần trong tháng này") }
                        },
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "see details>>",
                        fontSize = 12.sp,
                        color = Color(0xFF424242),
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }
            }

            LateDynamicTable(data = lateRecords)
        }
    }
}


@Composable
fun LateDynamicTable(data: List<AttendanceRecordDto>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .border(1.2.dp, Color(0xFF777778))
    ) {
        Row(Modifier.fillMaxWidth()) {
            LateTableCell("Date", 1f, isHeader = true)
            LateTableCell("Check-In", 1f, isHeader = true)
            LateTableCell("Check-Out", 1f, isHeader = true)
        }

        LazyColumn {
            items(data) { record ->
                Row(Modifier.fillMaxWidth()) {
                    LateTableCell(record.recordDate, 1f ,false)
                    LateTableCell(
                        record.checkInTime?.let {
                            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
                        }?.let {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
                        } ?: "--:--",
                        1f,
                        false
                    )
                    LateTableCell(
                        record.checkOutTime?.let {
                            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
                        }?.let {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
                        } ?: "--:--",
                        1f,
                        false
                    )
                }
            }
        }
    }
}


@Composable
fun RowScope.LateTableCell(text: String, weight: Float , isHeader: Boolean = false) {
    Box(
        modifier = Modifier
            .border(0.5.dp, Color(0xFF777778))
            .weight(weight)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            color = Color(0xFF777778)
        )
    }
}


@Composable
fun CanvasBarChart(modifier: Modifier = Modifier, data: List<WorkData>) {
    if (data.isEmpty()) return

    val maxValue = data.maxOfOrNull { it.minutes }?.toFloat() ?: 60f // Max value is 60 minutes for lateness

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barWidth = canvasWidth / (data.size * 2)
        val spaceBetweenBars = barWidth

        data.forEachIndexed { index, work ->
            val barHeight = (work.minutes / maxValue) * (canvasHeight - 150)
            val left = (index * (barWidth + spaceBetweenBars)) + spaceBetweenBars / 2
            val top = canvasHeight - barHeight - 70

            drawRoundRect(
                color = Color(0xFF777778),
                topLeft = Offset(x = left, y = top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(12f, 12f)
            )

            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    String.format("%.1f h", work.minutes),
                    left + barWidth / 2,
                    top - 5,
                    Paint().apply {
                        color = android.graphics.Color.BLACK
                        textAlign = Paint.Align.CENTER
                        textSize = 30f
                        isFakeBoldText = true
                    }
                )
            }


            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    work.day,
                    left + barWidth / 2,
                    canvasHeight - 25,
                    Paint().apply {
                        color = android.graphics.Color.BLACK
                        textAlign = Paint.Align.CENTER
                        textSize = 30f
                        isFakeBoldText = true
                    }
                )
            }
        }
    }
}

/*package com.example.id_face_app.presentation.screens

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Start
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.id_face_app.data.remote.dto.AttendanceRecordDto
import com.example.id_face_app.presentation.viewmodels.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.collections.forEachIndexed

data class WorkData(val day: String, val hours: Float)

@Composable
fun LateWorkingHours(navController: NavController, viewModel: HistoryViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadLateRecords()
    }

    val lateRecords = uiState.attendanceRecords
    val chartData = remember(lateRecords) {
        lateRecords.mapNotNull { record ->
            // Chỉ cần lấy các bản ghi có trạng thái là "late" từ API
            if (record.status == "late") {
                val checkInTime = record.checkInTime?.let {
                    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
                }

                if (checkInTime != null) {
                    val date = SimpleDateFormat("d MMM", Locale.getDefault()).format(checkInTime)
                    // Giả lập một giá trị ngẫu nhiên cho chiều cao cột, vì bạn không có dữ liệu số
                    WorkData(date, (0..8).random().toFloat())
                } else null
            } else null
        }
    }

    val lateCount = lateRecords.size

    Column(
        modifier = Modifier
            .padding(top = 40.dp, bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    contentDescription = "backHome",
                    tint = Color(0xFF777778),
                    modifier = Modifier.size(24.dp).padding(0.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Late Working Hours",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { navController.navigate("Home_Opening") }) {
                Icon(
                    imageVector = Icons.Default.Start,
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
                text = "Late Summary",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(top = 30.dp, bottom = 20.dp)
            )

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp, vertical = 10.dp)
                        .height(350.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (chartData.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp, vertical = 10.dp)
                        .height(350.dp)
                        .border(1.2.dp, Color(0xFF777778), shape = RoundedCornerShape(0.dp)),
                ) {
                    CanvasBarChart(
                        modifier = Modifier.fillMaxSize(),
                        data = chartData
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp, vertical = 10.dp)
                        .height(350.dp)
                        .border(1.2.dp, Color(0xFF777778), shape = RoundedCornerShape(0.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Không có ngày nào đi trễ.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
                    .height(100.dp)
                    .background(color = Color(0xFFBDBDBD), shape = RoundedCornerShape(10.dp))
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(Color.Black)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .height(80.dp)
                ) {
                    Text(
                        text = "Late",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(color = Color.Black)) { append("Bạn đã đi trễ ") }
                            withStyle(style = SpanStyle(color = Color.Black, fontWeight = FontWeight.Bold)) { append("$lateCount ") }
                            withStyle(style = SpanStyle(color = Color.Gray)) { append("lần trong tháng này") }
                        },
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "see details>>",
                        fontSize = 12.sp,
                        color = Color(0xFF424242),
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }
            }

            LateDynamicTable(data = lateRecords)
        }
    }
}


@Composable
fun LateDynamicTable(data: List<AttendanceRecordDto>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .border(1.2.dp, Color(0xFF777778))
    ) {
        Row(Modifier.fillMaxWidth()) {
            LateTableCell("Date", 0.5f, isHeader = true)
            LateTableCell("Check-In", 1f, isHeader = true)
            LateTableCell("Check-Out", 1f, isHeader = true)
        }

        LazyColumn {
            items(data) { record ->
                Row(Modifier.fillMaxWidth()) {
                    LateTableCell(record.recordDate, 0.5f ,false)
                    LateTableCell(
                        record.checkInTime?.let {
                            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
                        }?.let {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
                        } ?: "--:--",
                        1f,
                        false
                    )
                    LateTableCell(
                        record.checkOutTime?.let {
                            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
                        }?.let {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
                        } ?: "--:--",
                        1f,
                        false
                    )
                }
            }
        }
    }
}


@Composable
fun RowScope.LateTableCell(text: String, weight: Float , isHeader: Boolean = false) {
    Box(
        modifier = Modifier
            .border(0.5.dp, Color(0xFF777778))
            .weight(weight)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            color = Color(0xFF777778)
        )
    }
}


@Composable
fun CanvasBarChart(modifier: Modifier = Modifier, data: List<WorkData>) {
    if (data.isEmpty()) return

    val maxValue = 8f

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barWidth = canvasWidth / (data.size * 2)
        val spaceBetweenBars = barWidth

        data.forEachIndexed { index, work ->
            val barHeight = (work.hours / maxValue) * (canvasHeight - 150)
            val left = (index * (barWidth + spaceBetweenBars)) + spaceBetweenBars / 2
            val top = canvasHeight - barHeight - 70

            drawRoundRect(
                color = Color(0xFF777778),
                topLeft = Offset(x = left, y = top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(12f, 12f)
            )

            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    String.format("%.1f", work.hours),
                    left + barWidth / 2,
                    top - 5,
                    Paint().apply {
                        color = android.graphics.Color.BLACK
                        textAlign = Paint.Align.CENTER
                        textSize = 30f
                        isFakeBoldText = true
                    }
                )
            }

            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    work.day,
                    left + barWidth / 2,
                    canvasHeight - 25,
                    Paint().apply {
                        color = android.graphics.Color.BLACK
                        textAlign = Paint.Align.CENTER
                        textSize = 30f
                        isFakeBoldText = true
                    }
                )
            }
        }
    }
}*/

/*package com.example.id_face_app.presentation.screens

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Start
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.id_face_app.data.remote.dto.AttendanceRecordDto
import com.example.id_face_app.presentation.viewmodels.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.collections.forEachIndexed

data class WorkData(val day: String, val hours: Float)

@Composable
fun LateWorkingHours(navController: NavController, viewModel: HistoryViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadLateRecords()
    }

    val lateRecords = uiState.attendanceRecords
    val chartData = remember(lateRecords) {
        lateRecords.mapNotNull { record ->
            val checkInTime = record.checkInTime?.let {
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
            }
            val checkOutTime = record.checkOutTime?.let {
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
            }
            if (checkInTime != null && checkOutTime != null) {
                val diffInMillis = checkOutTime.time - checkInTime.time
                val diffInHours = diffInMillis / (1000 * 60 * 60f)
                if (diffInHours < 8f) {
                    val date = SimpleDateFormat("d MMM", Locale.getDefault()).format(checkInTime)
                    WorkData(date, diffInHours)
                } else null
            } else null
        }
    }

    val lateCount = lateRecords.size

    Column(
        modifier = Modifier
            .padding(top = 40.dp, bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    contentDescription = "backHome",
                    tint = Color(0xFF777778),
                    modifier = Modifier.size(24.dp).padding(0.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Late Working Hours",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { navController.navigate("Home_Opening") }) {
                Icon(
                    imageVector = Icons.Default.Start,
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
                text = "Late Summary",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(top = 30.dp, bottom = 20.dp)
            )

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp, vertical = 10.dp)
                        .height(350.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (chartData.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp, vertical = 10.dp)
                        .height(350.dp)
                        .border(1.2.dp, Color(0xFF777778), shape = RoundedCornerShape(0.dp)),
                ) {
                    CanvasBarChart(
                        modifier = Modifier.fillMaxSize(),
                        data = chartData
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp, vertical = 10.dp)
                        .height(350.dp)
                        .border(1.2.dp, Color(0xFF777778), shape = RoundedCornerShape(0.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Không có ngày nào đi trễ.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
                    .height(100.dp)
                    .background(color = Color(0xFFBDBDBD), shape = RoundedCornerShape(10.dp))
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(Color.Black)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .height(80.dp)
                ) {
                    Text(
                        text = "Late",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(color = Color.Black)) { append("Bạn đã đi trễ ") }
                            withStyle(style = SpanStyle(color = Color.Black, fontWeight = FontWeight.Bold)) { append("$lateCount ") }
                            withStyle(style = SpanStyle(color = Color.Gray)) { append("lần trong tháng này") }
                        },
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "see details>>",
                        fontSize = 12.sp,
                        color = Color(0xFF424242),
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }
            }

            LateDynamicTable(data = lateRecords)
        }
    }
}


@Composable
fun LateDynamicTable(data: List<AttendanceRecordDto>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .border(1.2.dp, Color(0xFF777778))
    ) {
        Row(Modifier.fillMaxWidth()) {
            LateTableCell("Date", 0.5f, isHeader = true)
            LateTableCell("Check-In", 1f, isHeader = true)
            LateTableCell("Check-Out", 1f, isHeader = true)
        }

        LazyColumn {
            items(data) { record ->
                Row(Modifier.fillMaxWidth()) {
                    LateTableCell(record.recordDate, 0.5f ,false)
                    LateTableCell(
                        record.checkInTime?.let {
                            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
                        }?.let {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
                        } ?: "--:--",
                        1f,
                        false
                    )
                    LateTableCell(
                        record.checkOutTime?.let {
                            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
                        }?.let {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
                        } ?: "--:--",
                        1f,
                        false
                    )
                }
            }
        }
    }
}

@Composable
fun RowScope.LateTableCell(text: String, weight: Float , isHeader: Boolean = false) {
    Box(
        modifier = Modifier
            .border(0.5.dp, Color(0xFF777778))
            .weight(weight)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            color = Color(0xFF777778)
        )
    }
}


@Composable
fun CanvasBarChart(modifier: Modifier = Modifier, data: List<WorkData>) {
    if (data.isEmpty()) return

    val maxValue = 8f

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barWidth = canvasWidth / (data.size * 2)
        val spaceBetweenBars = barWidth

        data.forEachIndexed { index, work ->
            val barHeight = (work.hours / maxValue) * (canvasHeight - 150)
            val left = (index * (barWidth + spaceBetweenBars)) + spaceBetweenBars / 2
            val top = canvasHeight - barHeight - 70

            drawRoundRect(
                color = Color(0xFF777778),
                topLeft = Offset(x = left, y = top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(12f, 12f)
            )

            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    String.format("%.1f", work.hours),
                    left + barWidth / 2,
                    top - 5,
                    Paint().apply {
                        color = android.graphics.Color.BLACK
                        textAlign = Paint.Align.CENTER
                        textSize = 30f
                        isFakeBoldText = true
                    }
                )
            }

            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    work.day,
                    left + barWidth / 2,
                    canvasHeight - 25,
                    Paint().apply {
                        color = android.graphics.Color.BLACK
                        textAlign = Paint.Align.CENTER
                        textSize = 30f
                        isFakeBoldText = true
                    }
                )
            }
        }
    }
}*/
/*
package com.example.id_face_app.presentation.screens

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Start
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.collections.forEachIndexed

// Data classes for API response
data class AttendanceRecord(
    val date: String,           // "3 Feb" format
    val checkIn: String,        // "07:16" format
    val checkOut: String,       // "17:16" format
    val status: String = "Online" // Status for display
) {
    // Calculate working hours (checkout - checkin)
    fun calculateWorkingHours(): Float {
        return try {
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val checkInTime = timeFormat.parse(checkIn)
            val checkOutTime = timeFormat.parse(checkOut)

            if (checkInTime != null && checkOutTime != null) {
                val diffInMillis = checkOutTime.time - checkInTime.time
                val diffInHours = diffInMillis / (1000 * 60 * 60f)

                // Handle case where checkout is next day (rare but possible)
                if (diffInHours < 0) {
                    24 + diffInHours
                } else {
                    diffInHours
                }
            } else {
                0f
            }
        } catch (e: Exception) {
            0f
        }
    }

    // Format for display in table
    fun getCheckInDisplay(): String = "$checkIn | $status"
    fun getCheckOutDisplay(): String = "$checkOut | $status"
}

data class WorkData(val day: String, val hours: Float)

// Sample data that simulates API response
val sampleAttendanceData = listOf(
    AttendanceRecord("3 Feb", "07:16", "15:16"), // 8 hours - won't show in chart
    AttendanceRecord("4 Feb", "07:16", "14:16"), // 7 hours - will show
    AttendanceRecord("5 Feb", "07:16", "13:46"), // 6.5 hours - will show
    AttendanceRecord("6 Feb", "07:16", "15:46"), // 8.5 hours - won't show
    AttendanceRecord("7 Feb", "08:00", "15:30"), // 7.5 hours - will show
    AttendanceRecord("8 Feb", "07:30", "16:00"), // 8.5 hours - won't show
)


@Composable
fun LateWorkingHours(attendanceData: List<AttendanceRecord> = sampleAttendanceData, navController : NavController) {

    // Filter data for chart (only days with < 8 hours)
    val chartData = attendanceData.mapNotNull { record ->
        val hours = record.calculateWorkingHours()
        if (hours < 8f) {
            WorkData(record.date, hours)
        } else null
    }

    // Calculate late count (days with < 8 hours)
    val lateCount = chartData.size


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
                    imageVector = Icons.Default.ArrowBackIosNew,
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
                    imageVector = Icons.Default.Start,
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
                text = "Late Summary",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(top = 30.dp, bottom = 20.dp)
            )

            // Chart container
            if (chartData.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp, vertical = 10.dp)
                        .height(350.dp)
                        .border(1.2.dp, Color(0xFF777778), shape = RoundedCornerShape(0.dp)),
                ) {
                    CanvasBarChart(
                        modifier = Modifier.fillMaxSize(),
                        data = chartData
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp, vertical = 10.dp)
                        .height(350.dp)
                        .border(1.2.dp, Color(0xFF777778), shape = RoundedCornerShape(0.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No days with less than 8 hours",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
                    .height(100.dp)
                    .background(color = Color(0xFF77778), shape = RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp))
            ){
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(Color.Black)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .height(80.dp)

                ){

                    Text(
                        text="Late",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(color = Color.Black)) {
                                append("You were late ")
                            }
                            withStyle(style = SpanStyle(color = Color.Black, fontWeight = FontWeight.Bold)) {
                                append("$lateCount ")
                            }
                            withStyle(style = SpanStyle(color = Color.Gray)) {
                                append("time${if (lateCount != 1) "s" else ""} this month")
                            }
                        },
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "see details>>",
                        fontSize = 12.sp,
                        color = Color(0xFF424242),
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }

            }
            // Attendance table
            LateDynamicTable(data = attendanceData)
        }
    }
}
@Composable
fun LateDynamicTable(data: List<AttendanceRecord>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .border(1.2.dp, Color(0xFF777778))

    ) {
        // Header row
        Row(Modifier.fillMaxWidth()) {
            LateTableCell("Date", 0.5f, isHeader = true)
            LateTableCell("Check-In", 1f, isHeader = true)
            LateTableCell("Check-Out", 1f, isHeader = true)
        }

        // Data rows (tự sinh theo list)
        LazyColumn {
            items(data) { record ->
                Row(Modifier.fillMaxWidth()) {
                    LateTableCell(record.date, 0.5f ,false)
                    LateTableCell(record.getCheckInDisplay(), 1f, false)
                    LateTableCell(record.getCheckOutDisplay(), 1f, false)
                }
            }
        }
    }
}

@Composable
fun RowScope.LateTableCell(text: String, weight: Float , isHeader: Boolean = false) {
    Box(
        modifier = Modifier
            .border(0.5.dp, Color(0xFF777778))
            .weight(weight) // weight đặt ở đây, Box nằm trong Row nên hợp lệ
            .padding(8.dp),
        contentAlignment = Alignment.Center// if (isHeader) Alignment.Center else Alignment.CenterStart
    ) {
        Text(
            text = text,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            color =Color(0xFF777778),// if (isHeader) Color(0xFF777778) else Color.DarkGray,
        )
    }
}


@Composable
fun CanvasBarChart(modifier: Modifier = Modifier, data: List<WorkData>) {
    if (data.isEmpty()) return

    val maxValue = 8f // Always use 8 as max since we're only showing < 8 hour days

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barWidth = canvasWidth / (data.size * 2)
        val spaceBetweenBars = barWidth

        data.forEachIndexed { index, work ->
            val barHeight = (work.hours / maxValue) * (canvasHeight - 150)
            val left = (index * (barWidth + spaceBetweenBars)) + spaceBetweenBars / 2
            val top = canvasHeight - barHeight - 70

            // Draw bar (all bars will be light gray since they're all < 8 hours)
            drawRoundRect(
                color = Color(0xFF777778),
                topLeft = Offset(x = left, y = top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(12f, 12f) // Bo góc trên
            )

            // Draw hours text above bar
            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    String.format("%.1f", work.hours),
                    left + barWidth / 2,
                    top - 5,
                    Paint().apply {
                        color = android.graphics.Color.BLACK
                        textAlign = Paint.Align.CENTER
                        textSize = 30f
                        isFakeBoldText = true // Bật in đậm
                    }
                )
            }

            // Draw date below bar
            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    work.day,
                    left + barWidth / 2,
                    canvasHeight - 25,
                    Paint().apply {
                        color = android.graphics.Color.BLACK
                        textAlign = Paint.Align.CENTER
                        textSize = 30f
                        isFakeBoldText = true // Bật in đậm

                    }
                )
            }
        }
    }
}*/
