package com.observador;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Altar da capela: o item na mão decide o final. */
public class Final {
    @SubscribeEvent
    public void altar(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer p)
                || !(event.getLevel() instanceof ServerLevel level)
                || event.getHand() != InteractionHand.MAIN_HAND
                || !level.getBlockState(event.getPos()).is(Blocks.CRYING_OBSIDIAN)) return;
        event.setCanceled(true);
        ItemStack mao = p.getMainHandItem();

        if (mao.is(Items.TNT)) {
            usar(level, mao, Finais.FUGA);
        } else if (mao.is(Observador.CONTRATO.get())) {
            if (level.getEntitiesOfClass(Augusto.class, p.getBoundingBox().inflate(12)).isEmpty()) {
                aviso(p, "Augusto precisa estar aqui.");
            } else usar(level, mao, Finais.JUSTICA);
        } else if (mao.is(Observador.OURO_AUGUSTO.get())) {
            usar(level, mao, Finais.CUMPLICIDADE);
        } else if (mao.is(Observador.PRONTUARIO.get())) {
            if (p.getInventory().countItem(Observador.REMEDIO.get()) < 5) {
                aviso(p, "Faltam 5 remédios.");
            } else {
                p.getInventory().clearOrCountMatchingItems(s -> s.is(Observador.REMEDIO.get()), 5,
                        p.inventoryMenu.getCraftSlots());
                usar(level, mao, Finais.CURA);
            }
        } else if (mao.is(Observador.REMEDIO.get()) && Sanidade.get(p) == 0) {
            usar(level, mao, Finais.ESQUECIMENTO);
        } else if (mao.is(Observador.ALIANCA.get())) {
            usar(level, mao, Finais.ALIANCA);
        } else if (mao.is(Observador.BRINQUEDO.get())) {
            usar(level, mao, Finais.INFANCIA);
        } else if (mao.isEmpty() && Sanidade.get(p) >= 100) {
            Finais.LOUCURA.concluir(level);
        } else {
            chefe(level, p, event);
        }
    }

    private static void usar(ServerLevel level, ItemStack mao, Finais fim) {
        mao.shrink(1);
        fim.concluir(level);
    }

    private static void aviso(ServerPlayer p, String texto) {
        p.displayClientMessage(Component.literal(texto), true);
    }

    private static void chefe(ServerLevel level, ServerPlayer p, PlayerInteractEvent.RightClickBlock event) {
        List<Item> paginas = List.of(Observador.PAGINA_1.get(), Observador.PAGINA_2.get(),
                Observador.PAGINA_3.get(), Observador.PAGINA_4.get());
        long tem = paginas.stream().filter(i -> p.getInventory().countItem(i) > 0).count();
        if (tem < 4) {
            aviso(p, "Faltam páginas: " + tem + "/4");
            return;
        }
        if (!level.getEntitiesOfClass(WatcherEntity.class, p.getBoundingBox().inflate(64),
                WatcherEntity::isChefe).isEmpty()) return;
        WatcherEntity chefe = Observador.WATCHER.get().create(level);
        if (chefe == null) return;
        chefe.moveTo(event.getPos().getX() + 0.5, event.getPos().getY(), event.getPos().getZ() - 4.5, 180, 0);
        chefe.tornarChefe();
        if (!level.addFreshEntity(chefe)) return;
        for (Item i : paginas) {
            p.getInventory().clearOrCountMatchingItems(s -> s.is(i), 1, p.inventoryMenu.getCraftSlots());
        }
        level.playSound(null, event.getPos(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 0.7F);
    }
}
