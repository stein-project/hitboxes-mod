/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.hitbox;

import dev.xavier.stein.loader.api.Entities;
import dev.xavier.stein.loader.api.WorldRender;

/**
 * Draws the boxes of one frame: for every entity the game itself drew this frame, its group's style
 * — the faces, the edges (solid or dashed), the eye line and the look line — all gathered into one
 * draw.
 *
 * <p>Only entities the game showed get a box (never one it left out: too far, out of view, hidden
 * by another mod), never an invisible one, and the boxes are depth-tested like the game's, so none
 * shows through a wall. The box is the entity's own bounding box, the one F3+B draws — not grown by
 * the margin the server's hit test adds.
 *
 * <p>Runs every frame for every entity: nothing here allocates.
 */
final class HitboxDrawer implements Runnable {

    /** What the game adds on every side of a living entity's box when testing the aim. */
    private static final double AIM_BORDER = 0.1;

    /** The game's look line is two blocks long. */
    private static final double LOOK_LENGTH = 2;

    /** No edge is cut into more dashes than this, however close or long. */
    private static final int MAX_DASHES = 64;

    private final EntityGroups groups = new EntityGroups();
    private final double[] box = new double[6];
    private final double[] look = new double[3];
    private final HitboxConfig.Style[] styles = new HitboxConfig.Style[EntityGroups.COUNT];

    // This frame's settings and camera, set by draw() before the batch runs.
    private HitboxConfig config;
    private Object self;
    private Object target;
    private boolean targetOnly;
    private double camX;
    private double camY;
    private double camZ;

    // The current entity's line width and dash length, in blocks.
    private double width;
    private double dash;

    /** This frame's partial tick, for the look lines. */
    private float partialTicks;

    /** Draws this frame's boxes (inside the mod's {@code WorldDraw} layer). */
    void draw(HitboxConfig c, Object self, Object target, boolean targetOnly, float partialTicks) {
        int n = WorldRender.drawnEntities();
        if (n == 0) {
            return;
        }
        this.config = c;
        this.self = self;
        this.target = target;
        this.targetOnly = targetOnly;
        this.partialTicks = partialTicks;
        styles[EntityGroups.PLAYERS] = c.players;
        styles[EntityGroups.MOBS] = c.mobs;
        styles[EntityGroups.ANIMALS] = c.animals;
        styles[EntityGroups.ITEMS] = c.items;
        styles[EntityGroups.PROJECTILES] = c.projectiles;
        styles[EntityGroups.OTHERS] = c.others;
        camX = WorldRender.cameraX();
        camY = WorldRender.cameraY();
        camZ = WorldRender.cameraZ();
        WorldRender.batch(this);
    }

    /** The batch's body: one entity after the other. */
    @Override
    public void run() {
        int n = WorldRender.drawnEntities();
        float pt = partialTicks;
        for (int i = 0; i < n; i++) {
            Object e = WorldRender.drawnEntity(i);
            if (e != null) {
                entity(e, pt);
            }
        }
    }

    private void entity(Object e, float pt) {
        boolean targeted = e == target;
        if (targetOnly && !targeted) {
            return;
        }
        if (e == self && !config.showSelf) {
            return;
        }
        // The game leaves an invisible entity's box out too; showing it would give it away.
        if (Entities.isInvisible(e)) {
            return;
        }
        HitboxConfig.Style s = styles[groups.of(e)];
        if (!s.shown || !WorldRender.entityBounds(e, box)) {
            return;
        }
        double feet = box[1]; // the eye line stays at the eyes when the box grows
        if (config.realSize && Entities.isLiving(e)) {
            grow(AIM_BORDER);
        }
        double cx = (box[0] + box[3]) / 2;
        double cz = (box[2] + box[5]) / 2;
        double dx = cx - camX;
        double dy = (box[1] + box[4]) / 2 - camY;
        double dz = cz - camZ;
        double pixel = WorldRender.pixelSize(Math.sqrt(dx * dx + dy * dy + dz * dz));
        width = s.lineWidth * pixel;
        dash = config.dashLength * pixel;

        if (s.fill && (s.fillArgb >>> 24) != 0) {
            WorldRender.box(box[0], box[1], box[2], box[3], box[4], box[5], s.fillArgb);
        }
        int outline = targeted && config.targetColorOn ? config.targetArgb : s.outlineArgb;
        if ((outline >>> 24) != 0) {
            edges(box[0], box[1], box[2], box[3], box[4], box[5], outline);
        }
        float eye = Entities.eyeHeight(e);
        double eyeY = feet + eye;
        if (s.eyeLine && Entities.isLiving(e)) {
            // A flat rectangle at the eyes, as wide as the box.
            line(box[0], eyeY, box[2], box[3], eyeY, box[2], s.eyeArgb);
            line(box[3], eyeY, box[2], box[3], eyeY, box[5], s.eyeArgb);
            line(box[3], eyeY, box[5], box[0], eyeY, box[5], s.eyeArgb);
            line(box[0], eyeY, box[5], box[0], eyeY, box[2], s.eyeArgb);
        }
        if (s.lookLine && Entities.look(e, pt, look)) {
            line(
                    cx,
                    eyeY,
                    cz,
                    cx + look[0] * LOOK_LENGTH,
                    eyeY + look[1] * LOOK_LENGTH,
                    cz + look[2] * LOOK_LENGTH,
                    s.lookArgb);
        }
    }

    /** Grows the current box by {@code d} on every side. */
    private void grow(double d) {
        box[0] -= d;
        box[1] -= d;
        box[2] -= d;
        box[3] += d;
        box[4] += d;
        box[5] += d;
    }

    /** The twelve edges of the box. */
    private void edges(double ax, double ay, double az, double bx, double by, double bz, int c) {
        if (!config.dashed) {
            WorldRender.boxOutline(ax, ay, az, bx, by, bz, width, c);
            return;
        }
        line(ax, ay, az, bx, ay, az, c);
        line(bx, ay, az, bx, ay, bz, c);
        line(bx, ay, bz, ax, ay, bz, c);
        line(ax, ay, bz, ax, ay, az, c);
        line(ax, by, az, bx, by, az, c);
        line(bx, by, az, bx, by, bz, c);
        line(bx, by, bz, ax, by, bz, c);
        line(ax, by, bz, ax, by, az, c);
        line(ax, ay, az, ax, by, az, c);
        line(bx, ay, az, bx, by, az, c);
        line(bx, ay, bz, bx, by, bz, c);
        line(ax, ay, bz, ax, by, bz, c);
    }

    /** One line in the current width, solid or dashed. */
    private void line(double x1, double y1, double z1, double x2, double y2, double z2, int c) {
        if (!config.dashed) {
            WorldRender.line(x1, y1, z1, x2, y2, z2, width, c);
            return;
        }
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        // Dash, gap, dash...: always a dash at both ends, so the corners stay drawn.
        int dashes = (int) Math.min(MAX_DASHES, Math.max(1, Math.round(length / (2 * dash))));
        double step = 1.0 / (2 * dashes - 1);
        for (int i = 0; i < dashes; i++) {
            double t0 = 2 * i * step;
            double t1 = t0 + step;
            WorldRender.line(
                    x1 + dx * t0,
                    y1 + dy * t0,
                    z1 + dz * t0,
                    x1 + dx * t1,
                    y1 + dy * t1,
                    z1 + dz * t1,
                    width,
                    c);
        }
    }
}
