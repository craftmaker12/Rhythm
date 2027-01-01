package com.craftmaker.rhythm.entity;

import com.craftmaker.rhythm.RhythmMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;

public class ShadowConductor extends JawTitan {
    private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("entity.rhythm-horror.shadow_conductor"),
        BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    public ShadowConductor(EntityType<? extends RhythmMob> type, Level level) {
        super(type, level);
        xpReward = 150;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel server)) return;
        bar.setProgress(getHealth() / getMaxHealth());
        // theme is 12 seconds long
        if (tickCount % 240 == 1) server.playSound(null, blockPosition(), RhythmMod.THEME, SoundSource.HOSTILE, 3f, 1f);
        if (getTarget() == null) return;
        if (tickCount % 100 == 0) shockwave(server);
        if (tickCount % 240 == 0
            && server.getEntitiesOfClass(RhythmMob.class, getBoundingBox().inflate(24), m -> m.kind().equals("shadow_minion")).size() < 4) {
            for (int i = 0; i < 2; i++) {
                ModEntities.SHADOW_MINION.spawn(server, blockPosition().offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2), MobSpawnType.MOB_SUMMONED);
            }
        }
    }

    private void shockwave(ServerLevel server) {
        triggerAnim("main", "attack");
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            server.sendParticles(ParticleTypes.SONIC_BOOM, getX() + Math.cos(a) * 5, getY() + 1, getZ() + Math.sin(a) * 5, 1, 0, 0, 0, 0);
        }
        for (ServerPlayer p : server.getPlayers(p -> p.distanceToSqr(this) < 196 && !p.isCreative() && !p.isSpectator())) {
            p.hurt(damageSources().sonicBoom(this), 8f);
            p.knockback(1.2, getX() - p.getX(), getZ() - p.getZ());
            p.hurtMarked = true;
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (hasCustomName()) bar.setName(getDisplayName());
    }
}
