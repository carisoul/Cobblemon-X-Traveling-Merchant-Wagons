package dev.cobblemon_x_tmwagons.mixin;

import com.sange.tm_wagon.entity.WagonCrowd;
import dev.cobblemon_x_tmwagons.HarnessLinks;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WagonCrowd.class)
public abstract class WagonCrowdMixin {

    /** Treat a hitched Pokémon like a hitched horse: the wagon never shoves it aside as a road obstacle. */
    @Inject(method = "protectedMob", at = @At("HEAD"), cancellable = true)
    private void cobblemon_x_tmwagons$protectPuller(Mob mob, CallbackInfoReturnable<Boolean> cir) {
        if (HarnessLinks.isHitched(mob)) {
            cir.setReturnValue(true);
        }
    }
}
