# Birowo Client

A Fabric client for Minecraft 1.21.11, built as a feature-driven shell: the framework, the
interface, the configuration and the command line are in place, and every feature is written
against them.

## Layout

The sources are split into three layers, and the split is the rule the whole project follows.

```
com.birowo.client
├── BirowoClient.java      the entry point; it wires everything together and owns nothing else
│
├── core/                  pure Java, no Minecraft on the classpath
│   ├── command/           the commands of the client and the manager that dispatches them
│   ├── config/            the configuration file and the typed settings it stores
│   ├── event/             the event bus and the events that travel on it
│   ├── feature/           the Feature base class, its categories and the registry
│   ├── gui/               the state of the interface: theme, panels, layout, animations
│   ├── keybind/           the contract for a key binding; the game-backed one is in platform
│   └── util/              small, tested pieces of arithmetic
│
├── features/              the features themselves, one package per group
│   ├── combat/            anchor/crystal/mace tools, JumpReset
│   ├── movement/          AutoSprint, FreeCam
│   ├── render/            ESP, debug overlays and local chunk experiments
│   └── misc/              AutoTool, Anti-Vanish, RelogMeta, SwingSpeed
│
└── platform/              everything that touches Minecraft
    ├── command/           the commands, wired into the Brigadier client command tree
    ├── keybind/           key bindings backed by the key bindings of the game
    ├── combat/            the movement assists used by combat features
    ├── mixin/             the mixins that reach into the game
    ├── render/            the render passes and the primitives that draw in the world
    ├── rotation/          the rotation the server is told about
    ├── screen/            the screens of the client, the interface among them
    └── world/             reading the world
```

A class in `core` never imports a Minecraft class. It reaches the game through a contract that
the `platform` layer implements, which is what makes the core testable: the tests in
`src/test/java` run without the game, and they cover the arithmetic, the event bus, the
configuration, the registry and the state of the interface.

The features in `features` are the one layer that is written against the game itself: a feature
that draws in the world or that reads the player has to speak to Minecraft. What it shares with
the rest of the client — the layers it draws with, the way it looks at the blocks around it —
comes from the `platform` layer.

## Writing a feature

A feature is a subclass of `Feature`. It declares what it is called, which category it is listed
under, and the settings it has:

```java
package com.birowo.client.features.combat;

import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;

public final class ExampleFeature extends Feature {
	private final ConfigValue<Boolean> enabled = setting(ConfigValues.ofBoolean("enabled", true));

	public ExampleFeature() {
		super("example", "Example", "Does something useful.", FeatureCategory.COMBAT);
	}

	@Override
	public void onTick() {
		// runs once per tick, while the feature is enabled
	}
}
```

Registering it is one line in `BirowoClient`:

```java
featureRegistry.register(new ExampleFeature());
```

That is all. A registered feature is ticked by the registry, drawn in the interface under its
category, listed by `.birowo list`, switched with `.birowo toggle example`, and its settings are
written to the configuration file and restored when the client starts again.

## The interface

The interface is opened with the **R** key and is not a feature of its own: it is the window
through which the features are seen. All category panels share a responsive multi-column layout
and can be dragged, collapsed, and scrolled. Use **Search** and **Reset** in the top toolbar to
search for features or restore the default layout with every category visible. Panel positions and
collapsed state are saved when changed and restored when the GUI opens. Click a feature row to
toggle it, right-click or use its three-dot control to expand compact settings inline below that feature,
and click a setting to change it. Sliders, toggles, enum choices, text inputs, keybinds,
block/player pickers, and preset colour swatches use the existing feature settings and keybind
systems. Profiles and a generic macro editor are not
provided; AnchorMacro remains in Combat.

The interface uses rounded, individually surfaced near-black panels with a cyan accent over the
undimmed world. The open/close animation is synchronized across the panels and toolbar, and module
states use animated sliding switches. Panel and setting animations remain frame-time based. Panel
positions are kept in `birowo_gui.json`, apart from feature settings in `birowo.json`. Existing
panel coordinates are restored across openings and compatible older layout versions.

## The features

