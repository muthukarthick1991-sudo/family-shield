package com.familyshield.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.familyshield.app.data.Role

object Routes {
    const val ROLE = "role"
    const val PAIR = "pair"
    const val CONSENT = "consent"
    const val CHILD_HOME = "child_home"
    const val PARENT_HOME = "parent_home"
    const val RULES = "rules"
    const val WEBFILTER = "webfilter"
    const val SCREENTIME = "screentime"
    const val SAFETY = "online_safety"
    const val STRANGER = "stranger_safety"
}

@Composable
fun AppNav(vm: MainViewModel) {
    val nav = rememberNavController()
    val role by vm.role.collectAsState()

    val start = when (role) {
        Role.UNSET -> Routes.ROLE
        Role.CHILD -> Routes.CHILD_HOME
        Role.PARENT -> Routes.PARENT_HOME
    }

    NavHost(navController = nav, startDestination = start) {
        composable(Routes.ROLE) { RoleScreen(vm, nav) }
        composable(Routes.PAIR) { PairScreen(vm, nav) }
        composable(Routes.CONSENT) { ConsentScreen(vm, nav) }
        composable(Routes.CHILD_HOME) { ChildHomeScreen(vm, nav) }
        composable(Routes.PARENT_HOME) { ParentHomeScreen(vm, nav) }
        composable(Routes.RULES) { FamilyRulesScreen(vm, nav) }
        composable(Routes.WEBFILTER) { WebFilterScreen(nav) }
        composable(Routes.SCREENTIME) { ScreenTimeScreen(nav) }
        composable(Routes.SAFETY) { OnlineSafetyScreen(vm, nav) }
        composable(Routes.STRANGER) { StrangerSafetyScreen(nav) }
    }
}
