package com.craftmaker.rhythm.entity;

import com.craftmaker.rhythm.RhythmData;
import com.craftmaker.rhythm.RhythmMod;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Shared GeckoLib mob. "kind" is the registry path and selects behaviour and assets. */
public class RhythmMob extends PathfinderMob implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("attack");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public RhythmMob(EntityType<? extends RhythmMob> type, Level level) {
        super(type, level);
    }

    public String kind() {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath();
    }

    private boolean hostile() {
        if (level().isClientSide || kind().equals("gloom_cat")) return false;
        if (kind().equals("shadow_minion")) return true;
        return RhythmData.get(level().getServer()).nightmare;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.4f) {
            @Override
            public boolean canUse() {
                return kind().equals("pale_lynx") && hostile() && super.canUse();
            }
        });
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false) {
            @Override
            public boolean canUse() {
                return hostile() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return hostile() && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<Player>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return hostile() && super.canUse();
            }
        });
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || tickCount % 40 != 0) return;
        boolean nightmare = RhythmData.get(level().getServer()).nightmare;
        if (!hostile()) setTarget(null);
        if (kind().equals("gloom_cat")) {
            Player p = level().getNearestPlayer(this, 24);
            if (p != null && nightmare) {
                getNavigation().moveTo(p, 1.3);
                if (distanceTo(p) < 6) p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0));
            }
        } else if (!nightmare && kind().equals("beat_bot") && random.nextInt(4) == 0) {
            playSound(RhythmMod.SYNTH, 0.8f, 1f);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        triggerAnim("main", "attack");
        return super.doHurtTarget(target);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return RhythmMod.STATIC;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return kind().equals("shadow_minion");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "main", 3, state -> {
            state.setAnimation(state.isMoving() ? WALK : IDLE);
            return PlayState.CONTINUE;
        }).triggerableAnim("attack", ATTACK));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
