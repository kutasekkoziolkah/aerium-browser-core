// Copyright 2026 Aerium Browser
// SPDX-License-Identifier: GPL-3.0-only

package com.aeriumbrowser.android.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.aeriumbrowser.android.api.AeriumCore;
import com.aeriumbrowser.android.api.BrowsingDataApi;
import com.aeriumbrowser.android.api.Slot;
import com.aeriumbrowser.android.api.SurfaceHost;
import com.aeriumbrowser.android.api.TabInfo;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.Collections;
import java.util.EnumSet;

/** Builds the Purple Swag Material 3 surfaces used by the native browser. */
final class PurpleSwagUi {
    // Material 3 "Purple Swag" — the classic violet tonal palette
    // (source color #6750A4), light scheme.
    private static final int BACKGROUND = 0xFFFEF7FF;
    private static final int CARD = 0xFFFFFFFF;
    private static final int ON_SURFACE = 0xFF1D1B20;
    private static final int MUTED = 0xFF49454F;
    private static final int ACCENT = 0xFF6750A4;
    private static final int ON_ACCENT = 0xFFFFFFFF;

    private PurpleSwagUi() {}

    static View create(Context context, AeriumCore core, SurfaceHost host, Slot slot) {
        // Pick up the Material 3 theme from Material Components when it is
        // available, without hard-coding a generated R.style id.
        int theme = context.getResources().getIdentifier(
                "Theme_Material3_DayNight_NoActionBar", "style", "com.google.android.material");
        Context c = theme == 0 ? context : new ContextThemeWrapper(context, theme);

        ScrollView scroll = new ScrollView(c);
        scroll.setBackgroundColor(BACKGROUND);
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(c, 24);
        box.setPadding(pad, pad, pad, pad);
        scroll.addView(box, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        switch (slot) {
            case SETTINGS:
                box.addView(title(c, "Settings"));
                box.addView(card(c, "Purple Swag",
                        "Material 3 violet palette. Light surface, purple accent."));
                box.addView(button(c, "Clear browsing data", v -> host.open(Slot.CLEAR_DATA)));
                box.addView(button(c, "Back to browser", v -> host.showDefault()));
                break;

            case ONBOARDING:
                box.addView(title(c, "Welcome to Aerium"));
                box.addView(card(c, "A browser built on Chromium",
                        "Fast, private and yours to customize."));
                box.addView(button(c, "Get started", v -> host.showDefault()));
                break;

            case MENU:
                box.addView(title(c, "Menu"));
                box.addView(button(c, "New tab", v -> host.open(Slot.NEW_TAB)));
                box.addView(button(c, "Tabs", v -> host.open(Slot.TAB_SWITCHER)));
                box.addView(button(c, "Site info", v -> host.open(Slot.SITE_PANEL)));
                box.addView(button(c, "Settings", v -> host.open(Slot.SETTINGS)));
                box.addView(button(c, "Close menu", v -> host.close()));
                break;

            case SITE_PANEL: {
                int tabId = host.tabId();
                boolean secure = tabId != SurfaceHost.NO_TAB
                        && core != null && core.sites().isSecure(tabId);
                box.addView(title(c, "Site info"));
                box.addView(card(c, secure ? "Secure connection" : "Connection not marked secure",
                        "Tab " + tabId));
                box.addView(button(c, "Site settings", v -> {
                    if (tabId != SurfaceHost.NO_TAB && core != null) {
                        core.sites().openSettings(tabId);
                    }
                }));
                box.addView(button(c, "Done", v -> host.close()));
                break;
            }

            case NEW_TAB: {
                box.addView(title(c, "New tab"));
                EditText field = new EditText(c);
                field.setHint("Search or type a URL");
                field.setHintTextColor(MUTED);
                field.setTextColor(ON_SURFACE);
                field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
                LinearLayout.LayoutParams fieldParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                fieldParams.bottomMargin = dp(c, 12);
                field.setLayoutParams(fieldParams);
                box.addView(field);
                box.addView(button(c, "Go", v -> {
                    String url = field.getText().toString().trim();
                    if (!url.isEmpty() && core != null) {
                        core.tabs().launch(url);
                        host.showDefault();
                    }
                }));
                break;
            }

            case TAB_SWITCHER:
                box.addView(title(c, "Tabs"));
                if (core == null) {
                    box.addView(card(c, "Tabs unavailable", "The browser core is not attached."));
                } else {
                    for (TabInfo tab : core.tabs().list(false)) {
                        String label = TextUtils.isEmpty(tab.title) ? tab.url : tab.title;
                        box.addView(button(c, label, v -> {
                            core.tabs().select(tab.id);
                            host.showDefault();
                        }));
                    }
                }
                box.addView(button(c, "Back to browser", v -> host.showDefault()));
                break;

            case CLEAR_DATA:
                box.addView(title(c, "Clear browsing data"));
                box.addView(card(c, "All time", "History, site data and cache will be removed."));
                box.addView(button(c, "Clear now", v -> {
                    if (core != null) {
                        core.browsingData().clear(
                                EnumSet.of(BrowsingDataApi.Kind.HISTORY,
                                        BrowsingDataApi.Kind.SITE_DATA,
                                        BrowsingDataApi.Kind.CACHE),
                                BrowsingDataApi.Period.ALL_TIME,
                                Collections.emptySet(),
                                host::close);
                    } else {
                        host.close();
                    }
                }));
                box.addView(button(c, "Cancel", v -> host.close()));
                break;
        }
        return scroll;
    }

    private static int dp(Context c, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, c.getResources().getDisplayMetrics()));
    }

    private static TextView title(Context c, String text) {
        TextView view = new TextView(c);
        view.setText(text);
        view.setTextColor(ACCENT);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        view.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(c, 16);
        view.setLayoutParams(params);
        return view;
    }

    private static MaterialCardView card(Context c, String heading, String body) {
        MaterialCardView card = new MaterialCardView(c);
        card.setCardBackgroundColor(ColorStateList.valueOf(CARD));
        LinearLayout inner = new LinearLayout(c);
        inner.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(c, 16);
        inner.setPadding(pad, pad, pad, pad);

        TextView h = new TextView(c);
        h.setText(heading);
        h.setTextColor(ON_SURFACE);
        h.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        inner.addView(h);

        TextView b = new TextView(c);
        b.setText(body);
        b.setTextColor(MUTED);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        inner.addView(b);

        card.addView(inner, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(c, 12);
        card.setLayoutParams(params);
        return card;
    }

    private static MaterialButton button(Context c, String text, View.OnClickListener listener) {
        MaterialButton button = new MaterialButton(c);
        button.setText(text);
        button.setAllCaps(false);
        button.setBackgroundTintList(ColorStateList.valueOf(ACCENT));
        button.setTextColor(ON_ACCENT);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(c, 6);
        button.setLayoutParams(params);
        return button;
    }
}
