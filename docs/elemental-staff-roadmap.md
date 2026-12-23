# Elemental staff roadmap

**Playable today** — [Fireball Staff](staffs/fireball.md) has five spells and 30 casts. The B toggle, one-second charge and stronger Inferno terrain effects have passed player testing. [Frost Staff](staffs/frost.md) has six spells and 36 casts. The player confirmed that all six Frost spells work in game.

Each staff page has two spell tables. Three tiers across two modes give six casts per spell. Six spells on each of eight staffs would give 288 casts before combinations. Unimplemented spells are proposals.

## Staff designs

Follow a staff name for its spell tables and signature mechanic. Destruction, building and physics are design estimates out of five. Difficulty estimates implementation effort.

| Staff | Empowered mode | Mechanic | Destruction | Building | Physics | Difficulty |
| --- | --- | --- | ---: | ---: | ---: | --- |
| [Fireball](staffs/fireball.md) | Inferno | Combustion | 5 | 1 | 2 | Implemented |
| [Lightning](staffs/lightning.md) | Tempest | Overcharge | 4 | 1 | 3 | Medium |
| [Frost](staffs/frost.md) | Absolute Zero | Freeze and shatter | 3 | 5 | 2 | In progress |
| [Wind](staffs/wind.md) | Hurricane | Momentum | 3 | 1 | 5 | Medium |
| [Earth](staffs/earth.md) | Worldbreaker | Terrain sculpting | 4 | 5 | 3 | High |
| [Water](staffs/water.md) | Tsunami | Fluid manipulation | 3 | 3 | 4 | High |
| [Void](staffs/void.md) | Singularity | Gravity manipulation | 5 | 3 | 5 | High |
| [Celestial](staffs/celestial.md) | Supernova | Stellar energy | 5 | 1 | 4 | Very high |

## Controls

| Input | Action | Availability |
| --- | --- | --- |
| R | Toggle empowered mode (Inferno for fire) | Current |
| B | Toggle standard or charged controls on the held staff | Current |
| Standard controls, right-click | Standard cast, hold for Flame Beam or Frost Beam | Current |
| Charged controls, tap right-click | Enhanced cast | Current |
| Charged controls, hold right-click for 20 ticks, then release | Ultimate cast | Current |
| V / Shift + V | Next / previous spell | Current |
| G | Open or dismiss the spell wheel | Current |

While flying, tap B once and release it. The staff shows [Charged] and stays
in charged controls across casts, spell changes, Inferno toggles and world
reloads. Tap B again to return to standard controls. Shift + right-click still
works as a shortcut in standard controls. Change the binding under Gameplay.

All spells use the same one-second charge and have no cooldown. Successful casts
cost durability in Survival.

## Proposed development order

Lightning can reuse targeting, chains and tornadoes. Frost introduces temporary terrain before the larger landscape changes planned for Earth and Void. Pick the next staff after playtesting. Release numbers remain open.

- [x] **Fireball** — Projectile casting, beams, chaining and tornadoes.
- [ ] **Lightning** — Electrical arcs, chaining and persistent storms.
- [ ] **Frost** — Temporary terrain, persistent status effects and shattering.
- [ ] **Wind** — Improved tornadoes, momentum and entity physics.
- [ ] **Earth** — Terrain generation and large-scale block manipulation.
- [ ] **Water** — Simulated fluids and traveling waves.
- [ ] **Void** — Gravity, orbiting debris and singularities.
- [ ] **Celestial** — Orbital attacks and staged effects.
- [ ] **Elemental interactions** — prototype combinations between existing spells.
- [ ] **Staff of the Elements** — select and combine two elements while casting.

Nature remains a separate idea for roots and terrain control.

## Elemental interactions

These experiments depend on both elements being available.

