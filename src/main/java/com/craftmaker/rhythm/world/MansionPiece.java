package com.craftmaker.rhythm.world;

import com.craftmaker.rhythm.RhythmMod;
import com.craftmaker.rhythm.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** 15 x 11 x 15 two-floor mansion, built block by block. */
public class MansionPiece extends StructurePiece {
    public MansionPiece(int x, int y, int z) {
        super(ModWorld.PIECE, 0, new BoundingBox(x, y, z, x + 14, y + 13, z + 14));
    }

    public MansionPiece(CompoundTag tag) {
        super(ModWorld.PIECE, tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                            BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        int ox = boundingBox.minX(), oy = boundingBox.minY(), oz = boundingBox.minZ();
        for (int x = 0; x < 15; x++) {
            for (int z = 0; z < 15; z++) {
                boolean wallX = x == 0 || x == 14, wallZ = z == 0 || z == 14;
                for (int y = 0; y <= 13; y++) {
                    BlockState s = Blocks.AIR.defaultBlockState();
                    if (y == 0) s = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
                    else if (y <= 9 && wallX && wallZ) s = Blocks.DARK_OAK_LOG.defaultBlockState();
                    else if (y <= 9 && (wallX || wallZ)) {
                        boolean window = (y == 3 || y == 7) && (x % 4 == 2 || z % 4 == 2);
                        s = (window ? Blocks.TINTED_GLASS : Blocks.DARK_OAK_PLANKS).defaultBlockState();
                        if (z == 0 && x >= 6 && x <= 8 && y <= 3) s = Blocks.AIR.defaultBlockState();
                    } else if (y == 5 && !(x >= 11 && z >= 11)) s = Blocks.SPRUCE_PLANKS.defaultBlockState();
                    else if (y == 10) s = Blocks.DEEPSLATE_TILES.defaultBlockState();
                    else if (y == 11 && x >= 2 && x <= 12 && z >= 2 && z <= 12) s = Blocks.DEEPSLATE_TILES.defaultBlockState();
                    else if (y == 12 && x >= 4 && x <= 10 && z >= 4 && z <= 10) s = Blocks.DEEPSLATE_TILES.defaultBlockState();
                    set(level, box, ox + x, oy + y, oz + z, s);
                }
            }
        }
        // stairs up to the second floor
        for (int i = 1; i <= 4; i++) set(level, box, ox + 13, oy + i, oz + 8 + i, Blocks.SPRUCE_PLANKS.defaultBlockState());
        // ritual altar
        for (int x = 6; x <= 8; x++) for (int z = 10; z <= 12; z++) set(level, box, ox + x, oy + 1, oz + z, Blocks.POLISHED_BLACKSTONE.defaultBlockState());
        set(level, box, ox + 7, oy + 2, oz + 11, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        set(level, box, ox + 6, oy + 2, oz + 10, Blocks.SOUL_LANTERN.defaultBlockState());
        set(level, box, ox + 8, oy + 2, oz + 12, Blocks.SOUL_LANTERN.defaultBlockState());
        set(level, box, ox + 1, oy + 1, oz + 1, Blocks.LANTERN.defaultBlockState());
        set(level, box, ox + 13, oy + 1, oz + 1, Blocks.LANTERN.defaultBlockState());
        createChest(level, box, random, new BlockPos(ox + 1, oy + 1, oz + 13), RhythmMod.id("chests/mansion"), null);
        createChest(level, box, random, new BlockPos(ox + 2, oy + 6, oz + 2), RhythmMod.id("chests/mansion"), null);
        BlockPos guard = new BlockPos(ox + 7, oy + 6, oz + 7);
        if (box.isInside(guard)) {
            var titan = ModEntities.JAW_TITAN.create(level.getLevel());
            if (titan != null) {
                titan.moveTo(guard.getX() + 0.5, guard.getY(), guard.getZ() + 0.5, 0, 0);
                titan.finalizeSpawn(level, level.getCurrentDifficultyAt(guard), MobSpawnType.STRUCTURE, null, null);
                titan.setPersistenceRequired();
                level.addFreshEntityWithPassengers(titan);
            }
        }
    }

    private void set(WorldGenLevel level, BoundingBox box, int x, int y, int z, BlockState state) {
        BlockPos pos = new BlockPos(x, y, z);
        if (box.isInside(pos)) level.setBlock(pos, state, 2);
    }
}
