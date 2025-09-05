package com.example.id_face_app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.id_face_app.presentation.screens.AccountScreen2
import com.example.id_face_app.presentation.screens.AverangeWokingHours
import com.example.id_face_app.presentation.screens.CheckInApp
import com.example.id_face_app.presentation.screens.HistoryScreen
import com.example.id_face_app.presentation.screens.LateWorkingHours
import com.example.id_face_app.presentation.screens.LoginScreen
import com.example.id_face_app.presentation.screens.PhotoInputScreen
import com.example.id_face_app.presentation.screens.RegisterScreen
import com.example.id_face_app.presentation.screens.SplashScreen
import com.example.id_face_app.presentation.viewmodels.RegisterViewModel
import androidx.compose.runtime.remember // <-- DÒNG BỊ THIẾU ĐÃ ĐƯỢC THÊM VÀO ĐÂY

@Composable
fun AppNavigation(navController: NavHostController) {

    NavHost(navController = navController, startDestination = "splash") {

        composable("splash") {
            SplashScreen(navController = navController)
        }

        // --- LUỒNG XÁC THỰC: BAO GỒM LOGIN VÀ TOÀN BỘ LUỒNG ĐĂNG KÝ ---
        navigation(
            startDestination = "login",
            route = "auth_flow"
        ) {
            composable("login") {
                LoginScreen(navController = navController)
            }

            // --- LUỒNG ĐĂNG KÝ (NESTED): ĐỂ CHIA SẺ VIEWMODEL ---
            navigation(
                startDestination = "register_info", // Màn hình nhập thông tin
                route = "register_flow"
            ) {
                composable("register_info") {
                    // Lấy BackStackEntry của cả luồng đăng ký ("register_flow")
                    val backStackEntry = remember(it) {
                        navController.getBackStackEntry("register_flow")
                    }
                    // Tạo ViewModel với vòng đời của BackStackEntry đó
                    val registerViewModel: RegisterViewModel = hiltViewModel(backStackEntry)

                    RegisterScreen(
                        navController = navController,
                        registerViewModel = registerViewModel
                    )
                }
                composable("photoInput") {
                    // Lấy lại chính xác cùng một BackStackEntry
                    val backStackEntry = remember(it) {
                        navController.getBackStackEntry("register_flow")
                    }
                    // Hilt sẽ trả về instance ViewModel đã được tạo ở màn hình trước
                    val registerViewModel: RegisterViewModel = hiltViewModel(backStackEntry)

                    PhotoInputScreen(
                        navController = navController,
                        viewModel = registerViewModel
                    )
                }
            }
        }

        // --- LUỒNG CHÍNH CỦA ỨNG DỤNG (SAU KHI ĐĂNG NHẬP) ---
        navigation(
            startDestination = "Home_Opening",
            route = "main_flow"
        ) {
            composable("Home_Opening") { CheckInApp(navController = navController) }
            composable("History") { HistoryScreen(navController = navController) }
            composable("AverageWorkingHours") { AverangeWokingHours(navController = navController) }
            composable("LateWorkingHours") { LateWorkingHours(navController = navController) }
            composable("account") { AccountScreen2(navController = navController) }
        }
    }
}

/*
@Composable
fun AppNavigation(navController: NavHostController) {
    // Tạo 1 instance duy nhất
    val registerViewModel: RegisterViewModel = viewModel(
        factory = DependencyInjection.provideRegisterViewModelFactory()
    )

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController = navController) }
        composable("login") { LoginScreen(navController = navController) }
        composable("account") { AccountScreen2(navController = navController) }
        composable("Home_Opening"){ CheckInApp(navController = navController) }
        composable("History"){ HistoryScreen(navController = navController) }
        composable("AverageWorkingHours"){ AverangeWokingHours(navController = navController) }
        composable("LateWorkingHours"){ LateWorkingHours(navController = navController) }

        // Truyền viewModel cho cả 2 màn
        composable("register") {
            RegisterScreen(
                navController = navController,
                viewModel = registerViewModel
            )
        }
        composable("PhotoInput") {
            PhotoInputScreen(
                navController = navController,
                viewModel = registerViewModel
            )
        }
    }
}


* */