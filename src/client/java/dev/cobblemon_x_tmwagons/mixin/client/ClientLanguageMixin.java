package dev.cobblemon_x_tmwagons.mixin.client;

import java.util.List;
import java.util.Map;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin {
    private static final String LEAD_REQUIRED = "message.tm_wagon.lead_horse_required";

    /**
     * Traveling Merchant Wagons says which animals can be hitched when you use the shafts without one.
     * Add Pokémon to that list. Done after all of a language's files are merged, so it doesn't depend on
     * the order the two mods' resources load in.
     */
    @Inject(method = "appendFrom", at = @At("TAIL"))
    private static void cobblemon_x_tmwagons$mentionPokemon(String language, List<Resource> resources, Map<String, String> output, CallbackInfo ci) {
        if ("en_us".equals(language) && output.containsKey(LEAD_REQUIRED)) {
            output.put(LEAD_REQUIRED, "Lead an adult horse, donkey, mule, camel, skeleton horse, zombie horse or Pokémon here first.");
        }
    }
}
