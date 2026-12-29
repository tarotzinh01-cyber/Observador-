package com.observador;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Esconder-se, companhia e lua de sangue. */
public class Mecanicas {
    public static boolean escondido(ServerPlayer p) {
        return p.isCrouching() && p.getPersistentData().getInt("observador_parado") >= 60;
    }

    public static boolean luaDeSangue(ServerLevel level) {
        return level.isNight() && (level.getDayTime() / 24000L) % 8 == 7;
    }

    @SubscribeEvent
    public void jogador(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)) return;
        CompoundTag d = p.getPersistentData();

        // agachado e parado por 3 s: as criaturas perdem você
        double dx = p.getX() - d.getDouble("observador_x");
        double dz = p.getZ() - d.getDouble("observador_z");
        d.putDouble("observador_x", p.getX());
        d.putDouble("observador_z", p.getZ());
        int parado = p.isCrouching() && dx * dx + dz * dz < 0.0004 ? d.getInt("observador_parado") + 1 : 0;
        d.putInt("observador_parado", parado);
        if (parado == 60) p.displayClientMessage(Component.literal("§7Você prende a respiração..."), true);

        // amigos por perto acalmam
        if (p.tickCount % 80 == 0 && Sanidade.get(p) > 0 && p.serverLevel().players().stream()
                .anyMatch(o -> o != p && !o.isSpectator() && o.distanceTo(p) < 8)) {
            Sanidade.somar(p, -1);
        }
    }

    @SubscribeEvent
    public void mundo(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level
                && level.dimension() == Level.OVERWORLD && level.getDayTime() % 24000L == 13000L
                && (level.getDayTime() / 24000L) % 8 == 7) {
            for (ServerPlayer p : level.players()) {
                p.sendSystemMessage(Component.literal("§4A lua está vermelha. Não saiam sozinhos."));
            }
        }
    }
}
