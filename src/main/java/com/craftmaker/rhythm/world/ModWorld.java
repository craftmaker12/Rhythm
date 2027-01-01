package com.craftmaker.rhythm.world;

import com.craftmaker.rhythm.RhythmMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public class ModWorld {
    public static StructureType<MansionStructure> TYPE;
    public static StructurePieceType PIECE;

    public static void register() {
        TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, RhythmMod.id("mansion"), () -> MansionStructure.CODEC);
        PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, RhythmMod.id("mansion"),
            (StructurePieceType) (context, tag) -> new MansionPiece(tag));
    }
}
