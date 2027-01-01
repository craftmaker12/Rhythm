package com.craftmaker.rhythm.client;

import com.craftmaker.rhythm.Morphs;
import com.craftmaker.rhythm.entity.ModEntities;
import com.craftmaker.rhythm.entity.RhythmMob;
import com.craftmaker.rhythm.item.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RhythmClient implements ClientModInitializer {
    private static final Map<UUID, String> MORPHS = new HashMap<>();
    private static final Map<UUID, RhythmMob> DUMMIES = new HashMap<>();
    public static boolean redSky;
    private static int nextId = -1000;

    public static RhythmMob dummy(UUID player) {
        return DUMMIES.get(player);
    }

    @Override
    public void onInitializeClient() {
        for (EntityType<? extends RhythmMob> type : ModEntities.BY_NAME.values()) {
            EntityRendererRegistry.register(type, RhythmRenderer::new);
        }
        ModItems.openSelector = () -> Minecraft.getInstance().setScreen(new SelectorScreen());
        ClientPlayNetworking.registerGlobalReceiver(Morphs.SYNC, (client, handler, buf, sender) -> {
            UUID id = buf.readUUID();
            String name = buf.readUtf();
            client.execute(() -> {
                DUMMIES.remove(id);
                if (name.equals("none")) MORPHS.remove(id);
                else MORPHS.put(id, name);
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            MORPHS.clear();
            DUMMIES.clear();
            redSky = false;
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null || client.isPaused()) return;
            if (client.level.getGameTime() % 10 == 0) {
                boolean found = false;
                for (var e : client.level.entitiesForRendering()) {
                    if (e.getType() == ModEntities.SHADOW_CONDUCTOR && e.isAlive()) found = true;
                }
                redSky = found;
            }
            for (Player p : client.level.players()) {
                String name = MORPHS.get(p.getUUID());
                if (name == null) continue;
                RhythmMob d = DUMMIES.get(p.getUUID());
                if (d == null || d.level() != client.level) {
                    d = ModEntities.BY_NAME.get(name).create(client.level);
                    if (d == null) continue;
                    d.setId(nextId--);
                    DUMMIES.put(p.getUUID(), d);
                }
                d.tickCount++;
                d.setPos(p.getX(), p.getY(), p.getZ());
                d.walkAnimation.update(p.walkAnimation.speed(), 1f);
            }
        });
    }
}
