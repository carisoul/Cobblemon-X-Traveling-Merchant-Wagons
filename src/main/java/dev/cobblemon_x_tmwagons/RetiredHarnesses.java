package dev.cobblemon_x_tmwagons;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Harnesses that were removed while hitched to a wagon that wasn't loaded at the time. When that
 * wagon next ticks it detaches them, so the hitch slot doesn't stay taken by an animal that no
 * longer exists. Saved with the world so it survives a restart.
 */
public final class RetiredHarnesses extends SavedData {
    private static final String NAME = CobbleWagons.MOD_ID + "_retired_harnesses";
    private final Set<UUID> retired = new HashSet<>();

    public static RetiredHarnesses get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(RetiredHarnesses::new, RetiredHarnesses::load, null), NAME);
    }

    private static RetiredHarnesses load(CompoundTag tag, HolderLookup.Provider registries) {
        RetiredHarnesses data = new RetiredHarnesses();
        for (String key : tag.getAllKeys()) {
            try {
                data.retired.add(UUID.fromString(key));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return data;
    }

    public void add(UUID harness) {
        if (retired.add(harness)) {
            setDirty();
        }
    }

    /** True (and forgets it) if this harness was retired. */
    public boolean consume(UUID harness) {
        boolean removed = retired.remove(harness);
        if (removed) {
            setDirty();
        }
        return removed;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        retired.forEach(id -> tag.putBoolean(id.toString(), true));
        return tag;
    }
}
