package dev.cobblemon_x_tmwagons;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CobbleWagons implements ModInitializer {
    public static final String MOD_ID = "cobblemon_x_tmwagons";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

    public static final EntityType<PokemonHarnessEntity> HARNESS = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            id("harness"),
            EntityType.Builder.<PokemonHarnessEntity>of(PokemonHarnessEntity::new, MobCategory.MISC)
                    // Same footprint as a vanilla horse, so the wagon's hitch spacing stays correct.
                    .sized(1.3964844F, 1.6F)
                    .clientTrackingRange(10)
                    .build("harness"));

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(HARNESS, AbstractHorse.createBaseHorseAttributes());
        PullerConfig.load();
        UseEntityCallback.EVENT.register(HarnessInteractions::onUseEntity);
        LOG.info("Cobblemon X Traveling Merchant Wagons ready ({} puller species)", PullerConfig.size());
    }
}
