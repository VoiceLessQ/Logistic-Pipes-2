# Logistic Pipes 2

A revival of [Logistics Pipes](https://github.com/RS485/LogisticsPipes), ported from Forge 1.12.2 to Minecraft **1.21.1** on **NeoForge, Forge and Fabric** — bringing the classic request-based item routing, automated crafting, and modular chassis pipes back to modern Minecraft.

See the original [CurseForge page](https://www.curseforge.com/minecraft/mc-mods/logistics-pipes) for background on what the mod has been since its 1.4.x days.

> **Beta / work in progress.** Expect bugs, crashes, missing polish, and the occasional broken feature. Back up your worlds before testing, and please open an issue if something goes wrong — noisy reports are more useful than silent frustration.

## NeoForge, Forge or Fabric?

One universal jar runs on all three loaders for Minecraft 1.21.1. Drop the same file into `mods/` and add the dependencies for your loader:

| Loader | Version | Also needed |
| --- | --- | --- |
| NeoForge | 21.1.x | [Kotlin for Forge](https://www.curseforge.com/minecraft/mc-mods/kotlin-for-forge) 5.x |
| Forge | 52.x | [Kotlin for Forge](https://www.curseforge.com/minecraft/mc-mods/kotlin-for-forge) 5.x |
| Fabric | Loader 0.16+ | [Fabric API](https://modrinth.com/mod/fabric-api) and [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin) 1.13.12+ |

Client and server must both use the universal jar. For Minecraft 1.20.1 (Forge and NeoForge 47.x) use the 0.0.6 release from the `1.20.1` branch; that line only gets crash fixes.

## What is Logistic Pipes

A logistics mod that lets you build pipe networks capable of requesting items on demand, automatically sorting inventory, and triggering crafting chains. Pipes connect to any inventory and route items intelligently based on your configured rules — no constant item flow, no lost items, just point-to-point delivery driven by what you ask for.

![Storage hall: sorted chests, a request table, crafting pipes and a furnace on one pipe line](docs/storage-hall.jpg)

## Status

Work in progress, but **feature-complete vs LP 1.12.2 upstream**. The migration ported the full 1014-file LP1 `dev` source; only 18 1.12.2-only legacy files (ASM coremods, OreDict recipe conditions, old `IGuiHandler` API, naming-collision utility classes) are intentionally not ported — each of those is either superseded by a modern equivalent (Mixins instead of coremod ASM, Tags instead of OreDict) or removed because the integrated mod doesn't exist on modern versions.

Core gameplay (placing pipes, routing, requesting, chassis modules, crafting) is fully functional. Polish and third-party integrations are the main outstanding work. See [MIGRATION.md](MIGRATION.md) for a detailed checkpoint and [CHANGELOG.md](CHANGELOG.md) for recent changes.

## Known Limitations

- **Mod integrations depend on the loader**: JEI and Storage Drawers work on all three loaders, CC: Tweaked on NeoForge and Fabric. Applied Energistics 2, The One Probe and EnderStorage work on NeoForge only, since those mods have no official Forge or Fabric build for 1.21.1. BuildCraft, IndustrialCraft 2, Thermal and NEI support is not ported; most of those mods have no modern release.
- **Items-in-transit rendering** — visible but still being polished.
- **No world upgrade path from 1.12.2 saves**: legacy data fixers are not ported.

## Planned

- Published API jar so addons can be built against a stable surface
- Performance improvements (render caching, dirty-flag system)

## Versions

- Minecraft **1.21.1**
- NeoForge **21.1.x** (built against 21.1.235), Forge **52.x** (52.1.19), Fabric Loader **0.16+** (0.19.5)
- Kotlin for Forge **5.x** on NeoForge and Forge; Fabric API and Fabric Language Kotlin on Fabric
- Java **21**
- Kotlin **2.4.0**

## Building

```bash
./gradlew build         # per-loader jars in neoforge/, forge/ and fabric/ build/libs/
./gradlew mergeJars     # universal jar in build/libs/ (after build)
./gradlew :neoforge:runClient   # dev client (also :fabric:runClient, :forge:runClient)
./gradlew check         # unit tests
```

Requires `git-lfs` for a small number of LFS-tracked JARs. If you cloned without it:

```bash
git lfs install && git lfs fetch && git lfs checkout
```

## Contributing

Issues and PRs welcome. Skim [MIGRATION.md](MIGRATION.md) and the open issues for current focus areas before starting work.

## Credits

- **Krapht** — original concept and early codebase
- **[RS485 and LogisticsPipes contributors](https://github.com/RS485/LogisticsPipes/contributors)** — the 1.12.2 codebase this project is built on
- **NoZeroG** — the 1.20.1 and 1.21.1 ports and ongoing maintenance

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## License

Distributed under the Minecraft Mod Public License 1.0.1 — see [LICENSE.md](LICENSE.md).
