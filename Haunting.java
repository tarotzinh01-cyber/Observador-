package com.observador;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Haunting {
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 200 != 0) return; // a cada 10 s

        ServerLevel level = player.serverLevel();
        if ((!(level.isNight() && level.canSeeSky(player.blockPosition().above()))
                && !(Sanidade.emCaverna(player) && Sanidade.get(player) >= Sanidade.ALTA)) || level.getDifficulty() == Difficulty.PEACEFUL
                || player.isCreative() || player.isSpectator()
                || player.getRandom().nextFloat() > (level.players().stream()
                        .anyMatch(o -> o != player && o.distanceTo(player) < 48) ? 0.2F : 0.4F)) return;

        // só um por vez perto do jogador
        if (!level.getEntitiesOfClass(WatcherEntity.class,
                player.getBoundingBox().inflate(80)).isEmpty()) return;

        // nasce atrás do jogador, a 16-28 blocos
        Vec3 look = player.getViewVector(1.0F);
        Vec3 back = new Vec3(-look.x, 0, -look.z).normalize()
                .yRot((player.getRandom().nextFloat() - 0.5F) * 1.5F)
                .scale(16 + player.getRandom().nextInt(13));
        BlockPos alvo = BlockPos.containing(player.position().add(back));
        BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, alvo);
        if (Sanidade.emCaverna(player)) {
            pos = null;
            for (int dy = 4; dy >= -4; dy--) {
                BlockPos p = alvo.above(dy);
                if (level.getBlockState(p.below()).isSolidRender(level, p.below())
                        && level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
                    pos = p;
                    break;
                }
            }
            if (pos == null) return;
        }

        WatcherEntity watcher = Observador.WATCHER.get().create(level);
        if (watcher == null) return;
        watcher.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        if (!level.noCollision(watcher) || level.containsAnyLiquid(watcher.getBoundingBox())) return;

        watcher.markNatural();
        level.addFreshEntity(watcher);
        player.playNotifySound(SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 1.0F, 0.7F);
    }
}
