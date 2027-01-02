# Changelog

## 0.30.0

- Fixed a crash when creating or opening a world with Lithium installed, present since 0.20.0. `guards` now stays off when Lithium, C2ME or Moonrise is installed.
- Fixed world creation hanging with ModernFix installed, present since 0.20.0. `surface` now stays off when ModernFix is installed.
- Fixed a client memory retention issue in `tint`. A color resolver that captured a world could keep it alive after disconnecting. The cache now uses weak references for both the world and its resolvers and discards previous entries on a world change.
- In a targeted test on 0.29.0, the client retained both closed worlds after two cycles. With the fix, all five test worlds and their resolvers were collectible. Total client heap still grew across these cycles.
- A separate server test reloaded 297 chunks 40 times and verified every saved marker. This short stress test does not establish stability over hours of play.

## 0.29.0

- `facelists` trims unused capacity in small face lists when building simple models. Lists stay mutable and keep their identity and order.
- `mipmaps` skips blending when all four pixels have zero alpha and the texture uses transparency-aware blending. The game still handles partial coverage. Both options are client-side and can be disabled separately. Restart after changing settings.
- After three reloads with the default resources, heap usage after collection was 0.42–0.70 MiB lower in two comparisons. Model and texture signatures matched across reloads.
- A test image with a large transparent area took about 44% less time to generate mipmaps. Random alpha values slowed the same operation by about 2–3%. We saw no consistent reduction in total reload time.

## 0.28.0

- The client now builds the character list once per shared Unihex provider during font preparation. Each font keeps its own union and provider order. The font manager clears its lookup table when preparation completes, including on failure.
- With the default resources, Unihex list builds fell from nine to five per launch. These calls allocated about 4.25 MiB less per launch across two pairs of runs. Peak process memory varied, and launch times were close.
- Disable `startup` and restart to use the original font preparation code.

## 0.27.0

- `locality` looks up one entity section directly when the index contains at least 256 sections and the entire search fits in one section after applying the game's margins. Smaller indexes and wider searches keep the ordered traversal. Disable the option and restart to use the original lookup everywhere.
- In two isolated comparisons with 1,024 sections, median lookup time fell by 29–30%. Tests checked section order, hidden and empty sections, early stops, creature pushes and boat collisions.
- Whole tick times varied in pens with 100, 500 and 1,000 cows. Peak ticks were higher with the option enabled in the final comparison. We did not establish a reduction in stutter.

## 0.26.0

- `routes` reuses the first foot cell classification for the final open-space check in the same ground node scan. The evaluator keeps the last set of terrain types and the raw foot type. A new scan gets a new set.
- `routepos` checks the game's existing path cache before creating a lookup function. A miss costs an extra lookup. The game still calculates missing values and clears the cache. Both options can be disabled separately. Restart after changing settings.
- In two comparisons of 200 requests per batch, median search time fell by 33–39% on flat ground and 8–21% in a fence maze. Temporary allocation per search increased from 10.7 to 14.9–17.9 kB on flat ground and decreased from 45.6 to 40.3 kB in the maze.
- Path nodes, costs and reachability matched with the settings off and on. Closing and reopening a passage restored the original routes. All 200 cows reached their destinations in a separate movement test.

## 0.25.0

- `perception` measures each candidate's distance once when sorting ordinary lists of 64 to 2,048 nearby living entities. It keeps equal distances in their original order and checks full precision before changing the list. It does not reuse positions between scans.
- `sites` skips the secondary job site search when a villager's profession has no matching block types and the search area is already loaded. A profession change still clears stale results. Farmers still scan for farmland.
- The game controls scan intervals, visibility and target selection. Both options can be disabled separately. Restart after changing the settings.
- With 500 or 1,000 candidates, median scan time fell by about 75–76% in isolated tests. At 100 candidates the results varied. The sorter reuses 32 KiB of numeric buffers per participating thread.

## 0.24.0

- `wire` calculates redstone dust strength from the four neighboring positions on flat runs with no external power source. It reads live block states in one loaded chunk and keeps the game's update queue and notification order.
- The full calculation still runs at chunk edges, near components, on steps and wherever the surrounding blocks fall outside the supported layout. Set `wire=false` and restart to disable the shortcut.
- In two comparisons with 128 observer clocks, average tick time fell by 34–35%. With 32 clocks the average fell by about 22%, while the 99th percentile varied between runs.

## 0.23.0

- `hoppers` checks each stack's actual limit before trying to push items into a full vanilla barrel, single chest or hopper. It reads the slots again on every attempt so a newly opened slot is available immediately.
- The optimization is limited to standard vanilla hoppers and the standard NeoForge inventory wrapper. Double chests, custom handlers and other inventories keep their existing transfer logic.
- In two comparisons with 5,000 hoppers facing full barrels, median server tick time fell by 63–66%. With active transfers, the median rose by 11–13 microseconds. Results depend on the workload.
- Redstone locking, comparator output, pulling from above and transfer cooldowns stay under game control. Set `hoppers=false` and restart to disable this optimization.

## 0.22.0

- `poiread` overlaps the region read for village points of interest with the wait for saved chunk reconstruction. Up to 128 entries per storage can be waiting for use. Writes and section removals invalidate them. The server still checks the blocks and decodes the records.
- `autosave` starts creating an empty temporary file at the beginning of an automatic save. If the file is late or unavailable, the game creates one as usual. The server still writes the world data, rotates the backup and publishes the file in order. Slow writes and renames can still stall a tick.
- Each option can be disabled separately. Restart after changing the settings.

## 0.21.0

