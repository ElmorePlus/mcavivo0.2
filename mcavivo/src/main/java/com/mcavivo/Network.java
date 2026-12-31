package com.mcavivo;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class Network {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(McaVivo.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    public record Blush(int entityId, int ticks) {}

    public static void register() {
        CHANNEL.registerMessage(0, Blush.class,
                (msg, buf) -> { buf.writeInt(msg.entityId()); buf.writeInt(msg.ticks()); },
                buf -> new Blush(buf.readInt(), buf.readInt()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> BlushClient.set(msg.entityId(), msg.ticks())));
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void blush(Entity entity, int ticks) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), new Blush(entity.getId(), ticks));
    }
}
