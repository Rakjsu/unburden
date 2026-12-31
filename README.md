<p align="center"><img src="docs/page/banner.png" width="880" alt="Unburden: the same game, less weight. NeoForge 1.21.1"></p>

<p align="center">
<a href="https://github.com/Rakjsu/unburden/releases/latest"><img src="docs/page/btn-download.png" width="210" alt="Download"></a>
<a href="https://github.com/Rakjsu/unburden/issues"><img src="docs/page/btn-bugs.png" width="210" alt="Report a bug"></a>
<a href="https://discord.gg/yPHehdCnrg"><img src="docs/page/btn-discord.png" width="210" alt="Discord"></a>
</p>

<p align="center"><b>An optimization mod for NeoForge 1.21.1. It uses less memory and skips work the game does for nothing.</b></p>

It adds no blocks or items. Results stay the same as in the unmodified game, with one deliberate exception: experience orbs merge more, and the total you collect does not change.

<img src="docs/page/head-jobs.png" width="880" alt="One mod, the job of several">

| Part | What it does | Covers the job of |
|---|---|---|
| `recipes` | Checks only the recipes that use an item you placed | FastSuite, FastFurnace, the recipe search of FastWorkbench |
| `structures` | Lays out villages and other jigsaw structures faster, piece for piece the same | Structure Layout Optimizer |
| `states` `shapes` `models` `items` | Keeps one copy of data the game stores many times | FerriteCore |
| `hidden` | Skips mobs and block entities behind solid blocks | EntityCulling |
| `footing` | Finds the block each mob stands on much faster | |
| `collisions` | Stops checking obstacles once a purely vertical move is fully blocked | |
| `sweep` | Checks for blocks in a moving entity's path on the server. Skips ordinary air and looks up each chunk once for small movements | |
| `nearby` | Filters out distant entities before checking collisions and pushes in crowded server sections. Keeps the original order and checks each candidate's current bounds | |
| `village` | Skips columns known to have no points of interest when villagers search for beds, bells and workstations | |
| `heat` | Reuses the fire hazard check for each block state while mobs plan routes. Tag updates clear the saved results | |
| `buffers` | Creates graphics resources for each chunk section layer on its first bind | Sodium, Embeddium |
| `relight` | Groups overlapping redraw requests within each chunk lighting pass on the client | |
| `sky` | Blends sky and fog colors with fewer temporary vectors per frame | |
| `poiread` | Starts reading village points of interest as soon as a saved chunk has passed validation | |
| `autosave` | Prepares an empty temporary file while the server saves players and chunks | |
| `window` | Shares queued chunk work across server ticks to reduce long pauses during exploration | |
| `inflate` | Reuses up to eight DEFLATE decompressors with region buffers enabled | |
| `ioread` | Skips empty write requests after asynchronous region reads | |
| `assembly` | Counts local block indices directly while rebuilding chunk sections | |
| `nbtread` | Reads NBT long arrays in batches after the game's size checks | |
| `rebuild` | Reuses decoded block states while loading each chunk | |
| `biomeload` | Reuses decoded biome entries while loading each chunk | |
| `deflate` | Speeds up DEFLATE region writes at the cost of potentially larger files | |
| `sectors` | Reuses temporary memory for region reads and sizes write buffers based on recent chunks | |
| `drain` | Counts pending unloads without walking the queue | |
| `async` | Checks chunk queues for pending work without building a stream | |
| `ticks` | Skips scanning scheduled block and fluid ticks while all are in the future | |
| `packing` | Saves uniform block and biome palettes without expanding their indices | |
| `guards` | Detects concurrent palette access with a separate lightweight guard per container | |
| `partial` | Releases terrain noise caches after carving and trims initial tick indexes on unfinished chunks | |
| `tasks` | Skips empty priorities and moves queued batches without copying them when possible | |
| `resident` | Shares immutable palette metadata and starts event and tick indexes small | |
| `lightstore` | Keeps fully lit sections compact, including during saves | |
| `scratch` | Reuses small arrays for terrain density sums within each worker thread | |
| `rules` | Checks immutable material and surface rules in order without allocating iterators | |
| `surface` | Reuses a lazy biome lookup within each surface generation context | |
| `tunnels` | Uses a local random generator for each cave tunnel | |
| `aquifers` | Reuses nearby aquifer sites when pressure cannot affect the result | |
| `noise` | Skips unnecessary coordinate wrapping in Perlin and blended terrain noise | |
| `region` | Reuses the central chunk when a generation step requests its own input | |
| `pacing` | Spreads background save checks over multiple ticks in large worlds | |
| `heights` | Skips the block scan when the saved chunk already contains every required heightmap | |
| `palettes` | Groups repeated block IDs when counting local palettes in chunk sections, preserving the game's count order | |
| `unloads` | Fixes a freeze on "Saving worlds" when terrain was still loading | |
| `notices` | Less repeated work on each block update, most of all in redstone. Also trims what The Aether and FallingTree repeat | |
| `layers` | Finds much faster where to place plants and other features in the Nether and in some modded biomes | |
| `islands` | Works out the shape of the End islands once per column. New End terrain took about a third less processor time | |
| `experience` | Merges experience orbs and collects them in batches | Clumps |
| `biomes` `tint` `ambience` | Less biome math in terrain, colors and ambient effects | |

