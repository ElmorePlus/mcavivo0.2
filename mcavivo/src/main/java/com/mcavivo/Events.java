package com.mcavivo;

import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Events {
    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide) return;

        if (event.getEntity() instanceof Mob mob && McaVivo.isMcaVillager(mob)) {
            // Remove o livro caso o mundo tenha sido salvo durante a leitura
            if (mob.getPersistentData().getBoolean(SitAndReadGoal.BOOK_TAG)) {
                mob.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                mob.getPersistentData().remove(SitAndReadGoal.BOOK_TAG);
            }
            mob.goalSelector.addGoal(0, new OrderGoal(mob));
            mob.goalSelector.addGoal(1, new SitAndReadGoal(mob));
            mob.goalSelector.addGoal(2, new TalkGoal(mob));
        }

        // Limpa assentos que sobraram de uma sessão anterior
        if (event.loadedFromDisk() && event.getEntity() instanceof ArmorStand seat
                && seat.getTags().contains(SitAndReadGoal.SEAT_TAG)) {
            var server = event.getLevel().getServer();
            server.tell(new TickTask(server.getTickCount(), () -> {
                seat.ejectPassengers();
                seat.discard();
            }));
        }
    }

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || !player.isShiftKeyDown()) return;
        if (!(event.getTarget() instanceof Mob mob) || !McaVivo.isMcaVillager(mob)) return;

        ItemStack held = player.getMainHandItem();
        boolean flower = held.is(ItemTags.FLOWERS);
        if (!flower && !held.isEmpty()) return;

        if (player instanceof ServerPlayer serverPlayer) {
            mob.getLookControl().setLookAt(player);
            mob.swing(InteractionHand.MAIN_HAND, true);
            if (flower) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                Network.blush(mob, 200);
            } else {
                serverPlayer.knockback(0.3, mob.getX() - player.getX(), mob.getZ() - player.getZ());
                serverPlayer.hurtMarked = true;
            }
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
