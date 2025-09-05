package com.example.id_face_app.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.id_face_app.R
import com.example.id_face_app.presentation.viewmodels.RegisterFormData
import com.example.id_face_app.presentation.viewmodels.RegisterViewModel

@Composable
fun RegisterScreen(
    navController: NavController,
    registerViewModel: RegisterViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    var idStaff by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var diaChi by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().background(color = Color(0xFFEFEFF0)).padding(20.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(painter = painterResource(id = R.drawable.logo), contentDescription = "Logo", modifier = Modifier.size(150.dp).padding(0.dp))
        Text(text = stringResource(id = R.string.register), fontSize = 20.sp, color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp, bottom = 0.dp), textAlign = TextAlign.Center)

        // ID Staff
        OutlinedTextField(
            value = idStaff,
            onValueChange = { idStaff = it },
            label = { Text(stringResource(id = R.string.idStaff), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Username
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(id = R.string.username), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(id = R.string.Email), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Phone
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text(stringResource(id = R.string.phone), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(id = R.string.passowrd), color = Color.Black) },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.Black
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Confirm Password
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text(stringResource(id = R.string.comfirm_passowrd), color = Color.Black) },
            singleLine = true,
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    Icon(
                        imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.Black
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )

        // Dia chi
        OutlinedTextField(
            value = diaChi,
            onValueChange = { diaChi = it },
            label = { Text(stringResource(id = R.string.diaChi), color = Color.Black) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFAFB1B6),
                unfocusedBorderColor = Color(0xFFAFB1B6),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFFAFB1B6),
                cursorColor = Color(0xFFAFB1B6),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color(0xFFAFB1B6)
            ),
            shape = RoundedCornerShape(15.dp)
        )
//        // Các trường OutlinedTextField giữ nguyên như file bạn cung cấp...
//        // ID Staff
//        OutlinedTextField(value = idStaff, onValueChange = { idStaff = it }, /* ... */)
//        // Username
//        OutlinedTextField(value = username, onValueChange = { username = it }, /* ... */)
//        // Email
//        OutlinedTextField(value = email, onValueChange = { email = it }, /* ... */)
//        // Phone
//        OutlinedTextField(value = phone, onValueChange = { phone = it }, /* ... */)
//        // Password
//        OutlinedTextField(value = password, onValueChange = { password = it }, /* ... */)
//        // Confirm Password
//        OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, /* ... */)
//        // Dia chi
//        OutlinedTextField(value = diaChi, onValueChange = { diaChi = it }, /* ... */)


        Button(
            onClick = {
                when {
                    idStaff.isBlank() -> Toast.makeText(context, "Vui lòng nhập mã nhân viên", Toast.LENGTH_SHORT).show()
                    // ... các validation khác ...
                    password != confirmPassword -> Toast.makeText(context, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show()
                    else -> {
                        val formData = RegisterFormData(idStaff, username, email, phone, password, confirmPassword, diaChi)
                        registerViewModel.updateFormData(formData)
                        navController.navigate("PhotoInput")
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18191A), contentColor = colorScheme.onPrimary),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(text = stringResource(id = R.string.Continue), fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(25.dp))

        Row(horizontalArrangement = Arrangement.Center) {
            Text(text = stringResource(id = R.string.dont_have_account), fontSize = 16.sp, color = Color.Black)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(id = R.string.login),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.clickable { navController.navigate("login") }
            )
        }
    }
}