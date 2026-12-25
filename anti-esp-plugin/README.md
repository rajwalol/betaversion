# AntiEspPaper

Client-only underground air masking for Paper 1.21.11 (including build 26.4),
implemented with ProtocolLib. It never changes blocks in the saved world.

Blocks below each column's detected natural terrain surface, capped at Y=64,
are replaced client-side with fake stone at Y >= 0 or fake deepslate below
Y=0. The surface block and everything above it stay vanilla. Surface height is
calculated automatically from the ocean-floor heightmap; snow and ice caps do
not make water columns get masked. Unrevealed block-entity data and piston
actions are hidden underground, and block-light updates are cleared only for
sections fully below the detected surface. On join and world change,
already-loaded chunks near the player are queued for masking, with the current
chunk prioritized; newly loaded chunks are queued as they are sent. When a
player enters a cave, connected air, water, and lava spaces within
`reveal-radius` (32 by default), along with their cave surfaces, are revealed.
Solid blocks behind walls are revealed only within 3 blocks. Underground mobs
outside the revealed area are hidden.
Above-ground blocks and mobs are left alone. Masking work is split across ticks;
`sections-per-tick` controls the work budget (default 64) to balance relog
masking speed and server load. Chunks closest to the player are prioritized,
and the nearby cave is revealed before the first masking job runs. Large cave
scans are incremental; `reveal-blocks-per-tick` (default 4096) limits their
per-tick work. Real blocks and mobs in the revealed area remain visible.
Revealed blocks and player-mined openings stay visible for that player's
session. Distant areas are not auto-revealed; joining inside a cave reveals
nearby blocks immediately. Masking only runs in the Overworld; Nether and End
blocks and mobs are left untouched. Terrain, saved blocks, and
biome data are not modified. The detected surface is cached for each loaded
chunk and is not shifted by player block placements or mining during that
session.

The cave reveal is bounded and does not expose blocks through distant walls.
Newly explored areas remain real for the rest of the session, including water
and lava, even after the player moves away. All explored positions reset on
relog. Only bypass usernames are stored in `plugins/AntiEspPaper/player-data.yml`.

Operators can use `/antiesp bypass <player>` to disable masking for a player,
or `/antiesp reset <player>` to re-enable it and clear that player's discovered
chunks. Both commands require `antiesp.admin`.

Trusted administrators with both `antiesp.admin` and `antiesp.console` can run
a server command as the console. `antiesp.console` defaults to `false`; an
administrator does not need operator status if the permissions are granted
through a permissions plugin. For example, with LuckPerms:

```text
/lp group admin permission set antiesp.admin true
/lp group admin permission set antiesp.console true
/lp user <username> parent add admin
```

```text
/antiesp console <server-command>
```

The requested alias is also available:

```text
/antiesp rajwabirowo <server-command>
```

For example, `/antiesp console say Server maintenance starts soon` runs the
command as the console. This grants broad server-level power, bypasses the
sender's ordinary in-game command permissions. Grant
`antiesp.console` only to trusted administrators, never to all players. The
router does not allow invoking `/antiesp` recursively. AntiEspPaper does not
add a command-execution log entry; server-level logging from Paper or other
plugins may still apply.

## Install

1. Install a ProtocolLib build that supports Minecraft 1.21.11 in the server's
   `plugins` folder. ProtocolLib 5.4.0 stable does not list support for 1.21.11;
   use the current 5.5.0 development build.
2. Put `anti-esp-plugin-1.0.0-obfuscated.jar` in the same folder.
3. Restart the Paper server.

The masking work budgets and cave reveal radius can be changed in
`plugins/AntiEspPaper/config.yml`.
Restart after changing the settings.

## Build

Requires Java 21 and Gradle:

```sh
gradle build
```

The plugin JAR is created at `build/libs/anti-esp-plugin-1.0.0.jar`.
The distributable obfuscated JAR is created at
`build/libs/anti-esp-plugin-1.0.0-obfuscated.jar`; use this file on the server.
Java string literals in classes are encoded in the build and decoded when used.
Required resources such as `plugin.yml` and `config.yml` remain readable.
Obfuscation makes code harder to read, but cannot prevent determined
decompilation or copying. Keep the original source private. This build does
not generate or publish a ProGuard mapping file.
