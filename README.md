# Hitboxes

A [Stein Loader](https://github.com/Stein-Project) mod for Minecraft 1.8.9: the game's F3+B hit boxes, drawn with
your own style.

- **Your style in place of the game's boxes**: edge color, opacity and width, filled faces, the eye height line and
  the look direction line, solid or dashed. The defaults draw exactly what F3+B draws.
- **Per kind of entity**: players, monsters, animals and villagers, items and XP, projectiles and the rest, each with
  its own style, or turned off.
- **Another color for the entity you aim at** (the one under the crosshair).
- **When they show**: with F3+B (as in the game), always, while a key is held, a key that turns them on and off, or
  only the entity you aim at. They hide with F1.
- **Only the drawing changes**: the boxes are the game's own bounding boxes, for the entities the game draws. No box
  for an invisible entity, none while you are blind, none through walls, and no "can be hit again" color.
- Servers can turn the boxes off (`hitboxes`).

## Download

Hitboxes is an official extra: add it in the [Stein Client](https://stein-project.github.io/client/), or by hand: download `Hitboxes.steinmod`
from the [latest release](https://github.com/Stein-Project/hitbox/releases/latest), put it in `.minecraft/mods` and
play with the **Stein Loader** profile.

## Building

You need **JDK 25 or newer**.
The [Stein SDK](https://github.com/Stein-Project/sdk) Gradle plugin prepares Minecraft 1.8.9 for compiling the
first time, from your own installation or from Mojang.

```sh
./gradlew build            # build/libs/Hitboxes.steinmod (also checks the formatting)
./gradlew spotlessApply    # format the code (google-java-format, AOSP style) and add the licence header
./gradlew installMod       # build and copy into .minecraft/mods
```

Before a Stein SDK release (developing the SDK and the mod together), build against a local SDK: in a clone of
[sdk](https://github.com/Stein-Project/sdk) run `./gradlew build publishPlugin`, then here
`./gradlew build -Pstein.sdkDir=<path to that clone>` (the plugin comes from its `build/maven-repo`, the SDK from
its `build/sdk/stein-sdk.jar`).

## Contributing

Bug reports, ideas and pull requests are welcome. Read the
[contributing guide](https://github.com/Stein-Project/.github/blob/main/CONTRIBUTING.md) first; your first pull
request asks you to sign the [CLA](https://github.com/Stein-Project/.github/blob/main/CLA.md). For a change to this
mod, also check in the game on both Vulkan and OpenGL that the boxes match the game's F3+B ones by default, that
invisible entities never get a box, and that nothing is drawn while blind or with F1.

Releases are made by the maintainer: a `v<version>` tag, with `changelog/<version>.en_US.md` (and optionally
`.pt_BR.md`) written first. Each stable release carries the mod's index, `steinmods.json` (see
`.github/workflows/release.yml`).

## Licence

Hitboxes is licensed under the [Mozilla Public License 2.0](LICENSE). Third-party notices are in [NOTICE](NOTICE).
The Stein name and logo are not covered by the licence: see the
[trademark policy](https://github.com/Stein-Project/.github/blob/main/TRADEMARK.md).

Stein is not an official Minecraft product. It is not approved by or associated with Mojang or Microsoft.

Created by [Breno Xavier](https://github.com/brenoxavier).
