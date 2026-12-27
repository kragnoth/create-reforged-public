# Create Reforged

[Create](https://github.com/Creators-of-Create/Create) for Minecraft 26.1.2 and NeoForge, as close to Create 6.0.11 for 1.21.1 as it gets. The mod id stays `create`.

This is an unofficial port by Kragnoth. The Create team did not make it and does not support it, so please report problems here and not to them.

## Requirements

- Minecraft 26.1.2
- NeoForge 26.1.2.130 or newer
- Java 25

Catnip, Ponder and Flywheel are included in the jar. JEI, Jade and Curios are optional.

**Back up your world before you install or update.**

## Building

With JDK 25:

```
./gradlew build
```

The jar lands in `build/libs/`. `./gradlew runClient` starts the game with the mod.

## Addons

Packages and class names are those of Create, so addons for Create 6 on 26.1.2 can be built against it. To build an addon against this source, check it out beside your project and add it to your `settings.gradle`:

```gradle
includeBuild('../create-reforged') {
    dependencySubstitution { substitute module('com.simibubi.create:create') using project(':') }
}
```

Storage on contraptions uses NeoForge's new transfer system. The old methods still work, but are deprecated.

## Licence and credits

Create is made by simibubi and the Create contributors. The code is under the MIT licence, see `LICENSE.md`. Create's textures, models and sounds come from Create 6.0.6 and earlier, when they were still under the MIT licence, apart from a few pictures from this port.