- `window` limits how long the server keeps starting queued chunk tasks between ticks. It leaves pending tasks in order and lets synchronous loads finish. A large batch may take more ticks to complete.
- Stress tests showed lower peak intervals when revisiting saved terrain. At 20 ticks per second, the test did not show a consistent improvement and some trips took longer. A single slow task or a world save can still cause a pause.
- The limit applies to the regular server loop. Startup, shutdown, tick sprints and the world save schedule are unchanged. Turn off `window` to compare behavior after restarting.

## 0.20.0

Cumulative update since 0.5.1. The milestones below group the changes by development version.

- **0.20.0** Reuses up to eight DEFLATE decompressors, skips empty write requests after reads and counts local block indices directly while rebuilding sections on the server thread. See `SectorInput`, `SectorInflaterMixin`, `IoReadMixin`, `AssemblyAccess`, `AssemblyMixin`.
- **0.19.0** Reads NBT long arrays in batches after quota checks and reuses decoded block states and biomes within each chunk. See `LongBatch`, `PaletteDecoder`, `NbtReadMixin`, `PaletteUnpack`, `RebuildMixin`, `BiomeLoadMixin`.
- **0.18.0** Uses DEFLATE level 4, reusable region buffers and constant-time unload queue size checks. Region files may grow and read times can vary. See `UnloadQueue`, `RegionDeflater`, `SectorBuffer`, `SectorInput`, `DeflateMixin`, `DrainMixin`, `SectorReadMixin`, `SectorWriteMixin`, `SectorStorageMixin`, `SectorInflaterMixin`.
- **0.17.0** Checks queues without streams, skips scans before scheduled ticks are due and saves uniform palettes directly. See `AsyncSorterMixin`, `TickScheduleMixin`, `PackingMixin`.
- **0.16.0** Reduces per-palette synchronization overhead and releases carving data and unnecessary task copies. See `PaletteGuard`, `PaletteGuardMixin`, `PartialNoiseAccess`, `PartialCarversMixin`, `PartialTicksMixin`, `TaskQueueMixin`.
- **0.15.0** Shares immutable metadata, keeps lighting compact and reuses temporary density arrays. See `LightBands`, `DensityScratch`, `ResidentPaletteMixin`, `ResidentEventsMixin`, `ResidentTicksMixin`, `LightStoreMixin`, `LightStoreSaveMixin`, `DensityScratchMixin`.
- **0.14.0** Reduces temporary allocations in material rules and surface biome lookups. See `RuleMaterialMixin`, `RuleSurfaceMixin`, `SurfaceBiomeMixin`.
- **0.13.0** Reduces repeated work in tunnel carving, aquifer lookups and terrain noise. See `AquiferSites`, `TunnelRandomMixin`, `AquiferMixin`, `NoiseBlendedMixin`, `NoisePerlinMixin`.
- **0.12.0** Reuses the generation center and spreads background save checks over ticks while keeping explicit saves intact. See `RegionCenterMixin`, `SaveCursor`, `SavePacingMixin`.
- **0.11.0** Creates section buffers on demand, groups lighting redraws and reduces temporary sky and fog vectors. See `SectionBuffer`, `SkyBlend`, `client/BuffersSectionMixin`, `client/BuffersVertexMixin`, `client/RelightMixin`, `client/SkyColorsMixin`, `client/SkyFogMixin`.
- **0.10.0** Avoids redundant height scans and groups repeated block indices when counting palettes. See `ChunkHeightsMixin`, `ChunkPaletteMixin`.
- **0.9.0** Skips empty columns during point of interest searches and reuses fire hazard checks until tags change. See `VillageColumns`, `VillagePoiMixin`, `VillageStorageMixin`, `Heat`, `HeatMixin`.
- **0.8.0** Reduces block collision lookups and keeps the normal path for missing chunks and unusual bounds. See `BlockSweep`, `BlockSweepMixin`.
- **0.7.0** Filters nearby entity searches by occupied columns and updates the index as entities move. See `Nearby`, `NearbyEntityMixin`, `NearbySectionMixin`.
- **0.6.0** Stops checking vertical motion once the path is fully blocked. See `CollisionsMixin`.
- **0.5.2** Releases world and block lookup references after rendering and visibility checks. See `Veil`, `Sight`.

## 0.5.1

- With ModernFix installed and FerriteCore removed, the game no longer opens on a warning that memory usage will be very high. Unburden does that job. The warning still shows if you turn off `states`, `shapes`, `models` or `items`.

## 0.5.0

Exploring new terrain costs less. The world comes out the same.

- `layers`: finds much faster where plants and other features go on each level of the Nether and of some modded caves and biomes.
- `islands`: works out the shape of the End islands once per column instead of at every height. In a large modpack, making new End terrain took about a third less processor time.
- Both can be turned off in the settings screen.

## 0.4.1

- Fixes a Minecraft bug that could freeze the game forever on "Saving worlds" when you left while terrain was still loading.
- Works with NeoForge 21.1.86 or newer. It asked for 21.1.268 before.
- Recipes from other mods that work like the game's own are now found by ingredient too.

## 0.4.0

- Settings screen, opened from the mod list, in English, Portuguese, Spanish, Russian and Chinese.
- Mobs find the block they stand on much faster.
- Asking for all recipes of a type no longer copies the whole list.
- Less repeated work on block updates with The Aether and FallingTree, which shows most in redstone.

## 0.3.4

First public release, for NeoForge 1.21.1.

- Recipe lookup by ingredient for crafting and smelting.
- Faster layout of jigsaw structures, with the same result.
- Less memory for block states, shapes, models and items.
- Mobs and block entities behind solid blocks are not drawn.
- Experience orbs merge and are collected in batches, shared fairly between players standing close together.
- Less biome work in terrain, colors and ambient effects.
- Each part can be turned off in `config/unburden.properties`.
