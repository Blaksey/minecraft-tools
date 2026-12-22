# Elemental staff roadmap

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

- [x] 8. Separate staff controls, cast tiers, projectile behavior and fire effects. Check all six existing attacks against the table below.
- [x] 9. Cycle spells in both directions, show the selection and remember it on each staff.
- [x] 10. Add a falling meteor, a meteor shower and an ultimate barrage.
- [x] 11. Add a vortex, fire tornado and firestorm. Share movement, pull, lift and lifetime across elements.
- [x] 12. Add explosive, chained and cascading attacks. Cap jumps and verify a chain terminates even in a crowd.
- [x] 13. Add a radial spell menu and icons. Check selection, cancellation and keyboard controls.

## Phase 2 continued — Flame Beam

- [x] 14. Add continuous casting as the fifth spell. Track the crosshair while held, stop on release, respect cover and apply damage at regular intervals. Provide simple particle feedback for both modes.
- [x] 15. Complete all six casts, including the wide burst, piercing attack and charged beams. Add sustained audio, converging charge particles, spiraling embers, impact sparks and a white-hot Solar Beam core.
- [x] 16. Add terrain carving to Solar Annihilation. Cut a five-block-wide tunnel, preserve unbreakable blocks, respect mob griefing and limit work per tick.

| Input | Normal | Inferno |
| --- | --- | --- |
| Hold right-click | Flamethrower, a widening 12-block cone | Solar Beam, a concentrated 48-block ray |
| Charged controls, tap | Wide, short-range fire burst | Piercing beam through multiple enemies |
| Charged controls, hold for one second | Large area blast | Solar Annihilation, a five-second sweeping ray |

Standard casts ignite targets without directly breaking terrain.
Reuse the targeting and timing for freeze rays, electric arcs, pressure beams
and disintegration beams. The completed fire staff will have 30 combinations.

## Phase 3 — More elements

- [ ] 17. Build a Frost Staff. Reuse the projectile and tornado spells with ice shards, slowing and freezing.
- [ ] 18. Build a Storm Staff with lightning strikes, chaining and electric cyclones.
- [ ] 19. Explore Tempest (wind and knockback), Nature (roots and terrain) and Void (gravity and implosion).

Future spell ideas include novas (fire shockwave, flash freeze, thunderclap).

## Phase 4 — Progression and customization

- [ ] Staff upgrades and unlockable spells
- [ ] Custom enchantments
- [ ] Configurable power and terrain damage
- [ ] Crafting and loot for additional staffs

## Where to make changes

- [BeamSpell](../src/main/java/blaksey/tools/magic/spell/BeamSpell.java) controls timing, targeting and cover. [BeamShape](../src/main/java/blaksey/tools/magic/spell/BeamShape.java) handles hitboxes. [FireBeam](../src/main/java/blaksey/tools/magic/element/FireBeam.java) sets range, spread, damage and ignition.

- [SpellBook](../src/main/java/blaksey/tools/magic/spell/SpellBook.java) handles selection. Add playable spells in order in [ModItems](../src/main/java/blaksey/tools/item/ModItems.java). Keep IDs stable across saves.
- [TornadoSpell](../src/main/java/blaksey/tools/magic/spell/TornadoSpell.java) moves and expires funnels. [TornadoPattern](../src/main/java/blaksey/tools/magic/spell/TornadoPattern.java) defines wind and balance. [FireTornado](../src/main/java/blaksey/tools/magic/element/FireTornado.java) provides ignition and particles.
- [ElementalStaffItem](../src/main/java/blaksey/tools/item/ElementalStaffItem.java) handles input, mode, charging and paying the cost of a successful cast.
- [CastTier](../src/main/java/blaksey/tools/magic/CastTier.java) determines when an enhanced cast becomes an ultimate.
- [Spell](../src/main/java/blaksey/tools/magic/spell/Spell.java) defines casting. [ProjectileSpell](../src/main/java/blaksey/tools/magic/spell/ProjectileSpell.java) handles aiming and spawning for any projectile element.
- [Element](../src/main/java/blaksey/tools/magic/element/Element.java) defines staff appearance and projectile effects. [FireElement](../src/main/java/blaksey/tools/magic/element/FireElement.java) supplies the fire variants.
- [FireShot](../src/main/java/blaksey/tools/magic/element/FireShot.java) holds attack balance. [FireImpact](../src/main/java/blaksey/tools/magic/element/FireImpact.java) controls splash ignition, blast exposure and terrain damage.

