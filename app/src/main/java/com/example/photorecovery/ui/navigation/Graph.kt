package com.example.animal_ringtone.ui.navigation

sealed class Graph(val route: String) {

    data object Scan :
        Graph("scan_graph")

    data object Profile :
        Graph("profile_graph")

    data object Battle :
        Graph("battle_graph")
}