| Feature      | Category  | What it does                                                  |
| ------------ | --------- | ------------------------------------------------------------- |
| Client HUD   | Client    | shows FPS, coordinates, branded active-module list and toggle notifications |
| Player Radar | Client    | shows nearby players on a circular, configurable radar        |
| Spotify HUD  | Client    | shows an animated Spotify card with album art and playback progress |
| AnchorMacro  | Combat    | places, charges and detonates anchors from a separate key    |
| AimAssist    | Combat    | smoothly assists aim toward selected nearby players or mobs |
| Auto Crystal | Combat    | places on crosshair obsidian or bedrock and breaks crosshair crystals with randomized delay, optional auto-switch/head-bob, kill pause, damage tick, target outline, and deferred disable to finish a break |
| AutoHitCrystal | Combat  | runs an obsidian and crystal placement sequence              |
| AutoInventoryTotem | Combat | restores off-hand totems and can keep a hotbar reserve       |
| AutoMace     | Combat    | selects an enchanted mace for falling attacks and shield stun-slams |
| Criticals   | Combat    | supports jump, minimal-hop and silent attack modes           |
| ShieldBreaker | Combat  | selects an axe when attacking a player who is blocking        |
| TriggerBot  | Combat    | attacks eligible targets under the crosshair                 |
| WTap        | Combat    | briefly releases forward after a sprint hit                  |
| SafeAnchor   | Combat    | covers dangerous respawn anchors using predicted damage      |
| Backtrack    | Combat    | briefly delays movement updates for a recently attacked target; configurable ESP colour and fill |
| KnockbackDelay | Combat  | delays incoming knockback when a player is under the crosshair |
| JumpReset    | Combat    | briefly presses jump when damage is received                |
| AutoSprint   | Movement  | sprints without the sprint key having to be held              |
| FreeCam      | Movement  | lets the camera leave the player                              |
| Freelook     | Movement  | separates camera and player turning with Player/Camera modes |
| AutoTool     | Misc      | puts the right tool into the hand before a block is mined     |
| Anti-Vanish  | Misc      | warns about watched players within a configurable block distance when they appear spectator, invisible, or vanished |
| Name Protect | Misc      | replaces your name with an alias and can mask other players and configured friends |
| AntiTrap     | Misc      | filters selected trap-bait entities and sign screens         |
| FastEXP      | Misc      | throws experience bottles at a configured interval           |
| CrystalOptimizer | Misc | removes attacked crystals locally when not weakened          |
| RelogMeta    | Misc      | disconnects locally after falling below Y=-5 once above Y=63  |
| SwingSpeed   | Misc      | changes the local hand-swing animation                       |
| Fake Stats   | Misc      | displays a configurable, visual-only fake server scoreboard |
| BlockESP     | Render    | scans the full height of loaded chunks within a horizontal range and highlights selected blocks through walls, with RGB, alpha and tracers |
| PlayerESP    | Render    | shows the other players of the server                         |
| Ambiance     | Render    | tints world fog with a configurable colour and intensity      |
| ItemModel    | Render    | adjusts first-person item pose, position, rotation and scale |
| Target       | Render    | marks the entity under the crosshair with a Ghost or rotating Square effect |
| Tracer       | Render    | draws a line to the target the player is looking at           |
| LightDebug   | Render    | shows block-light levels in nearby loaded chunks              |
| ChunkFinderV2 | Render  | scores nearby loaded chunks for player activity, farms and geodes; PlayerChunk requires configurable score and independent evidence thresholds |
| Sus Chunk Finder | Render | scans full chunk height for growth buildup and groups nearby amethyst geodes |
| Netherite Finder | Render | finds nearby ancient debris with block, box and tracer views |
| SpawnerNotifier | Render | marks underground spawners with a red beam and compact mob/location tag |
| Storage ESP | Render | highlights storage blocks in loaded chunks through terrain, with configurable block types, Shulker dye colours, fill opacity and tracers |

Every one of them is switched on and off in the interface, listed by `.birowo list` and
switched with `.birowo toggle <name>`. Their settings are written to `birowo.json` and restored
when the client starts again.

Sus Chunk Finder scans the full height of loaded chunks for vines, cave vines, kelp, bamboo,
beehives and budding amethyst. Flagged chunks show filled red boxes at the configured Render
Height. Notifications can be sent to chat, as toasts, or both, with a sound option and a rate limit.

ChunkFinderV2 PlayerChunk detection uses its own score threshold (default 10) and minimum number
of evidence types, independent of the general finder sensitivity. It checks underground activity
below Y=60 and draws player chunk markers at the configured Render Height. Enable
**Debug Player Chunks** to log candidate scores and evidence when investigating false positives.

On servers using AntiEspPaper, unexplored underground blocks are sent to the client as fake stone.
Client-side finders can only score the real blocks after the server reveals them; they cannot
identify structures hidden by the mask.

