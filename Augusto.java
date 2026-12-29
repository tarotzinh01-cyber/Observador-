package com.observador;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;

/** O dono da mina. Segue quem leva o contrato. */
public class Augusto extends Assombro {
    public Augusto(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean hurt(DamageSource fonte, float valor) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }

    @Override
    protected void customServerAiStep() {
        ServerPlayer p = alvo(32);
        if (p == null || tickCount % 10 != 0) return;
        if (p.getInventory().items.stream().anyMatch(s -> s.is(Observador.CONTRATO.get()))) {
            if (distanceTo(p) > 3) getNavigation().moveTo(p, 0.9);
            if (tickCount % 200 == 0) {
                p.displayClientMessage(Component.literal("Augusto: \"Esse papel é meu. Me devolva.\""), false);
            }
        }
    }
}