## Controls

| Input | Action | Availability |
| --- | --- | --- |
| R | Toggle empowered mode (Inferno for fire) | Current |
| B | Toggle standard or charged controls on the held staff | Current |
| Standard controls, right-click | Standard cast, hold for Flame Beam | Current |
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

## Flame Beam checks

Select Flame Beam with G then 5. Hold right-click and move your aim. Release
before using R to switch modes. Press B before right-clicking to use charged
controls. Changing sneak while firing does not change the cast.

| Cast | Range | Targets | Damage per hit | Durability |
| --- | ---: | --- | ---: | ---: |
| Normal hold | 12 | Cone up to 6 blocks wide | 3 | 1/s |
| Normal enhanced | 8 | Wide burst, 10 blocks across | 8 | 3 |
| Normal charged | 18 | Fire blast, 16 blocks across | 14 | 7 |
| Inferno hold | 48 | First target | 7 | 1/s |
| Inferno enhanced | 48 | Piercing shot | 14 | 5 |
| Inferno charged | 48 | Solar Annihilation, piercing sweep for five seconds | 18 | 20 |

Damage is before defenses. Sustained attacks pulse every half-second. Dry targets
that take fire damage burn for three seconds in normal mode or five in Inferno.

- Sweep across a group, then line up two mobs in Inferno. Check that the first shields the second.
- Test the one-second cue, charging particles, impact sparks and sustained audio. Compare a quick piercing shot to the standard ray.
- Charge in Inferno and release. Sweep across several targets. Verify the effect stops after five seconds or when switching slots, changing spells or modes, or starting a new cast.
- Release, swap slots and try the offhand. The stream should stop without firing a charged attack. Existing burns can continue.
- Standard streams cost one point at the start of each second in Survival. Enhanced and ultimate casts charge once on release. Creative preserves durability.
- Switch back to another spell and check quick, enhanced and charged casts.

### Terrain checks — Chunk 16

Use a disposable world. [BeamTerrain](../src/main/java/blaksey/tools/magic/element/BeamTerrain.java)
removes blocks without direct item drops. Fire may spread beyond the beam path.

- Aim the standard and enhanced casts at wood and stone. Flammable faces can catch fire. Neither cast cuts blocks directly.
- Charge in normal mode and fire at a wall. Check for a shallow cross-shaped cut of up to five blocks.
- In Inferno with charged controls, hold right-click for one second, then release. Aim steadily at solid stone to bore a rounded five-block-wide tunnel. Sweep sideways to cut a shallower trench. Look for sparks, embers and patches of fire.
- Put obsidian, bedrock or a chest in the center of the path. A protected center stops the cut. Individual protected cells on the perimeter are skipped. Fluid-filled blocks are also skipped.
- Repeat with mob griefing off. Beams should still hurt entities but leave the terrain intact and start no ground fires.

Each sweep attempts one 21-cell slice every two ticks, plus at most one ignition.
All beam casters in a dimension share a budget of 88 direct edits per tick.
The 48-block range and terrain shape limit tunnel length. The budget does not
limit secondary effects such as falling gravel, fluid flow and spreading fire.

## Chain Explosion checks

Fire into a line of mobs spaced about five blocks apart, then try a crowd.
The first hit marks visible mobs at their current positions. Sparks travel
between marks every five ticks. Each mob can be marked once per cast. Players
are excluded from selection but can still take blast damage.

| Mode | Cast | Extra blasts (max) | Branches per hit | Reach per jump | Power | Durability |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| Normal | Standard | 2 | 1 | 7 | 2 | 2 |
| Normal | Enhanced | 5 | 1 | 9 | 2 | 5 |
| Normal | Cascade | 10 | 2 | 10 | 3 | 10 |
| Inferno | Standard | 4 | 1 | 10 | 3 | 4 |
| Inferno | Enhanced | 9 | 1 | 12 | 4 | 9 |
| Inferno | Cascade | 18 | 3 | 14 | 5 | 20 |

