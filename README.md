# Cobblemon X Traveling Merchant Wagons

<img src="src/main/resources/assets/cobblemon_x_tmwagons/icon.png" width="128" align="right" alt="A Mudsdale hitched to a wagon">

A Fabric 1.21.1 compatibility mod for **Cobblemon** and **[Traveling Merchant Wagons](https://www.curseforge.com/minecraft/mc-mods/traveling-merchant-wagon)**. It lets your Pokémon pull wagons and carts in place of horses: Rhyhorn, Mudsdale, Tauros, Machamp, Arcanine and more.

## Requirements

| Mod | Version |
| --- | --- |
| Minecraft | 1.21.1 |
| Fabric Loader | 0.17.0 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api) | any for 1.21.1 |
| [Cobblemon](https://modrinth.com/mod/cobblemon) | 1.8.0 or newer |
| [Traveling Merchant Wagons](https://www.curseforge.com/minecraft/mc-mods/traveling-merchant-wagon) | 1.0.4 or newer |

Install it on both the client and the server.

## How to use

1. Send out a Pokémon that can pull a wagon.
2. Right-click it while holding a **Lead**. One lead is used up, and the Pokémon follows you.
3. Right-click the wagon's **horse shafts**, just like hitching a leashed horse. Two-horse shafts take two Pokémon.
4. Drive the wagon as usual. The Pokémon walks in front and plays its walking animation while the wagon moves.

| To... | Do this |
| --- | --- |
| Unhitch a Pokémon | Right-click it with **Shears**. The lead drops. |
| Take it off the lead before hitching | Right-click it with an empty hand or a lead. |
| Put it away | Recall it as usual (**R** works while it's hitched). It lets go and the lead drops. |

A Pokémon also lets go if it faints or a battle starts. Only a Pokémon's own trainer can put it on a lead.

## Which Pokémon can pull

There are two tiers. **Pullers** can pull any wagon. **Small-cart pullers** are lighter Pokémon that can only pull carts built on the small assembly jack: the Small Passenger Cart and the Flatbed Cart.

**Pullers:** Rapidash (both forms), Mudsdale, Zebstrika, Sawsbuck, Stantler, Wyrdeer, Gogoat, Glastrier, Spectrier, Keldeo, Cobalion, Terrakion, Virizion, Rhyhorn, Rhydon, Rhyperior, Tauros, Bouffalant, Miltank, Donphan, Piloswine, Mamoswine, Camerupt, Torterra, Copperajah, Girafarig, Farigiraf, Oinkologne, Dodrio, Krookodile, Machoke, Machamp, Ursaring, Ursaluna, Golem, Tyranitar, Aggron, Bewear, Arcanine, Stoutland, Luxray, Entei, Raikou, Suicune

**Small-cart pullers:** Ponyta, Mudbray, Skiddo, Lechonk, Furfrou, Absol, Mightyena, Houndoom

### Config

Both lists live in `config/cobblemon_x_tmwagons.json`, which is created on first launch. Add or remove species, then restart the game. Plain names such as `rhyhorn` mean Cobblemon species. Use a full id such as `mymod:thing` for Pokémon added by other mods.

```json
{
  "pullers": ["rhyhorn", "mudsdale", "..."],
  "small_cart_pullers": ["ponyta", "furfrou", "..."]
}
```

If a species is in both lists, it counts as a full puller.

## How it works

Traveling Merchant Wagons only knows how to hitch horses. When you put a Pokémon on a lead, this mod spawns an invisible stand-in horse (`cobblemon_x_tmwagons:harness`). It can't be clicked, pushed or hurt, and the only thing drawn for it is the lead rope. The wagon hitches the stand-in with its normal horse logic, and the Pokémon is pinned to the stand-in every tick.

Mixins fill the gaps:

- **`WagonEntity`**
  - doesn't count the Pokémon standing on the hitch spot as an obstacle;
  - doesn't collide with its own pullers;
  - enforces the small-cart tier;
  - frees hitch slots whose stand-in no longer exists, for example after a relog.
- **`WagonCrowd`**: the wagon doesn't shove a hitched Pokémon off the road.
- **`PokemonEntity`**: a hitched Pokémon's walk animation follows the wagon's movement.
- **`PlayerExtensionsKt`**: Cobblemon's aim trace (used by **R**) sees the Pokémon instead of its stand-in.
- **Client language**: the wagon's "lead a horse here first" hint also mentions Pokémon.

## Building

```
./gradlew build
```

The jar is written to `build/libs/`.

The build compiles against local copies of Cobblemon, Traveling Merchant Wagons and GeckoLib in `libs/`. These jars are not included in the repository, so download them yourself and place them there under these names:

- `libs/cobblemon-1.8.4.jar`
- `libs/tm_wagon-1.0.4.jar`
- `libs/geckolib-fabric-1.21.1-4.9.6.jar`

If Loom refuses a jar because it was built with a newer Loom version, lower the `Fabric-Loom-Version` line in that jar's manifest. That copy is only used for compiling.

## License

Apache License 2.0. See [LICENSE](LICENSE).

## Disclosure

This mod was created using **Claude Opus 5.5**, an AI model by Anthropic.
