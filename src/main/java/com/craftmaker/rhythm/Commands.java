package com.craftmaker.rhythm;

import com.craftmaker.rhythm.entity.ModEntities;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.structure.Structure;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class Commands {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(literal("rhythm")
            .then(literal("phase").requires(s -> s.hasPermission(2))
                .then(literal("calm").executes(c -> phase(c.getSource(), false)))
                .then(literal("nightmare").executes(c -> phase(c.getSource(), true))))
            .then(literal("summon").requires(s -> s.hasPermission(2))
                .then(argument("name", StringArgumentType.word())
                    .suggests((c, b) -> SharedSuggestionProvider.suggest(ModEntities.BY_NAME.keySet(), b))
                    .executes(c -> summon(c.getSource(), StringArgumentType.getString(c, "name")))))
            .then(literal("morph")
                .then(argument("name", StringArgumentType.word())
                    .suggests((c, b) -> {
                        b.suggest("none");
                        return SharedSuggestionProvider.suggest(Morphs.NAMES, b);
                    })
                    .executes(c -> {
                        boolean ok = Morphs.set(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "name"));
                        if (!ok) c.getSource().sendFailure(Component.literal("Unknown morph"));
                        return ok ? 1 : 0;
                    })))
            .then(literal("locate").requires(s -> s.hasPermission(2))
                .then(literal("mansion").executes(c -> locate(c.getSource()))))));
    }

    private static int phase(CommandSourceStack source, boolean nightmare) {
        RhythmData data = RhythmData.get(source.getServer());
        data.nightmare = nightmare;
        data.setDirty();
        source.getServer().getPlayerList().getPlayers().forEach(p ->
            p.playNotifySound(RhythmMod.STATIC, SoundSource.AMBIENT, 1f, 1f));
        source.sendSuccess(() -> Component.literal("Phase: " + (nightmare ? "nightmare" : "calm")), true);
        return 1;
    }

    private static int summon(CommandSourceStack source, String name) {
        EntityType<?> type = ModEntities.BY_NAME.get(name);
        if (type == null) {
            source.sendFailure(Component.literal("Unknown name"));
            return 0;
        }
        type.spawn(source.getLevel(), BlockPos.containing(source.getPosition()), MobSpawnType.COMMAND);
        return 1;
    }

    private static int locate(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        ResourceKey<Structure> key = ResourceKey.create(Registries.STRUCTURE, RhythmMod.id("mansion"));
        Holder<Structure> holder = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(key);
        Pair<BlockPos, Holder<Structure>> found = level.getChunkSource().getGenerator().findNearestMapStructure(
            level, HolderSet.direct(holder), BlockPos.containing(source.getPosition()), 100, false);
        if (found == null) {
            source.sendFailure(Component.literal("No mansion found nearby"));
            return 0;
        }
        BlockPos p = found.getFirst();
        source.sendSuccess(() -> Component.literal("Mansion of Echoes: " + p.getX() + " ~ " + p.getZ()), false);
        return 1;
    }
}
