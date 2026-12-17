// Copyright 2026 Aerium Browser
// SPDX-License-Identifier: GPL-3.0-only

package com.aeriumbrowser.android.ui

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import com.aeriumbrowser.android.api.AeriumCore
import com.aeriumbrowser.android.api.Branding
import com.aeriumbrowser.android.api.Slot
import com.aeriumbrowser.android.api.SurfaceFactory
import com.aeriumbrowser.android.api.SurfaceHost
import com.aeriumbrowser.android.api.ThemeTokens
import com.aeriumbrowser.android.api.ToolbarSpec
import com.aeriumbrowser.android.api.UiProvider
import com.aeriumbrowser.android.ui.surfaces.ClearDataSurface
import com.aeriumbrowser.android.ui.surfaces.MenuSurface
import com.aeriumbrowser.android.ui.surfaces.NewTabSurface
import com.aeriumbrowser.android.ui.surfaces.OnboardingSurface
import com.aeriumbrowser.android.ui.surfaces.SettingsSurface
import com.aeriumbrowser.android.ui.surfaces.SitePanelSurface
import com.aeriumbrowser.android.ui.surfaces.TabSwitcherSurface

/**
 * Material 3 / AMOLED Black implementation of the core's [UiProvider].
 *
 * The bridge discovers this class through ServiceLoader (see
 * `META-INF/services/com.aeriumbrowser.android.api.UiProvider`), so the app only
 * has to include this library for the browser to pick up the whole interface.
 */
class AeriumUiProvider : UiProvider {

    private var core: AeriumCore? = null

    override fun attach(core: AeriumCore) {
        this.core = core
    }

    override fun surface(slot: Slot): SurfaceFactory = when (slot) {
        Slot.SETTINGS -> ComposeSurface { host -> SettingsSurface(core, host) }
        Slot.ONBOARDING -> ComposeSurface { host -> OnboardingSurface(core, host) }
        Slot.MENU -> ComposeSurface { host -> MenuSurface(core, host) }
        Slot.SITE_PANEL -> ComposeSurface { host -> SitePanelSurface(core, host) }
        Slot.NEW_TAB -> ComposeSurface { host -> NewTabSurface(core, host) }
        Slot.TAB_SWITCHER -> ComposeSurface { host -> TabSwitcherSurface(core, host) }
        Slot.CLEAR_DATA -> ComposeSurface { host -> ClearDataSurface(core, host) }
    }

    override fun branding(): Branding = AmoledBranding

    override fun toolbar(): ToolbarSpec = ToolbarSpec(
        ToolbarSpec.Position.BOTTOM,
        listOf(
            ToolbarSpec.Button.BACK,
            ToolbarSpec.Button.FORWARD,
            ToolbarSpec.Button.RELOAD,
            ToolbarSpec.Button.HOME,
            ToolbarSpec.Button.TABS,
            ToolbarSpec.Button.MENU,
            ToolbarSpec.Button.EXTENSIONS,
        ),
    )

    override fun theme(): ThemeTokens = amoledThemeTokens()
}

/** Brand strings and the app logo. */
private object AmoledBranding : Branding {
    override fun appName(): String = "Aerium"

    @DrawableRes
    override fun logo(): Int = R.drawable.ic_aerium_logo
}

/**
 * Bridges a composable into the View world the core expects. Every surface is a
 * [ComposeView] wrapped in [AmoledBlackTheme], so each one gets the same look —
 * and the native chrome gets the matching [ThemeTokens] from [UiProvider.theme].
 */
private inline fun ComposeSurface(
    crossinline content: @Composable (SurfaceHost) -> Unit,
): SurfaceFactory = SurfaceFactory { context: Context, host: SurfaceHost ->
    ComposeView(context).apply {
        setContent {
            AmoledBlackTheme {
                content(host)
            }
        }
    }
}
