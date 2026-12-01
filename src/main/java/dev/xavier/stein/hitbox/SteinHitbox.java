/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.hitbox;

import dev.xavier.stein.loader.api.Chat;
import dev.xavier.stein.loader.api.Entities;
import dev.xavier.stein.loader.api.Game;
import dev.xavier.stein.loader.api.Hud;
import dev.xavier.stein.loader.api.Keys;
import dev.xavier.stein.loader.api.Lang;
import dev.xavier.stein.loader.api.ModConfig;
import dev.xavier.stein.loader.api.ModContext;
import dev.xavier.stein.loader.api.Page;
import dev.xavier.stein.loader.api.Screens;
import dev.xavier.stein.loader.api.Server;
import dev.xavier.stein.loader.api.SteinMod;
import dev.xavier.stein.loader.api.Targeting;
import dev.xavier.stein.loader.api.WorldRender;
import dev.xavier.stein.loader.api.draw.WorldDraw;
import dev.xavier.stein.loader.api.event.ClientTick;
import dev.xavier.stein.loader.api.event.Events;
import dev.xavier.stein.loader.api.event.GameHitboxDraw;
import dev.xavier.stein.loader.api.event.GameStarted;

/**
 * Hitboxes: the game's F3+B boxes, drawn with the player's own style, per group of entities.
 *
 * <p>Only the drawing changes. The boxes are the game's bounding boxes, the entities are the ones
 * the game drew this frame, and nothing is sent to the server or changes how the game plays. What
 * the game does not show stays hidden: no box for an invisible entity, none while the player is
 * blind, none through walls, and none with the HUD hidden (F1). There is deliberately no color for
 * "can be hit again": that is a timer of the server's rules, not a look.
 *
 * <p>While the mod is on, the game's own F3+B boxes are left out ({@link GameHitboxDraw}); by
 * default the mod's follow the same F3+B switch, so nothing changes until the player presses it. A
 * server can turn the boxes off ({@code hitboxes} in steinmod.json's features).
 */
public final class SteinHitbox implements SteinMod {

    static final String MOD_ID = "steinhitbox";

    /** The server feature that turns the boxes off. */
    static final String FEATURE = "hitboxes";

    private static final String CATEGORY = "key.categories.steinhitbox";

    /** The game's blindness effect. */
    private static final int BLINDNESS = 15;

    private final ModContext ctx = ModContext.of(this);
    private final HitboxDrawer drawer = new HitboxDrawer();

    private ModConfig<HitboxConfig> config;

    Keys.Binding key;

    /** -Dsteinhitbox.debugFps=true: logs the frame rate every five seconds (for measuring). */
    private static final boolean DEBUG_FPS = Boolean.getBoolean("steinhitbox.debugFps");

    /**
     * -Dsteinhitbox.debugVanilla=true: the mod draws nothing and leaves the game's F3+B boxes in
     * (for measuring its cost against the game's).
     */
    private static final boolean DEBUG_VANILLA = Boolean.getBoolean("steinhitbox.debugVanilla");

    private long nextFpsLog;

    /** The mod is off for now (a server or the player): the boxes are not drawn. */
    private volatile boolean suspended;

    /** The entities the last drawn frame had (for the debug line). */
    private int lastDrawn;

    HitboxConfig config() {
        return config.get();
    }

    /** After a change in the Panel: saves, and works the colors out again. */
    void changed() {
        config().refresh();
        config.save();
    }

    public SteinHitbox() {
        // The rest starts with the game: the options and keys need it, and listeners registered
        // from a listener of the mod count for the mod.
        Events.on(GameStarted.class, e -> start());
    }

    private void start() {
        config = ctx.config(HitboxConfig.class);
        config().refresh();
        key = Keys.bind("key.steinhitbox.show", Keys.KEY_NONE, CATEGORY);
        Events.on(ClientTick.End.class, e -> tick());
        if (!DEBUG_VANILLA) {
            // The game's own boxes never come out while the mod is on: the mod draws its own.
            Events.on(GameHitboxDraw.class, e -> e.cancel());
            WorldDraw.register(WorldDraw.Layer.AFTER_TRANSLUCENT, this::draw);
        }
    }

    private void tick() {
        HitboxConfig c = config();
        while (key.consumeClick()) {
            if (c.showMode == HitboxConfig.SHOW_TOGGLE && !Screens.isOpen()) {
                c.toggled = !c.toggled;
                config.save();
                Chat.actionBar(Lang.tr(c.toggled ? "steinhitbox.shown" : "steinhitbox.hidden"));
            }
        }
        if (DEBUG_FPS) {
            long now = System.nanoTime();
            if (now >= nextFpsLog) {
                nextFpsLog = now + 5_000_000_000L;
                ctx.log()
                        .info(
                                "fps "
                                        + Game.fps()
                                        + " mode "
                                        + c.showMode
                                        + " shown "
                                        + shown(c)
                                        + " entities "
                                        + lastDrawn);
            }
        }
    }

    /** This frame's boxes, after the translucent terrain (where the game draws its own). */
    private void draw(float partialTicks) {
        HitboxConfig c = config();
        if (suspended || !shown(c) || Hud.isHiddenWithF1() || !Server.allows(FEATURE)) {
            return;
        }
        Object self = Entities.self();
        // Blind, the player cannot see the entities: their boxes would show them.
        if (self == null || Entities.hasEffect(self, BLINDNESS)) {
            return;
        }
        boolean targetOnly = c.showMode == HitboxConfig.SHOW_TARGET;
        Object target = targetOnly || c.targetColorOn ? Targeting.pointedEntity() : null;
        if (targetOnly && target == null) {
            return;
        }
        lastDrawn = WorldRender.drawnEntities();
        drawer.draw(c, self, target, targetOnly, partialTicks);
    }

    /** Whether the show mode has the boxes on now. */
    private boolean shown(HitboxConfig c) {
        return switch (c.showMode) {
            case HitboxConfig.SHOW_ALWAYS, HitboxConfig.SHOW_TARGET -> true;
            case HitboxConfig.SHOW_HOLD -> key.isDown() && !Screens.isOpen();
            case HitboxConfig.SHOW_TOGGLE -> c.toggled;
            default -> Game.hitboxesShown();
        };
    }

    /**
     * A drawing description is not the mod's listener: it keeps running while a server or the
     * player has the mod off, so the mod stops drawing itself.
     */
    @Override
    public void onSuspend() {
        suspended = true;
    }

    @Override
    public void onResume() {
        suspended = false;
    }

    @Override
    public void onPage(Page page) {
        HitboxPage.build(this, page);
    }
}
