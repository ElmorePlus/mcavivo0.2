package com.mcavivo;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(McaVivo.ID)
public class McaVivo {
    public static final String ID = "mcavivo";

    public McaVivo() {
        Network.register();
        MinecraftForge.EVENT_BUS.register(new Events());
        MinecraftForge.EVENT_BUS.register(new ChatOrders());
    }

    public static boolean isMcaVillager(Entity entity) {
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return key != null && key.getNamespace().equals("mca")
                && (key.getPath().equals("male_villager") || key.getPath().equals("female_villager"));
    }
}
