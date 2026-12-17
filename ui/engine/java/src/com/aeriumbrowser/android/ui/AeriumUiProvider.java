// Copyright 2026 Aerium Browser
// SPDX-License-Identifier: GPL-3.0-only

package com.aeriumbrowser.android.ui;

import androidx.annotation.Nullable;

import com.aeriumbrowser.android.api.AeriumCore;
import com.aeriumbrowser.android.api.Branding;
import com.aeriumbrowser.android.api.Slot;
import com.aeriumbrowser.android.api.SurfaceFactory;
import com.aeriumbrowser.android.api.ThemeTokens;
import com.aeriumbrowser.android.api.ToolbarSpec;
import com.aeriumbrowser.android.api.UiProvider;

import org.chromium.build.annotations.ServiceImpl;

import java.util.Arrays;

/**
 * Material 3 / Purple Swag UI provider used by the Chromium build.
 *
 * The bridge discovers it through ServiceLoader; Chromium's compile_java.py
 * generates the META-INF/services entry from the {@link ServiceImpl} annotation.
 */
@ServiceImpl(UiProvider.class)
public final class AeriumUiProvider implements UiProvider {
    private AeriumCore mCore;

    @Override
    public void attach(AeriumCore core) {
        mCore = core;
    }

    @Override
    public @Nullable SurfaceFactory surface(Slot slot) {
        return (context, host) -> PurpleSwagUi.create(context, mCore, host, slot);
    }

    @Override
    public Branding branding() {
        return new Branding() {
            @Override
            public String appName() {
                return "Aerium";
            }

            @Override
            public int logo() {
                return android.R.drawable.ic_menu_info_details;
            }
        };
    }

    @Override
    public ToolbarSpec toolbar() {
        return new ToolbarSpec(
                ToolbarSpec.Position.BOTTOM,
                Arrays.asList(
                        ToolbarSpec.Button.BACK,
                        ToolbarSpec.Button.FORWARD,
                        ToolbarSpec.Button.RELOAD,
                        ToolbarSpec.Button.HOME,
                        ToolbarSpec.Button.TABS,
                        ToolbarSpec.Button.MENU,
                        ToolbarSpec.Button.EXTENSIONS));
    }

    @Override
    public ThemeTokens theme() {
        return new ThemeTokens(
                0xFFFEF7FF, // background — M3 light violet surface
                0xFFFFFFFF, // surface — white cards
                0xFF1D1B20, // onSurface
                0xFF6750A4, // accent — M3 purple primary
                0x336750A4, // haze — translucent accent
                28f); // Material 3 extra-large corner
    }
}