SpawnerNotifier works in multiplayer and inspects only chunks already loaded by the client; it
does not request chunks or read live world data from background threads. The Client HUD shows FPS,
player coordinates, enabled modules and module-toggle notifications.
Its module list uses bold, high-contrast text; settings control the list, position, font size,
logo size, text colour, background opacity, spacing, shadow and entry animation. Client HUD settings also
control the active-module edge glow in the Click GUI and its colour. The Player Radar draws player
skin heads on a circular, top-down map with adjustable position, size, range, orientation and
marker colour.
`SpawnerNotifier` scans only loaded chunks for underground spawner block entities, identifies the
configured mob type when that data is available, and draws a red-filled, block-sized outline plus
a beam up to the sky. Its compact tag displays the mob name and coordinates in a rounded box; new
detections play a sound. A spawner marker is removed immediately when its block changes or its
chunk unloads. Its optional `tracer` draws a line from the camera, and `notification` controls the
detection message. It cannot detect chunks the server has not sent to the client.

Right-click a feature to open its settings. The **Keybind** row at the bottom starts key capture;
press a keyboard key or mouse button to bind it, **Escape** cancels capture, and **Backspace**
clears the binding. The same bindings can also be changed in Minecraft's **Options → Controls**
under **Birowo Keys**. Feature bindings are unassigned by default except FreeCam (**V**); the
Click GUI stays on **R**.

KnockbackDelay uses `chance`, `air_delay`, `ground_delay` and `water_check`. Both delay settings
accept values from 0 to 5000 ms (up to five seconds). It only begins on a
self-velocity packet when a living player is within six blocks under the crosshair and the chance
roll succeeds. Air delay is used before three consecutive grounded ticks; ground delay is used
afterward. When activated, the velocity packet and following incoming Play packets are held and
replayed in order after the selected delay. The bounded queue is released immediately if it fills,
the connection changes, or the player enters fluid while `water_check` is enabled.

The module list is headed by **BIROWO CLIENT** and animates rows in and out with a short slide,
fade and scale. Bind **Move the Birowo HUD** under **Options → Controls** to open the HUD layout
editor. Its target list lets you move each Client HUD element (logo, module list, status, and
notifications) independently, as well as other HUD overlays such as Player Radar. Movement eases
smoothly and positions are saved in the client configuration. Category panels are 130 pixels wide, with long feature names trimmed when necessary. Right-clicking
a module expands its settings inline below that module; no separate settings window is opened.

Target marks the entity under the crosshair. `mode` selects the orbiting Ghost or rotating
billboard Square effect; `colour`, `line_width`, `animation_speed`, and `through_walls` configure
its appearance. The marker smoothly follows the target and fades in and out on acquisition.
JumpReset watches for a new damage indication on the local player and briefly supplies a jump
input. `jump_window_ms` controls the duration, and `ground_only` prevents triggering while
airborne. The server still determines the resulting movement and knockback.

SwingSpeed changes only the local hand-swing animation. `duration` is measured in ticks; values
below one are clamped to one to keep the animation valid. `smooth_mining` prevents repeated local
animation restarts while the client is actively breaking a block. Neither setting changes attack
timing or sends additional packets.

RelogMeta disconnects the local client with the reason `relog` after the player has been at or
above Y=63 and then falls below Y=-5. It does not reconnect automatically.

Click Anti-Vanish's player list setting to open the server player picker. Search by name, click
players to select or deselect them, then choose **Save** to apply the list; **Clear** removes the
current selections and **Escape** cancels without saving. Previously saved names stay in the list
even when those players are offline. The `max_distance` slider ranges from **Off** to 256 blocks
(64 by default); **Off** removes the distance limit. Spectators are detected from loaded player
entities or their server player-list game mode; invisibility is detected on loaded entities. Each
newly detected player gets a queued alert: their skin head, including the outer hat layer, spirals
from the top of the screen to the bottom with the Elder Guardian curse sound, followed by a red
“<name> WATCHING YOU” message, then the yellow
“Goodluck Birowo User” sign-off. Alert phases never overlap, and simultaneous detections play
one at a time. Alert text is shown at up to three times its previous size, with screen-width
clamping. The tracker remains visible over the alert dimming, shows **WATCHING YOU** while
detected, changes to **GONE** after three seconds without a detection, and keeps gone entries for
about fifteen seconds. The `detect_spectators` and `detect_invisible` settings control those checks.
This cannot detect players or state that the server never sends to the client.

