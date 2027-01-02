<p align="center"><img src="docs/page/banner.png" width="880" alt="Unburden. The same game. Less weight."></p>

<p align="center"><a href="https://github.com/Rakjsu/unburden/releases/latest"><img src="docs/page/download.svg" width="240" alt="Download"></a> <a href="https://github.com/Rakjsu/unburden/issues"><img src="docs/page/bugs.svg" width="240" alt="Report a bug"></a> <a href="https://discord.gg/yPHehdCnrg"><img src="docs/page/discord.svg" width="240" alt="Discord"></a></p>

<img src="docs/page/versions.svg" width="880" alt="Minecraft 1.21.1 • NeoForge 21.1.86+ • Java 21 • Client and server">

**Unburden** reduces memory use and repeated work when Minecraft loads chunks, checks nearby entities and searches for recipes. Install it on the client, the server or both. You can turn each optimization on or off separately.

[Benchmarks](#benchmarks) · [Mod coverage](#coverage) · [Installation](#install) · [Tests](#tests) · [Measurements](#measurements) · [Releases](#releases)

<a name="benchmarks"></a>

<img src="docs/page/title-memory.svg" width="880" alt="Memory, recipes and structures">

<img src="docs/page/performance.svg" width="880" alt="Memory use on a server with about 240 mods from 1977 to 1088 MB • Recipe lookup among 13,342 crafting recipes from 690 to 80 µs • Layout time for 226 structure types from 3240 to 1365 ms">

FerriteCore used **1,118 MB** in the same memory test. In a separate test with 32,929 recipes in All the Mods 10 Aeronautics, lookup time dropped from about 2,700 to 145 µs.

<img src="docs/page/title-walls.svg" width="880" alt="Behind the wall">

<img src="docs/page/walls.png" width="880" alt="A solid wall on the left and the chests and cows hidden behind it on the right">

We placed **840 chests and 160 cows** behind a wall to measure the effect of skipping hidden objects. With Sodium installed, enabling Unburden raised the frame rate from about **560 to 3,000 FPS** in this scene. We saw no measurable difference in open areas with few hidden objects.

When visibility is uncertain, Unburden draws the object. Players, name tags, glowing mobs and leashes stay visible.

<img src="docs/page/title-bases.svg" width="880" alt="Inside a busy base">

<img src="docs/page/bases.svg" width="880" alt="32 redstone clocks from 2876 to 2124 µs • 160 cows from 3106 to 2608 µs">

The figures above average two runs in a pack with about 240 mods. Some of the redstone savings came from reducing repeated work in The Aether and FallingTree. All benchmarks on this page come from one computer and cover different scenarios tested during development.

<img src="docs/page/machines.svg" width="880" alt="128 redstone clocks from 5.82 to 3.82 ms per tick • 5,000 hoppers facing full barrels from 8.74 to 3.13 ms per tick • One villager scan among 1,000 mobs from 157.4 to 37.5 µs">

These three come from test worlds without other mods, built to stress one thing at a time. We have not measured them inside a modpack. Smaller bases save less.

<img src="docs/page/title-travel.svg" width="880" alt="Exploration and autosaves">

When you return to a village, the server starts reading data about beds and workstations before it rebuilds saved chunks. During autosaves, it prepares an empty temporary file while saving players and chunks.

<img src="docs/page/travel.svg" width="880" alt="Total time waiting for village data from 148.4 to 24.4 ms • Average time per autosave from 31.2 to 20.9 ms">

**Test setup** · We ran two trips per configuration on an uncapped test server. Each trip covered 297 chunks and three return visits. We switched `poiread` and `autosave` on and off together and kept the other settings unchanged.

> Saves can still cause pauses. During a separate integrity test with a build running in the background, one save took 179 ms. The server thread still writes world data and rotates the backup.

<a name="coverage"></a>

<img src="docs/page/title-coverage.svg" width="880" alt="Which features does Unburden cover?">

| Mod | Feature covered | Setting |
|---|---|---|
| FastSuite and FastFurnace | Crafting and furnace recipe lookup | `recipes` |
| FastWorkbench | Recipe lookup only. The crafting screen and item handling remain separate | `recipes` |
| FerriteCore | Shared data for block states, shapes, models and items | `states`, `shapes`, `models`, `items` |
| EntityCulling | Skipping hidden entities and block entities | `hidden` |
| Clumps | Merging and collecting experience orbs | `experience` |
| Structure Layout Optimizer | Planning jigsaw structures such as villages | `structures` |

Unburden disables the matching optimization when it detects FastSuite, Clumps, FerriteCore, EntityCulling or Structure Layout Optimizer. With Lithium, `guards` stays off. With ModernFix, `surface` stays off. Merging experience orbs changes the number of orbs while preserving the total experience you collect.

**Lithium, ModernFix, Sodium and ImmediatelyFast** provide features beyond this list. We recommend keeping them if your pack uses them.

<img src="docs/page/title-areas.svg" width="880" alt="Optimizations by area">

| Area | What changes |
|---|---|
| Memory | Shares palette metadata, keeps uniform lighting compact and reuses temporary arrays. |
| Terrain | Avoids repeated calculations for noise, caves, aquifers and biomes. |
| Terrain colors | Keeps a separate color cache for the current world on each thread. World and resolver references are weak. |
| Models and textures | Trims spare space in small face lists and skips blending fully transparent groups of four pixels in mipmaps. |
| Font loading | Shares character lists for the same Unihex provider during font preparation. |
| Entity queries | Looks up one section directly when the search and its margins fit inside it and the index has at least 256 sections. |
| Navigation | Checks known cells first and avoids a repeated foot check during ground path searches. |
| Mob sensors | Reuses distances within a single scan and skips empty secondary job site searches for villagers. |
| Entities | Filters distant neighbors and reduces repeated collision and navigation checks. |
| Redstone | Reads neighboring dust directly on flat runs without external power. Leaves update scheduling to the game. |
| Hoppers | Checks each stack’s actual limit before trying to push into full barrels, single chests and hoppers. Rechecks each attempt. |
| Server | Spreads queued chunk work across ticks and skips scans until a block or fluid tick is due. |
| Storage | Reuses buffers and decompressors and speeds up palette reconstruction. Faster compression can produce larger region files. |
| Client | Delays buffer creation until first use and groups overlapping lighting updates. |

<a name="install"></a>

<img src="docs/page/title-install.svg" width="880" alt="Installation and settings">

1. Install Java 21 and NeoForge 21.1.86 or newer for Minecraft 1.21.1.
2. Download the [latest JAR](https://github.com/Rakjsu/unburden/releases/latest) and put it in your `mods` folder.
3. Start the game and open **Mods → Unburden → Config** to adjust individual settings.

On a server, edit `config/unburden.properties`. Change one line at a time to compare results. Restart the game or server for the changes to take effect.

```properties
poiread=true
autosave=true
window=true
```

Players without Unburden can join a server that runs it. You can also use it on the client alone.

<a name="tests"></a>

<img src="docs/page/title-tests.svg" width="880" alt="How we tested 0.30.0">

| Check | Result |
|---|---|
| Unit tests and GameTests | Passed with Unburden on and off |
| Comparison with optimizations disabled | Same results in every check |
| New world, Nether, End and exit | All the Mods 10, All the Mons and Techopolis 3 |
| Techopolis 3 with every original mod kept | Passed, next to Lithium, ModernFix, Sodium and FerriteCore |
| Conflicts with the other mods in the pack | None in those three, Infinity Legacy II and The Pixelmon Modpack |
| Saved terrain, tested in 0.22.0 | 891 chunk loads and 21,384 sections checked |
| World saves, tested in 0.22.0 | Both `level.dat` and `level.dat_old` passed the read check |

Earlier versions were also opened in All the Mods 10 Aeronautics. We have yet to test C2ME, Moonrise, or a large server with many players online.

<a name="measurements"></a>

<img src="docs/page/title-details.svg" width="880" alt="Detailed measurements">

Each test isolates one change in a world without other mods. Newest first.

### Closing worlds in 0.30.0

A terrain color callback that references a world could keep it in memory after leaving the game. In a targeted test with that callback, **both closed worlds remained reachable** on 0.29.0. After the fix, all five closed worlds and callbacks were collected. Total client heap still grew, so this result applies only to the tracked objects.

In a separate server stress test, 40 returns to the same region passed 11,880 saved block checks. After unloading, heap usage after collection went from 206.59 to 207.11 MiB. The longest tick interval during the returns was 73.18 ms.

### Models and textures in 0.29.0

After three resource reloads, Java heap usage after forced collection was **0.70 MiB lower** in one comparison and **0.42 MiB lower** in the other. We checked vertex data and texture pixels after each reload. The signatures matched with both options off and on.

Generating four mipmap levels for a 256 × 256 test texture with a fully transparent region covering 75% of the image took **283–285 µs**, down from **508–511 µs**. Opaque results varied. Random alpha values made the same operation about 2–3% slower. Total reload time showed no consistent improvement.

### Font loading in 0.28.0

On the client, sharing character lists during font preparation cut Unihex list builds from **nine to five**. In four launches, those calls allocated about **8.1 MiB** with the option enabled and **12.4 MiB** with it disabled. All seven font unions kept the same character counts and iteration order.

The client reached the title screen in 12.73–13.08 seconds. We saw no consistent drop in peak process memory. These measurements cover a standalone development client with the default resources.

### Local entity queries in 0.27.0

With 1,024 indexed sections, median section lookup time fell from **157 to 111 ns** and **160 to 112 ns** per query. Each batch used 4,096 boxes, including searches that crossed section boundaries. Both configurations visited the same number of sections.

This measures section selection alone. In separate pens with 100, 500 and 1,000 cows, tick times showed no consistent improvement. Peak ticks were higher with the option enabled in the final comparison.

### Ground paths in 0.26.0

For batches of 200 path requests, median search time fell by **33–39% on flat ground** and **8–21% in a fence maze**. Both runs produced the same paths with the options off and on, including after closing and reopening a passage.

Temporary allocation per request rose from 10.7 to 14.9–17.9 kB on flat ground and fell from 45.6 to 40.3 kB in the maze. We measured 51 batches after 120 warmup batches in each scenario. These figures cover path searches only. In a separate movement test, all 200 cows reached their destinations in both configurations.

### Mob sensors in 0.25.0

With 1,000 nearby creatures, a villager's median scan time fell from **157.5 to 37.8 µs** and **157.3 to 37.2 µs** in two comparisons. At 100 candidates the second comparison was nearly even. Lists below 64 entries still use the original sort.

We measured one observer scanning a fixed crowd, using 51 batches of 64 scans after warmup. These figures cover the sensor call only. The game still determines when mobs scan, what they see and how they react.

### Redstone dust in 0.24.0

With 128 observer clocks driving flat dust lines, average server tick time fell from **5.80 to 3.83 ms** and **5.83 to 3.80 ms** in two comparisons. We measured 900 ticks after 300 warmup ticks per run on an uncapped test server, changing only `wire`.

With 32 clocks the average also fell, but the slowest ticks varied between runs. Signal traces matched with and without the shortcut, including a separate test with comparators and pistons.

### Full hopper outputs in 0.23.0

With 5,000 hoppers pushing into full barrels, median server tick time fell from **8.67 to 2.98 ms** in one comparison and **8.81 to 3.27 ms** in the other. Each run measured 900 ticks after 300 warmup ticks on an uncapped test server. Only `hoppers` changed between runs.

During active transfers the median rose by 11–13 microseconds. All four runs delivered the same 745,000 items. Set `hoppers=false` to compare results on your own server.

<a name="releases"></a>

<img src="docs/page/title-releases.svg" width="880" alt="Release history">

| Version | Highlights |
|---|---|
| [0.30.0](https://github.com/Rakjsu/unburden/releases/tag/v0.30.0) | Fixes for Lithium and ModernFix, and closed worlds held by terrain color callbacks |
| [0.29.0](https://github.com/Rakjsu/unburden/releases/tag/v0.29.0) | Model face lists and transparent mipmaps |
| [0.28.0](https://github.com/Rakjsu/unburden/releases/tag/v0.28.0) | Unicode font loading on the client |
| [0.27.0](https://github.com/Rakjsu/unburden/releases/tag/v0.27.0) | Local entity queries in larger worlds |
| [0.26.0](https://github.com/Rakjsu/unburden/releases/tag/v0.26.0) | Ground pathfinding and repeated cell checks |
| [0.25.0](https://github.com/Rakjsu/unburden/releases/tag/v0.25.0) | Distance sorting for crowded areas and villager job site checks |
| [0.24.0](https://github.com/Rakjsu/unburden/releases/tag/v0.24.0) | Faster signal checks on flat redstone dust lines |
| [0.23.0](https://github.com/Rakjsu/unburden/releases/tag/v0.23.0) | Fewer failed hopper transfers into full inventories |
| [0.22.0](https://github.com/Rakjsu/unburden/releases/tag/v0.22.0) | Earlier village data reads and temporary file preparation during autosaves |
| [0.21.0](https://github.com/Rakjsu/unburden/releases/tag/v0.21.0) | Time limits for queued chunk work between ticks |
| [0.20.0](https://github.com/Rakjsu/unburden/releases/tag/v0.20.0) | Cumulative improvements to memory use, terrain, entities and storage |
| [0.5.1](https://github.com/Rakjsu/unburden/releases/tag/v0.5.1) | Fix for the ModernFix memory warning |

[Full changelog](https://github.com/Rakjsu/unburden/blob/main/CHANGELOG.md) · [All releases](https://github.com/Rakjsu/unburden/releases)

<img src="docs/page/title-next.svg" width="880" alt="What we want to measure next">

- How latency and throughput change as more players connect.
- Which operations still cause long autosaves under load.
- Startup time and server performance with multiple players online.

[Development roadmap and testing criteria](https://github.com/Rakjsu/unburden/blob/main/ROADMAP.md)

<details>
<summary><b>For mod authors</b></summary>

Recipes that use the standard matching logic participate in ingredient lookup automatically. If your custom `matches` method always requires the listed ingredients, register the recipe class in your mod constructor.

```java
if (ModList.get().isLoaded("unburden")) {
    RecipeHints.ingredientsAreRequired(MyRecipe.class);
}
```

Registration applies only to that exact class. Register subclasses separately.

</details>

<details>
<summary><b>Build from source</b></summary>

Run `./gradlew build` with JDK 21. The JAR goes to `neoforge/build/libs`. Run `./gradlew :core:test` to test the Java core.

</details>

---

<p align="center"><a href="https://github.com/Rakjsu/unburden/releases/latest"><img src="docs/page/download.svg" width="240" alt="Download"></a> <a href="https://github.com/Rakjsu/unburden/issues"><img src="docs/page/bugs.svg" width="240" alt="Report a bug"></a> <a href="https://discord.gg/yPHehdCnrg"><img src="docs/page/discord.svg" width="240" alt="Discord"></a></p>

[License](https://github.com/Rakjsu/unburden/blob/main/LICENSE.md) · All rights reserved.
