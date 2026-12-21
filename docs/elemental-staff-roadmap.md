# Elemental staff roadmap

Build one spell at a time and try it in a disposable world. A checked box means the
code has landed in a changeset. Record in-game results separately below, including
anything that needs another pass.

## Phase 1 — Fireball Staff

- [x] 1. Register the staff and add it to the Combat tab.
- [x] 2. Add right-click feedback and cooldowns.
- [x] 3. Launch player-owned fireballs along the crosshair.
- [x] 4. Add artwork, casting particles, durability and crafting.
- [x] 5. Add explosive attacks.
- [x] 6. Charge destructive shots and ignite exposed targets.
- [x] 7. Toggle Inferno mode per staff and ignite the face struck by Fire Splash.

## Phase 2 — Shared magic and new fire spells

- [x] 8. Separate staff controls, cast tiers, projectile behavior and fire effects. Check all six existing attacks against the table below.
- [x] 9. Cycle spells in both directions, show the selection and remember it on each staff.
- [ ] 10. Add a falling meteor, a meteor shower and an ultimate barrage. Verify targeting and impact timing.
- [ ] 11. Add a vortex, fire tornado and firestorm. Share movement, pull, lift and lifetime across elements. Verify entities are released when the vortex ends.
- [ ] 12. Add explosive, chained and cascading attacks. Cap jumps and verify a chain terminates even in a crowd.
- [ ] 13. Add a radial spell menu and icons. Check selection, cancellation and keyboard controls.

## Phase 3 — More elements

- [ ] 14. Build a Frost Staff. Reuse the projectile and tornado spells with ice shards, slowing and freezing.
- [ ] 15. Build a Storm Staff with lightning strikes, chaining and electric cyclones.
- [ ] 16. Explore Tempest (wind and knockback), Nature (roots and terrain) and Void (gravity and implosion).

Future spell ideas include beams (flamethrower, freeze ray, electric arc) and
novas (fire shockwave, flash freeze, thunderclap).

## Phase 4 — Progression and customization

- [ ] Staff upgrades and unlockable spells
- [ ] Custom enchantments
- [ ] Configurable power and terrain damage
- [ ] Crafting and loot for additional staffs

## Where to make changes

- [SpellBook](../src/main/java/blaksey/tools/magic/spell/SpellBook.java) handles selection. Add playable spells in order in [ModItems](../src/main/java/blaksey/tools/item/ModItems.java). Keep IDs stable across saves.

- [ElementalStaffItem](../src/main/java/blaksey/tools/item/ElementalStaffItem.java) handles input, mode, charging and paying the cost of a successful cast.
- [CastTier](../src/main/java/blaksey/tools/magic/CastTier.java) determines when an enhanced cast becomes an ultimate.
- [Spell](../src/main/java/blaksey/tools/magic/spell/Spell.java) defines casting. [ProjectileSpell](../src/main/java/blaksey/tools/magic/spell/ProjectileSpell.java) handles aiming and spawning for any projectile element.
- [Element](../src/main/java/blaksey/tools/magic/element/Element.java) defines staff appearance and projectile effects. [FireElement](../src/main/java/blaksey/tools/magic/element/FireElement.java) supplies the fire variants.
- [FireShot](../src/main/java/blaksey/tools/magic/element/FireShot.java) holds attack balance. [FireImpact](../src/main/java/blaksey/tools/magic/element/FireImpact.java) controls splash ignition, blast exposure and terrain damage.

## Controls

| Input | Action | Availability |
| --- | --- | --- |
| R | Toggle empowered mode (Inferno for fire) | Current |
| Right-click | Standard cast | Current |
| Sneak + release before the ready cue | Enhanced cast | Current |
| Sneak + hold for 40 ticks, then release | Ultimate cast | Current |
| V / Shift + V | Next / previous spell | Current |

## Spell selection checks

- With a staff in either hand, press V and Shift + V. Both show **Spell: Fireball (1/1)** until a second spell is available. Main hand wins if both hands hold staffs.
- Check R still changes modes. Pressing V while charging should leave the current cast alone.
- With commands enabled, press V with a main-hand staff and run `/data get entity @s SelectedItem`. Look for `blakseys-tools:selected_spell` set to `blakseys-tools:fireball`. Reload and inspect again before pressing V.
- Once Meteor is available, select different spells on two staffs. Switch slots, reload the world and cast with both.

## Fireball regression checklist

Run `./gradlew.bat runClient` from PowerShell. Test away from builds in a disposable
world with mob griefing enabled. Check costs in Survival and test large blasts
from a distance. Fire can spread even when a blast leaves blocks intact.

| Mode | Tier | Attack | Power | Cooldown (ticks) | Durability | Breaks blocks directly |
| --- | --- | --- | ---: | ---: | ---: | --- |
| Normal | Standard | Small fireball | 0 | 20 | 1 | No |
| Normal | Enhanced | Explosive | 2 | 60 | 3 | No |
| Normal | Ultimate | Destructive | 3 | 100 | 5 | Yes |
| Inferno | Standard | Fire Splash | 5 | 30 | 3 | No |
| Inferno | Enhanced | Crater | 8 | 80 | 8 | Yes |
| Inferno | Ultimate | Cataclysm | 16 | 160 | 16 | Yes |

- Check old and freshly crafted staffs, both hands, the crimson tint and mode persistence.
- Check the ready cue at two seconds and one projectile per release.
- Shoot a canopy from above. Fire Splash should ignite the struck face when fire can survive there.
- Check exposed and sheltered mobs. Normal blasts ignite for 4 seconds and Inferno blasts for 12.
- Disable mob griefing and confirm staff explosions preserve blocks and skip ground fires.

## Validation log

| Chunk | Result | Follow-up |
| --- | --- | --- |
| 1–6 | In-game testing passed | Keep the tuned launch speed of 1.2 blocks per tick. |
| 7 | Inferno tested. Direct ignition fix built. | Canopy shot included in the Chunk 8 checklist. |
| 8 | Build and Fabric initialization passed. A standalone check verified six attack profiles and five charge durations. In-game regression testing found zero regressions. | Ready for Chunk 9 — spell selection. |
| 9 | Build and Fabric initialization passed. Temporary checks covered cycling, wraparound, missing selections and saved IDs after reordering. | Run the spell selection checks above. |
