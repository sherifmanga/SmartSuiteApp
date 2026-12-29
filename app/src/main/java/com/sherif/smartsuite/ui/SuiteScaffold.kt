package com.sherif.smartsuite.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sherif.smartsuite.R

data class SuiteTab(val labelRes: Int, val iconRes: Int)

val suiteTabs = listOf(
    SuiteTab(R.string.nav_home, painterResource(R.drawable.ic_home)),
    SuiteTab(R.string.nav_capture, painterResource(R.drawable.ic_video)),
    SuiteTab(R.string.nav_qr, painterResource(R.drawable.ic_qr)),
    SuiteTab(R.string.nav_vault, painterResource(R.drawable.ic_graph))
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
                        icon = { Icon(painterResource(tab.iconRes), contentDescription = stringResource(tab.labelRes)) },
                        label = { Text(stringResource(tab.labelRes)) }
                    )
                }
            }
        },
        content = content
    )
}
