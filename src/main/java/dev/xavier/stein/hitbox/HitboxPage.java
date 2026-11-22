/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.hitbox;

import dev.xavier.stein.loader.api.Keys;
import dev.xavier.stein.loader.api.Lang;
import dev.xavier.stein.loader.api.Option;
import dev.xavier.stein.loader.api.Page;

import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Hitboxes' page in the Panel: when the boxes show, and the style of each group of entities. One
 * group is edited at a time (the "Entities" choice), so the page stays short.
 */
final class HitboxPage {

    /** Sub-options are indented under their option. */
    private static final String INDENT = "  ";

    /** The group being edited: kept while the game runs, so reopening the Panel stays on it. */
    private static int editing = EntityGroups.PLAYERS;

    private HitboxPage() {}

    /** Builds the page; the Panel calls it every time it opens. */
    static void build(SteinHitbox mod, Page page) {
        HitboxConfig c = mod.config();
        page.icon("grid");
        String[] colors = Colors.names();

        page.section(Lang.tr("steinhitbox.section.show"));
        page.option(
                Option.cycle(
                                Lang.tr("steinhitbox.showMode"),
                                names("steinhitbox.showMode.", MODES),
                                () -> c.showMode,
                                v -> {
                                    c.showMode = v;
                                    mod.changed();
                                })
                        .withKey(mod.key::key, mod.key::setKey));
        page.option(
                Option.toggle(
                        Lang.tr("steinhitbox.showSelf"),
                        () -> c.showSelf,
                        v -> {
                            c.showSelf = v;
                            mod.changed();
                        }));
        page.option(
                Option.toggle(
                        Lang.tr("steinhitbox.targetColorOn"),
                        () -> c.targetColorOn,
                        v -> {
                            c.targetColorOn = v;
                            mod.changed();
                        }));
        page.option(
                color(
                                INDENT + Lang.tr("steinhitbox.color"),
                                colors,
                                () -> c.targetColor,
                                v -> c.targetColor = v,
                                mod)
                        .visibleWhen(() -> c.targetColorOn));
        page.option(
                percent(
                                INDENT + Lang.tr("steinhitbox.opacity"),
                                () -> c.targetOpacity,
                                v -> c.targetOpacity = v,
                                mod)
                        .visibleWhen(() -> c.targetColorOn));
        page.option(
                Option.toggle(
                        Lang.tr("steinhitbox.dashed"),
                        () -> c.dashed,
                        v -> {
                            c.dashed = v;
                            mod.changed();
                        }));
        page.option(
                Option.slider(
                                INDENT + Lang.tr("steinhitbox.dashLength"),
                                2,
                                32,
                                1,
                                () -> c.dashLength,
                                v -> {
                                    c.dashLength = (float) v;
                                    mod.changed();
                                },
                                v -> Lang.tr("steinhitbox.pixels", String.valueOf((int) v)))
                        .visibleWhen(() -> c.dashed));

        page.section(Lang.tr("steinhitbox.section.entities"));
        page.option(
                Option.cycle(
                        Lang.tr("steinhitbox.group"),
                        names("steinhitbox.group.", EntityGroups.KEYS),
                        () -> editing,
                        v -> editing = v));
        styleOptions(mod, page, colors);

        page.restore(
                () -> {
                    HitboxConfig d = new HitboxConfig();
                    c.showMode = d.showMode;
                    c.toggled = d.toggled;
                    c.showSelf = d.showSelf;
                    c.dashed = d.dashed;
                    c.dashLength = d.dashLength;
                    c.targetColorOn = d.targetColorOn;
                    c.targetColor = d.targetColor;
                    c.targetOpacity = d.targetOpacity;
                    c.players = d.players;
                    c.mobs = d.mobs;
                    c.animals = d.animals;
                    c.items = d.items;
                    c.projectiles = d.projectiles;
                    c.others = d.others;
                    mod.changed();
                    mod.key.setKey(Keys.KEY_NONE);
                });
    }

    private static final String[] MODES = {"game", "always", "hold", "toggle", "target"};

