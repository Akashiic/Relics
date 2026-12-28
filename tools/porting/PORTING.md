# Relics 1.7.10 backport: porting guide and status

Upstream: NeoForge 1.21.1 (`1.21.1` branch of this repository). Target: Forge 1.7.10 with the GTNH buildscript,
Baubles Expanded (slots), GTNHLib (event bus, teams, JVM Downgrader stubs) and UniMixins.

## Build

* `./gradlew build` (tests: `./gradlew test`). Code is modern Java (records, `var`, `Stream#toList`...) compiled by
  JVM Downgrader to Java 8 bytecode; the API stubs come from GTNHLib at runtime. Lombok works as upstream.
* JOML is shaded (relocated to `it.hurts.sskirillss.relics.shadow.org.joml`).
* Mixins are listed explicitly in `src/main/resources/mixins.relics.json`.

## How a file is ported

1. Copy it from the `1.21.1` branch to the same path.
2. Run `python3 tools/porting/remap.py <file>`: imports, type names (`Player` -> `EntityPlayer`, ...), event bus,
   registries, data components/attachments call shapes, `Minecraft` fields, ResourceLocation helpers.
3. Compile and port the rest by hand, keeping upstream structure and names.

Conventions:

* Mark anything not ported yet with `// PORT-TODO:` (grep for it).
* Every event class with subscribers needs a public no-arg constructor (the 1.7.10 Forge bus instantiates it).
* Event handlers: GTNHLib `@EventBusSubscriber` (static methods, bus chosen automatically); `side = Side.CLIENT`
  for client-only classes. Tick events must check `event.phase`.
* Empty stacks are `null` in 1.7.10: guard every `stack.getItem()`.
* 1.7.10 experience uses a different curve: use `EntityUtils` (never vanilla `addExperience` with negatives).

## 1.21 -> 1.7.10 mapping (beyond remap.py)

| Upstream | Here |
|---|---|
| Curios slots / `ICurioItem` | Baubles Expanded via `WearableRelicItem` (`getCurioSlot()`, `curioTick`, `onEquip`...); slot map in `RelicSlots` (back=cape, necklace=amulet, hands=gauntlet, feet=new `feet` type) |
| `RelicsRelicContainers.CURIOS` | `RelicsRelicContainers.BAUBLES` |
| Data components | `utils/component/DataComponentType` (NBT under `relics.<id>`, cached) |
| Data attachments | `utils/attachment/AttachmentType` (`X.get(player)`, `X.set(player, v)`) |
| `Codec` / `StreamCodec` | `misc/codec` (same API, NBT/ByteBuf) |
| Payloads (`CustomPacketPayload`, `IPayloadContext`) | `network/` (same shape; register in `RelicsPayloads`) |
| `MobEffect` / holders | `RelicsPotion` + `RelicsMobEffects.X.get()`; helpers in `utils/mc/Effects`; ids in `config/relics/potion_ids.cfg`, inside the range `PotionEffect` really keeps (24-255 in TEOF), synced to clients on login |
| Particles (`ParticleOptions`, `sendParticles`) | `particles/` + `utils/mc/Particles` (`add` client, `send` server) |
| `SoundEvent` holders | `RelicsSounds.X` (`utils/mc/SoundEvent`) |
| `Component`, `Style`, `ChatFormatting` | `utils/mc/Component`, `Style` (RGB + fonts), `EnumChatFormatting` |
| `Mth`, `Vec3`, `BlockPos` | `utils/mc/*` (modern API) |
| Attributes (`Holder<Attribute>`) | `IAttribute`; modifier UUIDs derived from modern ids (`EntityUtils`) |
| FTB Teams | GTNHLib teams (`compat/gtnhlib`) + vanilla scoreboard teams |
| OctoLib config (YAML) | `octolib/config` (JSON with `//` comment keys, same POJOs) |

**Client-only vanilla calls.** Many 1.7.10 methods are `@SideOnly(CLIENT)` and missing on the server
(`Slot#func_111238_b`, `EntityPlayer#getItemInUse`, `World#getMoonPhase`, `IChatComponent#getFormattedText`...):
calling one from common code crashes the server only when that line runs (an inventory click took the TEOF server
down). Use the field (`player.itemInUse`, opened by the access transformer) or the common path
(`world.provider.getMoonPhase(time)`). A scan of the built jar against the `@SideOnly` methods of the decompiled
Minecraft sources finds them (`python3 tools/porting/sideonly_scan.py build/libs/relics-<commit>-dev.jar`, from the repository root, after a build); run it after porting code that touches vanilla.

## How a relic is ported (Roller Skate is the reference)

1. Copy the upstream files and run `remap.py` on them: the item (`items/relics/...`), its entities, packets, model
   and renderer (`client/models/items`, `client/renderer/items`, `client/renderer/entities`).
