package dev.cobblemon_x_tmwagons.mixin;

import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import dev.cobblemon_x_tmwagons.PokemonHarnessEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerExtensionsKt.class)
public abstract class PlayerExtensionsMixin {

    /**
     * Cobblemon finds what you're aiming at (for R: send out / recall / battle) by tracing a line for
     * the first living entity. The invisible harness sits exactly where its Pokémon stands, so the trace
     * found the harness instead and R did nothing. Report the Pokémon itself, or nothing if it's gone.
     */
    @Inject(method = "traceFirstEntityCollision(Lnet/minecraft/world/entity/LivingEntity;FFLjava/lang/Class;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/ClipContext$Fluid;)Lnet/minecraft/world/entity/Entity;",
            at = @At("RETURN"), cancellable = true)
    private static void cobblemon_x_tmwagons$seeThroughHarness(LivingEntity self, float maxDistance, float stepDistance, Class<?> entityClass,
                                                              Entity ignore, ClipContext.Fluid fluid, CallbackInfoReturnable<Entity> cir) {
        if (cir.getReturnValue() instanceof PokemonHarnessEntity harness) {
            Entity pokemon = harness.pokemon();
            cir.setReturnValue(pokemon != null && entityClass.isInstance(pokemon) ? pokemon : null);
        }
    }
}
