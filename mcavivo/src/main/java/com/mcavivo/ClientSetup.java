package com.mcavivo;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = McaVivo.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (String name : new String[]{"male_villager", "female_villager"}) {
            var id = new ResourceLocation("mca", name);
            if (!ForgeRegistries.ENTITY_TYPES.containsKey(id)) continue;
            var type = (EntityType<LivingEntity>) ForgeRegistries.ENTITY_TYPES.getValue(id);
            LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>> renderer = event.getRenderer(type);
            if (renderer != null) renderer.addLayer(new BlushLayer<>(renderer));
        }
    }
}
