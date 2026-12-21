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

- [ ] 8. Separate staff controls, cast tiers, projectile behavior and fire effects. Check all six existing attacks against the table below.
- [ ] 9. Cycle spells in both directions, show the selection and remember it on each staff. Verify switching slots and reloading a world.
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

## Controls

| Input | Action | Availability |
| --- | --- | --- |
| R | Toggle empowered mode (Inferno for fire) | Current |
| Right-click | Standard cast | Current |
| Sneak + release before the ready cue | Enhanced cast | Current |
| Sneak + hold for 40 ticks, then release | Ultimate cast | Current |
| V / Shift + V | Next / previous spell | Planned for 9 |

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
| 7 | Inferno tested. Direct ignition fix built. | Retest the canopy shot. |
