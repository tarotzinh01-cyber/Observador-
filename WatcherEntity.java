package com.observador;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class WatcherEntity extends Assombro {
    private boolean chefe;
    private int espera;
    private int perdao;
    private int fuga; // ticks restantes de perseguição
    private int stareTicks;
    private boolean natural; // criado pela assombração, some ao amanhecer

    public WatcherEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    public void tornarChefe() {
        chefe = true;
        setPersistenceRequired();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        setHealth(200);
        setCustomName(net.minecraft.network.chat.Component.literal("Elias, o Observador"));
        setCustomNameVisible(true);
    }

    public boolean isChefe() {
        return chefe;
    }

    public void markNatural() {
        natural = true;
    }

    @Override
    protected void customServerAiStep() {
        if (natural && level().isDay() && level().canSeeSky(blockPosition())) {
            discard();
            return;
        }
        if (espera > 0) espera--;
        ServerPlayer player = alvo(64);
        if (player == null) {
            freeze();
            return;
        }

        getLookControl().setLookAt(player, 60, 60);

        if (tickCount % 30 == 0 && distanceTo(player) < 24) {
            play(player, SoundEvents.WARDEN_HEARTBEAT, 1.0F);
        }

        if (tickCount % 20 == 0) apagarTochasPerto();

        if (fuga > 0) {
            perseguir(player);
            return;
        }

        if (isSeenByAnyone()) {
            if (chefe && level() instanceof net.minecraft.server.level.ServerLevel s && ++perdao >= 600) {
                Finais.PERDAO.concluir(s);
                discard();
                return;
            }
            // às vezes, em vez de sumir, ele corre atrás de você
            if (stareTicks == 60 && natural && !chefe && random.nextFloat() < 0.3F) {
                fuga = 200;
                play(player, SoundEvents.WARDEN_ROAR, 0.6F);
                return;
            }
            freeze();
            // encarar por 5 segundos faz ele desaparecer
            if (++stareTicks > 100 && !chefe) {
                play(player, SoundEvents.ENDERMAN_TELEPORT, 0.5F);
                discard();
            }
            return;
        }

        stareTicks = 0;
        getNavigation().moveTo(player, 1.0);

        if (distanceTo(player) < 1.8F && espera == 0) {
            espera = 60;
            doHurtTarget(player);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
            play(player, SoundEvents.WARDEN_ROAR, 1.4F);
            if (!chefe) discard();
        }
    }

    private void perseguir(ServerPlayer player) {
        fuga--;
        getNavigation().moveTo(player, 1.1);
        if (tickCount % 10 == 0) play(player, SoundEvents.WARDEN_HEARTBEAT, 1.4F);
        boolean naLuz = level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK,
                player.blockPosition()) >= 12;
        if (distanceTo(player) < 1.8F) {
            doHurtTarget(player);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160));
            discard();
        } else if (fuga == 0 || (naLuz && fuga < 160)) {
            play(player, SoundEvents.ENDERMAN_TELEPORT, 0.5F);
            discard();
        }
    }

    private void apagarTochasPerto() {
        var c = blockPosition();
        for (var p : net.minecraft.core.BlockPos.betweenClosed(c.offset(-3, -1, -3), c.offset(3, 3, 3))) {
            var e = level().getBlockState(p);
            if (e.is(net.minecraft.world.level.block.Blocks.TORCH)
                    || e.is(net.minecraft.world.level.block.Blocks.WALL_TORCH)) {
                level().destroyBlock(p.immutable(), true);
            }
        }
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource fonte, float valor) {
        perdao = 0; // atacar quebra o perdão
        return super.hurt(fonte, valor);
    }

    private void freeze() {
        getNavigation().stop();
        getMoveControl().setWantedPosition(getX(), getY(), getZ(), 0);
        setZza(0);
        setDeltaMovement(0, getDeltaMovement().y, 0);
    }

    private boolean isSeenByAnyone() {
        for (var player : level().players()) {
            if (player.isSpectator() || distanceTo(player) > 64
                    || (so != null && !so.equals(player.getUUID()))) continue;
            Vec3 toMe = getEyePosition().subtract(player.getEyePosition()).normalize();
            if (player.getViewVector(1.0F).dot(toMe) > 0.5 && player.hasLineOfSight(this)) {
                return true;
            }
        }
        return false;
    }

    private void play(ServerPlayer player, SoundEvent sound, float pitch) {
        player.playNotifySound(sound, SoundSource.HOSTILE, 1.0F, pitch);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Natural", natural);
        tag.putBoolean("Chefe", chefe);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        natural = tag.getBoolean("Natural");
        chefe = tag.getBoolean("Chefe");
    }
}
