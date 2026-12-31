package com.mcavivo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class BlushLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation WHITE = new ResourceLocation(McaVivo.ID, "textures/white.png");

    public BlushLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        if (entity.isInvisible() || !BlushClient.isBlushing(entity.getId())) return;
        if (!(getParentModel() instanceof HeadedModel headed)) return;

        pose.pushPose();
        headed.getHead().translateAndRotate(pose);
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(WHITE));
        cheek(pose, out, light, -3.5f, -1.5f);
        cheek(pose, out, light, 1.5f, 3.5f);
        pose.popPose();
    }

    private void cheek(PoseStack pose, VertexConsumer out, int light, float x1, float x2) {
        // Medidas em pixels do modelo, um pouco à frente do rosto
        float z = -4.6f / 16, top = -3f / 16, bottom = -2f / 16;
        vertex(pose, out, light, x1 / 16, top, z);
        vertex(pose, out, light, x1 / 16, bottom, z);
        vertex(pose, out, light, x2 / 16, bottom, z);
        vertex(pose, out, light, x2 / 16, top, z);
    }

    private void vertex(PoseStack pose, VertexConsumer out, int light, float x, float y, float z) {
        out.vertex(pose.last().pose(), x, y, z)
                .color(235, 80, 100, 150)
                .uv(0, 0)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(pose.last().normal(), 0, 0, -1)
                .endVertex();
    }
}
