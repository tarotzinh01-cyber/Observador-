package com.observador;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

/** Pequeno, rápido e ladrão de tochas. */
public class FilhoMina extends Assombro {
    public FilhoMina(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void customServerAiStep() {
        if (tickCount % 10 != 0) return;
        ServerPlayer p = alvo(24);
        if (p == null) return;
        getNavigation().moveTo(p, 1.2);
        if (distanceTo(p) < 1.5F) doHurtTarget(p);
        BlockPos c = blockPosition();
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-2, 0, -2), c.offset(2, 2, 2))) {
            var e = level().getBlockState(b);
            if (e.is(Blocks.TORCH) || e.is(Blocks.WALL_TORCH)) {
                level().destroyBlock(b.immutable(), false);
                playSound(SoundEvents.VEX_AMBIENT, 1.0F, 1.4F);
                return;
            }
        }
    }
}
