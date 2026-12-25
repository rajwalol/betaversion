SusChunkFinder
Finds bases via growth + cluster analysis

Overview
SusChunkFinder scans every vertical section of each nearby loaded chunk on a tick-budgeted schedule. It scores unusual buildup of vines, cave vines, kelp, bamboo, and beehives, and independently groups budding-amethyst positions into geodes. Nearby geodes vote for the chunks around them; only flagged chunks are highlighted. The overlay stays at the configured render height. New flags can be reported in chat, as toasts, or both, with an optional sound and rate limit. The scan reads loaded chunks on the client thread rather than accessing Minecraft world data from a background thread.

Demo
Photo / video coming soon.
Settings
Sensitivity
How many nearby geodes must vote for a chunk before it is highlighted (higher = requires more nearby geodes). Default 1, range 1 to 20.
Growth
Enables the growth-buildup scan that scores vines, cave vines, kelp, bamboo and beehives per chunk. Default on.
Clusters
Enables the amethyst-geode cluster detection. Default on.
Vines
Counts vines toward a chunk's growth score. Default on.
Cave Vines
Counts cave vines toward the growth score. Default on.
Kelp
Counts kelp toward the growth score. Default on.
Bamboo
Counts bamboo toward the growth score. Default on.
Beehives
Counts beehives/bee nests (heavily weighted) toward the growth score. Default on.
Overlay
Draws filled red boxes only for chunks flagged by growth or geode voting. The boxes stay at the
selected render height and have no chunk outline. Default on.
Notifications
Select Both, Toast, Chat, or Off. Default Both. At most five alerts are sent per minute, with a
five-minute cooldown for the same chunk.
Sound Alerts
Plays a sound when a new candidate is reported. Default on.
Show Clusters
Draws boxes around the individual amethyst geode blocks it found. Default on.
Alpha
Opacity of the highlight boxes. Default 50, range 10 to 255.
Sim Distance
How far (in chunks) geode votes spread around each group. Default 4, range 2 to 12.
Render Height
Y coordinate for the chunk overlay. Default 64.0, range -64.0 to 320.0.
Debug
Writes scan scores, source counts, and geode-voting summaries to the client log. Default off.

Growth score
Vines contribute 1 point per 8 blocks, cave vines 1 per 4, kelp 1 per 8, bamboo 1 per 8, and each beehive or bee nest 35 points. A chunk is highlighted at 100 points. Source toggles exclude their counts from the score.
Tips
Growth detection triggers on very overgrown chunks; disable growth types that are naturally common in your biome to reduce false positives.
Cluster detection keys off amethyst geodes, so it is most useful for finding stash bases built inside or near geodes.

Underground player activity
ChunkFinderV2's Player Chunks analysis checks below Y=60 for multiple signs of human activity,
including modified block patterns, storage, hidden ores, and built structures. It requires both
a score threshold and multiple evidence types, and its overlay uses the configured render height.
On servers using AntiEspPaper, unrevealed underground blocks are masked as fake stone; a client
cannot identify a base until the server reveals the real blocks.