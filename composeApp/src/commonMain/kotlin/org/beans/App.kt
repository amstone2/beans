package org.beans

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import org.beans.ui.AddBeanDialogButton
import org.beans.ui.BeansList
import org.beans.ui.CoffeeTheme

@Composable
fun App(beansAppDatabase: BeansAppDatabase) {
    CoffeeTheme(darkTheme = isSystemInDarkTheme()) {
        Scaffold(
            floatingActionButton = { AddBeanDialogButton(beansAppDatabase) },
            floatingActionButtonPosition = FabPosition.EndOverlay
        ) { innerPadding ->
            BeansList(beansAppDatabase, innerPadding)
        }
    }
}
