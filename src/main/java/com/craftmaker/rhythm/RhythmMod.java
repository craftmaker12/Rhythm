package com.craftmaker.rhythm;

import com.craftmaker.rhythm.entity.ModEntities;
import com.craftmaker.rhythm.item.ModItems;
import com.craftmaker.rhythm.world.ModWorld;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class RhythmMod implements ModInitializer {
    public static final String ID = "rhythm-horror";

    public static final SoundEvent SYNTH = sound("synth_beat");
    public static final SoundEvent STATIC = sound("static_transition");
    public static final SoundEvent ROAR = sound("titan_roar");
    public static final SoundEvent THEME = sound("conductor_theme");

    public static ResourceLocation id(String path) {
        return new ResourceLocation(ID, path);
    }

    private static SoundEvent sound(String name) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id(name), SoundEvent.createVariableRangeEvent(id(name)));
    }

    @Override
    public void onInitialize() {
        ModEntities.register();
        ModItems.register();
        ModWorld.register();
        Morphs.register();
        Commands.register();
    }
}
