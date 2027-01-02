# Development roadmap

These are proposed milestones. Test results determine which changes ship. A version number here does not promise a release date or full coverage of another mod.

| Target | Investigation | What to check |
|---|---|---|
| 0.23.0 | Hoppers and inventories (tested) | Idle, open, active and blocked setups at 100, 500, 1,000 and 5,000 hoppers. Check item counts and transfer timing. |
| 0.24.0 | Redstone and block updates (tested) | Update order, comparator output and tick spikes in large circuits. |
| 0.25.0 | Mob sensors and decisions (tested) | Target selection and reaction times in crowded areas. |
| 0.26.0 | Pathfinding (tested) | Route validity, reachability and work per search. |
| 0.27.0 | Entities and collisions (tested) | Movement, pushes and collision results under load. |
| 0.28.0 | Startup (tested) | Cold and warm startup times and peak memory use. |
| 0.29.0 | Models, textures and resources (tested) | Memory after resource reloads and visual consistency. |
| 0.30.0 | Long sessions (world cycling tested) | Retained memory, garbage collection pauses and stability across world changes. |
| 0.31.0 | Networking | Throughput, latency and correct synchronization with multiple players. |
| 0.32.0 | Entities and particles | Frame times, visibility and visual effects. |
| 0.33.0 | Terrain rendering | Chunk rebuild time, frame pacing and visual consistency. |
| 0.34.0 | Regression audit | Compare previous builds and recheck world integrity under sustained load. |

## How we evaluate changes

- Profile a repeatable workload before choosing an optimization. Compare the same scenario with the setting off and on, and against the previous version where possible.
- Record tick times, high percentiles, throughput, memory and garbage collection pauses. For client work, also measure frame times and FPS.
- Check behavior separately from speed. For storage changes, save, unload, reload and verify world data. Run longer stress tests for suspected leaks.
- Keep optimizations optional and use original code without adding runtime dependencies. Document tradeoffs and results that vary between runs.
- Publish versioned builds with release notes and a verified JAR. Keep the [download link](https://github.com/Rakjsu/unburden/releases/latest) independent of the version number.
