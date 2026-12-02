package dev.cobblemon_x_tmwagons;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.sange.tm_wagon.entity.HorseHarness;
import com.sange.tm_wagon.entity.WagonEntity;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

/**
 * An invisible stand-in horse. Traveling Merchant Wagons only knows how to hitch horses, so the
 * wagon hitches this entity and the linked Pokémon is kept locked to its position.
 *
 * Lifecycle: created when a trainer puts a Pokémon on a lead (leashed to the player, following the
 * Pokémon) -> hitched by the wagon's normal shaft click (leashed to the wagon, the Pokémon follows it)
 * -> released when unhitched, unleashed, or the Pokémon is recalled; it then removes itself.
 */
public class PokemonHarnessEntity extends Horse {
    private static final EntityDataAccessor<Integer> POKEMON_ID =
            SynchedEntityData.defineId(PokemonHarnessEntity.class, EntityDataSerializers.INT);
    private static final int ORPHAN_GRACE_TICKS = 40;

    private UUID pokemonUuid;
    private int orphanTicks;
    private boolean locked;
    private boolean prevNoAi;
    private boolean prevNoGravity;
    private int followCooldown;
    private int releaseWaitTicks;
    private static final int RELEASE_WAIT_TICKS = 200;

    public PokemonHarnessEntity(EntityType<? extends Horse> type, Level level) {
        super(type, level);
        setNoAi(true);
        setSilent(true);
        setInvulnerable(true);
        setNoGravity(true);
        setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(POKEMON_ID, -1);
    }

    public void link(PokemonEntity pokemon) {
        this.pokemonUuid = pokemon.getUUID();
        this.entityData.set(POKEMON_ID, pokemon.getId());
        moveTo(pokemon.getX(), pokemon.getY(), pokemon.getZ(), pokemon.getYRot(), 0.0F);
        HarnessLinks.put(pokemon, this);
    }

    /** The linked Pokémon, if it is loaded in this level (works on both sides). */
    public PokemonEntity pokemon() {
        if (level() instanceof ServerLevel server) {
            return pokemonUuid != null && server.getEntity(pokemonUuid) instanceof PokemonEntity p ? p : null;
        }
        return level().getEntity(entityData.get(POKEMON_ID)) instanceof PokemonEntity p ? p : null;
    }

    public boolean isHitched() {
        return HorseHarness.attached(this);
    }

    /** True if the linked Pokémon is only strong enough for small carts. */
    public boolean smallCartsOnly() {
        PokemonEntity pokemon = pokemon();
        return pokemon != null && PullerConfig.smallCartsOnly(pokemon.getPokemon().getSpecies().getResourceIdentifier().toString());
    }

    /** Tie the rope to the Pokémon's chest rather than a horse's head height, so it sits right on small Pokémon. */
    @Override
    protected Vec3 getLeashOffset() {
        PokemonEntity pokemon = pokemon();
        if (pokemon == null) {
            return super.getLeashOffset();
        }
        return new Vec3(0.0, pokemon.getBbHeight() * 0.6, pokemon.getBbWidth() * 0.4);
    }

    @Override
    public void tick() {
        super.tick();
        PokemonEntity pokemon = pokemon();

        if (level().isClientSide) {
            if (pokemon != null) {
                HarnessLinks.put(pokemon, this);
            }
            return;
        }

        if (pokemon == null || !pokemon.isAlive() || pokemon.isRemoved()) {
            // Recalled, fainted, or not loaded yet after a chunk load: give it a moment, then let go.
            if (++orphanTicks >= ORPHAN_GRACE_TICKS) {
                release(null);
            }
            return;
        }
        orphanTicks = 0;
        entityData.set(POKEMON_ID, pokemon.getId());
        HarnessLinks.put(pokemon, this);

        if (pokemon.isBattling() || pokemon.isVehicle() || pokemon.isPassenger()) {
            release(pokemon);
            return;
        }

        if (isHitched()) {
            lockToHarness(pokemon);
        } else if (getLeashHolder() instanceof Player player) {
            unlock(pokemon);
            followPokemon(pokemon, player);
        } else {
            // Unhitched with shears, the leash broke, or the wagon was removed.
            release(pokemon);
        }
    }

