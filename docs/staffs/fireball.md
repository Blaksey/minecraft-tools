# Fireball Staff

[Staff roadmap](../elemental-staff-roadmap.md) · [Shared controls](../elemental-staff-roadmap.md#controls)

**Playable except Volcano** · Press R to switch between Normal and Inferno. Use B to switch from standard to charged controls. Tap for enhanced or hold for one second and release for ultimate.

## Normal

| Spell | Right-click | Shift + right-click or B on, tap | Charged right-click |
| --- | --- | --- | --- |
| Fireball | Small fireball | Explosive fireball | Destructive fireball |
| Meteor | Single meteor | Five strikes | Nine-strike shower |
| Tornado | Small vortex | Large fire tornado | Three funnels |
| Chain Explosion | Two extra blasts | Five extra blasts | Branching cascade |
| Flame Beam | Hold for Flamethrower | Wide fire burst | Fire blast |
| Volcano (proposal) | Fire pillar | Multiple eruptions | Raise an erupting volcano |

## Inferno

| Spell | Right-click | Shift + right-click or B on, tap | Charged right-click |
| --- | --- | --- | --- |
| Fireball | Fire Splash | Crater | Cataclysm |
| Meteor | Large destructive meteor | Seven strikes | Thirteen-strike barrage |
| Tornado | Empowered vortex | Giant fire tornado | Five Inferno funnels |
| Chain Explosion | Longer chain | Empowered branches | Destructive Inferno cascade |
| Flame Beam | Hold for Solar Beam | Piercing beam | Solar Annihilation |
| Volcano (proposal) | Explosive magma eruption | Traveling volcanic fissures | Mount Doom — rain molten debris from a giant volcano |

## Combustion

Five spells are playable, giving 30 casts. Volcano would bring the total to 36. A fire shockwave is another candidate for a nova spell. For fuller tornadoes, layer several rotating bands of embers around each funnel.

## Balance and playtests

Power values below are base values. With mob griefing enabled, destructive Inferno blasts multiply power by the cube root of two to target roughly twice the crater volume. Terrain resistance affects the result. The larger blasts also extend damage and ignition reach.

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

Use a disposable world. [BeamTerrain](../../src/main/java/blaksey/tools/magic/element/BeamTerrain.java)
removes blocks without direct item drops. Fire may spread beyond the beam path.

- Aim the standard and enhanced casts at wood and stone. Flammable faces can catch fire. Neither cast cuts blocks directly.
- Charge in normal mode and fire at a wall. Check for a shallow cross-shaped cut of up to five blocks.
- In Inferno with charged controls, hold right-click for one second, then release. Aim steadily at solid stone to bore a rounded seven-block-wide tunnel. Sweep sideways to cut a shallower trench. Look for sparks, embers and patches of fire.
- Put obsidian, bedrock or a chest in the center of the path. A protected center stops the cut. Individual protected cells on the perimeter are skipped. Fluid-filled blocks are also skipped.
- Repeat with mob griefing off. Beams should still hurt entities but leave the terrain intact and start no ground fires.

Each sweep attempts one 45-cell slice every two ticks, plus at most one ignition.
All beam casters in a dimension share a budget of 184 direct edits per tick.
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

- Watch a single funnel from the side. Follow a bright ember as it moves around the axis, rises and fades. [TornadoParticle](../../src/client/java/blaksey/tools/client/TornadoParticle.java) controls the visual motion.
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

### Launch visibility after Chunk 17

Standing still during a shot made the flame burst obstruct aim. Fireball and Chain Explosion now show launch bursts only to other players. Offline build and Fabric server settings initialization passed. The player confirmed a clear crosshair with Fireball and could not reproduce the intermittent Frost projectile flash with this staff.
