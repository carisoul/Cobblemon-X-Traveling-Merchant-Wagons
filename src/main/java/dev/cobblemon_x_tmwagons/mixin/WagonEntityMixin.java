package dev.cobblemon_x_tmwagons.mixin;

import com.sange.tm_wagon.assembly.WagonPart;
import com.sange.tm_wagon.entity.WagonEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import dev.cobblemon_x_tmwagons.HarnessLinks;
import dev.cobblemon_x_tmwagons.PokemonHarnessEntity;
import dev.cobblemon_x_tmwagons.RetiredHarnesses;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WagonEntity.class)
public abstract class WagonEntityMixin {

    /** The Pokémon standing where its own harness is being hitched must not count as "something in the way". */
    @Redirect(
            method = "attachHorse",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<Entity> cobblemon_x_tmwagons$ignoreOwnPokemon(Level level, Entity horse, AABB area) {
        List<Entity> found = level.getEntities(horse, area);
        if (horse instanceof PokemonHarnessEntity) {
            found = new ArrayList<>(found);
            found.removeIf(e -> HarnessLinks.harnessOf(e) == horse);
        }
        return found;
    }

    @Shadow(remap = false)
    @Final
    private UUID[] horses;

    @Unique
    private final int[] cobblemon_x_tmwagons$missingTicks = new int[2];

    /** How long a hitched animal may be missing from fully loaded surroundings before its slot is freed. */
    @Unique
    private static final int MISSING_LIMIT_TICKS = 200;

    /**
     * Frees hitch slots whose animal no longer exists, so the wagon doesn't stay "occupied" forever:
     * <ul>
     *   <li>a Pokémon harness removed while this wagon wasn't loaded is freed as soon as the wagon ticks;</li>
     *   <li>otherwise, if the animal can't be found for 10 seconds while the entities around its hitch
     *       point are loaded, it is gone for good (this also clears wagons stuck before this fix).</li>
     * </ul>
     */
    @Inject(method = "updateHorses", at = @At("HEAD"), remap = false)
    private void cobblemon_x_tmwagons$freeVanishedSlots(CallbackInfo ci) {
        WagonEntity self = (WagonEntity) (Object) this;
        if (!(self.level() instanceof ServerLevel server)) {
            return;
        }
        for (int slot = 0; slot < horses.length; slot++) {
            UUID id = horses[slot];
            if (id == null) {
                cobblemon_x_tmwagons$missingTicks[slot] = 0;
                continue;
            }
            if (RetiredHarnesses.get(server).consume(id)) {
                cobblemon_x_tmwagons$missingTicks[slot] = 0;
                self.detachHorse(id, true); // the harness is gone, so the lead drops at the wagon
                continue;
            }
            boolean surroundingsLoaded = server.areEntitiesLoaded(ChunkPos.asLong(BlockPos.containing(self.horsePosition(slot))))
                    && server.areEntitiesLoaded(ChunkPos.asLong(self.blockPosition()));
            if (server.getEntity(id) != null || !surroundingsLoaded) {
                cobblemon_x_tmwagons$missingTicks[slot] = 0;
            } else if (++cobblemon_x_tmwagons$missingTicks[slot] >= MISSING_LIMIT_TICKS) {
                cobblemon_x_tmwagons$missingTicks[slot] = 0;
                self.detachHorse(id, true);
            }
        }
    }

    /** Lighter Pokémon may only be hitched to carts built on the small assembly jack. */
    @Inject(method = "attachHorse", at = @At("HEAD"), cancellable = true)
    private void cobblemon_x_tmwagons$smallCartsOnly(Player player, AbstractHorse horse, int slot, CallbackInfoReturnable<String> cir) {
        WagonEntity self = (WagonEntity) (Object) this;
        if (horse instanceof PokemonHarnessEntity harness && harness.smallCartsOnly()) {
            WagonPart body = self.cargoBody();
            if (body != WagonPart.SMALL_PASSENGER_BODY && body != WagonPart.FLATBED_BODY) {
                cir.setReturnValue("message.cobblemon_x_tmwagons.small_carts_only");
            }
        }
    }

    /** The wagon body doesn't collide with the Pokémon pulling it. */
    @Inject(method = "canCollideWith", at = @At("HEAD"), cancellable = true)
    private void cobblemon_x_tmwagons$noCollideWithPuller(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (HarnessLinks.isHitched(entity)) {
            cir.setReturnValue(false);
        }
    }
}
