package com.observador;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;

public class Sanidade {
    public static final int ALTA = 60;

    private static CompoundTag dados(Player player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag tag = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, tag);
        return tag;
    }

    public static int get(Player player) {
        return dados(player).getInt("observador_sanidade");
    }

    public static void somar(ServerPlayer player, int valor) {
        int novo = Mth.clamp(get(player) + valor, 0, 100);
        dados(player).putInt("observador_sanidade", novo);
        Rede.CANAL.send(PacketDistributor.PLAYER.with(() -> player), new Rede.Pacote(novo));
    }

    public static boolean emCaverna(ServerPlayer player) {
        return !player.serverLevel().canSeeSky(player.blockPosition().above())
                && player.getY() < player.serverLevel().getSeaLevel();
    }

    private static boolean pertoDeTocha(ServerPlayer player) {
        BlockPos centro = player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(centro.offset(-6, -3, -6), centro.offset(6, 3, 6))) {
            var estado = player.serverLevel().getBlockState(p);
            if (estado.is(Blocks.TORCH) || estado.is(Blocks.WALL_TORCH)
                    || estado.is(Blocks.SOUL_TORCH) || estado.is(Blocks.SOUL_WALL_TORCH)) return true;
        }
        return false;
    }

    @SubscribeEvent
    public void entrar(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!dados(player).getBoolean("observador_kit")) {
            dados(player).putBoolean("observador_kit", true);
            dar(player, new ItemStack(Observador.REMEDIO.get(), 3));
            dar(player, Historia.carta());
            dar(player, new ItemStack(Observador.RADIO.get()));
            dar(player, new ItemStack(Observador.LANTERNA.get()));
        }
        somar(player, 0);
    }

    private static void dar(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    @SubscribeEvent
    public void renascer(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) somar(player, -100);
    }

    @SubscribeEvent
    public void mudarDimensao(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) somar(player, 0);
    }

    @SubscribeEvent
    public void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer player)
                || player.isCreative() || player.isSpectator()
                || player.tickCount % 20 != 0) return; // a cada 1 s

        if (!emCaverna(player)) somar(player, -1);
        // perto de tocha sobe 1 a cada 8 s; no escuro, 1 por segundo
        else if (!pertoDeTocha(player) || player.tickCount % 160 == 0) somar(player, 1);

        if (get(player) >= ALTA && player.getRandom().nextFloat() < 0.15F) {
            // som vindo de trás, só para este jogador
            Vec3 look = player.getViewVector(1.0F);
            Vec3 pos = player.position().subtract(look.x * 4, 0, look.z * 4);
            var som = player.getRandom().nextBoolean()
                    ? Observador.SUSSURRO.get() : SoundEvents.STONE_STEP;
            player.connection.send(new ClientboundSoundPacket(
                    ForgeRegistries.SOUND_EVENTS.getHolder(som).orElseThrow(),
                    SoundSource.AMBIENT, pos.x, pos.y, pos.z, 1.0F, 0.8F,
                    player.getRandom().nextLong()));
        }
    }
}
