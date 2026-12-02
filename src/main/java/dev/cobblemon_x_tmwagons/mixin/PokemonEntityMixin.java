package dev.cobblemon_x_tmwagons.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.sange.tm_wagon.entity.HorseHarness;
import dev.cobblemon_x_tmwagons.HarnessLinks;
import dev.cobblemon_x_tmwagons.PokemonHarnessEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PokemonEntity.class)
public abstract class PokemonEntityMixin {

    /**
     * Cobblemon decides "walking" from how far the entity moved itself this tick (walkDist). A hitched
     * Pokémon is positioned by its harness instead, so that reads as standing still. Right after Cobblemon
     * computes the flag, mark it as walking whenever the wagon is moving; the WALK pose and the synced
     * MOVING flag are derived from it.
     */
    @Inject(
            method = "tick",
            at = @At(value = "FIELD",
                    target = "Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;isPokemonWalking:Z",
                    opcode = org.objectweb.asm.Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER))
    private void cobblemon_x_tmwagons$walkWhilePulling(CallbackInfo ci) {
        PokemonEntity self = (PokemonEntity) (Object) this;
        PokemonHarnessEntity harness = HarnessLinks.harnessOf(self);
        if (harness != null && harness.isHitched()) {
            self.setPokemonWalking(HorseHarness.pulling(harness));
        }
    }
}
