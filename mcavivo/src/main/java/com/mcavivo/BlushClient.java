package com.mcavivo;

import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Map;

public class BlushClient {
    private static final Map<Integer, Long> UNTIL = new HashMap<>();

    public static void set(int entityId, int ticks) {
        var level = Minecraft.getInstance().level;
        if (level != null) UNTIL.put(entityId, level.getGameTime() + ticks);
    }

    public static boolean isBlushing(int entityId) {
        var level = Minecraft.getInstance().level;
        return level != null && UNTIL.getOrDefault(entityId, 0L) > level.getGameTime();
    }
}
