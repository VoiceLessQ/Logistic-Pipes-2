# Changelog

All notable changes to this project are documented here. The format is based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
follows [Semantic Versioning](https://semver.org/) where practical.

## [Unreleased]

For Minecraft 1.21.4. One Universal jar for NeoForge, Forge and Fabric; has
everything from 0.1.3 for 1.21.1.

### Changed
- Needs NeoForge 21.4, Forge 54 or Fabric for 1.21.4.
- Compat: Storage Drawers on all three loaders, JEI on NeoForge only.
- AE2, The One Probe and EnderStorage have no 1.21.4 version, so they are not supported here.

### Fixed
- Networks no longer stay without power or routes after pipes are placed, broken or loaded.
- A pipe finds a neighbour in a chunk that loads later right away, instead of after up to 30 seconds.
- CC: Tweaked: `setTurtleConnect` stays on when a computer calls it, so pipes connect to turtles.
- Side configuration popups light their blocks like the world instead of dark.

## [0.1.3] - 2026-12-28

### Fixed
- Forge: the raw basic and raw FPGA chips can be crafted.
- Pipes and machine blocks are shaded again, placed and in inventories, instead of flat; routed pipe items have the red and grey corners back.
- Request table and high speed tube items show their own shape in inventories.
- Creative tab no longer lists the MJ and EU power supplier upgrades.
- Power providers keep their stored energy when the world reloads.
- Pipes with a disconnection, opaque or power supplier upgrade no longer cause block updates on every world save.

## [0.1.2] - 2026-12-02

### Fixed
- Client crash when opening a chassis pipe that has the Upgrade Module upgrade; its upgrade config buttons work again.

## [0.1.1] - 2026-12-02

### Fixed
- Server crash when a fluid extractor or insertion pipe was on a network with a basic fluid pipe.

## [0.1.0] - 2026-12-02

For Minecraft 1.21.1. One Universal jar for NeoForge, Forge and Fabric; has
everything from 0.0.5 for 1.20.1.

### Added
- Universal jar: one single jar runs on NeoForge, Forge and Fabric. NeoForge/Forge need Kotlin for Forge; Fabric needs Fabric API and Fabric Language Kotlin.
- Compat: JEI and Storage Drawers on all three loaders, CC: Tweaked on NeoForge and Fabric; AE2, The One Probe and EnderStorage on NeoForge only.
- CC: Tweaked: pipes and LP blocks are peripherals again, with LP1's Lua API.
- AE2: fluid pipes reach the network's fluids through an ME interface.
- EnderStorage: the supplier's slot finder opens adjacent ender chests.
- Update check in `/lp version`, chat on login and the Mods screen.
- HUD glasses: hold Ctrl on a block to see its name, tooltip and mod (needs JEI).
- Optional Crafting Pipe Mk2 (64 items) and Mk3 (128, holds ingredients): `craftingPipeMk2Mk3`.
- Optional LP 0.9 beta recipes with the old crafted parts: `classicBetaRecipes`.

### Fixed
- Server crash when a request ran before routing finished updating.
- HUD glasses panels: see-through, black text, LP1 size and position.
- Request monitor shows requests again, with working zoom.
- Search and text fields in LP screens are visible.
- Popups cover the screen behind them; the wheel scrolls only the popup.
- Guide book uses LP1's font.
- Pipe signs show on a board, right after placing.
- Side configuration view no longer hides the pipe.
- Curved and gain high-speed tubes face the right way (T0biasCZe).
- Breaking a high-speed tube from any of its blocks drops it.
- Machine blocks have their map colour.
- Request macros keep enchantments and names.
- Fluids that differ only by data stay separate.
- Computer requests report missing items properly instead of nil.
- Program compiler saves tiers and programs to the disk.
- Pipes touching several blocks find their inventory or tank again.

## [0.0.3] - 2026-10-09

First release for Minecraft 1.21.1 (NeoForge 21.1). Requires Kotlin for Forge 5
or newer. Worlds from the 1.20.1 version are not migrated. There is no
MinecraftForge build and none is planned. Same features and fixes as 0.0.3
for 1.20.1.

### Added
- Coloured remote orderers are back: craft an orderer with any dye. The
  orderer keeps its link, and resetting it keeps the colour.
- AE2 support is back: a pipe next to an ME interface reaches the whole ME
  network (or only the interface's own slots once it has config set).
- Storage Drawers support is back: pipes see each drawer's full count and fill
  drawers already holding an item before empty ones.
- The One Probe support is back: probing a pipe shows its modules, filters,
  satellite name and upgrades.
- Creative Power Source block: endless Forge Energy for testing power setups
  without a generator mod.
- Recipes for the RF Power Provider and RF Power Supplier Upgrade (1.12.2 only
  had them through Thermal Expansion).
- Optional circuit-only upgrade recipes: with `betaUpgradeRecipes` on (off by
  default), module upgrades are crafted without a Logistics Programmer.

### Fixed: crashes and lost items
- Client crash when joining a world saved with items inside pipes.
- The game failed to start with The One Probe installed.
- A dedicated server hung on `stop`.
- Breaking a pipe dropped nothing, and the items inside it were lost.
- Machine blocks (Power Junction, providers, crafting tables, security station
  and others) dropped nothing when mined.
- The Logistics Crafting Table refunded every ingredient on each craft.
- Changing `chassisSlots` on an existing world crashed the server or wiped
  chassis contents.

### Fixed: recipes
- Fluid Basic and Fluid Terminus pipes are craftable again.
- The Logistics Programmer is no longer used up in crafting, and stacks to 64.
- The reset recipe accepts several items of the same kind at once.

### Fixed: GUIs and controls
- Keyboard shortcuts work again in most screens (Escape, arrows, Home, End,
  Delete, Page Up/Down, Ctrl+V), and the mouse wheel works in five popups.
- Popups receive mouse and keyboard input; Escape closes only the popup.
- Text fields take focus on click; Backspace and arrows work in the amount field.
- Check boxes toggle on the first click.
- ItemSink and Provider module screens show item tooltips again. Shift-clicking
  an item fills the next free filter slot, and with a fuzzy upgrade, hovering a
  filter slot opens the fuzzy flag list.
- The slot finder works again: the hovered slot shows red, and clicking it
  picks that slot.
- The sneaky and disconnection upgrade side pickers show pipes, chests and
  other animated blocks again.
- Collapsed crafting pipe tabs (fluid, byproduct, cleanup) and the statistics
  crafting tab show their icons again.
- Quick-sort markers show only for chests and clear when the chest closes.
- Request monitor "Save as Image" works again (writes `screenshots/*_tree.png`).
- 1.20.1: ItemSink and Provider module slots sat in the wrong place in release
  builds (#2, thanks T0biasCZe).

### Fixed: rendering
- HUD glasses panels show up in the world, with their content and the target
  crosshair. HUD glasses use their own texture and give no armour.
- High-speed tubes render without garbled textures and have their real shape
  for collision, selection and pick-block.
- Ghost preview when holding a pipe.
- Machine blocks keep their placed rotation and hide cover plates where a pipe
  connects.
- Powered and unpowered pipe textures, and end caps against solid blocks after
  a world load.
- Breaking or hitting a pipe shows particles in the pipe's own texture, and
  item and power sparkles are glowing stars again.
- Filled fluid containers show the fluid's own texture in the window.
- Laser power particles no longer corrupt other translucent particles.

### Fixed: server, config and commands
- Config changes apply without a restart (for example `powerUsageDisabled`).
- `chassisSlots` config restored (default 1, 2, 3, 4, 8; needs a restart).
- `pipeDurability` controls break time again (default 0.25); `threadCount`
  accepts 0 for synchronous routing.
- `/logisticspipes` and `/lp` work from the server console and RCON.
- NBT sent by clients is capped at 2 MiB, like vanilla packets.
- A pipe saved without its type is removed with a warning instead of staying
  as an invisible block.
- Pipes can be placed into grass and snow, but not inside entities.
- The RF Power Provider fills when fed by a cable or conduit.
- Routing channels no longer go missing when the first one was made outside
  the overworld. Channels saved in another dimension's data folder before this
  fix need to be made again.
- The "missing the current version information" chat line on login is gone.
  The old update server is offline, so there is no version check.
- 1.20.1: the request pipe failed in single player with a `noClientRouting`
  error (#1, thanks T0biasCZe).

### Performance
- Routing table rebuilds are about 4x cheaper. On a 1728-router test grid,
  breaking one pipe dropped from 21 s to under 5 s of routing thread time and
  from about 300 ms to 15-25 ms on the server thread.
- A router queues one rebuild per change instead of one per tick.

### Known issues
- HUD glasses work but still have layering and readability glitches.

## [0.0.2] - 2026-06-10

Second public beta for NeoForge 1.20.1. Fixes the 0.0.1 production crash.

### Fixed
- 0.0.1 crashed on load on every production install (#1).
- The mod failed to load on dedicated servers.
- The Request Table was invisible.
- Middle-click pick-block on pipes gave nothing.
- The client crashed when rejoining a world that had pipes.
- The guide book did not scroll and its buttons did nothing.
- The Creative Tab Based Item Sink module sank nothing on dedicated servers.
- Five fluid pipes (request, provider, satellite, insertion, extractor) were uncraftable.
- The fluid type picker never opened from fluid module slots.
- The orderer popup setting is saved.
- A few packets could crash dedicated servers.

### Changed
- Guide book links point at this repository; original credits stay.

### Removed
- Dead compat stubs for 1.12-era mods (BuildCraft, IC2, Thermal Expansion, NEI, IronChest, OpenComputers and others), with no change in behaviour.

## [0.0.1] - 2026-04-16

First public beta of Logistic Pipes 2, a NeoForge 1.20.1 revival of the
classic Logistics Pipes. Distributed under the MMPL-1.0.1.

### Added
- The full Forge 1.12.2 mod ported to NeoForge 1.20.1: pipes, routing, chassis
  pipes (Mk1 to Mk5) with modules, request, provider, crafting and satellite
  pipes, all GUIs, recipes and commands.

### Known issues
- JEI cannot load on NeoForge 1.20.1 yet; see [MIGRATION.md](MIGRATION.md).
- Third-party mod integrations are stubbed until those mods are ported.
- Travelling item rendering is still being tuned.
- The side configuration view is not ported yet.
- 1.12.2 worlds cannot be upgraded; start a fresh world.

### Credits
- **Krapht**: original Logistics Pipes concept
- **RS485 and the LogisticsPipes contributors**: the 1.12.2 codebase this
  port is built on; see
  [upstream contributors](https://github.com/RS485/LogisticsPipes/contributors)
- **NoZeroG**: NeoForge 1.20.1 migration and ongoing maintenance

[0.0.1]: https://github.com/VoiceLessQ/Logistic-Pipes-2/releases/tag/v0.0.1