| Elements | Combination | Effect |
| --- | --- | --- |
| Fire + Frost | Thermal Shock | Frozen terrain explodes into steam |
| Fire + Wind | Firestorm | An Inferno tornado rapidly expands |
| Fire + Earth | Magma | Terrain turns into flowing lava |
| Fire + Void | Dark Sun | A flaming singularity draws matter inward |
| Frost + Lightning | Flash Shatter | Electricity detonates frozen enemies |
| Frost + Water | Glacier | Large bodies of water freeze instantly |
| Frost + Wind | Blizzard | A wall of ice and snow travels across the ground |
| Lightning + Water | Conduction | Connected water carries electrical damage |
| Lightning + Wind | Supercell | A hurricane generates lightning |
| Lightning + Void | Electromagnetic Collapse | A charged singularity arcs between targets |
| Earth + Water | Mudslide | A wave of debris carries enemies away |
| Earth + Wind | Sandstorm | A tornado hurls rock fragments |
| Earth + Void | Asteroid Belt | Terrain fragments orbit a gravity well |
| Water + Wind | Waterspout | A giant water column spins up |
| Void + Celestial | Eclipse | A collapsing star becomes a black hole |

## Progression and customization

- [ ] Staff upgrades and unlockable spells
- [ ] Custom enchantments
- [ ] Configurable power and terrain damage
- [ ] Crafting and loot for additional staffs

## Where to make changes

Keep shared casting and targeting in `magic/spell/` and the common `Element` contract in `magic/element/`. Group each new element's implementations together, starting with `magic/element/frost/`. Existing Fire classes stay in place for now. Keep rendering in the client source set.

- [BeamSpell](../src/main/java/blaksey/tools/magic/spell/BeamSpell.java) controls timing, targeting and cover. [BeamShape](../src/main/java/blaksey/tools/magic/spell/BeamShape.java) handles hitboxes. [FireBeam](../src/main/java/blaksey/tools/magic/element/FireBeam.java) sets range, spread, damage and ignition.

- [SpellBook](../src/main/java/blaksey/tools/magic/spell/SpellBook.java) handles selection. Add playable spells in order in [ModItems](../src/main/java/blaksey/tools/item/ModItems.java). Keep IDs stable across saves.
- [TornadoSpell](../src/main/java/blaksey/tools/magic/spell/TornadoSpell.java) moves and expires funnels. [TornadoPattern](../src/main/java/blaksey/tools/magic/spell/TornadoPattern.java) defines wind and balance. [FireTornado](../src/main/java/blaksey/tools/magic/element/FireTornado.java) provides ignition and particles.
- [ElementalStaffItem](../src/main/java/blaksey/tools/item/ElementalStaffItem.java) handles input, mode, charging and paying the cost of a successful cast.
- [CastTier](../src/main/java/blaksey/tools/magic/CastTier.java) determines when an enhanced cast becomes an ultimate.
- [Spell](../src/main/java/blaksey/tools/magic/spell/Spell.java) defines casting. [ProjectileSpell](../src/main/java/blaksey/tools/magic/spell/ProjectileSpell.java) launches one or more projectiles per volley. Each element supplies the directions, common speed and one durability cost. Launch feedback plays once when any projectile spawns.
- [Element](../src/main/java/blaksey/tools/magic/element/Element.java) defines staff appearance and projectile effects. [FireElement](../src/main/java/blaksey/tools/magic/element/FireElement.java) supplies the fire variants.
- [FireShot](../src/main/java/blaksey/tools/magic/element/FireShot.java) holds attack balance. [FireImpact](../src/main/java/blaksey/tools/magic/element/FireImpact.java) controls splash ignition, blast exposure and terrain damage.

## Implementation history

Build one spell at a time and try it in a disposable world. A checked box means the
code has landed in a changeset. Record in-game results separately below, including
anything that needs another pass.

## Phase 1 — Fireball Staff