    /** On a lead: the harness rides along with the Pokémon, and the Pokémon trots after its trainer. */
    private void followPokemon(PokemonEntity pokemon, Player player) {
        setPos(pokemon.getX(), pokemon.getY(), pokemon.getZ());
        setYRot(pokemon.getYRot());
        setDeltaMovement(Vec3.ZERO);

        double distance = pokemon.distanceTo(player);
        if (distance > 9.0) {
            // Catch up before the vanilla leash snaps at 10 blocks.
            pokemon.getNavigation().stop();
            pokemon.teleportTo(player.getX(), player.getY(), player.getZ());
        } else if (distance > 3.5 && --followCooldown <= 0) {
            followCooldown = 10;
            pokemon.getNavigation().moveTo(player, 1.4);
        }
    }

    /** Hitched: the wagon moves the harness; the Pokémon is pinned to it and animates while moving. */
    private void lockToHarness(PokemonEntity pokemon) {
        if (!locked) {
            prevNoAi = pokemon.isNoAi();
            prevNoGravity = pokemon.isNoGravity();
            locked = true;
        }
        pokemon.setNoAi(true);
        pokemon.setNoGravity(true);
        pokemon.getNavigation().stop();
        pokemon.setDeltaMovement(Vec3.ZERO);
        pokemon.fallDistance = 0.0F;
        pokemon.setPos(getX(), getY(), getZ());
        pokemon.setYRot(getYRot());
        pokemon.setYHeadRot(getYRot());
        pokemon.setYBodyRot(getYRot());
        // The Pokémon is placed, not moved, so it never works out that it's standing on the ground.
        // Several models only play their standing idle while on the ground; copy it from the harness,
        // which the wagon keeps up to date.
        pokemon.setOnGround(onGround());
    }

    private void unlock(PokemonEntity pokemon) {
        if (!locked || pokemon == null) {
            return;
        }
        locked = false;
        pokemon.setNoAi(prevNoAi);
        pokemon.setNoGravity(prevNoGravity);
        pokemon.getEntityData().set(PokemonEntity.getMOVING(), false);
    }

    /** Lets go of the Pokémon, gives the lead back, and removes this harness. */
    public void release(PokemonEntity pokemon) {
        if (level().isClientSide || isRemoved()) {
            return;
        }
        unlock(pokemon != null ? pokemon : pokemon());
        if (isHitched()) {
            // The wagon only frees a hitch slot when the animal is detached through it. Right after a world
            // loads the wagon may not be loaded yet, so wait for it rather than vanishing and leaving the
            // slot taken. If it never turns up, remove() records this harness for the wagon to clear later.
            WagonEntity wagon = HorseHarness.owner(this);
            if (wagon == null && ++releaseWaitTicks < RELEASE_WAIT_TICKS) {
                return;
            }
            if (wagon != null) {
                wagon.detachHorse(this, true); // drops the lead, like unhitching a horse
            }
        } else if (isLeashed()) {
            dropLeash(true, true);
        }
        discard();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && reason.shouldDestroy() && isHitched() && level() instanceof ServerLevel server) {
            WagonEntity wagon = HorseHarness.owner(this);
            if (wagon != null) {
                wagon.detachHorse(this, true);
            } else {
                RetiredHarnesses.get(server).add(getUUID());
            }
        }
        PokemonEntity pokemon = pokemon();
        if (pokemon != null) {
            if (!level().isClientSide) {
                unlock(pokemon);
            }
            HarnessLinks.remove(pokemon, this);
        }
        super.remove(reason);
    }

    // --- Make the stand-in horse behave as if it isn't there ----------------------------------

    @Override
    public boolean isPickable() {
        return false; // clicks and attacks go to the Pokémon instead
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean shouldDropExperience() {
        return false;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return BuiltInLootTables.EMPTY;
    }

    @Override
    public boolean shouldShowName() {
        return false;
    }

    // --- Save data ------------------------------------------------------------------------------

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (pokemonUuid != null) {
            tag.putUUID("CobbleWagonsPokemon", pokemonUuid);
        }
        tag.putBoolean("CobbleWagonsLocked", locked);
        tag.putBoolean("CobbleWagonsPrevNoAi", prevNoAi);
        tag.putBoolean("CobbleWagonsPrevNoGravity", prevNoGravity);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        pokemonUuid = tag.hasUUID("CobbleWagonsPokemon") ? tag.getUUID("CobbleWagonsPokemon") : null;
        locked = tag.getBoolean("CobbleWagonsLocked");
        prevNoAi = tag.getBoolean("CobbleWagonsPrevNoAi");
        prevNoGravity = tag.getBoolean("CobbleWagonsPrevNoGravity");
        setNoAi(true);
        setNoGravity(true);
    }
}
