package com.example.grahocoffe

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.grahocoffe.ui.theme.GrahoCoffeTheme
import com.example.grahocoffe.view.ComBeranda
import com.example.grahocoffe.view.ComFormKategori
import com.example.grahocoffe.view.ComFormLogin
import com.example.grahocoffe.view.ComFormPesanan
import com.example.grahocoffe.view.ComFormProduk
import com.example.grahocoffe.view.ComFormRegister
import com.example.grahocoffe.view.ComMenu
import com.example.grahocoffe.view.ComPemesananUtama
import com.example.grahocoffe.view.isAdminRole
import com.example.grahocoffe.viewmodel.ViewModelKategori
import com.example.grahocoffe.viewmodel.ViewModelLogin
import com.example.grahocoffe.viewmodel.ViewModelPemesanan
import com.example.grahocoffe.viewmodel.ViewModelProduk

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GrahoCoffeTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {
                    composable("login") {
                        val viewModel: ViewModelLogin = viewModel()
                        ComFormLogin(
                            viewModel = viewModel,
                            onLoginSuccess = {
                                val userInput = Uri.encode(viewModel.uname.trim())
                                val displayName = Uri.encode(
                                    viewModel.namaLengkap.ifBlank { viewModel.uname.trim() }
                                )
                                val roleInput = Uri.encode(viewModel.role)
                                navController.navigate("beranda/$userInput/$displayName/$roleInput") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onRegisterClick = {
                                navController.navigate("register") {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable("register") { backStackEntry ->
                        val loginEntry = navController.getBackStackEntry("login")
                        val viewModel: ViewModelLogin = viewModel(loginEntry)
                        ComFormRegister(
                            viewModel = viewModel,
                            onRegisterSuccess = {
                                navController.popBackStack()
                            },
                            onBackToLogin = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("beranda/{username}/{displayName}/{role}") { backStackEntry ->
                        val un = backStackEntry.arguments?.getString("username") ?: ""
                        val displayName = backStackEntry.arguments?.getString("displayName") ?: un
                        val role = backStackEntry.arguments?.getString("role") ?: "pelanggan"
                        ComBeranda(
                            username = un,
                            displayName = displayName,
                            role = role,
                            navController = navController
                        )
                    }

                    composable("halaman_menu/{username}/{role}") { backStackEntry ->
                        val un = backStackEntry.arguments?.getString("username") ?: ""
                        val role = backStackEntry.arguments?.getString("role") ?: "pelanggan"
                        ComMenu(
                            username = un,
                            role = role,
                            navController = navController
                        )
                    }

                    composable("data_kategori/{role}") { backStackEntry ->
                        val role = backStackEntry.arguments?.getString("role") ?: "pelanggan"
                        if (isAdminRole(role)) {
                            val kategoriViewModel: ViewModelKategori = viewModel()
                            ComFormKategori(
                                viewModel = kategoriViewModel,
                                onBackClick = { navController.popBackStack() }
                            )
                        } else {
                            LaunchedEffect(Unit) {
                                navController.popBackStack()
                            }
                        }
                    }

                    composable("data_produk/{role}") { backStackEntry ->
                        val role = backStackEntry.arguments?.getString("role") ?: "pelanggan"
                        if (isAdminRole(role)) {
                            val produkViewModel: ViewModelProduk = viewModel()
                            ComFormProduk(
                                viewModel = produkViewModel,
                                onBackClick = { navController.popBackStack() }
                            )
                        } else {
                            LaunchedEffect(Unit) {
                                navController.popBackStack()
                            }
                        }
                    }

                    composable("data_pesanan/{username}/{role}") { backStackEntry ->
                        val un = backStackEntry.arguments?.getString("username") ?: ""
                        val role = backStackEntry.arguments?.getString("role") ?: "pelanggan"
                        val pesananViewModel: ViewModelPemesanan = viewModel()
                        ComFormPesanan(
                            viewModel = pesananViewModel,
                            username = un,
                            role = role,
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable("pemesanan/{username}") { backStackEntry ->
                        val un = backStackEntry.arguments?.getString("username") ?: "pelanggan"
                        ComPemesananUtama(
                            navController = navController,
                            usernamePemesan = un
                        )
                    }
                }
            }
        }
    }
}