    /** The options of the group being edited: each reads the group at the moment it is used. */
    private static void styleOptions(SteinHitbox mod, Page page, String[] colors) {
        HitboxConfig c = mod.config();
        Supplier<HitboxConfig.Style> s = () -> c.styles()[editing];
        page.option(
                Option.toggle(
                        Lang.tr("steinhitbox.shown.group"),
                        () -> s.get().shown,
                        v -> {
                            s.get().shown = v;
                            mod.changed();
                        }));
        page.option(
                color(
                        Lang.tr("steinhitbox.outline"),
                        colors,
                        () -> s.get().outline,
                        v -> s.get().outline = v,
                        mod));
        page.option(
                percent(
                        INDENT + Lang.tr("steinhitbox.opacity"),
                        () -> s.get().outlineOpacity,
                        v -> s.get().outlineOpacity = v,
                        mod));
        page.option(
                Option.slider(
                        INDENT + Lang.tr("steinhitbox.lineWidth"),
                        0.5,
                        5,
                        0.5,
                        () -> s.get().lineWidth,
                        v -> {
                            s.get().lineWidth = (float) v;
                            mod.changed();
                        },
                        v ->
                                Lang.tr(
                                        "steinhitbox.pixels",
                                        v == (int) v
                                                ? String.valueOf((int) v)
                                                : String.valueOf(v))));
        page.option(
                Option.toggle(
                        Lang.tr("steinhitbox.fill"),
                        () -> s.get().fill,
                        v -> {
                            s.get().fill = v;
                            mod.changed();
                        }));
        page.option(
                color(
                                INDENT + Lang.tr("steinhitbox.color"),
                                colors,
                                () -> s.get().fillColor,
                                v -> s.get().fillColor = v,
                                mod)
                        .visibleWhen(() -> s.get().fill));
        page.option(
                percent(
                                INDENT + Lang.tr("steinhitbox.opacity"),
                                () -> s.get().fillOpacity,
                                v -> s.get().fillOpacity = v,
                                mod)
                        .visibleWhen(() -> s.get().fill));
        page.option(
                Option.toggle(
                        Lang.tr("steinhitbox.eyeLine"),
                        () -> s.get().eyeLine,
                        v -> {
                            s.get().eyeLine = v;
                            mod.changed();
                        }));
        page.option(
                color(
                                INDENT + Lang.tr("steinhitbox.color"),
                                colors,
                                () -> s.get().eyeColor,
                                v -> s.get().eyeColor = v,
                                mod)
                        .visibleWhen(() -> s.get().eyeLine));
        page.option(
                Option.toggle(
                        Lang.tr("steinhitbox.lookLine"),
                        () -> s.get().lookLine,
                        v -> {
                            s.get().lookLine = v;
                            mod.changed();
                        }));
        page.option(
                color(
                                INDENT + Lang.tr("steinhitbox.color"),
                                colors,
                                () -> s.get().lookColor,
                                v -> s.get().lookColor = v,
                                mod)
                        .visibleWhen(() -> s.get().lookLine));
    }

    /** A choice among the palette, for a color saved as RRGGBB. */
    private static Option color(
            String label,
            String[] names,
            Supplier<String> get,
            Consumer<String> set,
            SteinHitbox mod) {
        return Option.cycle(
                label,
                names,
                () -> Colors.index(get.get()),
                i -> {
                    set.accept(Colors.HEX[i]);
                    mod.changed();
                });
    }

    /** An opacity from 0 to 100%, in steps of 5. */
    private static Option percent(String label, IntSupplier get, IntConsumer set, SteinHitbox mod) {
        return Option.slider(
                label,
                0,
                100,
                5,
                get::getAsInt,
                v -> {
                    set.accept((int) Math.round(v));
                    mod.changed();
                },
                v -> (int) v + "%");
    }

    private static String[] names(String prefix, String[] keys) {
        String[] out = new String[keys.length];
        for (int i = 0; i < keys.length; i++) {
            out[i] = Lang.tr(prefix + keys[i]);
        }
        return out;
    }
}
