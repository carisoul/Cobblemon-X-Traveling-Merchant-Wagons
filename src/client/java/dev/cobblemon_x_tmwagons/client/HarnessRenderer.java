package dev.cobblemon_x_tmwagons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cobblemon_x_tmwagons.PokemonHarnessEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Draws nothing but the lead rope; the Pokémon itself is what you see. */
public final class HarnessRenderer extends MobRenderer<PokemonHarnessEntity, HarnessRenderer.EmptyModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_white.png");

    public HarnessRenderer(EntityRendererProvider.Context context) {
        super(context, new EmptyModel(), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(PokemonHarnessEntity entity) {
        return TEXTURE;
    }

    public static final class EmptyModel extends EntityModel<PokemonHarnessEntity> {
        @Override
        public void setupAnim(PokemonHarnessEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        }
    }
}