2. Build (`compileJava`) and fix what is left by hand. The usual leftovers:
   * **Data components**: add them to `RelicsDataComponents` with the item (`construct(name, codec)`, same ids as
     upstream).
   * **Curios lookups** (`CuriosApi...findCurio(identifier, index)`) become
     `RelicStackResolver.resolve(player, RelicStackResolver.BAUBLES, index)`.
   * **`ItemStack.EMPTY` is `null`**: `remap.py` guards `x.getItem() instanceof`; check other calls on stacks.
   * **Client-trusted packets**: upstream sometimes lets the client send damage or positions; cap them on the
     server (see `C2SCreateSpark`).
   * Things 1.7.10 lacks (elytra, swimming pose, block tags...) get the closest behaviour and a `// PORT-TODO:`
     only when nothing reasonable exists.
3. Register:
   * the item in `RelicsItems` (its Curios slot comes from `RelicSlots.curioSlotOf`, filled from upstream's
     `data/curios/tags/item`);
   * entities in `RelicsEntities` (append at the end: FML ids follow the order) with `EntityType.Builder.of(Foo::new,
     Foo.class, MobCategory.MISC)`; `remap.py` adds the `(World)` constructor 1.7.10 needs;
   * packets in `RelicsPayloads` (append at the end);
   * model layers, worn renderers, entity renderers and trails in `client/handlers/ClientRenderRegistry`.
4. Check it in game, on the vanilla body and on a 3D Futura Engine model.

### Building blocks

