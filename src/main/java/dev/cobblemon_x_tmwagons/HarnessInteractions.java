package dev.cobblemon_x_tmwagons;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.sange.tm_wagon.entity.HorseHarness;
import com.sange.tm_wagon.entity.WagonEntity;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/** Right-click handling on Pokémon: lead on, lead off, and shears to unhitch. */
final class HarnessInteractions {

    static InteractionResult onUseEntity(Player player, Level level, InteractionHand hand, Entity entity, EntityHitResult hit) {
        if (!(entity instanceof PokemonEntity pokemon) || player.isSpectator()) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        PokemonHarnessEntity harness = HarnessLinks.harnessOf(pokemon);

        if (harness != null) {
            // Shears unhitch, the same as for a horse.
            if (stack.is(Items.SHEARS) && harness.isHitched()) {
                if (!level.isClientSide) {
                    WagonEntity wagon = HorseHarness.owner(harness);
                    if (wagon != null) {
                        wagon.detachHorse(harness, true);
                    }
                    harness.release(pokemon);
                    player.displayClientMessage(Component.translatable("message.cobblemon_x_tmwagons.unhitched", pokemon.getDisplayName()), true);
                }
                return InteractionResult.SUCCESS;
            }
            // Clicking a Pokémon you are leading takes the lead off.
            if (!harness.isHitched() && harness.getLeashHolder() == player && (stack.isEmpty() || stack.is(Items.LEAD))) {
                if (!level.isClientSide) {
                    harness.release(pokemon);
                    player.displayClientMessage(Component.translatable("message.cobblemon_x_tmwagons.off_lead", pokemon.getDisplayName()), true);
                }
                return InteractionResult.SUCCESS;
            }
            if (stack.is(Items.LEAD)) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable("message.cobblemon_x_tmwagons.already_hitched", pokemon.getDisplayName()), true);
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        if (!stack.is(Items.LEAD) || !isOwner(player, pokemon)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        String species = pokemon.getPokemon().getSpecies().getResourceIdentifier().toString();
        if (!PullerConfig.canPull(species)) {
            player.displayClientMessage(Component.translatable("message.cobblemon_x_tmwagons.not_a_puller", pokemon.getDisplayName()), true);
            return InteractionResult.SUCCESS;
        }
        if (pokemon.isBattling() || pokemon.isBusy() || pokemon.isVehicle() || pokemon.isPassenger()) {
            player.displayClientMessage(Component.translatable("message.cobblemon_x_tmwagons.busy", pokemon.getDisplayName()), true);
            return InteractionResult.SUCCESS;
        }

        PokemonHarnessEntity created = new PokemonHarnessEntity(CobbleWagons.HARNESS, level);
        created.link(pokemon);
        level.addFreshEntity(created);
        created.setLeashedTo(player, true);
        stack.consume(1, player);
        player.displayClientMessage(Component.translatable("message.cobblemon_x_tmwagons.on_lead", pokemon.getDisplayName()), true);
        return InteractionResult.SUCCESS;
    }

    private static boolean isOwner(Player player, PokemonEntity pokemon) {
        UUID owner = pokemon.getOwnerUUID();
        return owner != null && owner.equals(player.getUUID());
    }

    private HarnessInteractions() {}
}