- Fire at empty ground. Expect one impact and no jumps. Try a wall between groups.
- Charge for one second and check for the Cascade cue and branching bursts.
- Only Cascade directly breaks blocks. Ground fire and destruction require mob griefing.
- Repeat casts without a cooldown. Confirm each cast costs durability once and all chains end.

## Tornado checks

Future polish: add more overlapping swirls for a fuller funnel. The rotating embers improved readability.

Face open ground in a disposable world. Funnels start three blocks ahead and
travel in the direction you face. The ground must be within 48 blocks below eye
level. Radius and height are in blocks per funnel. Costs apply once per cast.

| Mode | Cast | Funnels | Radius | Height | Duration | Durability |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| Normal | Vortex | 1 | 3 | 5 | 3s | 2 |
| Normal | Fire tornado | 1 | 5 | 9 | 5s | 5 |
| Normal | Firestorm | 3 | 4 | 8 | 6s | 12 |
| Inferno | Vortex | 1 | 5 | 8 | 4s | 5 |
| Inferno | Fire tornado | 1 | 8 | 14 | 7s | 10 |
| Inferno | Firestorm | 5 | 6 | 12 | 8s | 22 |

- Watch a single funnel from the side. Follow a bright ember as it moves around the axis, rises and fades. [TornadoEmber](../src/client/java/blaksey/tools/client/TornadoEmber.java) controls the visual motion.
- Try a group of mobs on flat ground. Check inward pull, rotation, lift and release when the funnel passes or expires. Players should stay outside the wind effect.
- Check that dry, fire-vulnerable mobs ignite. Standard casts leave no fire trail. Enhanced and ultimate casts can light the ground when mob griefing is enabled.
- Check the one-second Firestorm cue and watch the funnels spread into a fan. Compare frame rate in both modes.
- Try one-block slopes, a solid wall and a cliff. Funnels should climb small steps and stop at walls or steep drops. Blocked casts should cost nothing.
- Switch back to Meteor and Fireball. Check their charge cues and persistence across reloads.

## Meteor checks

Aim at a block or living target within 48 blocks in a disposable world. The spell
locks onto the target column when cast. Moving mobs can dodge. Every strike can
ignite and break terrain when mob griefing is enabled.

| Mode | Cast | Meteors | Spread radius | Power each | Durability per cast |
| --- | --- | ---: | ---: | ---: | ---: |
| Normal | Standard | 1 | 0 | 3 | 2 |
| Normal | Enhanced | 5 | 6 | 2 | 6 |
| Normal | Ultimate | 9 | 10 | 4 | 12 |
| Inferno | Standard | 1 | 0 | 6 | 5 |
| Inferno | Enhanced | 7 | 10 | 4 | 12 |
| Inferno | Ultimate | 13 | 16 | 6 | 24 |

- Check the center strike on flat ground, then watch the shower spread outward. The charge cue should say “Meteor barrage ready!” after one second.
- Aim into empty sky. Expect a hint and no durability cost. Dimensions with ceilings also reject casts.
- Try a roof and a hillside. Meteors fall from above the surface. Height limits and terrain can change impact order. Unloaded outer columns are skipped.
- Switch back to Fireball and verify the original shots and charge cue.

## Fireball regression checklist

Run `./gradlew.bat runClient` from PowerShell. Test away from builds in a disposable
world with mob griefing enabled. Check costs in Survival and test large blasts
from a distance. Fire can spread even when a blast leaves blocks intact.

| Mode | Tier | Attack | Power | Durability | Breaks blocks directly |
| --- | --- | --- | ---: | ---: | --- |
| Normal | Standard | Small fireball | 0 | 1 | No |
| Normal | Enhanced | Explosive | 2 | 3 | No |
| Normal | Ultimate | Destructive | 3 | 5 | Yes |
| Inferno | Standard | Fire Splash | 5 | 3 | No |
| Inferno | Enhanced | Crater | 8 | 8 | Yes |
| Inferno | Ultimate | Cataclysm | 16 | 16 | Yes |

- Check old and freshly crafted staffs, both hands, the crimson tint and mode persistence.
- Check the ready cue at one second and one projectile per release.
- Shoot a canopy from above. Fire Splash should ignite the struck face when fire can survive there.
- Check exposed and sheltered mobs. Normal blasts ignite for 4 seconds and Inferno blasts for 12.
- Disable mob griefing and confirm staff explosions preserve blocks and skip ground fires.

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