**Already using one of those mods?** You can keep it. If FastSuite, Clumps, Structure Layout Optimizer, FerriteCore or EntityCulling is installed, the matching part turns itself off.

<img src="docs/page/head-walls.png" width="880" alt="Nothing drawn behind walls">
<img src="docs/page/walls.png" width="880" alt="Left: a stone wall. Right: the chests and cows behind it, which the game still draws">
<img src="docs/page/fps.png" width="880" alt="Sodium: about 560 fps. Sodium with Unburden: about 3,000 fps">

This is a test scene built to show the effect. When in doubt, Unburden draws. Players, name tags, glowing mobs and leashes always show. With an Iris shader, shadows are left alone.

<img src="docs/page/head-memory.png" width="880" alt="Less memory">
<img src="docs/page/memory.png" width="880" alt="Without: 1,977 MB. With Unburden: 1,088 MB">

FerriteCore reached 1,118 MB in the same test. The saving grows with the number of mods. In a game with no other mods it was about 50 MB.

<img src="docs/page/head-recipes.png" width="880" alt="Instant recipe lookup">
<img src="docs/page/recipes.png" width="880" alt="Without: 690 microseconds. With Unburden: 80 microseconds">

In All the Mods 10 Aeronautics, with 32,929 crafting recipes, it went from about 2,700 to 145 microseconds.

The game's own check still has the last word on every recipe, and the order is the game's, so two recipes with the same items give the result you would get without the mod.

<img src="docs/page/head-structures.png" width="880" alt="Same structures, built faster">
<img src="docs/page/structures.png" width="880" alt="Without: 3,240 ms. With Unburden: 1,365 ms">

<img src="docs/page/head-bases.png" width="880" alt="Lighter bases">
<img src="docs/page/bases.png" width="880" alt="32 redstone clocks: from 2,876 to 2,124 microseconds per tick. 160 cows: from 3,106 to 2,608">

New in 0.4.0. Part of the redstone gain comes from The Aether and FallingTree, which were in this pack. Without them it is smaller. Hoppers and furnaces barely registered in our tests, so they were left alone.

<img src="docs/page/head-honest.png" width="880" alt="What to expect">

- **It will not raise your frame rate everywhere.** In an ordinary world, with nothing much hidden, we measured no difference. The gain shows in bases full of chests, machines and animals behind walls.
- **It does not replace Sodium, Lithium, ModernFix or ImmediatelyFast.** It was tested next to them.
- **All numbers come from one computer.** Yours will differ.
- **Not tested yet:** a large modpack server with many players online. Two players on a test server worked, with the mod on both sides or only one.

<img src="docs/page/head-install.png" width="880" alt="Install">

1. Install NeoForge 21.1.86 or newer for Minecraft 1.21.1.
2. Put the jar from [Releases](https://github.com/Rakjsu/unburden/releases/latest) in your `mods` folder.

It works on the client, on the server or on both. Players without it can join a server that has it, and the other way around.

**Opened and walked through in these modpacks**, replacing the mods it covers: All the Mods 10, All the Mods 10 Aeronautics, All the Mons, Infinity Legacy II, Techopolis 3 and The Pixelmon Modpack. Each one went from the menu to a new world, the Nether and the End, and back out.

<img src="docs/page/head-settings.png" width="880" alt="Settings">

Open the mod list, pick Unburden and press Config. Each part says what it does and can be turned off, and the screen shows when another mod already does the job. Changes apply after restarting the game.

On a server, edit `config/unburden.properties`: one line per part, `true` or `false`.

<details>
<summary><b>For mod authors</b></summary>

Recipes that keep the game's own check are found by ingredient on their own. If yours has its own `matches`, it is always checked, one by one, so nothing breaks. To have it found by ingredient too, promise that `matches` only says yes when every non-empty ingredient from `getIngredients()` is in the input:

```java
if (ModList.get().isLoaded("unburden")) {
    RecipeHints.ingredientsAreRequired(MyRecipe.class);
}
```

Call it in your mod constructor. It covers that exact class, not its subclasses.

</details>

<details>
<summary><b>Build from source</b></summary>

Java 21.

```
./gradlew build
```

The jar goes to `neoforge/build/libs`. The rules in `core` are plain Java and have their own tests: `./gradlew :core:test`.

</details>

---

All rights reserved: play with it and read the code, but please do not copy or re-upload it. See [LICENSE.md](LICENSE.md). Changes are listed in [CHANGELOG.md](CHANGELOG.md).

Not affiliated with Mojang, Microsoft or the authors of the mods named here. Unburden contains none of their code.
