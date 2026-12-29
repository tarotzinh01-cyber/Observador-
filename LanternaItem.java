package com.observador;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Clarão que paralisa o que estiver na sua frente. A bateria acaba. */
public class LanternaItem extends Item {
    public LanternaItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p && level instanceof ServerLevel s) {
            Vec3 olhar = p.getViewVector(1F);
            for (Assombro a : s.getEntitiesOfClass(Assombro.class, p.getBoundingBox().inflate(12))) {
                Vec3 dir = a.getEyePosition().subtract(p.getEyePosition()).normalize();
                if (olhar.dot(dir) < 0.7 || !p.hasLineOfSight(a)) continue;
                if (a instanceof Vulto) a.discard();
                else a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 6));
            }
            for (int i = 1; i <= 8; i++) {
                Vec3 ponto = p.getEyePosition().add(olhar.scale(i));
                s.sendParticles(ParticleTypes.END_ROD, ponto.x, ponto.y, ponto.z, 3, 0.1 * i, 0.1 * i, 0.1 * i, 0);
            }
            s.playSound(null, p.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 1F, 0.6F);
            stack.hurtAndBreak(1, p, j -> j.broadcastBreakEvent(hand));
            p.getCooldowns().addCooldown(this, 300);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
