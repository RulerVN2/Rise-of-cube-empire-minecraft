# Future idea: Pasture (like the Khitans in AoE2)

**Status: ONLY AN IDEA KEPT FOR LATER, not made.** Not part of the current `ron-core` version and not assigned to any faction (Villager, Illager, The Horde, Nether). The Khitans are an Age of Empires II civilization, not a faction of this mod. Do not treat this as unfinished work.

## The idea (by the project owner)
- A special farm-like building, **twice as expensive as a normal Farm**.
- **Two workers on one Pasture** (a normal Farm has one).
- The Pasture **spawns animals** that the workers slaughter for meat (food).
- The animals **stand still inside an area and cannot run away**; **only the owner can kill them** (nobody else can damage them).

## AoE2 reference (looked up, numbers not verified)
- The official Khitans page describes the Pasture as their own renewable food source, worked by two villagers at once, replacing the Farm for that civilization.
- Exact cost and spawn rules in AoE2 were not confirmed; the owner's description is the design specification.

## Feasibility test (simulated with a GameTest)
- Test code: `roce/PastureAnimals` (vanilla animals with `setNoAi(true)` + `setPersistenceRequired()` + an owner tag; `LivingHurtEvent` cancels damage that does not come from the owner's units), and `NonUnitServerEvents.moveAnimalsOutOfWater` skips Pasture animals.
- Test `pastureAnimalStaysAndOnlyOwnerKills`: the animal stands still; another player's Villager does not hurt it; the owner's Villager kills it and gets the meat. Passed 4/4 runs in CI (53/53).
- The test code has no effect in the game, because no building spawns such animals.

## Left to do if it is made for real
- The building (schematic, icon, names per faction, twice the Farm's price), assigning two workers, spawning animals periodically with a limit.
- Remove the animals when the Pasture is destroyed; check whether animals without AI are still knocked back when hit.
- Choose the animal, the food per animal, which factions get a Pasture and whether it replaces the Farm.
