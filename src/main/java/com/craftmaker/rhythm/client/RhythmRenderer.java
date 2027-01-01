package com.craftmaker.rhythm.client;

import com.craftmaker.rhythm.RhythmMod;
import com.craftmaker.rhythm.entity.RhythmMob;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class RhythmRenderer extends GeoEntityRenderer<RhythmMob> {
    public RhythmRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        shadowRadius = 0.5f;
    }

    private static class Model extends GeoModel<RhythmMob> {
        @Override
        public ResourceLocation getModelResource(RhythmMob mob) {
            return RhythmMod.id("geo/" + mob.kind() + ".geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(RhythmMob mob) {
            return RhythmMod.id("textures/entity/" + mob.kind() + ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(RhythmMob mob) {
            return RhythmMod.id("animations/" + mob.kind() + ".animation.json");
        }
    }
}
