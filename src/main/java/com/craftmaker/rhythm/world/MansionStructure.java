package com.craftmaker.rhythm.world;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

public class MansionStructure extends Structure {
    public static final Codec<MansionStructure> CODEC = simpleCodec(MansionStructure::new);

    public MansionStructure(Structure.StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
        return onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, builder -> {
            int x = context.chunkPos().getMinBlockX();
            int z = context.chunkPos().getMinBlockZ();
            int y = context.chunkGenerator().getFirstOccupiedHeight(x + 8, z + 8, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
            builder.addPiece(new MansionPiece(x, y, z));
        });
    }

    @Override
    public StructureType<?> type() {
        return ModWorld.TYPE;
    }
}
