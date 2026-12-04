package com.wardrobelibrary.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.wardrobelibrary.WardrobeApp
import com.wardrobelibrary.ocr.TesseractTagReader
import com.wardrobelibrary.ui.closet.ClosetScreen
import com.wardrobelibrary.ui.closet.ClosetViewModel
import com.wardrobelibrary.ui.detail.ItemDetailScreen
import com.wardrobelibrary.ui.detail.ItemDetailViewModel
import com.wardrobelibrary.ui.edit.EditItemScreen
import com.wardrobelibrary.ui.edit.EditItemViewModel
import com.wardrobelibrary.ui.settings.SettingsScreen
import com.wardrobelibrary.ui.settings.SettingsViewModel
import kotlinx.serialization.Serializable

// The app's screens. Type-safe routes: the arguments are checked by the compiler, not typed as strings.
@Serializable
object ClosetRoute

@Serializable
data class ItemDetailRoute(val id: Long)

/** [id] 0 = add a new item. */
@Serializable
data class EditItemRoute(val id: Long = 0L)

@Serializable
object SettingsRoute

@Composable
fun WardrobeNavHost(app: WardrobeApp) {
    val nav = rememberNavController()
    val photoFile = app.photoStore::file

    NavHost(navController = nav, startDestination = ClosetRoute) {
        composable<ClosetRoute> { entry ->
            ClosetScreen(
                viewModel = viewModel { ClosetViewModel(app.repository) },
                photoFile = photoFile,
                // Only while this screen is showing: a quick double tap opens one screen, not two.
                onOpenItem = { id ->
                    if (entry.lifecycle.currentState == Lifecycle.State.RESUMED) nav.navigate(ItemDetailRoute(id))
                },
                onAddItem = dropUnlessResumed { nav.navigate(EditItemRoute()) },
                onOpenSettings = dropUnlessResumed { nav.navigate(SettingsRoute) },
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(
                viewModel = viewModel { SettingsViewModel(app.backup) },
                onBack = dropUnlessResumed { nav.popBackStack() },
            )
        }
        composable<ItemDetailRoute> { entry ->
            val route = entry.toRoute<ItemDetailRoute>()
            ItemDetailScreen(
                viewModel = viewModel { ItemDetailViewModel(app.repository, route.id) },
                photoFile = photoFile,
                onBack = dropUnlessResumed { nav.popBackStack() },
                onEdit = dropUnlessResumed { nav.navigate(EditItemRoute(route.id)) },
                onDeleted = { nav.popBackStack(ClosetRoute, inclusive = false) },
            )
        }
        composable<EditItemRoute> { entry ->
            val route = entry.toRoute<EditItemRoute>()
            EditItemScreen(
                viewModel = viewModel {
                    EditItemViewModel(app.repository, app.photoStore, route.id, newTagReader = { TesseractTagReader.create(app) })
                },
                photoFile = photoFile,
                onClose = { if (nav.currentBackStackEntry == entry) nav.popBackStack() },
            )
        }
    }
}
