package dev.cobblemon_x_tmwagons;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;

/** Pokémon entity -> the harness entity standing in for it. Kept separately for client and server entity instances. */
public final class HarnessLinks {
    private static final Map<Entity, PokemonHarnessEntity> LINKS = Collections.synchronizedMap(new WeakHashMap<>());

    public static void put(Entity pokemon, PokemonHarnessEntity harness) {
        LINKS.put(pokemon, harness);
    }

    public static void remove(Entity pokemon, PokemonHarnessEntity harness) {
        LINKS.remove(pokemon, harness);
    }

    public static PokemonHarnessEntity harnessOf(Entity pokemon) {
        PokemonHarnessEntity harness = LINKS.get(pokemon);
        return harness == null || harness.isRemoved() ? null : harness;
    }

    /** True if this entity is a Pokémon currently hitched to a wagon. */
    public static boolean isHitched(Entity entity) {
        PokemonHarnessEntity harness = harnessOf(entity);
        return harness != null && harness.isHitched();
    }

    private HarnessLinks() {}
}
