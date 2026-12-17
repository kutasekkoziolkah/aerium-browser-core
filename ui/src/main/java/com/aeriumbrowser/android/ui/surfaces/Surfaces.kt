// Copyright 2026 Aerium Browser
// SPDX-License-Identifier: GPL-3.0-only

package com.aeriumbrowser.android.ui.surfaces

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeriumbrowser.android.api.AeriumCore
import com.aeriumbrowser.android.api.BrowsingDataApi
import com.aeriumbrowser.android.api.Slot
import com.aeriumbrowser.android.api.SurfaceHost
import java.util.EnumSet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AmoledScaffold(
    title: String,
    host: SurfaceHost,
    content: @Composable () -> Unit,
) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = { host.close() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            content()
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B0B0D)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun FullWidthButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(text)
    }
}

@Composable
private fun FullWidthOutlinedButton(text: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(text)
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun SettingsSurface(core: AeriumCore?, host: SurfaceHost) {
    AmoledScaffold("Settings", host) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                InfoCard(
                    "AMOLED Black",
                    "True black background and surface. Warm amber accent. Material 3 shapes and type.",
                )
            }
            item { FullWidthButton("Clear browsing data") { host.open(Slot.CLEAR_DATA) } }
            item { FullWidthOutlinedButton("Back to browser") { host.showDefault() } }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun OnboardingSurface(core: AeriumCore?, host: SurfaceHost) {
    AmoledScaffold("Welcome to Aerium", host) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            InfoCard("A browser built on Chromium", "Fast, private and yours to customize.")
            FullWidthButton("Get started") { host.showDefault() }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun MenuSurface(core: AeriumCore?, host: SurfaceHost) {
    AmoledScaffold("Menu", host) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { FullWidthButton("New tab") { host.open(Slot.NEW_TAB) } }
            item { FullWidthButton("Tabs") { host.open(Slot.TAB_SWITCHER) } }
            item { FullWidthButton("Site info") { host.open(Slot.SITE_PANEL) } }
            item { FullWidthButton("Settings") { host.open(Slot.SETTINGS) } }
            item { FullWidthOutlinedButton("Close menu") { host.close() } }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun SitePanelSurface(core: AeriumCore?, host: SurfaceHost) {
    val tabId = host.tabId()
    val secure = tabId != SurfaceHost.NO_TAB && core?.sites()?.isSecure(tabId) == true

    AmoledScaffold("Site info", host) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            InfoCard(
                if (secure) "Secure connection" else "Connection not marked secure",
                "Tab $tabId",
            )
            FullWidthButton("Site settings") {
                if (tabId != SurfaceHost.NO_TAB) core?.sites()?.openSettings(tabId)
            }
            FullWidthOutlinedButton("Done") { host.close() }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun NewTabSurface(core: AeriumCore?, host: SurfaceHost) {
    var query by remember { mutableStateOf("") }

    AmoledScaffold("New tab", host) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search or type a URL") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            FullWidthButton("Go") {
                val url = query.trim()
                if (url.isNotEmpty()) {
                    core?.tabs()?.launch(url)
                    host.showDefault()
                }
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun TabSwitcherSurface(core: AeriumCore?, host: SurfaceHost) {
    val tabs = core?.tabs()?.list(false).orEmpty()

    AmoledScaffold("Tabs", host) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(tabs, key = { it.id }) { tab ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0B0B0D)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            core?.tabs()?.select(tab.id)
                            host.showDefault()
                        },
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            tab.title.ifBlank { tab.url },
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(tab.url, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                }
            }
            item { FullWidthOutlinedButton("Back to browser") { host.showDefault() } }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun ClearDataSurface(core: AeriumCore?, host: SurfaceHost) {
    AmoledScaffold("Clear browsing data", host) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            InfoCard("All time", "History, site data and cache will be removed.")
            FullWidthButton("Clear now") {
                core?.browsingData()?.clear(
                    EnumSet.of(
                        BrowsingDataApi.Kind.HISTORY,
                        BrowsingDataApi.Kind.SITE_DATA,
                        BrowsingDataApi.Kind.CACHE,
                    ),
                    BrowsingDataApi.Period.ALL_TIME,
                    emptySet<String>(),
                ) { host.close() }
            }
            FullWidthOutlinedButton("Cancel") { host.close() }
        }
    }
}
