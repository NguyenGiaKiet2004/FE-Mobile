package com.example.id_face_app.presentation.screens


import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Start
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.example.id_face_app.presentation.viewmodels.HistoryViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import com.example.id_face_app.data.remote.dto.AttendanceRecordDto
import androidx.compose.runtime.getValue

@Composable
fun HistoryScreen(navController : NavController, viewModel: HistoryViewModel = hiltViewModel()){
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val calendar = Calendar.getInstance()

    // DatePicker cho "From"
    val fromDatePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val newDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            viewModel.onDateRangeChanged(newDate, uiState.toDate)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // DatePicker cho "To"
    val toDatePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val newDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            viewModel.onDateRangeChanged(uiState.fromDate, newDate)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).apply {
        setOnShowListener {
            if (uiState.fromDate.isNotEmpty()) {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val from = sdf.parse(uiState.fromDate)
                datePicker.minDate = from?.time ?: System.currentTimeMillis()
            }
        }
    }


    Column(
        modifier = Modifier
            .padding(top= 40.dp, bottom = 16.dp)
    ){
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {navController.popBackStack()}) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    contentDescription = "backHome",
                    tint = Color(0xFF777778),
                    modifier = Modifier.size(24.dp).padding(0.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))


            Text(
                text = "Presence History",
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
                .padding(horizontal = 10.dp).height(700.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(color = Color(0xFFEFEFF0)),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Text(
                text="Select Date",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(top = 30.dp, bottom = 20.dp)
            )

            Row (
                modifier = Modifier.padding(horizontal = 10.dp),
            ){

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "From",
                        fontSize = 12.sp,
                        color = Color.Black,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    OutlinedTextField(
                        value = uiState.fromDate,
                        onValueChange = { viewModel.onDateRangeChanged(it, uiState.toDate) },
                        placeholder = { Text("dd/mm/yyyy", fontSize = 13.sp) },
                        leadingIcon = {
                            IconButton(onClick = {fromDatePickerDialog.show()}) {
                                Icon(
                                    Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        },
                        trailingIcon = {
                            Icon(
                                Icons.Default.Cancel,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            cursorColor = Color.Black,
                            focusedIndicatorColor = Color.Blue,
                            unfocusedIndicatorColor = Color.DarkGray,
                            focusedPlaceholderColor = Color.Gray,
                            unfocusedPlaceholderColor = Color.Gray,
                            focusedLeadingIconColor = Color(0xFF777778),
                            unfocusedLeadingIconColor = Color(0xFF777778),
                            focusedTrailingIconColor = Color(0xFF777778),
                            unfocusedTrailingIconColor = Color(0xFF777778)
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                        modifier = Modifier.height(50.dp),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                Spacer(modifier = Modifier.width(15.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "To",
                        fontSize = 12.sp,
                        color = Color.Black,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    OutlinedTextField(
                        value = uiState.toDate,
                        onValueChange = { viewModel.onDateRangeChanged(uiState.fromDate, it) },
                        placeholder = { Text("dd/mm/yyyy", fontSize = 13.sp) },
                        leadingIcon = {
                            IconButton(onClick = {toDatePickerDialog.show()}) {
                                Icon(
                                    Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        },
                        trailingIcon = {
                            IconButton(onClick = {}) {
                                Icon(
                                    Icons.Default.Cancel,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            cursorColor = Color.Black,
                            focusedIndicatorColor = Color.Blue,
                            unfocusedIndicatorColor = Color.DarkGray,
                            focusedPlaceholderColor = Color.Gray,
                            unfocusedPlaceholderColor = Color.Gray,
                            focusedLeadingIconColor = Color(0xFF777778),
                            unfocusedLeadingIconColor = Color(0xFF777778),
                            focusedTrailingIconColor = Color(0xFF777778),
                            unfocusedTrailingIconColor = Color(0xFF777778)
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                        modifier = Modifier.height(50.dp),
                        shape = RoundedCornerShape(8.dp),
                    )

                }

            }

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(top = 20.dp),
                    color = Color(0xFF1F4792)
                )
            } else {
                DynamicTable(data = uiState.attendanceRecords)
            }
        }
    }
}


@Composable
fun DynamicTable(data: List<AttendanceRecordDto>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .border(1.2.dp, Color(0xFF777778))
    ) {
        Row(Modifier.fillMaxWidth()) {
            TableCell("Date", 1f, isHeader = true)
            TableCell("Check-In", 1f, isHeader = true)
            TableCell("Check-Out", 1f, isHeader = true)
        }

        LazyColumn {
            items(data) { record ->
                Row(Modifier.fillMaxWidth()) {
                    TableCell(
                        record.recordDate, 1f, false)
                    TableCell(
                        record.checkInTime?.let {
                            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(it)
                        }?.let {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
                        } ?: "--:--",
                        1f,
                        false
                    )
                    TableCell(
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
fun RowScope.TableCell(text: String, weight: Float , isHeader: Boolean = false) {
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
            color = Color(0xFF777778),
        )
    }
}


//package com.example.id_face_app.presentation.screens
//
//
//import android.app.DatePickerDialog
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.RowScope
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.defaultMinSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.ArrowBackIosNew
//import androidx.compose.material.icons.filled.CalendarMonth
//import androidx.compose.material.icons.filled.Cancel
//import androidx.compose.material.icons.filled.Start
//import androidx.compose.material3.Icon
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.LocalTextStyle
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Text
//import androidx.compose.material3.TextFieldDefaults
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.compose.foundation.lazy.items
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.ui.platform.LocalContext
//import androidx.navigation.NavController
//import java.text.SimpleDateFormat
//import java.util.Calendar
//import java.util.Locale
//
//
//// Dữ liệu mẫu
//data class Person(val date: String, val timeCheckIn: String, val timeCheckOut: String)
//
//
//@Composable
//fun HistoryScreen(navController : NavController){
//    val context = LocalContext.current
//    val calendar = Calendar.getInstance()
//    // Biến lưu ngày đã chọn
//// State cho "From" và "To"
//    val fromDate = remember { mutableStateOf("03/02/2023") }
//    val toDate = remember { mutableStateOf("04/02/2023") }
//
//// DatePicker cho "From"
//    val fromDatePickerDialog = DatePickerDialog(
//        context,
//        { _, year, month, dayOfMonth ->
//            fromDate.value = "$dayOfMonth/${month + 1}/$year"
//        },
//        calendar.get(Calendar.YEAR),
//        calendar.get(Calendar.MONTH),
//        calendar.get(Calendar.DAY_OF_MONTH)
//    )
//
//// DatePicker cho "To"
//// DatePicker cho "To" (set minDate dựa vào fromDate)
//    val toDatePickerDialog = DatePickerDialog(
//        context,
//        { _, year, month, dayOfMonth ->
//            toDate.value = "%02d/%02d/%04d".format(dayOfMonth, month + 1, year)
//        },
//        calendar.get(Calendar.YEAR),
//        calendar.get(Calendar.MONTH),
//        calendar.get(Calendar.DAY_OF_MONTH)
//    ).apply {
//        // Khi mở dialog "To", sẽ set minDate = fromDate
//        setOnShowListener {
//            if (fromDate.value.isNotEmpty()) {
//                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
//                val from = sdf.parse(fromDate.value)
//                datePicker.minDate = from?.time ?: System.currentTimeMillis()
//            }
//        }
//    }
//
//
//    Column(
//        modifier = Modifier
//            .padding(top= 40.dp, bottom = 16.dp)
//    ){
//        Row(
//            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            // Avatar placeholder
//            IconButton(onClick = {navController.popBackStack()}) {
//                Icon(
//                    imageVector = Icons.Default.ArrowBackIosNew,
//                    contentDescription = "backHome",
//                    tint = Color(0xFF777778),
//                    modifier = Modifier.size(24.dp).padding(0.dp)
//                )
//            }
//
//            Spacer(modifier = Modifier.weight(1f))
//
//
//                Text(
//                    text = "Presence History",
//                    fontSize = 16.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color.Black
//                )
//
//            Spacer(modifier = Modifier.weight(1f))
//
//            IconButton(onClick = {navController.navigate("Home_Opening")}) {
//                Icon(
//                    imageVector = Icons.Default.Start,
//                    contentDescription = null,
//                    tint = Color(0xFF777778),
//                    modifier = Modifier.size(24.dp)
//                )
//            }
//
//        }
//
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 10.dp).height(700.dp)
//                .clip(RoundedCornerShape(25.dp))
//                .background(color = Color(0xFFEFEFF0)),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ){
//            Text(
//                text="Select Date",
//                fontSize = 16.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.Black,
//                modifier = Modifier.padding(top = 30.dp, bottom = 20.dp)
//            )
//
//            Row (
//                modifier = Modifier.padding(horizontal = 10.dp),
//                ){
//
//                Column(modifier = Modifier.weight(1f)) {
//                    Text(
//                        text = "From",
//                        fontSize = 12.sp,
//                        color = Color.Black,
//                        modifier = Modifier.padding(bottom = 4.dp)
//                    )
//                    OutlinedTextField(
//                        value = fromDate.value,
//                        onValueChange = { fromDate.value = it },
//                        placeholder = { Text("dd/mm/yyyy", fontSize = 13.sp) }, // giảm fontSize
//                        leadingIcon = {
//                            IconButton(onClick = {fromDatePickerDialog.show()}) {
//                                Icon(
//                                    Icons.Default.CalendarMonth,
//                                    contentDescription = null,
//                                    modifier = Modifier.size(24.dp) // icon nhỏ
//                                )
//                            }
//
//                        },
//                        trailingIcon = {
//                            Icon(
//                                Icons.Default.Cancel,
//                                contentDescription = null,
//                                modifier = Modifier.size(24.dp)
//                            )
//                        },
//                        singleLine = true,
//                        colors = TextFieldDefaults.colors(
//                            focusedContainerColor = Color.Transparent,
//                            unfocusedContainerColor = Color.Transparent,
//                            focusedTextColor = Color.Black,
//                            unfocusedTextColor = Color.Black,
//                            cursorColor = Color.Black,
//                            focusedIndicatorColor = Color.Blue,
//                            unfocusedIndicatorColor = Color.DarkGray,
//                            focusedPlaceholderColor = Color.Gray,
//                            unfocusedPlaceholderColor = Color.Gray,
//                            focusedLeadingIconColor = Color(0xFF777778),
//                            unfocusedLeadingIconColor = Color(0xFF777778),
//                            focusedTrailingIconColor = Color(0xFF777778),
//                            unfocusedTrailingIconColor = Color(0xFF777778)
//                        ),
//                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
//                        modifier = Modifier
//                            .defaultMinSize(minHeight = 1.dp) // bỏ giới hạn mặc định
//                            .height(45.dp), // chiều cao giống ảnh
//                        shape = RoundedCornerShape(8.dp)
//                    )
//                }
//
//                Spacer(modifier = Modifier.width(15.dp))
//
//                Column(modifier = Modifier.weight(1f)) {
//                    Text(
//                        text = "To",
//                        fontSize = 12.sp,
//                        color = Color.Black,
//                        modifier = Modifier.padding(bottom = 4.dp)
//                    )
//                    OutlinedTextField(
//                        value = toDate.value,
//                        onValueChange = { toDate.value = it },
//                        placeholder = { Text("dd/mm/yyyy", fontSize = 13.sp) }, // giảm fontSize
//                        leadingIcon = {
//                            IconButton(onClick = {toDatePickerDialog.show()}) {
//                                Icon(
//                                    Icons.Default.CalendarMonth,
//                                    contentDescription = null,
//                                    modifier = Modifier.size(24.dp) // icon nhỏ
//                                )
//                            }
//
//                        },
//                        trailingIcon = {
//                            IconButton(onClick = {}) {
//                                Icon(
//                                    Icons.Default.Cancel,
//                                    contentDescription = null,
//                                    modifier = Modifier.size(24.dp)
//                                )
//                            }
//
//                        },
//                        singleLine = true,
//                        colors = TextFieldDefaults.colors(
//                            focusedContainerColor = Color.Transparent,
//                            unfocusedContainerColor = Color.Transparent,
//                            focusedTextColor = Color.Black,
//                            unfocusedTextColor = Color.Black,
//                            cursorColor = Color.Black,
//                            focusedIndicatorColor = Color.Blue,
//                            unfocusedIndicatorColor = Color.DarkGray,
//                            focusedPlaceholderColor = Color.Gray,
//                            unfocusedPlaceholderColor = Color.Gray,
//                            focusedLeadingIconColor = Color(0xFF777778),
//                            unfocusedLeadingIconColor = Color(0xFF777778),
//                            focusedTrailingIconColor = Color(0xFF777778),
//                            unfocusedTrailingIconColor = Color(0xFF777778)
//                        ),
//                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
//                        modifier = Modifier
//                            .defaultMinSize(minHeight = 1.dp) // bỏ giới hạn mặc định
//                            .height(45.dp), // chiều cao giống ảnh
//                        shape = RoundedCornerShape(8.dp),
//                    )
//
//                }
//
//            }
//            // Giả sử đây là dữ liệu lấy từ database
//            val people = listOf(
//                Person("3 Feb", "07 : 16 | Online", "17 : 16 | Online"),
//                Person("4 Feb", "07 : 16 | Online", "14 : 16 | Online"),
//                Person("5 Feb", "07 : 16 | Online", "18 : 16 | Online"),
//                Person("6 Feb", "07 : 16 | Online", "21 : 16 | Online")
//
//            )
//
//            DynamicTable(data = people)
//        }
//    }
//}
//
//
//@Composable
//fun DynamicTable(data: List<Person>) {
//    Column(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(20.dp)
//            .border(1.2.dp, Color(0xFF777778))
//
//    ) {
//        // Header row
//        Row(Modifier.fillMaxWidth()) {
//            TableCell("Date", 0.5f, isHeader = true)
//            TableCell("Check-In", 1f, isHeader = true)
//            TableCell("Check-Out", 1f, isHeader = true)
//        }
//
//        // Data rows (tự sinh theo list)
//        LazyColumn {
//            items(data) { person ->
//                Row(Modifier.fillMaxWidth()) {
//                    TableCell(person.date, 0.5f ,false)
//                    TableCell(person.timeCheckIn.toString(), 1f, false)
//                    TableCell(person.timeCheckOut, 1f, false)
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun RowScope.TableCell(text: String, weight: Float , isHeader: Boolean = false) {
//    Box(
//        modifier = Modifier
//            .border(0.5.dp, Color(0xFF777778))
//            .weight(weight) // weight đặt ở đây, Box nằm trong Row nên hợp lệ
//            .padding(8.dp),
//        contentAlignment = Alignment.Center// if (isHeader) Alignment.Center else Alignment.CenterStart
//    ) {
//        Text(
//            text = text,
//            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
//            color =Color(0xFF777778),// if (isHeader) Color(0xFF777778) else Color.DarkGray,
//        )
//    }
//}