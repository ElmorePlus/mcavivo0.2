package com.mcavivo;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class ChatOrders {
    private static final Pattern STOP = Pattern.compile("\\b(pare de me seguir|para de me seguir|pode ir|pode levantar|levanta)\\b");
    private static final Pattern SIT = Pattern.compile("\\b(senta aqui|sente aqui|senta comigo|sente comigo|senta do meu lado|sente ao meu lado|senta ao meu lado)\\b");
    private static final Pattern FOLLOW = Pattern.compile("\\b(me segue|me siga|vem comigo|venha comigo)\\b");

    private static String simplify(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    @SubscribeEvent
    public void onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        String text = simplify(event.getRawText());
        int order;
        if (STOP.matcher(text).find()) order = OrderGoal.NONE;
        else if (SIT.matcher(text).find()) order = OrderGoal.SIT;
        else if (FOLLOW.matcher(text).find()) order = OrderGoal.FOLLOW;
        else return;
        player.server.execute(() -> apply(player, text, order));
    }

    private void apply(ServerPlayer player, String text, int order) {
        List<Mob> near = player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(12),
                McaVivo::isMcaVillager);
        near.sort(Comparator.comparingDouble(player::distanceToSqr));
        if (near.isEmpty()) return;

        // Se o nome aparecer na frase, escolhe esse aldeão; senão, o mais próximo
        Mob target = near.stream()
                .filter(m -> text.matches(".*\\b" + Pattern.quote(simplify(m.getName().getString()).split(" ")[0]) + "\\b.*"))
                .findFirst().orElse(near.get(0));

        target.getPersistentData().putInt(OrderGoal.ORDER, order);
        target.getPersistentData().putUUID(OrderGoal.OWNER, player.getUUID());
        String reply = order == OrderGoal.FOLLOW ? "Claro, vou com você!"
                : order == OrderGoal.SIT ? "Tá bom, vou sentar aqui." : "Tudo bem, até mais!";
        player.sendSystemMessage(Component.literal("<" + target.getName().getString() + "> " + reply));
    }
}
