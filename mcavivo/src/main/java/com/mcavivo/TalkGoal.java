package com.mcavivo;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

import java.util.EnumSet;

/** Dois aldeões próximos param, se olham e gesticulam como numa conversa. */
public class TalkGoal extends Goal {
    private final Mob mob;
    private Mob partner;
    private int ticks;

    public TalkGoal(Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (mob.isPassenger() || mob.isSleeping() || mob.isBaby()) return false;
        if (mob.getRandom().nextInt(200) != 0) return false;
        partner = mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(6),
                        other -> other != mob && McaVivo.isMcaVillager(other) && available(other))
                .stream().findFirst().orElse(null);
        return partner != null;
    }

    private boolean available(Mob other) {
        return other.isAlive() && !other.isPassenger() && !other.isSleeping() && !other.isBaby()
                && other.getPersistentData().getInt(OrderGoal.ORDER) == OrderGoal.NONE;
    }

    @Override
    public void start() {
        ticks = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return ticks < 200 && mob.hurtTime == 0 && available(partner) && mob.distanceToSqr(partner) < 100;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        ticks++;
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        mob.getLookControl().setLookAt(partner);
        partner.getLookControl().setLookAt(mob);
        if (mob.distanceToSqr(partner) > 5) {
            if (ticks % 10 == 1) mob.getNavigation().moveTo(partner, 0.5);
            return;
        }
        mob.getNavigation().stop();
        partner.getNavigation().stop();
        // Os dois se alternam: um gesticula, depois o outro
        if (ticks % 30 == 0) {
            Mob speaker = (ticks / 30) % 2 == 0 ? mob : partner;
            speaker.swing(InteractionHand.MAIN_HAND, true);
        }
    }

    @Override
    public void stop() {
        partner = null;
        mob.getNavigation().stop();
    }
}
