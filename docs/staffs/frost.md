# Frost Staff

[Staff roadmap](../elemental-staff-roadmap.md) · [Shared controls](../elemental-staff-roadmap.md#controls)

**Concept** · Press R to switch between Normal and Absolute Zero. Use B to switch from standard to charged controls. Tap for enhanced or hold for one second and release for ultimate.

## Chunk 17 — First playable Ice Shard

Find Frost Staff in Combat or use `/give @s blakseys-tools:frost_staff`. Craft it diagonally with a stick at bottom left, an amethyst shard in the center and packed ice at top right.

Chunk 17 started with a single piercing crystal for each input. Chunk 19 adds the patterns below. Shards stop at solid cover and expire after 40 ticks of flight. Normal speed is 1.8 blocks per tick. Absolute Zero uses 2.5. The staff has 250 durability.

| Input | Normal damage | Absolute Zero damage | Survival cost |
| --- | ---: | ---: | ---: |
| Standard | 6 | 10 | 1 |
| Charged tap | 8 | 12 | 2 |
| Charged hold for 20 ticks and release | 10 | 14 | 3 |

Damage is in points before armor and shatter bonuses. All 36 casts are implemented. The player confirmed that all six Frost spells work in game.

### Implementation plan

- [x] 17. Staff, models, recipe, wheel and piercing projectile.
- [x] 18. Freeze buildup, thawing and shatter.
- [x] 19. Ice Shard spreads, barrages and explosive variants.
- [x] 20. Frost Beam combat.
- [x] 21. Ice Tornado.
- [x] 22. Temporary ice paths over water and ground.
- [x] 23. Charged walls and glaciers.
- [x] 24. Frost Nova.
- [x] 25. Blizzard.
- [x] 26. Glacial Spike and staggered ice growth.
- [x] 27. Absolute Zero formations and Glacial Eruption.
- [x] 28. Balance review and automated regression checks across both staffs.

### Validation

Chunk 17 passed the offline build and Fabric server settings initialization. Resource JSON parsed and the built jar contains both models, texture, recipe and unlock. Temporary wheel checks matched drawing and hit testing for one and five spells at six sizes.

**First playtest.** Standing still during a cast obscured the target, especially with Frost. Moving sideways helped. The chime was difficult to hear beside Fireball.

**Follow-up.** Only other players receive the launch burst. Snow trails start after two flight ticks. An ice-ball throw now accompanies the chime. Offline build and Fabric server settings initialization passed. The player confirmed clear crosshairs on both staffs but occasionally saw the Frost projectile flash across the screen.

**Shard visibility.** The client hides the caster's own crystal while its interpolated position is within two blocks of the camera. The offline build passed and the jar includes the renderer. The player confirmed the flash is fixed and reported no lasting effect on landing.

- Stand still and rapid-fire at a distant target in both modes. Check that the crosshair stays clear and compare launch volume against Fireball. A nearby second player should still see the burst.

- Line up two mobs, a solid wall and a third mob. Both exposed mobs should take damage once per shard. The wall and third mob should remain intact. Repeat rapidly while flying.
- Press R for a blue tint and faster shot. Toggle B independently. Check tap and hold, including the ready message and sound after one second.
- G should show Ice Shard, Frost Beam, Ice Tornado, Frost Nova, Blizzard and Glacial Spike on shortcuts 1–6. V and Shift + V should switch between them. Switch to Fireball and check all five wheel shortcuts and a normal Fireball cast. Reload and verify each staff kept its settings.
- Craft the staff and check the costs above in Survival. Creative should preserve durability.

## Normal

| Spell | Right-click | Shift + right-click or B on, tap | Charged right-click |
| --- | --- | --- | --- |
| Ice Shard | Piercing icicle | Spread of icicles | Exploding ice spear |
| Frost Nova | Freeze nearby enemies | Expanding freeze wave | Freeze a wide area |
| Blizzard | Damaging snowfall | Traveling snowstorm | Sustained rain of ice shards |
| Ice Tornado | Freezing funnel | Trap enemies in a larger funnel | Multiple traveling funnels |
| Frost Beam | Continuous freezing stream | Pierce and freeze enemies | Encase targets in ice |
| Glacial Spike | Raise one spike | Traveling line of spikes | Cluster of jagged pillars |

## Absolute Zero

| Spell | Right-click | Shift + right-click or B on, tap | Charged right-click |
| --- | --- | --- | --- |
| Ice Shard | Exploding spear cluster | Giant icicle barrage | Colossal glacier projectile shatters on impact |
| Frost Nova | Freeze terrain and enemies | Turn mobs into frozen statues | Ice Age — freeze the landscape, then shatter it |
| Blizzard | Dense hailstorm | Roaming super-blizzard | Eternal Winter — sustained storm of falling glaciers |
| Ice Tornado | Vortex filled with ice debris | Intersecting frozen funnels | Polar Vortex — rotating wall of ice tornadoes |
| Frost Beam | Freeze terrain and water instantly | Build thick packed ice walls | Absolute Freeze — encase structures in glaciers |
| Glacial Spike | Towering ice formations | Traveling mountain range | Glacial Eruption — raise an ice mountain |

## Freeze and shatter

### Chunk 18 — Combat

Only damaging hits advance Frost. Hits rejected during Minecraft's damage immunity window do not build it up. All shard tiers use the same sequence. Each shot remembers its launch mode.

| Mode | First hit | Second hit | Third hit | Shatter bonus and fragment damage | Radius |
| --- | --- | --- | --- | ---: | ---: |
| Normal | Chill | Freeze | Shatter | 6 | 3 blocks |
| Absolute Zero | Freeze | Shatter | New cycle | 10 | 5 blocks |

Chill halves movement speed, flying speed and jump strength for four seconds. Snowflakes mark the target. Freezing reduces those attributes to zero for two seconds, then leaves two seconds of chill. Three bands of blue ice particles and a cracking sound signal the shatter window. Gravity, knockback and attacks still work.

The next damaging shard against a frozen target consumes Frost. Its mode determines the bonus damage and the burst radius. Fragments damage exposed neighbors once without spreading Frost or triggering another shatter. The caster is excluded.

**Automated checks.** Offline build and Fabric server settings initialization passed. A temporary check used Minecraft's effect timer with a vanilla effect holder to verify both hit sequences, both shatter profiles and thaw timing across 80 follow-up delays.

**First playtest.** Combat worked well, but ice appeared to disappear before the target could move. Shatter was difficult to see and hear.

**Visibility and sound follow-up.** Three bright cyan bands now rotate around the frozen mob. The server refreshes them every five ticks and each lasts six ticks. Listen for a resonant chime on freeze and a higher crack with one second left. Shatter sends a bright ring out to the damage radius with two sprays of fragments, breaking glass and a low impact sound. The new particles disappear within one block of the camera. Damage and timing are unchanged.

**Follow-up validation.** Offline build, Fabric server settings initialization and the 80-delay timing check passed. The player immediately recognized the revised stages and found the expanding ring useful for judging range. For regression checks use standard shots about one second apart against a ravager or iron golem in a disposable world.

- Watch for snow, then ice bands and a crack, then a burst. Try Absolute Zero and check for the burst on hit two.
- Stop after freezing. Check that movement resumes slowly after two seconds and fully after four.
- Place mobs beside the target and behind a wall. Check exposed neighbors, cover, caster safety and rapid repeated shots. Confirm the crosshair stays clear.

## Chunk 19 — Ice Shard patterns

| Mode | Input | Projectiles | Impact |
| --- | --- | --- | --- |
| Normal | Standard | One icicle | Pierces mobs |
| Normal | Charged tap | Five icicles in a 28° fan | Pierces mobs |
| Normal | Charged hold | One rotating, four-finned ice spear | 4-block radius |
| Absolute Zero | Standard | Three spears in a 12° fan | 2-block radius per spear |
| Absolute Zero | Charged tap | 13 giant icicles fired together, center plus rings at 7° and 14° | Pierces mobs |
| Absolute Zero | Charged hold | One blue ice glacier with a sparkling trail | 8-block radius |

Explosive shots burst on the first mob or solid block. The expanding ring marks the radius. Exposed mobs take the listed shard damage and advance Frost, including shatter if already frozen. Overlapping shots share one direct or blast hit per target per cast. Shatter fragments remain separate. No terrain changes. A volley costs durability once. Tune the six profiles in [FrostShot](../../src/main/java/blaksey/tools/magic/element/frost/FrostShot.java).

**Automated checks.** Offline build and Fabric server settings initialization passed. Temporary checks verified all six profiles, the single-projectile volley constructor, 15,984 aiming cases including vertical shots, and 80 freeze timing delays.

**First playtest.** The attacks worked well. Projectiles felt slightly slow while moving or flying, but the speed was acceptable. The Normal ultimate resembled a basic shot. The Absolute Zero glacier was easy to distinguish.

**Normal ultimate follow-up.** The new 3D spear points along its flight path. Four swept fins form a rotating star from behind. Speeds, damage, impact radius and the glacier are unchanged. The offline build passed. A temporary geometry check verified a closed 32-face mesh, rear fin visibility and alignment over 13,320 directions. In-game appearance is pending.

- Compare the Normal standard shot with a charged hold while stationary and flying sideways. Check the star from behind, the point from the side and the four-block impact ring. Toggle R and confirm the glacier still looks distinct.

- Fly above a crowd and compare both taps while aiming level and straight down. Check spread, piercing and the center shot.
- Hit the ground beside mobs with the spear, cluster and glacier. Check radius, shelter behind a wall, intact terrain and caster safety. Overlap the cluster on a fresh ravager. It should freeze once, then shatter on a second damaging cast.
- Fire repeatedly while stationary and flying. Check for camera flashes, especially with the glacier, and confirm a wall one block away still counts as an impact.
- Check Survival costs of 1, 2 and 3 per volley and no Creative wear. Retest Fireball and Chain Explosion in both modes for one projectile, one launch sound and their usual impacts.

### Future improvement — long-range projectile visibility

The player reported that shards disappear around 15–20 blocks away while distant impacts still register. Minecraft bases rendering on the 0.2-block hitbox, giving a base cutoff of 12.8 blocks before view scaling. Increasing the model size alone does not change this. The default tracking range is five chunks.

Later, evaluate an Ice Shard render-distance override and server tracking range against the 40-tick flight distances (72 blocks Normal, 100 Absolute Zero). Keep near-camera hiding and collision unchanged. Test distant impacts, moving casters and repeated barrages at several entity distance settings.

## Chunk 20 — Frost Beam combat

Press V from Ice Shard or open G and press 2. The saved spell ID is `blakseys-tools:frost_beam`. Ice Shard remains first. Charge for 20 ticks to see the ready message and hear the release cue. The two charging sparks converge below the crosshair.

| Mode | Input | Attack | Range | End radius | Damage per pulse | Survival cost |
| --- | --- | --- | ---: | ---: | ---: | --- |
| Normal | Hold standard | Stream stops at first target | 24 | 0 | 3 | 1 per second started |
| Normal | Charged tap | Piercing freeze ray | 40 | 0 | 7 | 3 |
| Normal | Charged hold | Encase exposed mobs in a cone | 24 | 6 | 10 | 6 |
| Absolute Zero | Hold standard | Piercing freezing stream | 40 | 0 | 5 | 1 per second started |
| Absolute Zero | Charged tap | Wide freezing wave and wall | 28 | 8 | 12 | 5 |
| Absolute Zero | Charged hold | Absolute Freeze, four-second glacier sweep | 48 | 3 | 8 | 16 |

Ranges and radii are in blocks. A zero radius is a precise ray. Held beams and the sweep pulse every ten ticks, starting immediately. Other charged releases pulse once. Normal standard builds chill, freeze and shatter. Charged hits and Absolute Zero freeze immediately. Any damaging pulse on a frozen target shatters it, including targets frozen by Ice Shard. Encasement uses the existing ice bands. Standard Absolute Zero freezes surfaces in Chunk 22. Chunk 23 adds walls and glaciers. Tune combat in [FrostBeam](../../src/main/java/blaksey/tools/magic/element/frost/FrostBeam.java).

**Automated checks.** Offline build and Fabric server settings initialization passed. Temporary checks covered six profiles per element, charge timing, 360 beam directions, freeze and shatter transitions, twelve beam packet round trips, Ice Shard aiming and two- and five-spell wheel layouts at six sizes.

**Player feedback.** All six Frost Beam variants felt good. Flame Beam starts closer to the camera and both origins felt good. Keep the current offsets.

- Hold the stream on a ravager and release. Aim should track while flying, damage should stop on release and sound should fade promptly. Check for clear aim while looking down.
- Line up mobs with a wall behind them. Compare the Normal stream with the piercing tap. Check that the wall protects a mob behind it. Sweep both wide attacks over a crowd.
- Charge Absolute Freeze, release and steer for four seconds. Switch slots or spells mid-sweep to stop it. Compare Survival costs with Creative.
- Freeze with Ice Shard and finish with Frost Beam. Reload with Beam selected and check R and B. Retest Flame Beam with both held modes, charged attacks and Solar Annihilation, including the Fire Elemental's beam visuals and sound.

## Chunk 21 — Ice Tornado

Open G and press 3 for Ice Tornado (`blakseys-tools:ice_tornado`). Cast over open ground within 48 blocks below eye level. Funnels start three blocks ahead and travel along the horizontal facing direction. Each follows slopes and stops independently at walls, cliffs, unloaded areas or the world border. Ice Tornado leaves blocks unchanged.

| Mode | Input | Formation | Pull radius | Height | Lifetime | Survival cost |
| --- | --- | --- | ---: | ---: | ---: | ---: |
| Normal | Standard | Single freezing funnel | 3 | 5 | 3s | 2 |
| Normal | Charged tap | Larger trapping funnel | 5 | 9 | 5s | 5 |
| Normal | Charged hold | Three traveling funnels in a fan | 4 | 8 | 6s | 12 |
| Absolute Zero | Standard | Vortex with tumbling ice | 5 | 9 | 4s | 5 |
| Absolute Zero | Charged tap | Two weaving funnels | 5 | 12 | 7s | 10 |
| Absolute Zero | Charged hold | Polar Vortex, six orbiting funnels | 5 | 14 | 9s | 22 |

Wind pulls and lifts exposed, pushable mobs every tick. Every half second each cast can hit each caught mob once, even where funnels overlap. Normal pulses deal 2 damage and progress through chill, freeze and shatter. Absolute Zero pulses deal 4 damage and freeze immediately or shatter frozen targets. Players are excluded from funnel pull and direct pulses. Shatter still respects PvP rules.

Twins cross every 2.8 seconds. Polar Vortex opens over two seconds to an eight-block orbit radius while advancing. A revolution takes six seconds. Tune paths in [TornadoPattern](../../src/main/java/blaksey/tools/magic/spell/TornadoPattern.java) and empowered profiles and pulses in [FrostTornado](../../src/main/java/blaksey/tools/magic/element/frost/FrostTornado.java).

**Automated checks.** Offline build and Fabric server settings initialization passed. Temporary checks covered 12 tornado profiles across 72 headings, crossing and ring geometry, wind, overlapping pulses, three packet styles, Frost Beam and Ice Shard regressions and three- and five-spell wheels.

**Player feedback.** All six Ice Tornado variants passed. The player liked the distinct formations compared with Fire Tornado, the visible freezing and the color change in Absolute Zero.

- From Creative flight, try all six casts over a flat field. Watch rotation from the side, then look down on the twin crossings and the expanding ring. Check visibility while flying through the funnels.
- Catch a ravager. Check lift, freezing, shatter and release. Freeze a mob with Frost Beam first, then hit it with a funnel.
- Repeat casts rapidly on uneven ground. Check performance, shelter behind walls and cleanup after nine seconds plus a brief particle fade. Check blocked casts cost nothing.
- Retest Fire Tornado in both modes for pull, ignition, ember motion and the three- and five-funnel fans. Check staggered wind audio.

## Chunk 22 — Temporary ice paths

Select Frost Beam with G then 2. Enable Absolute Zero with R and leave charged controls off. Hold right-click and sweep across a lake or the top of firm ground within 40 blocks. Aim at the leading edge of existing ice to extend a bridge. The beam stops at water, including flowing water, but only exposed source water and regular air become temporary ice.

[IceTerrain](../../src/main/java/blaksey/tools/magic/element/frost/IceTerrain.java) samples a rounded five-block-wide patch every two ticks, up to 21 cells. It skips occupied spaces, checks build and interaction permissions and respects mob griefing and the world border. The beam still costs one durability per second started in Survival.

[TemporaryIce](../../src/main/java/blaksey/tools/magic/terrain/TemporaryIce.java) stores water and age on the block. Fresh ice thaws after six five-second steps. Recasting resets the age, giving about 25–30 seconds from the last pass. Time pauses while the chunk is inactive. Heavy edit traffic can delay thaw. Pistons cannot move the ice and it drops no items. Scheduled ticks leave replacement blocks alone.

**Automated checks.** Offline build and Fabric server initialization passed. Temporary checks verified serialization and thaw transitions for all 12 ice states, refresh, water targeting across 12 beam profiles, 100 ticks of shared edit limits, Fire terrain slices and existing beam and shard checks.

**Player feedback.** The player confirmed placement on water and land in Absolute Zero. Normal mode passes through water by design. Thaw, overlap and world reload checks remain open.

- Fly over a lake and paint a path. Land on it, then get clear before it thaws. Confirm water returns and dry paths disappear.
- Refresh half a bridge, replace one tile with stone, reload and revisit after unloading the chunk. Check the refreshed half lasts longer and the stone remains.
- Try a crowded shore, flowing water, chests and disabled mob griefing. Check for unwanted placements. Retest Flame Beam terrain cutting and Frost combat with several rapid sweeps.

## Chunk 23 — Charged walls and glaciers

Select Frost Beam with **G → 2**. Enable **Absolute Zero with R** and **charged controls with B**. Aim at a solid surface or source water. Normal mode retains its combat casts.

| Cast | Terrain effect | Range | Survival cost |
| --- | --- | ---: | ---: |
| Tap | A wall 11 blocks wide, two thick and five high with alternating sixth-block battlements | 28 | 5 |
| Hold one second and release | Steer Absolute Freeze for four seconds. Every half second it samples a new glacier site up to 15 blocks across, with a central peak 13 blocks above the base | 48 | 16 |

On open ground the wall faces the nearest cardinal direction across your aim. On a building it follows the struck face. Glacier growth spreads in layers from three blocks below the anchor to cover uneven ground. Sweep along the exterior to wrap a structure. Terrain targeting can see through temporary ice. Solid walls block growth and combat still respects ice cover.

[IceFormation](../../src/main/java/blaksey/tools/magic/element/frost/IceFormation.java) checks at most 384 candidate positions per level per tick. Up to 16 formations can wait for the shared 184-edit budget. Walls have priority. Switching away stops new samples. Already started formations can finish for up to two seconds. Busy areas may see partial formations. Ice uses the same thaw, permissions and replacement rules as paths. New blocks skip occupied cells and leave two blocks of clearance around the caster.

**Automated checks.** Offline build and Fabric server settings initialization passed. Temporary checks covered eight wall placements, 1,452 unique glacier candidates, 12 rays through ice to stone, beam water targeting, all ice state round trips, thaw transitions and 100 budget ticks. Fire terrain, beam combat and Ice Shard checks passed.

**Player feedback.** Walls and glaciers worked well and the size felt impactful. Keep the current dimensions.

- Tap on a flat field, a lake and a building face. Check wall orientation, gaps around mobs, and the space around the caster.
- Fly beside a house and sweep across its front and roof. Check the exterior shape and look inside for ice behind solid walls. Switch slots midway to stop the sweep.
- Repeat rapidly, then watch thaw after about 30 seconds of loaded time. Reload with ice present. Check that original buildings, water and player replacements survive.
- Check standard paths, Normal combat, disabled mob griefing and Survival costs.

## Chunk 24 — Frost Nova

Press G then 4 for Frost Nova (`blakseys-tools:frost_nova`). The wave stays where you cast it. In flight it centers on the first solid surface or water directly below you within 48 blocks of eye level. With no surface in reach it starts at your feet.

| Mode | Input | Radius | Damage | Durability | Effect |
| --- | --- | ---: | ---: | ---: | --- |
| Normal | Standard | 6 | 4 | 2 | Instant freeze |
| Normal | Charged tap | 12 | 7 | 4 | Expanding wave over 16 ticks |
| Normal | Charged hold | 18 | 10 | 8 | Wide freeze over 6 ticks |
| Absolute Zero | Standard | 8 | 6 | 4 | Freeze mobs and lay temporary ice |
| Absolute Zero | Charged tap | 12 | 8 | 7 | Immobilize mobs in ice bands for five seconds. They can still attack. |
| Absolute Zero | Charged hold | 15 | 6 per wave | 18 | Ice Age freezes the area, then sends a shatter wave 1.5 seconds later |

Each wave can hit an exposed mob once. The first freezes surviving mobs or shatters already frozen ones. The second only hits mobs still frozen. Ice Age removes its own brittle ice as the second wave passes. Existing walls and glaciers keep their thaw timers. Both terrain casts use the beam's placement protections and shared edit budget.

**Automated checks.** The offline build and Fabric server settings initialization passed. Temporary checks covered six casts, 906 terrain columns across both patterns, statue and shatter timing, packet styles, ice restoration, cover, beam, shards, funnels and spell selection.

**Player feedback.** Frost Nova passed playtesting. Keep the current size and timing.

- Compare all six casts on open ground and in flight. Check wave visibility over new ice and crosshair clarity.
- Compare exposed mobs with mobs behind a wall. Watch for the statue bands and cast again to shatter.
- Try Ice Age across a shoreline beside a glacier. Check the second wave, returning water and intact glacier.

## Chunk 25 — Blizzard

Press G then 5 for Blizzard (`blakseys-tools:blizzard`). Aim at an exposed mob, block or water surface within 48 blocks. The storm starts over that column. Moving storms follow the direction you faced at release. Misses and blocked casts cost no durability.

| Mode | Input | Radius | Duration | Damage per pulse | Durability | Effect |
| --- | --- | ---: | ---: | ---: | ---: | --- |
| Normal | Standard | 5 | 4 s | 2 | 3 | Stationary snowfall |
| Normal | Charged tap | 6 | 6 s | 3 | 6 | Snowstorm travels about 29 blocks forward |
| Normal | Charged hold | 8 | 7 s | 3 | 12 | Three piercing icicles every quarter second |
| Absolute Zero | Standard | 7 | 5 s | 4 | 6 | Dense hail that freezes on first hit |
| Absolute Zero | Charged tap | 9 | 8 s | 5 | 12 | Roaming hail sweeps six blocks to either side as it advances |
| Absolute Zero | Charged hold | 12 | 9 s | 4 | 24 | Eternal Winter drops six glaciers at 1.5-second intervals |

Storms pulse immediately and once per second against exposed mobs. Roofs shelter mobs from pulses. Falling projectiles use Ice Shard collision, damage and shatter rules and can hit other players where PvP allows. The first glacier falls in the center and the others spread around it. No storm edits blocks. Each caster can sustain three storms per dimension. A fourth replaces the oldest.

**Automated checks.** The offline build and Fabric server settings initialization passed. Temporary checks covered all six profiles, paths over 72 headings, projectile counts, Frost effect packets, five-slot wheel geometry and previous Frost spells.

**Player feedback.** Blizzard passed playtesting. Keep the current snow and hail effects.

- Cast beside a roof and compare sheltered mobs with exposed ones. Check freeze and shatter timing.
- Compare both charged taps across a slope and water. Fly through the storm and check crosshair visibility.
- Compare both ultimates for impact, sound and frame rate with overlapping storms.
- Retest Fireball Staff Meteor targeting on a block and a mob after the targeting code was shared.

## Chunk 26 — Glacial Spike

Press G then 6 for Glacial Spike (`blakseys-tools:glacial_spike`). Aim at a mob near the ground, solid ground or still water within 48 blocks. The line starts at the target and continues away from you along your horizontal facing.

| Normal | Shape | Impact radius per peak | Damage | Durability |
| --- | --- | ---: | ---: | ---: |
| Standard | One 8-block spire | 3 | 8 | 3 |
| Charged tap | Seven 6–7 block spikes, three blocks apart | 3 | 10 | 6 |
| Charged hold | A 12-block spire surrounded by six shorter pillars | 4 | 14 | 12 |

Each peak hits exposed mobs as it erupts. Overlapping peaks share one direct hit per mob per cast. A hit freezes surviving mobs or shatters already frozen ones. Shatter fragments can still damage nearby targets. Spikes share the beam's terrain protections, growth queue, edit budget and automatic thaw. When mob griefing is disabled, combat and burst effects still work.

## Chunk 27 — Absolute Zero formations

| Absolute Zero | Shape | Impact radius per peak | Damage | Durability |
| --- | --- | ---: | ---: | ---: |
| Standard | An 18-block tower with three smaller spires | 5 | 12 | 6 |
| Charged tap | Seven peaks, 10–16 blocks high, advancing 30 blocks | 5 | 16 | 13 |
| Charged hold | Glacial Eruption raises a six-ridged mountain up to 25 blocks across and 28 high | 12 | 22 | 25 |

Glacial Eruption hits once at the base and grows outward and upward over about two seconds on open ground. It can fill gaps up to two blocks below the base. Ice thaws after about 25–30 seconds of loaded time. Competing terrain edits can delay growth and thaw. The queue accepts up to 16 pending formations per level, counting each peak separately. A full queue rejects casts without charging durability. Unfinished peaks expire five seconds after their scheduled start.

**Automated checks.** The offline build and Fabric server settings initialization passed. Temporary checks covered all six profiles across 360 headings, ordered layers, unique cells, six-slot wheel geometry and the earlier Frost spells. Glacial Eruption took 39 simulated growth ticks for 4,334 candidate cells without competing edits.

**Player feedback.** The player confirmed that all six spells work, including Glacial Spike. Keep these checks for future changes.

- Try G then 6 and cycle across the last slot in both directions. Compare both standard casts on open ground beside mobs.
- Aim charged taps along a slope, across a shoreline and toward a wall. Check the spacing and how the line stops at steep changes.
- Compare the pillar cluster and Glacial Eruption from the air. Check impact timing, frame rate and the sound as the ice rises.
- Check water restoration after thaw. Retest beam walls and glaciers while spikes grow and check that existing structures remain intact.

## Chunk 28 — Balance and regression review

Keep the current damage, freeze timing and durability costs after the six-spell playtest. Both staffs have 250 durability and charge an ultimate in 20 ticks. Glacial Eruption costs 25 durability, enough for 10 casts from a fresh staff. Eternal Winter and Inferno Meteor each cost 24, also allowing 10 casts before the remaining durability falls below the full cost. Compare those three casts in Survival if the large attacks feel too cheap or too expensive.

The offline build and Fabric server settings initialization passed. Temporary checks covered both wheel sizes, charge timing, Fire and Frost beams, tornadoes, Fire terrain slices, Meteor spread, chain routing, Frost projectiles, freeze and shatter, Nova, Blizzard, spike growth and ice restoration. These checks did not measure live multiplayer performance or compare damage in matched encounters.

Keep [long-range shard visibility](#future-improvement--long-range-projectile-visibility) as a separate follow-up.

### Future terrain experiments

Try solidifying flowing lava or adding longer-lived ice bridges. Frozen terrain could shatter too.
