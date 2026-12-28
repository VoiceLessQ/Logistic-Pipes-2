# Porting to NeoForge 1.21.1

Working notes for moving Logistic Pipes 2 from NeoForge 1.20.1 to 1.21.1. Local
branch `port/1.21.1`, cut from `1.20.1`. Not pushed.

## Why this branch exists

The old `1.21.1` branch on the remote is a 42-commit Architectury scaffold that
never received the real port. It shares no history with `1.20.1` (zero common
commits). `1.20.1` is the actual codebase: 4134 commits, near complete. So the
port starts from there, not from the scaffold. The scaffold stays on the remote,
untouched.

## Decisions

- NeoForge only, single project, same shape as 1.20.1. Fabric can come later as
  its own phase on a working 1.21 build.
- Target Minecraft 1.21.1, NeoForge 21.1.x.
- ModDevGradle instead of NeoGradle 7. Kotlin 2.x. No SRG reobf: 1.20.2+ runs
  Mojmap at runtime, so the hand-rolled TinyRemapper step gets deleted.
- Local only for now. Nothing pushed, remote left alone.

## Pinned versions (verified live 2026-07-10)

- Minecraft 1.21.1, NeoForge 21.1.235
- ModDevGradle 2.0.141, Gradle 8.14.4, Java 21 toolchain
- Kotlin 2.4.0, kotlinx coroutines 1.11.0, serialization 1.11.0 (match KFF's bundle)
- Kotlin for Forge (neoforge) 5.12.0, modLoader "kotlinforforge" loaderVersion [5,)

Still to verify against live API when the phases reach them:
- capability handles (EnergyStorage / ItemHandler / FluidHandler, BLOCK variants)
- FluidStack changes (moved to data components in 1.20.5+, not just a rename)
- KFF 5.12.0 loads as language provider at runClient (KFF issue #154 territory)
- kaml 0.55.0 vs serialization 1.11.0 (likely needs a bump; surfaces at Phase 1)

## Phases

- [x] 0. Branch and toolchain. Done 2026-07-10: gradle.properties versions,
      NeoGradle to ModDevGradle, reobf/TinyRemapper/srgutils block deleted, Java
      17 to 21, Kotlin 2.4.0 compilerOptions, mods.toml to neoforge.mods.toml,
      Gradle 8.7 to 8.14.4. Config resolves, NeoForge 21.1.235 downloads, api
      source set compiles. Main still fails on the forge namespace (Phase 1).
- [x] 1. Namespace rename. Done 2026-07-10 (commit 22c9d1b39, 129 files).
      Verified target packages against the neoforge-21.1.235 jar. Safe 1:1 renames
      applied (distmarker, eventbus->bus.api, forgespi->neoforgespi, fml, and
      fluids/energy/items/server/client/event/registries/common.crafting ->
      neoforge.*). Left as net.minecraftforge on purpose for their phases:
      common.capabilities + common.util.LazyOptional (Phase 2), network.* (Phase 3),
      common.MinecraftForge and event shapes (Phase 4). Build still red.
- [x] 2. Capabilities. Done 2026-07-12. getCapability overrides removed from
      the pipe and the RF provider; new LPCapabilities registers on
      RegisterCapabilitiesEvent (pipe item+fluid, RF provider + power junction
      energy, crafting table item via getInvWrapper). All consumer lookups moved
      to level.getCapability(Capabilities.X.BLOCK, pos, side): PowerProxy (2),
      RF provider neighbor pull, LogisticsEventListener, TransportInvConnection,
      InventoryUtilFactory, InventoryHelper, PathFinder, FluidRoutedPipe.
      FluidIdentifier moved to Capabilities.FluidHandler.ITEM. Also added a
      creative_power_source testing block (CreativePowerSourceBlock/-TileEntity,
      bottomless FE, pushes 1M FE/t to all neighbors; redstone block texture).
- [x] 3. Networking bridge. Done 2026-07-12. LPPacketPayload implements
      CustomPacketPayload (Type + StreamCodec); PayloadRegistrar
      playBidirectional on RegisterPayloadHandlersEvent; static
      PacketDistributor sends; framing and index IDs unchanged.
- [x] 4. Events, fluids, and the wider 1.20.5/1.21 churn. Done 2026-07-12.
      Tick events to Pre/Post, RenderFrameEvent, RenderGuiLayerEvent,
      TextureAtlasStitchedEvent, EventBusSubscriber; RegistryObject to
      DeferredHolder; ForgeConfigSpec to ModConfigSpec (ModContainer
      registration); ItemStack NBT to CUSTOM_DATA via StackTag shim (~150
      sites; getTag returns a COPY, mutate-then-setTag); ItemStack/FluidStack
      save/parse with HolderLookup.Provider (RegistryAccessUtil, dist-safe);
      BlockEntity load/save/updateTag family with Provider; Block.use split
      into useWithoutItem/useItemOn; recipes to CraftingInput/RecipeHolder,
      ShapelessResetRecipe on MapCodec/StreamCodec, NBTIngredient as
      ICustomIngredient; SavedData Factory; ServerPlayer AT for LP's
      MenuType-less container flow; renderers to addVertex/setColor and
      Matrix4fStack; blitRepeating/blitNineSliced replaced with local tilers;
      pack finder on PackLocationInfo (format 48); JEI 19.21.1.312 API wired.
      compileJava + compileKotlin GREEN on JDK 21.
- [ ] 5. Verify. runClient, cold-load rejoin test, dedicated server launch.
      Then in-game: creative_power_source next to an RF power provider for
      power testing.

## Build

JDK 21 only (Kotlin 1.9 dies on newer JDKs; 2.x still wants a sane JDK here):

    JAVA_HOME=<jdk21> ./gradlew "-Dorg.gradle.java.home=<jdk21>" \
      -Pkotlin.compiler.execution.strategy=in-process --no-daemon \
      compileJava compileKotlin

## Gotchas found while mapping the surface

- The capability wiring does not actually exist yet on 1.20.1. Four javadocs and
  a comment in LPRegistries claim it is wired, but capabilities are exposed only
  through per-block-entity getCapability overrides on the pipe and the RF
  provider. The power junction and crafting table expose accessors
  (`getEnergyInterface`, `getInvWrapper`) that nothing currently reads. Phase 2
  is the moment to wire them for real.
- LPPacketPayload is already half converted. Its comments mention
  CustomPacketPayload and RegisterPayloadsEvent, but the code still uses the
  1.20.1 messageBuilder model. Phase 3 finishes what was started.
- Packet IDs are the packet's index in a list sorted by class name, with null
  gaps kept on purpose. Do not switch to a success counter: it would shift every
  later ID and desync client and server.
- One item capability outlier: `FluidIdentifier` reads FLUID_HANDLER_ITEM off an
  ItemStack, so it moves to the ItemCapability path, not the block path used
  everywhere else.
- MDG only puts Minecraft on the main source set. The separate api source set
  (src/api/kotlin, src/api/java) needs `addModdingDependenciesTo sourceSets.api`
  in the neoForge block, or its Kotlin fails on unresolved vanilla MC classes.
- Rename ordering trap: `net.minecraftforge.event` is a prefix of
  `net.minecraftforge.eventbus`, so the eventbus->bus.api rule must run before
  the event->neoforge.event rule or eventbus imports get mangled.

## 1.21.4

Branch `1.21.4`, cut from `1.21.1`. NeoForge 21.4.161, Fabric loader 0.19.5 with
API 0.119.4+1.21.4 and FLK 1.13.12, Forge 54.1.22, Kotlin for Forge 5.12.0. All
three loaders run, and `mergeJars` builds one universal jar.

What changed since 1.21.1:

- Recipes stay on the server. `CraftingUtil.getRecipeList` is empty on a client.
  The request table and the crafting table work out their result on the server;
  the client only shows the synced result slot and the `CraftingSetType` target.
- `Registry.get(id)` returns an Optional. Use `getValue`, or `containsKey` for a
  null check. Kotlin `as?` and `== null` hide the mistake: every chassis lost its
  modules on load until a GameTest caught it.
- Items and blocks need their id before construction: `LPRegistries.itemProperties()`
  and `blockProperties()`.
- Each item has `assets/logisticspipes/items/<id>.json`. Pipes, machine blocks and
  the fluid window use special model renderers, registered through
  `ClientProxy.registerSpecialModels`.
- Recipe JSON ingredients are plain strings (`"minecraft:stick"`, `"#c:sands"`).
- NeoForge renames hooks without a compile error when LP implements them without
  `@Override` (`getCraftingRemainingItem` is now `getCraftingRemainder`). Compare the
  `I*Extension` interfaces after each version bump.
- GUI drawing is batched. `SimpleGraphics.setShaderColor` flushes first; a direct
  `RenderSystem.setShaderColor` around a blit does nothing.

Forge only:

- No `RenderLevelStageEvent`: world overlays run in a pass from `AddFramePassEvent`.
- No `c:sands` item tag, so the Forge jar brings one for the two raw chips.
- `accesstransformer.cfg` is generated from `lp_at.cfg` by `:forge:generateForgeAt`,
  which runs before `processResources`. ForgeGradle reads the file while configuring,
  so after an edit to `lp_at.cfg` the first compile still sees the old entries. Run
  the task once, then build.

Optional mods, checked 2026-12-28:

| Mod | 1.21.4 build | State |
|---|---|---|
| Storage Drawers | 15.0.4, all three loaders | GameTests pass with it loaded |
| JEI | 20.0.0.4, NeoForge | API bumped |
| CC: Tweaked | API 1.115.1 | GameTests and a real turtle on production servers (NeoForge, Fabric); no Forge build |
| AE2, The One Probe, EnderStorage | none found | code compiles against the 1.21.1 API and stays inactive |

Still open: a visual pass by the owner (guide book tab colours, fluid container in
hand and on the ground, pipe items, HUD and world overlays on Forge).
