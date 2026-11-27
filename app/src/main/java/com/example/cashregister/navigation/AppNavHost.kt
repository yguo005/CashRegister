package com.example.cashregister.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cashregister.ui.screens.HistoryDetailScreen
import com.example.cashregister.ui.screens.HistoryScreen
import com.example.cashregister.ui.screens.HomeScreen
import com.example.cashregister.ui.screens.ManagerScreen
import com.example.cashregister.ui.screens.RestockScreen

@Composable
fun AppNavHost(modifier: Modifier = Modifier){
    // The navController remembers which screen is showing and the back stack
    // rememberNavController():creates the object that tracks the back stack, the pile of screens you've visited.
    // navigate(...) pushes a screen onto the pile, and the system Back gesture pops one off.
    val navController = rememberNavController()

    //NavHost { ... }: the area that shows whichever screen is on top of the back stack.
    NavHost(
        navController = navController,
        startDestination = Routes.HOME, // first screen when the app opens
        modifier = modifier
    ) {
        //composable(route) { ... }: "when the route is X, show this screen".
        composable(Routes.HOME){
            HomeScreen(onManagerClicked = {navController.navigate(Routes.MANAGER)}) //Routes.MANAGER is the String "manager" from the Routes object.
        }
        composable(Routes.MANAGER){
            ManagerScreen(
                // navigate(): for "go forward".
                onHistoryClicked = {navController.navigate(Routes.HISTORY)},
                onRestockClicked = {navController.navigate(Routes.RESTOCK)}
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                onPurchaseClicked = {id-> navController.navigate(Routes.historyDetail(id))} //a lambda that receives the id from HistoryScreen, builds "history/2", and navigates.
            )
        }

        composable (
            // the pattern "history/{purchaseId}"
            route = Routes.HISTORY_DETAIL,
            //tells Navigation that the {purchaseId} part is an Int
            arguments = listOf(navArgument("purchaseId"){type = NavType.IntType})
        ) {backStackEntry -> // { backStackEntry -> ... }: it carries the arguments taken from the route.
            val id = backStackEntry.arguments?.getInt("purchaseId")?: 0 //reads the number back out of the route. arguments could be null, so it uses ?. and ?:
            HistoryDetailScreen(
                purchaseId = id,
                onBackClicked = {navController.popBackStack()}
            )
        }
        composable(Routes.RESTOCK){
            //popBackStack(): for "go back"
            RestockScreen(onCancelClicked = {navController.popBackStack()}) // Removes the top screen from the back stack, so return to whatever is underneath. Restock was opened from Manager, so that's Manager
        }
    }
}