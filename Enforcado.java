package com.observador;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Espera no teto e despenca. */
public class Enforcado extends Assombro {
    public Enforcado(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    private boolean caiu;

    @Override
    protected void customServerAiStep() {
        ServerPlayer p = alvo(20);
        if (!caiu) {
            setNoGravity(true);
            setDeltaMovement(0, 0, 0);
            if (p != null && p.getY() < getY() && Math.abs(p.getX() - getX()) < 2.5
                    && Math.abs(p.getZ() - getZ()) < 2.5) {
                caiu = true;
                setNoGravity(false);
                playSound(SoundEvents.GHAST_SCREAM, 1.5F, 0.6F);
            }
        } else if (p != null && tickCount % 10 == 0) {
            getNavigation().moveTo(p, 1.1);
            if (distanceTo(p) < 1.8F) doHurtTarget(p);
        }
    }
}
