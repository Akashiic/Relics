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
| camera shakes, chromatic aberration | `dev/shake`, `dev/chromatic_aberration` (the post shader itself is still to be ported) |

## Kunftig

The generic pieces (codecs, item data components, entity attachments, `Mth`/`Vec3`/`BlockPos`) were proposed to
Kunftig in Akashiic/Kunftig#26 (`com.akashic.kunftig.modern`). Once it is merged, Relics should depend on Kunftig and
drop its own copies (import rewrite; the APIs match except Kunftig's Java 8 `BlockPos` is a class, not a record).

## Status

Done: build, core API (templates/data/leveling/abilities/research/synergies/targeting), config, network framework,
attachments, data components, Baubles bridge, effects (logic + client hooks), particles, sounds, assets (lang in
all 7 languages, textures, sounds.json), Chef Hat + meatballs (pilot), unit tests.

Pending (in this order):

1. Ability activation: hotkeys, active-abilities HUD, ability packets, cooldown ticking, rank handler.
2. Client compat layer (`GuiGraphics`/`PoseStack`/`RenderSystem`/`Font`/`Screen`/widgets) and the description
   screens (relic, ability, synergy, research), OctoLib tweens/UI particles.
3. Remaining relics (22) with their entities, packets and data components; worn-relic renderers (models/layers);
   post effects (shaders); loot (chest loot by dimension/biome/table), commands, dispenser behaviours.
4. In-game verification of everything above as it lands.

## Verified in game (TEOF 6.5 client + Crucible server copy, 2026-11-27)

* Joins the server; Chef Hat and meatballs exist with their pt_BR names and the Relics tooltip.
* Baubles: the new feet slot ("Pés") shows with its icon; the Chef Hat equips by right click and by hand into the
  head slot, and stays there after reopening and after a restart.
* Effects: ids moved from the old 1100+ to 225-234 by themselves (TEOF masks effect ids above 255); a client with
  other ids is synced on login; anti-regeneration and bleeding show on the client with icon and translated name.

Still to be checked in game: the Chef Hat's ability (meatball drops, eating, healing), the worn hat model
(renderer not ported yet), everything in the pending list.
