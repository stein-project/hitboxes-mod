/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.hitbox;

/**
 * Hitboxes' settings, {@code config/steinhitbox.json}. The field names are the file's keys: they
 * never change (a new option is a new field). Every default draws what the game's F3+B draws: a
 * white box, the red eye line and the blue look line, solid, one pixel wide.
 */
final class HitboxConfig {

    /** Shown while the game's own switch, F3+B, is on: the game's behaviour. */
    static final int SHOW_GAME_SWITCH = 0;

    /** Always shown. */
    static final int SHOW_ALWAYS = 1;

    /** Shown while the mod's key is held. */
    static final int SHOW_HOLD = 2;

    /** The mod's key turns them on and off. */
    static final int SHOW_TOGGLE = 3;

    /** Only the box of the entity under the crosshair. */
    static final int SHOW_TARGET = 4;

    static final int SHOW_COUNT = 5;

    /** One of the SHOW_ constants. */
    int showMode = SHOW_GAME_SWITCH;

    /** The state of the toggle key ({@link #SHOW_TOGGLE}), kept across restarts. */
    boolean toggled = false;

    /** Your own box in third person (the game shows it with F3+B). */
    boolean showSelf = true;

    /**
     * The box the crosshair really aims at: the game tests a box 0.1 block bigger on every side
     * than the one F3+B draws, so the aim turned onto a player before reaching the drawn line.
     */
    boolean realSize = false;

    /** Dashed lines instead of solid ones. */
    boolean dashed = false;

    /** The length of a dash (and of the gap after it), in screen pixels. */
    float dashLength = 6;

    /** The entity under the crosshair gets its own outline color. */
    boolean targetColorOn = false;

    /** That color, RRGGBB. */
    String targetColor = "FFFF55";

    /** Its opacity, in percent. */
    int targetOpacity = 100;

    Style players = new Style();
    Style mobs = new Style();
    Style animals = new Style();
    Style items = new Style();
    Style projectiles = new Style();
    Style others = new Style();

    /** The look of one group of entities. */
    static final class Style {

        /** This group's boxes are drawn. */
        boolean shown = true;

        /** The edges' color, RRGGBB. */
        String outline = "FFFFFF";

        /** The edges' opacity, in percent. */
        int outlineOpacity = 100;

        /** The lines' width, in screen pixels. */
        float lineWidth = 1;

        /** The faces are filled. */
        boolean fill = false;

        /** The faces' color, RRGGBB. */
        String fillColor = "FFFFFF";

        /** The faces' opacity, in percent. */
        int fillOpacity = 25;

        /** The red line at the height of the eyes (living entities). */
        boolean eyeLine = true;

        /** Its color, RRGGBB. */
        String eyeColor = "FF0000";

        /** The blue line where the entity looks, two blocks long. */
        boolean lookLine = true;

        /** Its color, RRGGBB. */
        String lookColor = "0000FF";

        // Worked out by refresh(), not saved.
        transient int outlineArgb;
        transient int fillArgb;
        transient int eyeArgb;
        transient int lookArgb;

        /** Everything but whether the group shows, from {@code o}. */
        void copyLook(Style o) {
            outline = o.outline;
            outlineOpacity = o.outlineOpacity;
            lineWidth = o.lineWidth;
            fill = o.fill;
            fillColor = o.fillColor;
            fillOpacity = o.fillOpacity;
            eyeLine = o.eyeLine;
            eyeColor = o.eyeColor;
            lookLine = o.lookLine;
            lookColor = o.lookColor;
        }

        /** Repairs what a hand-edited file may leave, and works out the colors. */
        void refresh() {
            outlineOpacity = Colors.clampPercent(outlineOpacity);
            fillOpacity = Colors.clampPercent(fillOpacity);
            if (!(lineWidth >= 0.5F && lineWidth <= 5)) {
                lineWidth = 1;
            }
            outlineArgb = Colors.argb(outline, outlineOpacity);
            fillArgb = Colors.argb(fillColor, fillOpacity);
            eyeArgb = Colors.argb(eyeColor, 100);
            lookArgb = Colors.argb(lookColor, 100);
        }
    }

    // Worked out by refresh(), not saved.
    transient int targetArgb;

    /** Group {@code g}'s style ({@link EntityGroups} order), with no new array. */
    Style style(int g) {
        return switch (g) {
            case 0 -> players;
            case 1 -> mobs;
            case 2 -> animals;
            case 3 -> items;
            case 4 -> projectiles;
            default -> others;
        };
    }

    /** The groups in {@link EntityGroups} order. */
    Style[] styles() {
        return new Style[] {players, mobs, animals, items, projectiles, others};
    }

    /** Repairs what a hand-edited file may leave, and works out the colors. */
    void refresh() {
        if (showMode < 0 || showMode >= SHOW_COUNT) {
            showMode = SHOW_GAME_SWITCH;
        }
        if (!(dashLength >= 2 && dashLength <= 32)) {
            dashLength = 6;
        }
        targetOpacity = Colors.clampPercent(targetOpacity);
        targetArgb = Colors.argb(targetColor, targetOpacity);
        if (players == null) {
            players = new Style();
        }
        if (mobs == null) {
            mobs = new Style();
        }
        if (animals == null) {
            animals = new Style();
        }
        if (items == null) {
            items = new Style();
        }
        if (projectiles == null) {
            projectiles = new Style();
        }
        if (others == null) {
            others = new Style();
        }
        for (Style s : styles()) {
            s.refresh();
        }
    }
}
