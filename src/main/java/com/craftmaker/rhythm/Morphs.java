package com.craftmaker.rhythm;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.List;
import java.util.UUID;

public class Morphs {
    public static final ResourceLocation REQUEST = RhythmMod.id("morph_request");
    public static final ResourceLocation SYNC = RhythmMod.id("morph_sync");
    public static final List<String> NAMES = List.of("jaw_titan", "pale_lynx", "gloom_cat", "beat_bot");

    private static List<MobEffect> effects(String morph) {
        return switch (morph) {
            case "jaw_titan" -> List.of(MobEffects.DAMAGE_BOOST, MobEffects.DAMAGE_RESISTANCE);
            case "pale_lynx" -> List.of(MobEffects.MOVEMENT_SPEED, MobEffects.JUMP);
            case "gloom_cat" -> List.of(MobEffects.NIGHT_VISION, MobEffects.SLOW_FALLING);
            case "beat_bot" -> List.of(MobEffects.MOVEMENT_SPEED, MobEffects.DIG_SPEED);
            default -> List.of();
        };
    }

    public static boolean set(ServerPlayer player, String name) {
        if (!name.equals("none") && !NAMES.contains(name)) return false;
        RhythmData data = RhythmData.get(player.server);
        String old = data.morphs.getOrDefault(player.getUUID(), "none");
        effects(old).forEach(player::removeEffect);
        if (name.equals("none")) data.morphs.remove(player.getUUID());
        else data.morphs.put(player.getUUID(), name);
        data.setDirty();
        apply(player, name);
        for (ServerPlayer other : PlayerLookup.all(player.server)) send(other, player.getUUID(), name);
        return true;
    }

    private static void apply(ServerPlayer player, String name) {
        for (MobEffect e : effects(name)) player.addEffect(new MobEffectInstance(e, 300, 1, true, false, true));
    }

    private static void send(ServerPlayer to, UUID who, String name) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUUID(who);
        buf.writeUtf(name);
        ServerPlayNetworking.send(to, SYNC, buf);
    }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(REQUEST, (server, player, handler, buf, sender) -> {
            String name = buf.readUtf(32);
            server.execute(() -> {
                if (player.getInventory().contains(new net.minecraft.world.item.ItemStack(com.craftmaker.rhythm.item.ModItems.SELECTOR))) {
                    set(player, name);
                }
            });
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            RhythmData.get(server).morphs.forEach((uuid, name) -> send(handler.player, uuid, name));
        });
        ServerTickEvents.END_SERVER_TICK.register((MinecraftServer server) -> {
            if (server.getTickCount() % 40 != 0) return;
            RhythmData data = RhythmData.get(server);
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                apply(p, data.morphs.getOrDefault(p.getUUID(), "none"));
            }
        });
    }
}
