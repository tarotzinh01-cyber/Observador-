package com.observador;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Chora parada e persegue quem chega perto. */
public class Noiva extends Assombro {
    public Noiva(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    private boolean furiosa;

    @Override
    protected void customServerAiStep() {
        if (!furiosa && tickCount % 70 == 0) playSound(SoundEvents.GHAST_WARN, 0.7F, 0.5F);
        ServerPlayer p = alvo(24);
        if (p == null) return;
        if (!furiosa && distanceTo(p) < 5) {
            furiosa = true;
            playSound(SoundEvents.GHAST_SCREAM, 2.0F, 1.3F);
        }
        if (furiosa && tickCount % 10 == 0) {
            getNavigation().moveTo(p, 1.25);
            if (distanceTo(p) < 1.8F) doHurtTarget(p);
        }
    }
}
