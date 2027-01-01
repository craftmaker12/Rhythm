package com.craftmaker.rhythm.item;

import com.craftmaker.rhythm.RhythmMod;
import com.craftmaker.rhythm.entity.ModEntities;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class ModItems {
    /** Set by the client entrypoint so common code never loads GUI classes. */
    public static Runnable openSelector = () -> {};

    public static final Item SELECTOR = add("rhythm_selector", new Item(new Item.Properties().stacksTo(1)) {
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (level.isClientSide) openSelector.run();
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
        }
    });
    public static final Item CROWN_SHARD = add("cursed_crown_shard", new Item(new Item.Properties()));
    public static final Item TOP_HAT = add("cursed_top_hat", new Item(new Item.Properties().stacksTo(1)) {
        @Override
        public InteractionResult useOn(UseOnContext context) {
            if (context.getLevel() instanceof ServerLevel level) {
                var pos = context.getClickedPos().above();
                var box = new net.minecraft.world.phys.AABB(pos).inflate(64);
                if (!level.getEntitiesOfClass(com.craftmaker.rhythm.entity.ShadowConductor.class, box).isEmpty()) {
                    return InteractionResult.FAIL;
                }
                ModEntities.SHADOW_CONDUCTOR.spawn(level, pos, MobSpawnType.MOB_SUMMONED);
                level.playSound(null, pos, RhythmMod.STATIC, net.minecraft.sounds.SoundSource.HOSTILE, 2f, 0.7f);
                context.getItemInHand().shrink(1);
            }
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
    });
    public static final Item BATON = add("conductor_baton", new Item(new Item.Properties().stacksTo(1)) {
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                for (var e : server.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(8))) {
                    e.hurt(player.damageSources().sonicBoom(player), 10f);
                }
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.SONIC_BOOM, player.getX(), player.getY() + 1, player.getZ(), 1, 0, 0, 0, 0);
                player.getCooldowns().addCooldown(this, 100);
            }
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
        }
    });

    private static Item add(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, RhythmMod.id(name), item);
    }

    public static void register() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, RhythmMod.id("main"), FabricItemGroup.builder()
            .title(Component.translatable("itemGroup.rhythm-horror"))
            .icon(() -> new ItemStack(SELECTOR))
            .displayItems((params, output) -> {
                output.accept(SELECTOR);
                output.accept(CROWN_SHARD);
                output.accept(TOP_HAT);
                output.accept(BATON);
            })
            .build());
    }
}
