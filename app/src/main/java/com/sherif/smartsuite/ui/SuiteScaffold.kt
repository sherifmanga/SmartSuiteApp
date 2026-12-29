package com.sherif.smartsuite.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.sherif.smartsuite.R

data class SuiteTab(val labelRes: Int, val icon: ImageVector)

val suiteTabs = listOf(
    SuiteTab(R.string.nav_home, Icons.Rounded.Home),
    SuiteTab(R.string.nav_capture, Icons.Rounded.Videocam),
    SuiteTab(R.string.nav_qr, Icons.Rounded.QrCodeScanner),
    SuiteTab(R.string.nav_vault, Icons.Rounded.AccountTree)
)

@Composable
fun SuiteScaffold(
    selected: Int,
    onTabSelected: (Int) -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                suiteTabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { onTabSelected(index) },
                        icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                        label = { Text(stringResource(tab.labelRes)) }
                    )
                }
            }
        },
        content = content
    )
}