- [x] 1. Register the staff and add it to the Combat tab.
- [x] 2. Add right-click feedback. Spell cooldowns were removed after Chunk 11.
- [x] 3. Launch player-owned fireballs along the crosshair.
- [x] 4. Add artwork, casting particles, durability and crafting.
- [x] 5. Add explosive attacks.
- [x] 6. Charge destructive shots and ignite exposed targets.
- [x] 7. Toggle Inferno mode per staff and ignite the face struck by Fire Splash.

## Phase 2 — Shared magic and new fire spells

- [x] 8. Separate staff controls, cast tiers, projectile behavior and fire effects. Check all six existing attacks against the [Fireball checklist](staffs/fireball.md#fireball-regression-checklist).
- [x] 9. Cycle spells in both directions, show the selection and remember it on each staff.
- [x] 10. Add a falling meteor, a meteor shower and an ultimate barrage.
- [x] 11. Add a vortex, fire tornado and firestorm. Share movement, pull, lift and lifetime across elements.
- [x] 12. Add explosive, chained and cascading attacks. Cap jumps and verify a chain terminates even in a crowd.
- [x] 13. Add a radial spell menu and icons. Check selection, cancellation and keyboard controls.

## Phase 2 continued — Flame Beam

- [x] 14. Add continuous casting as the fifth spell. Track the crosshair while held, stop on release, respect cover and apply damage at regular intervals. Provide simple particle feedback for both modes.
- [x] 15. Complete all six casts, including the wide burst, piercing attack and charged beams. Add sustained audio, converging charge particles, spiraling embers, impact sparks and a white-hot Solar Beam core.
- [x] 16. Add terrain carving to Solar Annihilation. Cut a five-block-wide tunnel (later widened to seven), preserve unbreakable blocks, respect mob griefing and limit work per tick.

See [Fireball spell checks](staffs/fireball.md#balance-and-playtests) for attack profiles, costs and terrain checks.

## Phase 3 — Frost Staff

- [x] 17. Register Frost Staff and launch piercing Ice Shards in both modes. See the [Frost guide](staffs/frost.md) for balance, checks and planned spells.
- [x] Keep projectile launch bursts out of the caster's view with `Element.showLaunchToOthers`. The player confirmed clear aim with both staffs and the Frost renderer fix.
- [x] 18. Add timed Frost buildup, thawing and shatter damage to Ice Shard. See the [Frost guide](staffs/frost.md#freeze-and-shatter) for checks.
- [x] 19. Complete Ice Shard with spreads, explosive clusters, a barrage and a glacier. Retest the shared launcher with Fireball and Chain Explosion.
- [x] 20. Add Frost Beam combat. Both elements share beam timing, targeting, client frames and sound lifetime. The new `beam` packet replaces `fire_beam`, so use matching builds on clients and servers. See [Frost Beam checks](staffs/frost.md#chunk-20--frost-beam-combat).

- [x] 21. Add [Ice Tornado](staffs/frost.md#chunk-21--ice-tornado) with shared fan, crossing and orbit paths. Fire and Frost share wind, terrain following and the `tornado` packet, which replaces `fire_tornado`. Use matching builds on clients and servers.

- [x] 22. Ice Tornado passed player testing. Add [temporary ice paths](staffs/frost.md#chunk-22--temporary-ice-paths) to standard Absolute Zero. Fire and Frost beam edits share a per-level budget of 184 edits per tick including ice aging and thaw.

- [x] 23. Standard Absolute Zero placement passed on land and water. Add [charged walls and glaciers](staffs/frost.md#chunk-23--charged-walls-and-glaciers) with bounded growth and automatic thaw.
- [x] 24. Walls and glaciers passed player testing at their current size. Add [Frost Nova](staffs/frost.md#chunk-24--frost-nova) with shared radial waves, frozen statues and Ice Age. Use matching client and server builds for the new Frost effects.
- [x] 25. Frost Nova passed player testing. Add [Blizzard](staffs/frost.md#chunk-25--blizzard) with shared Meteor targeting, moving storms, falling icicles and Eternal Winter.
- [x] 26. Blizzard passed player testing. Add [Glacial Spike](staffs/frost.md#chunk-26--glacial-spike) on shortcut 6 with layered growth, traveling spikes and clustered pillars.
- [x] 27. Add [Absolute Zero formations](staffs/frost.md#chunk-27--absolute-zero-formations) including a traveling mountain range and Glacial Eruption.
- [x] 28. [Review balance and run automated regression checks](staffs/frost.md#chunk-28--balance-and-regression-review) across both staffs. Keep current tuning after the six-spell Frost playtest.

## Spell selection checks

Press G while holding a staff. The wheel opens over live gameplay and does not
pause the world. The center shows the active spell number. The highlighted
sector previews the spell named above the wheel.

| Wheel position | Shortcut | Spell |
| --- | --- | --- |
| Top | 1 | Fireball |
| Upper right | 2 | Meteor |
| Lower right | 3 | Tornado |
| Lower left | 4 | Chain Explosion |
| Upper left | 5 | Flame Beam |

- Click an icon or use a number to select immediately. Arrow keys and the scroll wheel move the highlight. Enter or Space confirms.
- Test Escape, G, right-click and clicking the center or outside the ring. All should close the wheel without changing the spell.
- Confirm the wheel ignores input during a charge. Check the G binding under Gameplay and try a different GUI scale.

- With a staff in either hand, press V and Shift + V. Cycle through Fireball, Meteor, Tornado, Chain Explosion and Flame Beam. Main hand wins if both hands hold staffs.
- Check R still changes modes. Pressing V while charging should leave the current cast alone.
- With commands enabled, select Meteor on a main-hand staff and run `/data get entity @s SelectedItem`. Look for `blakseys-tools:selected_spell` set to `blakseys-tools:meteor`. Reload and inspect again before pressing V.
- Select different spells on two staffs. Switch slots, reload the world and cast with both.

## Validation log

| Chunk | Result | Follow-up |
| --- | --- | --- |
| 1–6 | In-game testing passed | Keep the tuned launch speed of 1.2 blocks per tick. |
| 7 | Inferno tested. Direct ignition fix built. | Canopy shot included in the Chunk 8 checklist. |
| 8 | Build and Fabric initialization passed. A standalone check verified six attack profiles and five charge durations. In-game regression testing found zero regressions. | Ready for Chunk 9 — spell selection. |
| 9 | In-game selection checks passed with Fireball. | Recheck persistence with two spells. |
| 10 | Meteor playtest passed. | Save further balance feedback for a later pass. |
| 11 | First playtest found the spin hard to see. Replaced stationary flame clusters with orbiting embers and removed spell cooldowns across all three spells. Build and Fabric initialization passed. | Recheck rotation from the side, rapid casting, mob release and frame rate with overlapping funnels. |
| 12 | Build and Fabric startup passed. Temporary checks covered all six chain profiles, loops, empty targets and crowds of 100. | Playtest alongside the spell wheel. |
| 13 | Combined build and Fabric startup passed. Temporary layout checks matched drawn and clickable sectors at six sizes. | Verify in-game appearance, keyboard and mouse input, cancellation and saved selection. |
| 14 | Beam mechanics, range and continuous casting passed the playtest. | Preserve the tested standard casts. |
| 15 | Build, six profile checks, charge boundary and 360-direction geometry checks passed. | Test the six attacks, cancellation, sound and particles in-game. |
| 16 | Combined build and Fabric initialization passed. Checked both cut sizes along three axes and 101 ticks of edit budgets. | Test live terrain, protection, fire and performance with Chunk 15. |
| Flying controls | Build and Fabric startup passed. Charge boundary checked at ticks 19 and 20. | Fly at a fixed height, tap B, cast repeatedly with a tap and a hold, then toggle back. Check that R and V preserve the setting. |
| Inferno and controls playtest | Player confirmed stronger destruction and switching between B and R felt good. | Recheck blast size on different terrain when tuning power. |
