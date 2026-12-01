package com.santy.colgantes.network;

import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class StruggleC2S {
    private static final Map<UUID, State> PROGRESS = new HashMap<>();

    public static void handle(StruggleC2S message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> registerClick(context.getSender()));
        context.setPacketHandled(true);
    }

    private static void registerClick(ServerPlayer player) {
        if (player == null || !player.isAlive()) return;
        List<com.santy.colgantes.entity.ColganteEntity> attached =
                com.santy.colgantes.entity.ColganteEntity.attachedTo(player);
        if (attached.isEmpty()) {
            PROGRESS.remove(player.getUUID());
            return;
        }

        long now = player.serverLevel().getGameTime();
        State state = PROGRESS.computeIfAbsent(player.getUUID(), id -> new State());
        if (now - state.lastClick > 30L) state.clicks = 0;
        state.lastClick = now;
        state.clicks++;

        if (state.clicks >= 9) {
            attached.sort((a, b) -> Double.compare(a.distanceToSqr(player), b.distanceToSqr(player)));
            attached.get(0).releaseFromPlayer(player, 100L);
            state.clicks = 0;
            player.displayClientMessage(Component.literal("¡Te arrancaste uno!  Seguí forcejeando.")
                    .withStyle(ChatFormatting.GREEN), true);
        } else {
            player.displayClientMessage(Component.literal("FORCEJEO  " + state.clicks + "/9")
                    .withStyle(ChatFormatting.GOLD), true);
        }
    }

    private static final class State {
        private int clicks;
        private long lastClick;
    }
}
