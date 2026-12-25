package org.beans

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import org.beans.ui.addbag.AddBagButton
import org.beans.ui.home.CoffeeList
import org.beans.ui.theme.CoffeeTheme

@Composable
fun App(beansAppDatabase: BeansAppDatabase) {
    CoffeeTheme(darkTheme = isSystemInDarkTheme()) {
        Scaffold(
            floatingActionButton = { AddBagButton(beansAppDatabase) },
            floatingActionButtonPosition = FabPosition.EndOverlay
        ) { innerPadding ->
            CoffeeList(beansAppDatabase, innerPadding)
        }
    }
}
