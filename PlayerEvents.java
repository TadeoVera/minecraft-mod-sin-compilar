package com.santy.colgantes.util;

import com.santy.colgantes.entity.ColganteEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerEvents {
    private static final UUID DRAG_MODIFIER_ID = UUID.fromString("8ecb2176-8bb6-4a4a-81a6-f06c28f74401");
    private static final Map<UUID, Integer> LAST_ATTACHED_COUNTS = new HashMap<>();
    private static final Map<UUID, Long> LAST_DAMAGE_TICKS = new HashMap<>();
    private static final long DAMAGE_INTERVAL_TICKS = 80L; // One slow pulse every four seconds.

    private PlayerEvents() { }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;

        long time = Math.floorMod(player.serverLevel().getDayTime(), 24000L);
        int count = (time >= 13000L && time < 23000L) ? ColganteEntity.attachedTo(player).size() : 0;
        UUID id = player.getUUID();
        int previous = LAST_ATTACHED_COUNTS.getOrDefault(id, -1);
        if (count != previous) {
            var movement = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movement != null) {
                movement.removeModifier(DRAG_MODIFIER_ID);
                if (count > 0) {
                    double reduction = switch (Math.min(count, 6)) {
                        case 1 -> 0.04D;
                        case 2 -> 0.14D;
                        case 3 -> 0.32D;
                        case 4 -> 0.52D;
                        case 5 -> 0.67D;
                        default -> 0.78D;
                    };
                    movement.addTransientModifier(new AttributeModifier(DRAG_MODIFIER_ID,
                            "Colgantes drag", -reduction, AttributeModifier.Operation.MULTIPLY_TOTAL));
                }
            }
            LAST_ATTACHED_COUNTS.put(id, count);
        }

        // A single clinger causes a very slow drain; a larger group makes the drain gradually worse.
        if (count > 0 && player.isAlive() && !player.isCreative() && !player.isSpectator()) {
            long now = player.serverLevel().getGameTime();
            long lastDamage = LAST_DAMAGE_TICKS.getOrDefault(id, now);
            if (now - lastDamage >= DAMAGE_INTERVAL_TICKS) {
                double damage = 1.0D + (Math.min(count, 6) - 1) * 0.2D;
                ColganteEntity source = ColganteEntity.attachedTo(player).stream().findFirst().orElse(null);
                if (source != null) player.hurt(player.damageSources().mobAttack(source), (float) damage);
                LAST_DAMAGE_TICKS.put(id, now);
            }
        } else {
            LAST_DAMAGE_TICKS.remove(id);
        }

        if (count >= 3 && player.getDeltaMovement().y > 0.12D && !player.isFallFlying()) {
            player.setDeltaMovement(player.getDeltaMovement().x, 0.0D, player.getDeltaMovement().z);
            player.fallDistance = 0.0F;
            player.hurtMarked = true;
        }
        if (count == 0) LAST_ATTACHED_COUNTS.put(id, 0);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        LAST_ATTACHED_COUNTS.remove(id);
        LAST_DAMAGE_TICKS.remove(id);
        var movement = event.getEntity().getAttribute(Attributes.MOVEMENT_SPEED);
        if (movement != null) movement.removeModifier(DRAG_MODIFIER_ID);
    }
}
