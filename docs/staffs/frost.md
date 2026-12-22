# Frost Staff

[Staff roadmap](../elemental-staff-roadmap.md) · [Shared controls](../elemental-staff-roadmap.md#controls)

**Concept** · Press R to switch between Normal and Absolute Zero. Use B to switch from standard to charged controls. Tap for enhanced or hold for one second and release for ultimate.

## Chunk 17 — First playable Ice Shard

Find Frost Staff in Combat or use `/give @s blakseys-tools:frost_staff`. Craft it diagonally with a stick at bottom left, an amethyst shard in the center and packed ice at top right.

All tiers currently fire one piercing crystal. Each shard can hit each mob once, stops at solid cover and expires after 40 ticks of flight. Normal speed is 1.8 blocks per tick. Absolute Zero uses 2.5. The staff has 250 durability.

| Input | Normal damage | Absolute Zero damage | Survival cost |
| --- | ---: | ---: | ---: |
| Standard | 6 | 10 | 1 |
| Charged tap | 8 | 12 | 2 |
| Charged hold for 20 ticks and release | 10 | 14 | 3 |

Damage is in points before armor. These are starting values for testing. The tables below describe the planned attacks.

### Implementation plan

- [x] 17. Staff, models, recipe, wheel and piercing projectile.
- [x] 18. Freeze buildup, thawing and shatter.
- [ ] 19. Ice Shard spreads, barrages and explosive variants.
- [ ] 20–21. Frost Beam combat, then Ice Tornado.
- [ ] 22–23. Temporary terrain and complete beam effects.
- [ ] 24–25. Frost Nova, then Blizzard.
- [ ] 26–27. Glacial Spike and large terrain effects.
- [ ] 28. Balance and regression checks across both staffs.

### Validation

Chunk 17 passed the offline build and Fabric server settings initialization. Resource JSON parsed and the built jar contains both models, texture, recipe and unlock. Temporary wheel checks matched drawing and hit testing for one and five spells at six sizes.

**First playtest.** Standing still during a cast obscured the target, especially with Frost. Moving sideways helped. The chime was difficult to hear beside Fireball.

**Follow-up.** Only other players receive the launch burst. Snow trails start after two flight ticks. An ice-ball throw now accompanies the chime. Offline build and Fabric server settings initialization passed. The player confirmed clear crosshairs on both staffs but occasionally saw the Frost projectile flash across the screen.

**Shard visibility.** The client hides the caster's own crystal while its interpolated position is within two blocks of the camera. The offline build passed and the jar includes the renderer. The player confirmed the flash is fixed and reported no lasting effect on landing.

- Stand still and rapid-fire at a distant target in both modes. Check that the crosshair stays clear and compare launch volume against Fireball. A nearby second player should still see the burst.

- Line up two mobs, a solid wall and a third mob. Both exposed mobs should take damage once per shard. The wall and third mob should remain intact. Repeat rapidly while flying.
- Press R for a blue tint and faster shot. Toggle B independently. Check tap and hold, including the ready message and sound after one second.
- G should show Ice Shard with shortcut 1. V and Shift + V should keep it selected. Switch to Fireball and check all five wheel shortcuts and a normal Fireball cast. Reload and verify each staff kept its settings.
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

The next damaging shard against a frozen target consumes Frost. Its mode determines the bonus damage and the burst radius. Fragments damage exposed neighbors once without spreading Frost or triggering another shatter. The caster is excluded. Block impacts still give sound and particles only.

**Automated checks.** Offline build and Fabric server settings initialization passed. A temporary check used Minecraft's effect timer with a vanilla effect holder to verify both hit sequences, both shatter profiles and thaw timing across 80 follow-up delays.

**First playtest.** Combat worked well, but ice appeared to disappear before the target could move. Shatter was difficult to see and hear.

**Visibility and sound follow-up.** Three bright cyan bands now rotate around the frozen mob. The server refreshes them every five ticks and each lasts six ticks. Listen for a resonant chime on freeze and a higher crack with one second left. Shatter sends a bright ring out to the damage radius with two sprays of fragments, breaking glass and a low impact sound. The new particles disappear within one block of the camera. Damage and timing are unchanged.

**Follow-up validation.** Offline build, Fabric server settings initialization and the 80-delay timing check passed. Visual continuity and sound balance still need player testing. Use standard shots about one second apart against a ravager or iron golem in a disposable world.

- Watch for snow, then ice bands and a crack, then a burst. Try Absolute Zero and check for the burst on hit two.
- Stop after freezing. Check that movement resumes slowly after two seconds and fully after four.
- Place mobs beside the target and behind a wall. Check exposed neighbors, cover, caster safety and rapid repeated shots. Confirm the crosshair stays clear.

### Future terrain experiments

Fly across a lake to freeze it, build an ice bridge or defensive wall, solidify flowing lava or encase a village in ice. Frozen terrain could shatter too.
