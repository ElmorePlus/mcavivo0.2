package com.mcavivo;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/** Cumpre pedidos feitos pelo chat: seguir ou sentar ao lado do jogador. */
public class OrderGoal extends Goal {
    public static final String ORDER = "mcavivo_order";
    public static final String OWNER = "mcavivo_owner";
    public static final int NONE = 0, FOLLOW = 1, SIT = 2;

    private final Mob mob;
    private ArmorStand seat;
    private int ticks;

    public OrderGoal(Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private int order() {
        return mob.getPersistentData().getInt(ORDER);
    }

    private Player owner() {
        var data = mob.getPersistentData();
        return data.hasUUID(OWNER) ? mob.level().getPlayerByUUID(data.getUUID(OWNER)) : null;
    }

    @Override
    public boolean canUse() {
        return order() != NONE && owner() != null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        ticks = 0;
    }

    @Override
    public void tick() {
        Player player = owner();
        if (player == null) return;
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        mob.getLookControl().setLookAt(player);

        if (order() == FOLLOW) {
            standUp();
            if (ticks++ % 10 == 0) {
                if (mob.distanceToSqr(player) > 9) mob.getNavigation().moveTo(player, 0.8);
                else mob.getNavigation().stop();
            }
        } else if (seat == null) {
            if (mob.distanceToSqr(player) > 3) {
                if (ticks++ % 10 == 0) mob.getNavigation().moveTo(player, 0.7);
            } else {
                mob.getNavigation().stop();
                // Ajuste o -0.5 se o aldeão ficar alto ou baixo demais no chão
                seat = Seats.sit(mob, mob.getX(), mob.getY() - 0.5, mob.getZ());
                seat.setYRot(player.getYRot());
                mob.setYRot(player.getYRot());
                mob.setYBodyRot(player.getYRot());
            }
        }
    }

    private void standUp() {
        if (seat != null) {
            mob.stopRiding();
            seat.discard();
            seat = null;
        }
    }

    @Override
    public void stop() {
        standUp();
        mob.getNavigation().stop();
    }
}
