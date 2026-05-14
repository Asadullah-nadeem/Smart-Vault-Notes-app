package com.example.smartvaultnotes.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.smartvaultnotes.ui.screens.favorites.FavoritesScreen
import com.example.smartvaultnotes.ui.screens.gallery.GalleryScreen
import com.example.smartvaultnotes.ui.screens.home.HomeScreen
import com.example.smartvaultnotes.ui.screens.note.AddEditNoteScreen
import com.example.smartvaultnotes.ui.screens.settings.SettingsScreen

sealed class Screen(val route: String, val title: String? = null, val icon: ImageVector? = null) {
    object Home : Screen("home", "Notes", Icons.Default.Home)
    object Gallery : Screen("gallery", "Gallery", Icons.Default.PhotoLibrary)
    object Favorites : Screen("favorites", "Favorites", Icons.Default.Favorite)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object AddEditNote : Screen("add_edit_note?noteId={noteId}") {
        fun passNoteId(noteId: Long = -1L) = "add_edit_note?noteId=$noteId"
    }
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNoteClick = { noteId ->
                    navController.navigate(Screen.AddEditNote.passNoteId(noteId))
                },
                onAddNoteClick = {
                    navController.navigate(Screen.AddEditNote.passNoteId())
                }
            )
        }
        composable(Screen.Gallery.route) {
            GalleryScreen()
        }
        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onNoteClick = { noteId ->
                    navController.navigate(Screen.AddEditNote.passNoteId(noteId))
                }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen()
        }
        composable(
            route = Screen.AddEditNote.route,
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            AddEditNoteScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
