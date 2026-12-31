package com.mcavivo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;

/** Assento invisível usado para o aldeão ficar na pose de sentado. */
public class Seats {
    public static ArmorStand sit(Mob mob, double x, double y, double z) {
        ArmorStand seat = new ArmorStand(EntityType.ARMOR_STAND, mob.level());
        CompoundTag tag = seat.saveWithoutId(new CompoundTag());
        tag.putBoolean("Marker", true);
        tag.putBoolean("Invisible", true);
        seat.load(tag);
        seat.setPos(x, y, z);
        seat.addTag(SitAndReadGoal.SEAT_TAG);
        mob.level().addFreshEntity(seat);
        mob.startRiding(seat, true);
        return seat;
    }
}
