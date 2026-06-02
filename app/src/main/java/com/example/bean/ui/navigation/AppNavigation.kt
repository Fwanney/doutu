package com.example.bean.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bean.ui.screens.custom.CustomDesignScreen
import com.example.bean.ui.screens.custom.CustomListScreen
import com.example.bean.ui.screens.detail.PatternDetailScreen
import com.example.bean.ui.screens.export.ExportScreen
import com.example.bean.ui.screens.favorites.FavoritesScreen
import com.example.bean.ui.screens.home.HomeScreen
import com.example.bean.ui.screens.preview.PreviewScreen
import com.example.bean.ui.screens.settings.SettingsScreen
import com.example.bean.ui.screens.upload.UploadScreen
import com.example.bean.ui.theme.OxfordBlue
import com.example.bean.ui.theme.TextSlate

/**
 * 导航路由定义
 */
object Routes {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val CUSTOM_LIST = "custom_list"
    const val SETTINGS = "settings"
    const val UPLOAD = "upload"
    const val CUSTOM_DESIGN = "custom_design/{width}/{height}"
    const val PREVIEW = "preview/{imageUri}/{width}/{height}/{scaleMode}"
    const val CUSTOM_PREVIEW = "custom_preview/{patternId}"
    const val EXPORT = "export/{patternId}"
    const val PATTERN_DETAIL = "pattern_detail/{patternId}"
}

/**
 * 底部导航项
 */
sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Home : BottomNavItem(Routes.HOME, "首页", Icons.Default.Home)
    data object Favorites : BottomNavItem(Routes.FAVORITES, "收藏", Icons.Default.Favorite)
    data object CustomList : BottomNavItem(Routes.CUSTOM_LIST, "自制", Icons.Default.Create)
    data object Settings : BottomNavItem(Routes.SETTINGS, "设置", Icons.Default.Settings)
}

/**
 * 主导航图
 */
@Composable
fun MainNavigation() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 首页
            composable(Routes.HOME) {
                HomeScreen(
                    onNavigateToUpload = {
                        navController.navigate(Routes.UPLOAD)
                    },
                    onNavigateToCustomDesign = { width, height ->
                        navController.navigate("custom_design/$width/$height")
                    },
                    onNavigateToPatternDetail = { patternId ->
                        navController.navigate("pattern_detail/$patternId")
                    }
                )
            }

            // 收藏
            composable(Routes.FAVORITES) {
                FavoritesScreen(
                    onNavigateToPatternDetail = { patternId ->
                        navController.navigate("pattern_detail/$patternId")
                    }
                )
            }

            // 自制列表
            composable(Routes.CUSTOM_LIST) {
                CustomListScreen(
                    onNavigateToCustomDesign = { width, height ->
                        navController.navigate("custom_design/$width/$height")
                    },
                    onNavigateToPatternDetail = { patternId ->
                        navController.navigate("pattern_detail/$patternId")
                    }
                )
            }

            // 设置
            composable(Routes.SETTINGS) {
                SettingsScreen()
            }

            // 上传图片
            composable(Routes.UPLOAD) {
                UploadScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToPreview = { imageUri, width, height, scaleMode ->
                        navController.navigate(
                            "preview/${java.net.URLEncoder.encode(imageUri, "UTF-8")}/$width/$height/$scaleMode"
                        )
                    }
                )
            }

            // 自定义设计
            composable(
                route = Routes.CUSTOM_DESIGN,
                arguments = listOf(
                    navArgument("width") { type = NavType.IntType },
                    navArgument("height") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val width = backStackEntry.arguments?.getInt("width") ?: 29
                val height = backStackEntry.arguments?.getInt("height") ?: 29

                CustomDesignScreen(
                    width = width,
                    height = height,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToPreview = { patternId ->
                        navController.navigate("custom_preview/$patternId")
                    }
                )
            }

            // 预览（从上传图片）
            composable(
                route = Routes.PREVIEW,
                arguments = listOf(
                    navArgument("imageUri") { type = NavType.StringType },
                    navArgument("width") { type = NavType.IntType },
                    navArgument("height") { type = NavType.IntType },
                    navArgument("scaleMode") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val imageUri = java.net.URLDecoder.decode(
                    backStackEntry.arguments?.getString("imageUri") ?: "",
                    "UTF-8"
                )
                val width = backStackEntry.arguments?.getInt("width") ?: 29
                val height = backStackEntry.arguments?.getInt("height") ?: 29
                val scaleMode = backStackEntry.arguments?.getString("scaleMode") ?: "FIT"

                PreviewScreen(
                    imageUri = imageUri,
                    width = width,
                    height = height,
                    scaleModeName = scaleMode,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToExport = { patternId ->
                        navController.navigate("export/$patternId")
                    }
                )
            }

            // 预览（从自定义设计）
            composable(
                route = Routes.CUSTOM_PREVIEW,
                arguments = listOf(
                    navArgument("patternId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val patternId = backStackEntry.arguments?.getString("patternId") ?: ""

                PatternDetailScreen(
                    patternId = patternId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToExport = { id ->
                        navController.navigate("export/$id")
                    }
                )
            }

            // 图纸详情
            composable(
                route = Routes.PATTERN_DETAIL,
                arguments = listOf(
                    navArgument("patternId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val patternId = backStackEntry.arguments?.getString("patternId") ?: ""
                PatternDetailScreen(
                    patternId = patternId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToExport = { id ->
                        navController.navigate("export/$id")
                    }
                )
            }

            // 导出
            composable(
                route = Routes.EXPORT,
                arguments = listOf(
                    navArgument("patternId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val patternId = backStackEntry.arguments?.getString("patternId") ?: ""
                ExportScreen(
                    patternId = patternId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToHome = {
                        navController.popBackStack(Routes.HOME, inclusive = false)
                    }
                )
            }
        }
    }
}

/**
 * 底部导航栏
 */
@Composable
private fun BottomNavigationBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Favorites,
        BottomNavItem.CustomList,
        BottomNavItem.Settings
    )

    NavigationBar(
        containerColor = androidx.compose.ui.graphics.Color.White
    ) {
        items.forEach { item ->
            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = { Text(item.title) },
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = OxfordBlue,
                    selectedTextColor = OxfordBlue,
                    unselectedIconColor = TextSlate,
                    unselectedTextColor = TextSlate,
                    indicatorColor = OxfordBlue.copy(alpha = 0.1f)
                )
            )
        }
    }
}
