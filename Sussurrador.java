package com.observador;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Cego: só percebe quem anda sem agachar. */
public class Sussurrador extends Assombro {
    private final Map<UUID, Vec3> posicoes = new HashMap<>();
    private UUID presa;

    public Sussurrador(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void customServerAiStep() {
        if (tickCount % 10 != 0) return;
        if (tickCount % 80 == 0) playSound(Observador.SUSSURRO.get(), 1.0F, 0.6F);
        presa = null;
        for (var p : level().players()) {
            if (!(p instanceof ServerPlayer s) || s.isCreative() || s.isSpectator()) continue;
            Vec3 antes = posicoes.put(s.getUUID(), s.position());
            if (antes != null && distanceTo(s) < 20 && !s.isCrouching()
                    && antes.distanceToSqr(s.position()) > 0.25) presa = s.getUUID();
        }
        if (presa != null && level().getPlayerByUUID(presa) instanceof ServerPlayer s) {
            getNavigation().moveTo(s, 1.1);
            if (distanceTo(s) < 1.8F) doHurtTarget(s);
        }
    }
}
