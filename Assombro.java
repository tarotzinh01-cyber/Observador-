package com.observador;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Base das entidades. Se "so" for definido, apenas esse jogador enxerga. */
public abstract class Assombro extends Monster {
    protected UUID so;

    protected Assombro(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public void visivelSo(UUID jogador) {
        so = jogador;
    }

    @Override
    public boolean broadcastToPlayer(ServerPlayer player) {
        return so == null || so.equals(player.getUUID());
    }

    @Override
    public boolean shouldBeSaved() {
        return so == null && super.shouldBeSaved();
    }

    protected ServerPlayer alvo(double alcance) {
        ServerPlayer melhor = null;
        double menor = alcance;
        for (Player p : level().players()) {
            if (!(p instanceof ServerPlayer s) || s.isCreative() || s.isSpectator() || !s.isAlive()) continue;
            if (so != null && !so.equals(s.getUUID())) continue;
            boolean chefao = this instanceof WatcherEntity w && w.isChefe();
            if (!chefao && Mecanicas.escondido(s)) continue;
            if (distanceTo(s) < menor) {
                menor = distanceTo(s);
                melhor = s;
            }
        }
        return melhor;
    }
}
