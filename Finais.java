package com.observador;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Os 10 finais. */
public enum Finais {
    DESCANSO("Descanso", "Elias foi derrotado e finalmente dorme."),
    PERDAO("Perdão", "Vocês olharam para ele até ele ir em paz."),
    LOUCURA("Loucura", "Alguém precisa ficar olhando. Agora é você."),
    FUGA("Fuga", "O túnel foi selado. Os sussurros continuam."),
    JUSTICA("Justiça", "Augusto ficou frente a frente com quem abandonou."),
    CUMPLICIDADE("Cumplicidade", "O ouro é seu. O segredo também."),
    CURA("Cura", "O remédio certo existia. Ninguém tinha tentado."),
    ESQUECIMENTO("Esquecimento", "Você já não lembra quem era Elias."),
    ALIANCA("Aliança", "A noiva parou de esperar."),
    INFANCIA("Infância", "As crianças da mina voltaram para casa.");

    public final String titulo;
    public final String texto;

    Finais(String titulo, String texto) {
        this.titulo = titulo;
        this.texto = texto;
    }

    public void concluir(ServerLevel level) {
        List<ServerPlayer> todos = level.getServer().getPlayerList().getPlayers();
        for (ServerPlayer p : todos) {
            CompoundTag raiz = p.getPersistentData();
            CompoundTag dados = raiz.getCompound(Player.PERSISTED_NBT_TAG);
            dados.putBoolean("observador_final_" + name(), true);
            raiz.put(Player.PERSISTED_NBT_TAG, dados);
            int vistos = 0;
            for (Finais f : values()) {
                if (dados.getBoolean("observador_final_" + f.name())) vistos++;
            }
            p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("§6Final: " + titulo)));
            p.sendSystemMessage(Component.literal("§6" + texto + " §7(" + vistos + "/10 finais)"));
            Sanidade.somar(p, this == LOUCURA ? 100 : -100);
            ItemStack premio = new ItemStack(Items.DIAMOND, 5);
            if (!p.getInventory().add(premio)) p.drop(premio, false);
            p.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 1F, 0.7F);
        }
    }
}
