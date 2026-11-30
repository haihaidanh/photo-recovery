package com.example.animal_ringtone.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Language : Screen("select_language")
    object Onboarding : Screen("onboarding")
    object Setting : Screen("setting")

    object RequestPermission : Screen("request_permission")
    object ResultScan : Screen("result_scan")
    object PreviewWallpaper : Screen("preview_wallpaper")
    object ChangeLanguage : Screen("change_language")
    object ResetRingtone : Screen("reset_ringtone")
    object MyFavorite : Screen("my_favorite")

    object SoundPlaying : Screen("sound_playing?from={from}") {
        fun createRoute(from: String): String {
            return "sound_playing?from=$from"
        }
    }
}