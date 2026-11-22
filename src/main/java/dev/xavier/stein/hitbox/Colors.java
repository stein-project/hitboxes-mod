/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.hitbox;

import dev.xavier.stein.loader.api.Lang;

/**
 * The colors the Panel offers for lines and faces, and turning a saved RRGGBB with an opacity into
 * the ARGB the drawing takes. The palette starts with the game's own F3+B colors (white, pure red,
 * pure blue); the file takes any RRGGBB.
 */
final class Colors {

    /** RRGGBB of each palette entry. */
    static final String[] HEX = {
        "FFFFFF", "AAAAAA", "555555", "000000", "FF0000", "FF5555", "FFAA00", "FFFF55", "55FF55",
        "00AA00", "55FFFF", "0000FF", "5555FF", "AA00AA", "FF55FF",
    };

    /** The lang key of each entry's name. */
    private static final String[] NAMES = {
        "white",
        "gray",
        "darkGray",
        "black",
        "red",
        "lightRed",
        "orange",
        "yellow",
        "green",
        "darkGreen",
        "aqua",
        "blue",
        "lightBlue",
        "purple",
        "pink",
    };

    /**
     * The game color code closest to each entry, so its name shows in about its color (black as
     * dark gray, to stay readable on the Panel).
     */
    private static final String CODES = "f7884c6ea2b195d";

    private Colors() {}

    /** The palette's names, in the game's language and in about their colors. */
    static String[] names() {
        String[] out = new String[HEX.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = "§" + CODES.charAt(i) + Lang.tr("steinhitbox.color." + NAMES[i]);
        }
        return out;
    }

    /** The palette index of a saved color, or -1 for one picked by hand in the file. */
    static int index(String hex) {
        for (int i = 0; i < HEX.length; i++) {
            if (HEX[i].equalsIgnoreCase(hex)) {
                return i;
            }
        }
        return -1;
    }

    /** RRGGBB (with or without '#') and an opacity in percent as ARGB; white if unreadable. */
    static int argb(String hex, int opacityPercent) {
        int rgb = 0xFFFFFF;
        if (hex != null) {
            String h = hex.startsWith("#") ? hex.substring(1) : hex;
            if (h.length() == 6) {
                try {
                    rgb = Integer.parseInt(h, 16);
                } catch (NumberFormatException e) {
                    rgb = 0xFFFFFF;
                }
            }
        }
        int a = Math.round(clampPercent(opacityPercent) * 2.55F);
        return a << 24 | rgb;
    }

    static int clampPercent(int p) {
        return Math.max(0, Math.min(100, p));
    }
}
