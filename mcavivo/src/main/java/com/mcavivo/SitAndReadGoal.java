package com.mcavivo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.EnumSet;

/** O aldeão procura uma escada próxima, senta nela e lê por um tempo. */
public class SitAndReadGoal extends Goal {
    public static final String SEAT_TAG = "mcavivo_seat";
    public static final String BOOK_TAG = "mcavivo_book";

    private final Mob mob;
    private BlockPos chair;
    private ArmorStand seat;
    private int walking, reading;

    public SitAndReadGoal(Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (mob.getPersistentData().getInt(OrderGoal.ORDER) != OrderGoal.NONE) return false;
        if (mob.isPassenger() || mob.isSleeping() || mob.isBaby() || !mob.level().isDay()) return false;
        if (mob.getRandom().nextInt(400) != 0) return false;
        chair = BlockPos.findClosestMatch(mob.blockPosition(), 8, 2, this::isFreeChair).orElse(null);
        return chair != null;
    }

    private boolean isFreeChair(BlockPos pos) {
        var state = mob.level().getBlockState(pos);
        return state.getBlock() instanceof StairBlock
                && state.getValue(StairBlock.HALF) == Half.BOTTOM
                && mob.level().getBlockState(pos.above()).isAir()
                && mob.level().getEntitiesOfClass(ArmorStand.class, new net.minecraft.world.phys.AABB(pos),
                        a -> a.getTags().contains(SEAT_TAG)).isEmpty();
    }

    @Override
    public void start() {
        walking = 0;
        reading = 0;
    }

    @Override
    public boolean canContinueToUse() {
        if (mob.hurtTime > 0 || walking > 200 || reading > 600) return false;
        return seat == null || mob.getVehicle() == seat;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        // Evita que a IA do MCA puxe o aldeão para outro lugar
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        if (seat == null) {
            if (walking++ % 20 == 0) {
                mob.getNavigation().moveTo(chair.getX() + 0.5, chair.getY(), chair.getZ() + 0.5, 0.6);
            }
            if (mob.blockPosition().closerThan(chair, 1.8) && isFreeChair(chair)) sit();
        } else {
            reading++;
            mob.setXRot(35);
        }
    }

    private void sit() {
        mob.getNavigation().stop();
        // Ajuste o 0.5 se o aldeão ficar alto ou baixo demais
        seat = Seats.sit(mob, chair.getX() + 0.5, chair.getY() + 0.5, chair.getZ() + 0.5);

        if (mob.getOffhandItem().isEmpty()) {
            mob.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.BOOK));
            mob.getPersistentData().putBoolean(BOOK_TAG, true);
        }
    }

    @Override
    public void stop() {
        if (mob.getPersistentData().getBoolean(BOOK_TAG)) {
            mob.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            mob.getPersistentData().remove(BOOK_TAG);
        }
        if (seat != null) {
            mob.stopRiding();
            seat.discard();
            seat = null;
        }
        mob.getNavigation().stop();
    }
}