The Tracer can be drawn in two ways. On the screen it starts in the middle of the screen, at the
crosshair, and ends at the target; the line is always the same width and is never hidden by what
is in front of it. In the world it starts at the eye of the player and ends at the middle of the
target; it is a part of the world, so it grows thinner as it goes further away and it can be
hidden by what stands in front of it. The place of the target on the screen is the one the game
itself computes, with the very matrix it draws the world with.

### The players

The PlayerESP marks every other player with a box, which may be filled, so that a player who is
behind a wall is still to be seen. A line may be drawn to a player as well; it points at the head
of the player, which is the part worth aiming at, and the setting `tracer_target` says whether it
points at the head, at the middle of the body or at the feet.

A player who is behind the camera has no place on the screen, so the line to such a player is
drawn to the edge of the screen in the direction the player lies in. The line is therefore never
lost: it always says where the player is.

### Free look

FreeLook orbits the player in third person without changing the player's rotation. Its `distance`,
`sensitivity`, `through_walls` and `invert_y` settings control the camera. The previous camera
perspective and smooth-camera option are restored when FreeLook is disabled.

### The free camera

Toggle FreeCam with **V**. The camera moves independently with the movement keys, space bar and
sneak key; the mouse wheel changes its speed. `speed_scroll_sensitivity` controls wheel changes.
By default the player's movement and jump inputs remain locked to the values held when FreeCam was
activated. `keep_walking` and `keep_jumping` independently allow those captured inputs to continue.
The camera is not saved as enabled, so it cannot activate by accident when the game is opened.

## The opening animation

When the game opens, the client plays the logo over the title screen: the blue slash burns from
one end to the other, the letter appears out of it, and the name is typed out letter by letter.
The logo holds for a moment and then fades away, leaving the title screen as it was. Pressing
**Escape** skips it.

The same logo is shown when the player joins a server. It is drawn on the HUD rather than as a
screen of its own, so that the player can play while it is on screen: it fades in over the
world, holds for a moment and fades away again.

The animation is split in two, like everything else here. `core/gui/IntroTimeline` and
`core/gui/JoinLogoTimeline` hold the timing and turn a number of seconds into a frame; they are
pure Java and are covered by the tests. `platform/screen/IntroScreen` and
`platform/screen/JoinLogoOverlay` are the stages: they draw the three layers of the logo and ask
the timeline what should be on screen. The layers themselves live in
`assets/birowo/textures/gui/`: `logo_mark.png` for the letter, `logo_slash.png` for the slash and
`logo_word.png` for the name.

## Commands

| Command              | What it does                                  |
| -------------------- | --------------------------------------------- |
| `.birowo`            | lists the commands                            |
| `.birowo list`       | lists every feature and whether it is enabled  |
| `.birowo toggle <f>` | switches a feature on or off                   |
| `.birowo spotify connect` | authorizes the Spotify HUD in the browser |

### Spotify HUD setup

By default, Spotify HUD reads the active Spotify desktop media session on Windows and uses
Spotify's local playback cache if that session is unavailable. To use Birowo's Spotify Web API
fallback (including on other operating systems), create a Spotify developer app and add this exact
redirect URI to its settings:
`http://127.0.0.1:8888/callback`. Copy its Client ID into the Spotify HUD feature's `client_id`
setting, then run `.birowo spotify connect` and approve access in the browser. Connecting enables
the `spotify_api_fallback` setting; local Windows playback remains preferred when available. The
authorization uses PKCE and requests only `user-read-currently-playing`. Refresh tokens are stored
locally in `birowo-spotify.json` in the game's config directory (owner-only permissions on POSIX
file systems); they are not added to `birowo.json` or sent anywhere except Spotify's token endpoint.
The card can be positioned by percentage, scaled, resized, and recoloured in its settings; album
art, playback progress, and the paused state can each be shown or hidden.

## Building

The build uses the Gradle wrapper and needs a Java 21 toolchain, which the toolchain resolver in
`settings.gradle` provisions on its own.

```bash
./gradlew build      # compiles and runs the tests
./gradlew test       # runs the tests only
./gradlew runClient  # starts the game with the client
```

## Configuration

| File          | What it holds                                        |
| ------------- | ---------------------------------------------------- |
| `birowo.json` | the state and the settings of every feature           |
| `birowo_gui.json` | the positions of the panels of the interface       |

Both files are written to the config directory of the game. A key the current build does not know
about is kept verbatim, so a file written by another version never costs the user their settings,
and a file that cannot be parsed is backed up rather than thrown away.
