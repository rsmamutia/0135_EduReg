package com.example.edureg.view.controllNavigasi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.edureg.repositori.AplikasiEduReg
import com.example.edureg.view.*
import com.example.edureg.view.route.*

@Composable
fun EduRegApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val onboardingDone = remember {
        (context.applicationContext as AplikasiEduReg).container.repositoryAuth.isOnboardingDone()
    }
    HostNavigasi(
        navController = navController,
        startDestination = if (onboardingDone) DestinasiHome.route else DestinasiOnboarding.route,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: String = DestinasiHome.route,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiOnboarding.route) {
            HalamanOnboarding(
                onFinished = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiOnboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiHome.route) {
            HalamanHome(
                navigateToAuth = { navController.navigate(DestinasiAuth.route) },
                navigateToSiswa = { navController.navigate(DestinasiSiswa.route) },
                navigateToAdmin = { navController.navigate(DestinasiAdmin.route) },
                navigateToChatbot = { navController.navigate(DestinasiChatbot.route) }
            )
        }

        composable(DestinasiAuth.route) {
            HalamanAuth(
                navigateBack = { navController.popBackStack() },
                navigateToSiswa = {
                    navController.navigate(DestinasiSiswa.route) {
                        popUpTo(DestinasiAuth.route) { inclusive = true }
                    }
                },
                navigateToAdmin = {
                    navController.navigate(DestinasiAdmin.route) {
                        popUpTo(DestinasiAuth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiSiswa.route) {
            HalamanSiswa(
                navigateBackToHome = {
                    navController.popBackStack(DestinasiHome.route, inclusive = false)
                },
                navigateToFormulir = { navController.navigate(DestinasiEntryPendaftaran.route) },
                navigateToBerkas = { navController.navigate(DestinasiBerkas.route) },
                navigateToNotifikasi = { navController.navigate(DestinasiNotifikasi.route) },
                navigateToChatbot = { navController.navigate(DestinasiChatbot.route) },
                onLoggedOut = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiEntryPendaftaran.route) {
            HalamanEntryPendaftaran(
                navigateBack = { navController.popBackStack() },
                navigateToBerkas = {
                    navController.navigate(DestinasiBerkas.route)
                }
            )
        }

        composable(DestinasiBerkas.route) {
            HalamanBerkas(
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiNotifikasi.route) {
            HalamanNotifikasi(
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiChatbot.route) {
            HalamanChatbot(
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiAdmin.route) {
            HalamanAdmin(
                navigateBackToHome = {
                    navController.popBackStack(DestinasiHome.route, inclusive = false)
                },
                navigateToDetailPendaftar = { id ->
                    navController.navigate("${DestinasiDetailPendaftar.route}/$id")
                },
                navigateToManajemenAdmin = {
                    navController.navigate(DestinasiManajemenAdmin.route)
                },
                onLoggedOut = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = DestinasiDetailPendaftar.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailPendaftar.pendaftarIdArg) {
                type = NavType.IntType
            })
        ) {
            HalamanDetailPendaftar(
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiManajemenAdmin.route) {
            HalamanManajemenAdmin(
                navigateBack = { navController.popBackStack() }
            )
        }
    }
}
