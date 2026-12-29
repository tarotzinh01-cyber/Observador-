package com.observador;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Usa o nome e a skin de um amigo. Ataca quando alguém chega perto. */
public class Imitador extends Assombro {
    private static final EntityDataAccessor<Optional<UUID>> COPIA =
            SynchedEntityData.defineId(Imitador.class, EntityDataSerializers.OPTIONAL_UUID);
    private boolean revelado;

    public Imitador(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(COPIA, Optional.empty());
    }

    public void copiar(Player player) {
        entityData.set(COPIA, Optional.of(player.getUUID()));
        setCustomName(Component.literal(player.getGameProfile().getName()));
        setCustomNameVisible(true);
    }

    public UUID copiado() {
        return entityData.get(COPIA).orElse(getUUID());
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16));
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void customServerAiStep() {
        ServerPlayer p = alvo(24);
        if (p == null) return;
        if (!revelado && distanceTo(p) < 3) {
            revelado = true;
            playSound(SoundEvents.ENDERMAN_SCREAM, 1.0F, 0.6F);
            if (getCustomName() != null) {
                setCustomName(getCustomName().copy().withStyle(ChatFormatting.DARK_RED));
            }
        }
        if (revelado && tickCount % 10 == 0) {
            getNavigation().moveTo(p, 1.2);
            if (distanceTo(p) < 1.8F) doHurtTarget(p);
        }
    }
}
