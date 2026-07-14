package com.jetbrains.kmpapp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.jetbrains.kmpapp.screens.detail.ProductDetailScreen
import com.jetbrains.kmpapp.screens.list.ProductListScreen
import kotlinx.serialization.Serializable
import org.koin.compose.KoinContext

@Serializable
object ListDestination

@Serializable
data class DetailDestination(val productId: Int)

@Composable
fun App() {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            KoinContext {
                val navController: NavHostController = rememberNavController()
                NavHost(
                    navController = navController, 
                    startDestination = ListDestination,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable<ListDestination> {
                        ProductListScreen(navigateToDetails = { productId ->
                            navController.navigate(DetailDestination(productId))
                        })
                    }
                    composable<DetailDestination> { backStackEntry ->
                        ProductDetailScreen(
                            productId = backStackEntry.toRoute<DetailDestination>().productId,
                            navigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