| Upstream | Here |
|---|---|
| `Entity`, `ThrowableProjectile` | `entities/compat/ModernEntity`, `ModernThrowableProjectile` (modern lifecycle: `tick`, `defineSynchedData`, `add/readAdditionalSaveData`, `onHitEntity/Block`, `getOwner`) |
| `EntityType`, `SynchedEntityData`, `EntityDataSerializers` | `entities/compat` (DataWatcher slots 20-31 per class) |
| `EntityRenderer`, `NoopRenderer` | `client/compat/entity/EntityRenderer`, `NullRenderer` |
| `ModelPart`, `CubeListBuilder`, `HumanoidModel`, `RenderType`, `MultiBufferSource` | `client/compat/model` |
| worn relic layers (`ICurioRenderer`) | `client/layer/WornRelicsLayer` (vanilla body and 3D Futura Engine bones) |
| `Attributes` | `init/RelicsAttributes` (step height, gravity, jump, attack speed, max absorption, reach are Relics' own) |
| `LivingIncomingDamageEvent`, `LivingDamageEvent.Pre/Post` | `api/events/living` (fired from `LivingHurtEvent` and the damage mixins) |
| `level.damageSources()` | `utils/mc/DamageSources` |
| `BlockState`, `Direction` | `utils/mc/BlockState`, `Direction` |
| OctoLib trails | `octolib/particle/trail` |
| camera shakes, chromatic aberration | `dev/shake`, `dev/chromatic_aberration`; the post shaders are GLSL 120 copies in `shaders/legacy`, run by `client/post_effects/PostEffects` |

## Kunftig

The generic pieces (codecs, item data components, entity attachments, `Mth`/`Vec3`/`BlockPos`) were proposed to
Kunftig in Akashiic/Kunftig#26 (`com.akashic.kunftig.modern`). Once it is merged, Relics should depend on Kunftig and
drop its own copies (import rewrite; the APIs match except Kunftig's Java 8 `BlockPos` is a class, not a record).

## Status

Done: build, core API (templates/data/leveling/abilities/research/synergies/targeting), config, network framework,
attachments, data components, Baubles bridge, effects (logic + client hooks), particles, sounds, assets (lang in
all 7 languages, textures, sounds.json), unit tests, the ability wheel, and these relics (all compile and are
registered; the server boots with them on Crucible and every mixin below is applied there):

| Relic | 1.7.10 adaptation (what differs from upstream) |
|---|---|
| Chef Hat | worn model on the vanilla biped and on 3D Futura Engine's head bone |
| Roller Skate, Springy Boot | server-side movement from `KnownMovement` (server player motion is ~0) |
| Cut Glass Boot | Forge `IFluidContainerItem` tank; fluids walkable (`BlockFluidCollisionMixin`); the flask tooltip image (`FluidFlaskImage`) |
| Experience Disperser, Hunting Belt, Pet Bone | - |
| Reflective Necklace | shared `AbstractNecklaceRenderer` (pendant swing from the cape chase fields) |
| Piglin Mask | no piglins: Zombie Pigmen keep calm (`PigZombieNeutralityMixin`), defend (legion) and barter thrown gold ingots and golden teeth for the 1.16 table in 1.7.10 items (`PiglinBarterLoot`) |
| Chorus Staff | 1.7.10 raytrace and teleport |
| Jellyfish Necklace, Kinetic Belt | jump read at the key binding; the chain packet trusts only a position; jump boost and air drag in `EntityLivingBaseKineticMixin`; absorption cap = attribute + Absorption effect |
| Sphere of Self Sacrifice | fullness textures as icons |
| Leafy Mantle | leaves walkable from above, passable, sneak to sink (`BlockLeavesCollisionMixin`; vanilla and modded leaves) |
| Ghostly Mantle | the fog keeps its own air count (1.7.10 resets air every tick out of water) |
| Clot of Time | 1.7.10 item use; the client keeps the use while the key is held (each stack change is a new item to it) and sends the release; a path that crosses dimensions stops at the crossing |
| Midnight Mantle | moon phase icons; `dragonRays`/`lightning` render types; the night sky drawn after `RenderGlobal#renderSky` (`RenderGlobalSkyMixin`, optional hooks), vanilla stars hidden while worn |
| Shield of Retaliation | `ProjectileCompat` for 1.7.10's projectile kinds; captured projectiles held by placing them each tick; cooldown on the stack |
| Ring of the Seven Deadly Sins | cursed through Baubles `canUnequip`; greed via `EnchantmentHelperGreedMixin` and drop events; lust via `EntityAIMateLustMixin` + `EntityJoinWorldEvent` (also Crucible); the hurt timer counts down in the worn tick too (upstream's Curios calls `inventoryTick` on worn stacks) |
| Rider Flute | horses/donkeys/mules and saddled pigs; capture through `EntityInteractEvent` |
| Astral Satchel | main inventory or Et Futurum Chrono's off hand; reach 3 blocks; `note.pling` for the chime; entering by `onItemRightClick`, use and attack read from `MouseEvent`; the world is replaced in `EntityRenderer#renderWorld` (`EntityRendererAstralMixin`); entries drawn by the dropped-item renderer, not fog-tinted; nebula and void shaders as GLSL 120 copies in `shaders/legacy` (`GlslProgram`), without them a plain background and a cut at half transition; storage window as described under Upstream 0.12.14 |
| Glitchy Mantle | air and phase collision (`BlockGlitchCollisionMixin`), no push out of blocks on the client (`EntityPlayerSPPhaseMixin`); the illusion is drawn by its own renderer (owner's skin on a biped, not the copied pose) |

Chest loot (`level/RelicChestLoot`): a relic may be added when a chest is filled through
`WeightedRandomChestContent#generateChestContents` (vanilla structures and most mods), with upstream's rules matched
against modern-style names: the ChestGenHooks category becomes the loot table (`dungeonChest` is
`minecraft:chests/simple_dungeon`, a mod's category `forge:chests/<category>`, chests filled outside ChestGenHooks
the dimension's generic chest), dimensions `minecraft:overworld`/`the_nether`/`the_end` or `forge:<name>`, biomes
`minecraft:<name>`. Chance per chest: `relicGenChance` in the loot config. Mods that fill chests by other means get no
relics.

Description screens (relic, ability, synergy, research): open by holding the research key (Shift) over a relic in
any inventory (`DescriptionHandler`); the research fog is upstream's reveal shader computed on the CPU
(`RevealMask`, tested); the screens' z offsets are kept inside the 1.7.10 GUI depth range (-1000..1000).
Verified in game on 2026-11-30: the relic page, the ability page (unknown abilities in the alien font), the research
minigame (fog, links, completing the Chorus Staff's constellation, progress saved on the server) and the unlocked
ability page afterwards. Verified on 2026-12-19, on the Kinetic Belt with the Jellyfish Necklace: the synergy page
(locked card with the number of conditions while only one relic is worn, unlocked with both; the mode arrows switch
Electric Arc off and on and save it; the description and targeting tabs, a targeting toggle kept after reopening);
reset (level 10 to 0, points given back, 0.1 level of experience, quality lowered); upgrade (three levels for six
points); reroll (at maximum quality it asks for Shift to be held, then rolled the stats from 10/10/10 to 8/6/10).
Two bugs fixed that day and seen fixed in game: the inventory key did not close a screen (it was compared with the
GLFW code instead of the LWJGL one), and the buttons' tooltips were drawn under the RELICS logo.

Astral Satchel verified in game on 2026-11-30: research, entering (void sweep), the astral space (nebula, stars,
sphere, motes), dropping items into it (thrown, counted, merged into the aimed entry), the aimed entry's tooltip,
flying to an entry and taking it back, pushing it (it bounces off the sphere) and leaving with the void sweep.

Midnight Mantle sky seen in game on 2026-11-30: worn at night, the coloured star layers replace the vanilla stars and
a research constellation is drawn. Effects active at login reach the client after the effect id sync (seen with
Glitch; before the fix DragonAPI crashed on an unknown id).

Seen in game on 2026-11-30 as well: the relic experience bottle (thrown, its orbs gave a worn Midnight Mantle 9.75
experience, a quarter shared as upstream), and the entity glitch (a glitched cow behind grass: the RGB split only on
the cow, the grass in front untouched; the mask is drawn in most frames).

Relic tooltips (upstream's styles, `TooltipBorderHandler`, `TooltipParticles`, `GuiGraphicsMixin`): each relic's
border and background colors, its gradient name, the animated frame with quality stars and particles, and in slots
the upgrade/research icons and the flawless beams. In TEOF ChromaticTooltips draws the tooltips: each relic gets a
theme there (added by reflection, again after a reload), the name gradient goes on the tooltip's first line as the
pack's RGB markup (`<gradient:#..:#..>`), and the frame is drawn on the box of its `RenderTooltipEvent`; without it
Relics draws the tooltip itself (`GuiScreenRelicTooltipMixin`, to be checked). ChromaticTooltips' signatures are
compile-only stubs in `src/main/java/com/slprime`, excluded from every jar. Seen in game on 2026-11-30 (TEOF): colors,
frame, gradient name and slot icons. The three registry-name lines under the name come from the pack (dirt has them
too).

The frame is a strip of animation frames (160 wide, 64 per frame) stepped by its `.mcmeta`; seen animating in game on
2026-12-01 (the screenshots match frames 27, 1, 9 and 19 a second apart). It is uploaded straight from the image
(`TooltipParticles.bindFrame`): through the texture manager TEOF gave it a quarter of its resolution.

3D hand models (upstream's `*_3d` models under `neoforge:separate_transforms`): `client/model/JsonItemModel` loads
the JSON model (parents, elements, face UVs, element rotations, display transforms) and `JsonItemRenderer` draws it in
the hand while the inventory, the ground and frames keep the icon. The placement is worked out, not tuned: what 1.7.10
applies for a flat held item after the hand (`RenderPlayer#renderEquippedItems`, `ItemRenderer#renderItemInFirstPerson`,
`ForgeHooksClient#renderEquippedItem`) is undone, then modern's (`ItemInHandLayer`, `ItemInHandRenderer`) and the
model's display are applied. A flat icon put through both chains lands on the same spot (center within 0.1 block);
modern holds items more upright than 1.7.10, and the models follow modern. First person seen in game on 2026-12-01
(chorus staff, shield, sphere, satchel, flute, clot). In third person TEOF's 3D Futura Engine model places held items
in its own hands; on the vanilla body it is still to be checked.

Tooltip images (upstream's `Item#getTooltipImage`, missing in 1.7.10): `api/tooltip/TooltipImages`. An item lists the
image's lines, which go right under the name (where NeoForge puts the image); the drawn part is a marker line that
ChromaticTooltips turns into a component (`TooltipRegistry.addLineConverter`) and the tooltip Relics draws reserves.
The Cut Glass Boot's flask (fluid textures, animated, under `flask.png`) and the Rider Flute's mount list
(`[health/max ❤] - name`, the heart flashing while a stored mount heals) use it. The flask was seen in game on
2026-12-01 (empty, and with water and lava, animated); the flute's list with a stored horse (`[15.5/53 ❤] - Horse`)
on 2026-12-19.

Client hooks shared by several relics: `ContainerSlotClickEvent` is fired on the client before a click is sent
(`PlayerControllerSlotClickMixin`) and on the server in `Container#slotClick` (`ContainerSlotClickMixin`); the
movement input event is fired at the start of `EntityPlayerSP#updateEntityActionState`: the Aether swaps the input object
in TEOF and another mod rewrites the input read in `onLivingUpdate` (a hook there failed to apply).

Pending (in this order):

1. In-game check of Tremor's hand shaking, of the entity glitch (a world-stage effect, like the chromatic aberration)
   and of the Shield's and Chorus Staff's aberration (same effect as the satchel's, too short to catch on the test client).
2. In-game verification of chest loot and of the relics not yet played (see below).

Abilities played in game on 2026-12-19 (TEOF client, Crucible server copy, relics maxed with `/relics relic maximize`):

* `/relics` (upstream's command as a `CommandBase`, permission level 2, on the held relic): `relic maximize` shows
  level 35, MAX, 100% quality and five stars on the description screen.
* Chorus Staff: the blink carries about 30 blocks.
* Roller Skate: sprinting speeds up from about 5.6 to 9 and then 14.5 blocks a second.
* Springy Boot: a sneak jump throws back and up (about 19 blocks back, 5 up); a 14-block drop does no harm.
* Cut Glass Boot: right-clicking water fills the tank, and the wearer walks on water (only on fluids it holds).
* Leafy Mantle: sneaking on leaves sinks into them and gives the camouflage effect.
* Glitchy Mantle: equipping no longer kicks the player (a client-only `setRotationYawHead` was called on the
  server); phase walks through a three-high stone wall. Standing on air kicked with "Flying is not enabled": the
  server's fly check looks at block materials, so the mantle now resets it while it holds the player up: walking
  100 blocks on air and standing still until the forced fall no longer kick. Sneaking sinks through blocks, as
  upstream (into a cave at y -38 in TEOF's deep world).
* Kinetic Belt: holding jump in the air glides down at about 5 blocks a second (gravity 0.08 -> 0.008) and lands
  without damage. Its "slots" ability (extra charm slots, also the Hunting Belt's) does nothing yet: Baubles
  Expanded's slots are fixed at startup and TEOF uses all 20.
* Jellyfish Necklace: in water the max health goes from 20 to 50 and heals about a heart a second; out of water the
  extra health becomes absorption (retention). Touching a mob paralyses it, throws it back and sends arcs (at the
  maximum level they kill a 500-health zombie in two seconds).
* Reflective Necklace: no orbs came out while the wearer had absorption hearts: the damage events fired only when
  health was lost. They fire now right after the absorption, as NeoForge's `actuallyHurt` does (on Forge in
  `damageEntity`, on Crucible in `damageEntity_CB`), with `Post` at the method's returns. Seen since: each hit makes
  an orb, and hitting a cow sends them into it (9 to 1.5 health, stunned, then bouncing on).

Mobs can't be tested at the spawn: TEOF's WorldGuard region `spawn` (x -117..188, z -193..169) denies mob spawning,
which removes summoned mobs too. The mob tests use a platform at x 295-310, y 120, z 295-315.

The side scan (`tools/porting/sideonly_scan.py <dev jar>`, about 10 minutes) follows class hierarchies now: a
client-only method reached through a subclass (the illusion's `setRotationYawHead`) was missed before. Its last run
found `getItemInUseDuration` in the Clot of Time's server cooldown (now `EntityUtils.getItemInUseDuration`); the
other hits are in client-only callers.

* Ghostly Mantle: walking leaves a fog (three clouds within six blocks); a zombie in it got tremor and lost about
  4 health a second until it died. A 100-damage hit left 1 health, with immortality and flight (space flies). Under
  Angelica the fog clouds drew the whole particle sheet: Angelica batches particles through a capturing tessellator
  and replays the quads it can't read with the last texture; a normal set on the quad makes it let them through as
  drawn (`RelicsParticleFX`), to be checked in game. The death it cancels now goes first (`HIGHEST`): OpenBlocks
  had stored a post-mortem inventory for it. Gaze: hits on a 200-health zombie laid up to 13 charges, which took 3
  off its hits and added 7 to the player's; the zombie got tremor. After the fix, a screenshot of the fog under
  Angelica at night showed grey clouds and no sheet (a single look: to be checked again on a GPU).
* Midnight Mantle: at night (time 18000) the attack speed goes up by 2.5 (full moon) and darkness gives the vanishing
  effect. Eight cow hits taken at night each left a star (eight stars); a pig summoned on one set it off (about 150
  damage, a stun of 30 ticks). Hitting a 200-health zombie brought the starfall down on it: a 14.4-damage shockwave
  on one target, one bounce, the zombie stunned for 10 ticks.
* Experience Disperser: three 50-point orbs gave 72 experience to a fresh Springy Boot worn with it (the player's
  share).
* Hunting Belt: a tamed wolf near the wearer takes 10% off a hit (5 to 4.5); the wolf's bites hit four times as
  hard (two bites, 25.8 damage on a zombie); a wolf that dies drops a Pet Bone (20 health to collect, an empty bar).
  It also dropped two wolf pelts from Witching Gadgets (added to the drop list) and a wolf hide from Blood Arsenal
  (spawned straight into the world during the drops event), which would let a pet be killed for loot and revived
  again and again: the pet's drops are captured from the first handler of the event on and cleared after the last
  one; four wolves killed after that dropped only their bone. A bone filled by killing zombies (20 of 20) revived
  the wolf, tamed, with 20 health.
* Shield of Retaliation: a 6-damage hit taken while raising it was blocked whole (one block, 6 damage blocked); a
  hit on a shield not raised in time took 75% more (4 to 7). An arrow shot at the raised shield was caught and sent back
  (one projectile reflected). A zombie hit just after raising it was blocked (3.5 damage) and stunned for 10 ticks,
  with the cows in front of the shield.
* Sphere of Self Sacrifice: a sacrifice costs 6.6 magic damage (6 in TEOF, which lowers magic damage elsewhere) and
  heals 13.2 over 10 seconds; salvation cut a 15-damage hit to 6.6; crouching and using it with two charges sent two
  projectiles at a cow (13.2 damage). Those projectiles' statistics were lost at first: after a right click with an
  item that has no use duration, 1.7.10's server puts a copy of the held stack in the slot, so what a relic writes
  later to the stack it was used with went to a stack no longer in the inventory. A relic now stays in its slot as
  it is (`NetHandlerPlayServerUseMixin`, as on 1.21.1), and the salvo's statistics are kept.

* Chef Hat: six cows killed with a sword dropped three meatballs, cooked at rank 5; eating one healed 7 (to full
  health), counted in its statistics. A meatball, like upstream's, is only eaten when hungry.
* Piglin Mask: a hit on a zombie sent a calm pigman after it (legion). Five gold ingots dropped at a pigman were
  taken at once (pocket) and paid back with 253 items at the maximum level (up to 12 trades an ingot, as upstream).
  Six cows killed dropped five golden teeth, picked up for the frenzy. Neutrality: the mixin is applied, but in
  TEOF a hit pigman's pack stays calm even without the mask (DragonAPI's aggro events), so it changes nothing there.

* Clot of Time: after a walk of ten blocks, holding it took the player back along the path to where it began.
  With 8 health left after the walk, the rewind brought it back to the 20 it had on the path (12 restored), and a
  5-damage hit taken during the rewind took nothing (invulnerability).
* Rider Flute: a tamed horse was stored by clicking it, and also by using the flute while riding it; using it again
  brought the horse back with its health (53). A horse stored with 5 health healed to 11.5 in about 13 seconds
  (regeneration); ridden, a 10-damage hit on the horse took 5 and a 10-damage hit on the rider took 5 (resistance,
  half at the maximum level).
* Ring of the Seven Deadly Sins, at the maximum level: after standing still, a 100-damage hit did nothing (sloth); a
  punch from two blocks above a 300-health zombie counted pride, envy and wrath (a damage window); with hunger low
  every attribute was 2% lower (gluttony); two cows fed wheat gave six calves at once one time and one calf the next
  (lust's extra offspring is random). Greed: ten cows killed with a sword dropped 131 leather and beef (about 14 a
  cow, a looting level near 13) and one dropped nothing (nullified_tables 1); ten diamond ores broken gave 59
  diamonds (fortune). Trying to take the ring out of its slot in survival hurt the player and counted an unequip
  attempt, and the screen went red and grey for a moment (the sins effect, drawn over the open screen as upstream
  does). Before the fix that day the hurt timer never counted down while the ring was worn, so it hurt once only.
* Screen effects: the chromatic aberration was seen on entering and leaving the Astral Satchel's space (colour fringes
  on the world and the held item, the HUD untouched). It had never been drawn in TEOF: DragonAPI turns the world call
  in `EntityRenderer#updateCameraAndRender` into a call to `ASMCallsClient.onRenderWorld`, where the world-stage
  hook could not find it (`EntityRendererPostMixin` now hooks both; seen in the loaded class). The Shield's release
  shook the camera (one arrow caught and sent back).

Testing notes: Bukkit's `give` gives 64 of an item whatever its stack size (`minecraft:give` gives one); the server's
clear-lag plugin removes summoned mobs within a minute; its zombies kill an unarmoured player in seconds. `NoAI` does not exist in 1.7.10: a summoned mob always moves and attacks.

Every relic has now been played at least once, and every ability above has been seen working in TEOF. What is
left to be checked is written as such above (the Ghostly fog on a GPU, the tooltip without ChromaticTooltips, the
pending list).

## Audit against upstream (2026-12-20)

Four read-only audits compared the port with upstream 1.21.1: the relics (two halves), the screens and tooltip, and
the core (data, packets, mixins, Baubles). What they found and what was done:

* Screens:
  * Upstream's automatic GUI scale was missing, so the description screens came out at the video settings' scale
    (small at 1920x1080 with scale 2). Now done in `ScaledResolutionAutoScaleMixin`.
  * The relic on the relic page's big card slid out of its frame: 1.7.10's `RenderItem` adds 50 to its depth, and
    the card's Y swing turned that into a sideways slide.
  * Flawless beams were drawn behind the slot.
  * The action buttons crashed with the research key bound to a mouse button.
* Relics:
  * Recipes added: meatball smelting, golden tooth to gold.
  * The Piglin Mask had no loot source (no bastions); it now comes from nether fortress chests.
  * Greed deleted a killed player's inventory (`PlayerDropsEvent` is a `LivingDropsEvent`).
  * Gluttony scaled Relics' gravity: the blacklist keeps modern ids.
  * The Glitchy Mantle multiplied the fall distance instead of the damage.
  * The Ghostly fog's air drain did not add up across clouds.
  * Projectiles hit Glitchy illusions.
  * The moon and necklaces jittered on the local player.
  * Holding use in the astral space did not repeat.
  * A revived pet kept its old dimension.
* Core:
  * Relics' effects were not sent to other clients (vanishing, stun and glitch as others see them).
  * Stun and paralysis did not stop mobs on the server.
  * Client packets trusted their values: research hint amount (free experience), research links (research
    skipped), ability modes, and the targeting string length (a 2 GB allocation).
  * Description packets with an empty slot threw.
  * Research and targeting could be lost on login, respawn and dimension change (now sent again 10 ticks later).

Left as they are:
* Quick-store into the satchel: the stack briefly swaps on the client before the server's resync puts it back.
* Effect ids moved to the server's are not restored on disconnect: a singleplayer world opened afterwards in the same
  session reads saved Relics effects under the server's ids. With the pack's matching configs the ids are the same.
* The Golden Tooth feeds the first worn Piglin Mask only (upstream loops over all of them, giving the teeth once per
  mask).
* The Piglin Mask barter looks at the nearest player only.
* Greed does not empty chest or fishing loot, which upstream's loot modifier does.
* Mob equipment drops are emptied by Greed with the rest, where upstream keeps them.

To be checked in game: the automatic scale on a real 1080p screen, the effect sync seen by a second player, stun on
mobs, the astral hold.

## UI audit (2026-12-20)

A pass over the screens, HUD layers, tooltips and lang files:

* The stun vignette (upstream's `StunEffectLayer`, a HUD layer) was never ported although its texture was: now drawn
  while the player is stunned.
* Seven lang values had a stray `%` (`10% of`, `%2$s% more`): 1.7.10 formats every translation with `String.format`,
  which throws there, so those descriptions read "Format error: ..." in every language. Escaped as `%%`. Check new
  lang lines by formatting every value with Java (a stray `%` is harmless on 1.21, which falls back to the raw text).
* Translations that lost a placeholder: pt_BR Roller Skate (it held the flavour text instead of the description),
  tr_TR Jellyfish charge, uk_UA Leafy disappearance, ja_JP hint cost.
* The research hint's cost line printed the raw key `relics.description.relic.status.*` (no lang has it, upstream
  neither): a coloured check or cross now.
* The Discord and documentation buttons did nothing where AWT's `Desktop` is unsupported (many Linux desktops): they
  fall back to LWJGL's `Sys.openURL`.
* The tooltip Relics draws itself (without ChromaticTooltips) is kept inside the screen's top and left edges.

Work in progress in the UI: `api/relics/wip/WipFeatures` lists features that exist but do nothing (or partly nothing)
because a system is missing on 1.7.10. Their ability card gets a "WIP" mark (red: no effect; orange: partial) with
the reason in its tooltip, and the ability page a line with the reason. Entries: Kinetic and Hunting Belt extra
charm slots (Baubles Expanded's slots are fixed); partial: Midnight Mantle phase and Piglin Mask frenzy attack speed
(no attack cooldown), greed on chest/fishing loot (no loot tables), and, only without Et Futurum Chrono, Astral
Satchel from the off hand.
Remove an entry once its system exists.

## Bug hunt and absent systems (2026-12-20, second pass)

A read of the core and the relics' server code (the screens were audited apart) for bugs outside the upstream
comparison. Fixed:

* Singleplayer can freeze: the step height bookkeeping (`RelicsAttributes.Events`) and the Glitchy Mantle's collision
  cache (`BlockGlitchCollisionMixin`) were plain `WeakHashMap`s written by the client and the integrated server's
  threads at once; a corrupted bucket loses entries or makes a lookup spin forever. Both are synchronized now.
* The Sphere of Self Sacrifice's projectile read its stack on the client too, where it is always null: a client
  crash whenever the client's copy reached the target before the server removed it.
* The ability lock took the click count the client sent: one crafted packet broke the lock of an ability below the
  required level. The server now adds one break per click, and only while the ability may be unlocked.
* A Rider Flute mount stored in one dimension and called in another kept the old dimension (the Pet Bone had the same
  bug, fixed in the first audit).
* Particles "for everyone tracking the chunk" (Springy Boot, falling stars) were sent to a sphere centred at y 128:
  players deep underground or high up missed them. They go to every player within view distance of the chunk now.
* One scheduled task that threw (its entity gone, for example) crashed the server tick; it is logged now and the
  other tasks run.
* Packets queued for a stopped integrated server ran in the next world opened with a dead player; the queue is
  cleared on server stop.

Features waiting on systems 1.7.10 (or this pack) does not have, marked in the code with `// WIP(<system>):` and shown
as WIP on the description screens (`api/relics/wip/WipFeatures`, from the UI audit):

| Relic / ability | What does nothing yet | Missing system |
|---|---|---|
| Kinetic Belt, Hunting Belt / slots (Arsenal Expansion) | the whole ability (`getSlotModifiers` is never read) | Bauble slots added to one player at run time (Baubles Expanded fixes them at startup) |
| Midnight Mantle / phase | the Full Moon attack speed bonus (the damage bonus works) | attack cooldown (1.9 combat) |
| Piglin Mask / looting | the frenzy's attack speed bonus (the damage bonus works) | attack cooldown |
| Ring of the Seven Deadly Sins / greed | emptying chest and fishing loot (block and mob drops work) | loot tables and global loot modifiers |

## Off hand (2026-12-27)

1.7.10 has no off hand; the one relics use is Et Futurum Chrono's, through `compat/etfuturum/OffHand` (its
`OffhandAPI`, looked up by name: no dependency, and without that mod everything stays in the main hand). While the off
hand's item is used or ticked, Chrono puts it in the selected slot, so `use` and `onUpdate` need nothing. What does:

* Lookups: the hand and inventory containers also visit the off hand, as slot 40 (modern `SLOT_OFFHAND`). Without it
  the Shield of Retaliation did not block, and the Clot of Time did not remember, from the off hand.
* Slots that are remembered (Astral Satchel): `getActingSlot`, not `inventory.currentItem`, which is the main hand's
  slot while the off hand acts. The satchel the player is inside cannot be swapped to the other hand
  (`OffhandAPI#addSwapCondition`).
* Item use answers with a stack only in 1.7.10, so a use that changes nothing on that side (Rider Flute, Astral
  Satchel) looks like nothing happened and the click goes on to the other hand: `ItemBase` reports every consumed
  result with `OffhandAPI#markHandActed`.
* `EnumAction.block` is taken for a sword, which lets the off hand go first: `OffhandAPI#addItemNotSword` for the shield
  and the clot.
* The client keeps the use of the shield and the clot by itself only in the main hand; Chrono does it in the off hand.

## Upstream 0.12.14 (2026-12-20)

The port now follows upstream `1.21.1` at ab74f30 (mod 0.12.14) instead of b6616bd (0.12.11), merged three-way
with the port as the base. What came in:

* Leveling rework: no more per-ability upgrade or reset. Rank points are kept per relic type on the player
  (`RelicsAttachments.PLAYER_RANK_POINTS`, `RankHandler`); shattering a relic (dismantle) gives them back, and a rank
  up costs player experience plus rank points. Ability locks moved from the stack to the player's research
  (`ResearchComponent.lock_open`).
* Stat stacking (`StatStacking`, types additive / multiplicative / sequential / best / mixed / parallel) when several
  copies of a relic are worn, with its texts in the description screen.
* Relic containers as references (`RelicStackReference`: Baubles, inventory, hands) and the `RelicStacks` lookup.
* `SlotBeltItem` as the base of the Hunting and Kinetic belts. It computes the slot amount like upstream but stays WIP:
  Baubles Expanded cannot add slots to one player at run time (see the absent systems table).
* Upstream fixes (c59e95f, f9ec92a, d69af86, fa6569d) and the relic fracture effect of the dismantle, drawn with a
  `#version 130` copy of upstream's shader in `shaders/legacy/relic_fracture.*` (no effect without GLSL 1.30).
* Commands: `/relics player rank_points <set|add|take> <n>` and `/relics player lock <ability|all> <true|false>`;
  `relic points` and `ability level` are gone with the upgrade system.
* Texts: the 34 new keys in en_US and ru_RU from upstream, translated by hand to pt_BR; the other languages fall back
  to English for them.

Saved relics are migrated when a player first holds or wears them (`LegacyRelicDataMigration`, from the relic's
inventory and Baubles ticks): a fully broken stack lock (5 breaks) opens that ability's lock in the player's research,
and the obsolete leveling points, ability points and lock keys are removed. The relic's level, experience, rank,
stats and research are kept. As upstream, spent leveling points and the experience paid for ability upgrades are not
refunded.

The second change brought the rest of 0.12.14:

* Astral Satchel rework: ranks emergency exit (1), storage management (3) and infinite stacks (5); stats radius,
  cooldown, window scale and immortality duration; metrics for visits, time in the subspace and prevented deaths.
  Deposits go through `ItemTossEvent` (Q, clicks outside the window, creative drops) instead of upstream's client
  mixins. Swapping uses the hotbar and the off hand.
* Astral space visuals: shader dome with nebula and shell grid (`astral_nebula.fsh`), the new star field and
  constellations, item glows and merge links, the void rim colours of the palette (golden when visually flawless).
* Storage window (rank 3): right-click the satchel in an inventory. Container screens give their raw mouse and
  keyboard events to `AstralStorageOverlay` first (`GuiScreenAstralStorageMixin`, 1.7.10 has no screen input
  events) and the window is drawn on `DrawScreenEvent.Post`. Differences: the window grows out of the vanilla tooltip
  box and reveals its contents as it grows (no offscreen void sweep), the pickup scale pulse on the cursor item is
  not drawn, the creative screen works on the player's inventory menu.
* Sky renderers (`client/renderer/sky`), the relic aura in GUIs and the tooltip particle fixes.
* Texts: the astral keys from upstream in en_US and ru_RU, by hand in pt_BR; quick storage and immortality keys are
  gone with those modifiers.

## Verified in game (TEOF 6.5 client + Crucible server copy, 2026-11-27)

* Relic tooltip frame drawn at full resolution (2026-12-01; it had come out at a quarter of it through the texture
  manager); inventory clicks no longer crash the server.
* Joins the server; Chef Hat and meatballs exist with their pt_BR names and the Relics tooltip.
* Baubles: the new feet slot ("Pés") shows with its icon; the Chef Hat equips by right click and by hand into the
  head slot, and stays there after reopening and after a restart.
* Effects: ids moved from the old 1100+ to 225-234 by themselves (TEOF masks effect ids above 255); a client with
  other ids is synced on login; anti-regeneration and bleeding show on the client with icon and translated name.

Still to be checked in game: the worn hat model (renderer not ported yet), everything in the pending list. The Chef
Hat's ability was seen working on 2026-12-19 (above).
