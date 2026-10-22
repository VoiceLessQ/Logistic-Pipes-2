# Changelog

All notable changes to this project are documented here. The format is based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
follows [Semantic Versioning](https://semver.org/) where practical.

## [Unreleased]

### Added
- Fabric and Forge support: one jar runs on NeoForge, Forge and Fabric. NeoForge and Forge need Kotlin for Forge; Fabric needs Fabric API and Fabric Language Kotlin. JEI and Storage Drawers work on all three, CC: Tweaked on NeoForge and Fabric; AE2, The One Probe and EnderStorage stay NeoForge only.
- ComputerCraft support through CC: Tweaked: pipes and LP blocks are peripherals again, with LP1's Lua commands and events.
- AE2: fluid pipes reach the whole network's fluids through an ME interface, like item pipes.
- EnderStorage: the supplier pipe's slot finder opens ender chests next to the pipe.
- Update check: `/lp version`, a chat note on login and the Mods screen show when a newer release is out.
- HUD glasses: hold Ctrl while looking at a block to see its name, tooltip and mod (needs JEI).
- Crafting Logistics Pipe Mk2 and Mk3 are back as an option: turn on `craftingPipeMk2Mk3` to craft them. Mk2 pulls up to 64 items per action, Mk3 up to 128 and holds ingredients while the machine is full. Extraction upgrades still add on top.
- LP 0.9's beta recipes are back as an option: turn on `classicBetaRecipes` to craft pipes, modules, chassis, upgrades and machine blocks from the old crafted parts (Micro Servo, Routing Logic Processor and six more) instead of the Logistics Programmer.

### Fixed
- HUD glasses panels are see-through with black text again and sit on their block at LP1's size; long mod names are cut to fit.
- The request monitor shows your requests again, with LP1's background, working zoom and the order tree kept inside the window.
- Search and text fields in LP screens are visible again.
- Popups cover the screen behind them, and the mouse wheel scrolls only the open popup.
- The guide book uses LP1's font again.
- Pipe signs show again on a wooden board, and new pipes show them right away instead of after a rejoin.
- The side configuration view no longer hides the pipe behind neighbouring blocks.
- Curved and gain high-speed tubes face the right way again (T0biasCZe).
- Machine blocks show LP1's metal colour on maps.
- Request macros keep enchantments and custom names on saved items.
- Fluids that differ only by data (such as mod potion fluids) stay separate in requests and tanks.
- Computer requests report missing items as resources instead of nil.
- The program compiler saves researched tiers and compiled programs on the disk again, so programmers can be flashed.
- Pipes touching more than one block (such as a machine and a power junction) find their inventory or tank again; before, fluid providers and crafters there sat idle.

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
