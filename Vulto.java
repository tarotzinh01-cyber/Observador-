package com.observador;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Só aparece e some. Não causa dano. */
public class Vulto extends Assombro {
    private int duracao = 200;
    private double distancia = 12;

    public Vulto(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public void susto() {
        duracao = 25;
        distancia = 0;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void customServerAiStep() {
        ServerPlayer p = alvo(64);
        if (p != null) getLookControl().setLookAt(p, 90, 90);
        if (p == null || tickCount > duracao || distanceTo(p) < distancia) discard();
    }
}
