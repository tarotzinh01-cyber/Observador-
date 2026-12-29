package com.observador;

import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/** Agachado: troca o lugar. Em pé: diz onde ele fica. */
public class RadioItem extends Item {
    public RadioItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            int n = stack.getOrCreateTag().getInt("lugar");
            Estrutura.Tipo[] tipos = Estrutura.Tipo.values();
            if (p.isCrouching()) {
                n = (n + 1) % tipos.length;
                stack.getOrCreateTag().putInt("lugar", n);
            }
            String nome = tipos[n].name().toLowerCase(Locale.ROOT).replace('_', ' ');
            ChunkPos c = Comandos.maisPerto(p.serverLevel().getSeed(), p.blockPosition(), tipos[n]);
            String texto = "Rádio: " + nome;
            if (!p.isCrouching() && c != null) {
                texto += " em X " + (c.getMinBlockX() + 8) + ", Z " + (c.getMinBlockZ() + 8);
            }
            p.displayClientMessage(Component.literal(texto), false);
            p.playNotifySound(SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 1F, 0.5F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.literal("Botão direito: onde fica. Agachado: troca o lugar."));
    }
}
