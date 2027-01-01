package com.craftmaker.rhythm.entity;

import com.craftmaker.rhythm.RhythmMod;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.biome.Biomes;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModEntities {
    public static final Map<String, EntityType<? extends RhythmMob>> BY_NAME = new LinkedHashMap<>();

    public static final EntityType<RhythmMob> BEAT_BOT = add("beat_bot", RhythmMob::new, MobCategory.CREATURE, 0.6f, 1.8f, 24, 0.33, 4);
    public static final EntityType<RhythmMob> PALE_LYNX = add("pale_lynx", RhythmMob::new, MobCategory.CREATURE, 0.6f, 1.7f, 20, 0.36, 4);
    public static final EntityType<RhythmMob> GLOOM_CAT = add("gloom_cat", RhythmMob::new, MobCategory.CREATURE, 0.6f, 1.5f, 20, 0.28, 1);
    public static final EntityType<RhythmMob> BUCKET_HEAD = add("bucket_head", RhythmMob::new, MobCategory.CREATURE, 0.8f, 1.9f, 60, 0.2, 7);
    public static final EntityType<RhythmMob> RETRO_MONITOR = add("retro_monitor", RhythmMob::new, MobCategory.CREATURE, 0.8f, 1.5f, 24, 0.25, 3);
    public static final EntityType<JawTitan> JAW_TITAN = add("jaw_titan", JawTitan::new, MobCategory.MONSTER, 1.4f, 2.0f, 200, 0.34, 10);
    public static final EntityType<ShadowConductor> SHADOW_CONDUCTOR = add("shadow_conductor", ShadowConductor::new, MobCategory.MONSTER, 0.9f, 2.9f, 400, 0.28, 12);
    public static final EntityType<RhythmMob> SHADOW_MINION = add("shadow_minion", RhythmMob::new, MobCategory.MONSTER, 0.5f, 1.1f, 10, 0.32, 3);

    private static <T extends RhythmMob> EntityType<T> add(String name, EntityType.EntityFactory<T> factory, MobCategory category,
                                                          float width, float height, double health, double speed, double damage) {
        EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, RhythmMod.id(name),
            EntityType.Builder.of(factory, category).sized(width, height).clientTrackingRange(8).build(name));
        FabricDefaultAttributeRegistry.register(type, Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, health)
            .add(Attributes.MOVEMENT_SPEED, speed)
            .add(Attributes.ATTACK_DAMAGE, damage)
            .add(Attributes.FOLLOW_RANGE, 32));
        BY_NAME.put(name, type);
        return type;
    }

    public static void register() {
        var where = BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.DARK_FOREST);
        for (EntityType<?> type : new EntityType<?>[]{BEAT_BOT, PALE_LYNX, GLOOM_CAT, RETRO_MONITOR}) {
            BiomeModifications.addSpawn(where, MobCategory.CREATURE, type, 3, 1, 1);
        }
    }
}
