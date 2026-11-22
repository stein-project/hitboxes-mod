/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.hitbox;

import dev.xavier.stein.loader.api.Entities;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Which group of the settings an entity belongs to: players, mobs, animals, items, projectiles or
 * the rest. The answer depends only on the entity's class, so it is worked out once per class and
 * then read from a map (no allocation per entity per frame).
 */
final class EntityGroups {

    static final int PLAYERS = 0;
    static final int MOBS = 1;
    static final int ANIMALS = 2;
    static final int ITEMS = 3;
    static final int PROJECTILES = 4;
    static final int OTHERS = 5;

    static final int COUNT = 6;

    /** The groups' lang keys, in order. */
    static final String[] KEYS = {"players", "mobs", "animals", "items", "projectiles", "others"};

    /** The boxed group numbers, shared: the map's values allocate nothing. */
    private static final Integer[] BOXED = {PLAYERS, MOBS, ANIMALS, ITEMS, PROJECTILES, OTHERS};

    private final Map<Class<?>, Integer> byClass = new IdentityHashMap<>();

    /** The entity's group (one of the constants). */
    int of(Object entity) {
        Integer g = byClass.get(entity.getClass());
        if (g == null) {
            g = BOXED[classify(entity)];
            byClass.put(entity.getClass(), g);
        }
        return g;
    }

    private static int classify(Object entity) {
        if (Entities.isPlayer(entity)) {
            return PLAYERS;
        }
        if (Entities.isProjectile(entity)) {
            return PROJECTILES;
        }
        switch (Entities.kind(entity)) {
            case HOSTILE:
                return MOBS;
            case PASSIVE:
                return ANIMALS;
            default:
                break;
        }
        String type = Entities.typeName(entity);
        if ("Item".equals(type) || "XPOrb".equals(type)) {
            return ITEMS;
        }
        return OTHERS;
    }
}
