package com.observador.client;

import com.observador.Observador;
import com.observador.Rede;
import com.observador.Sanidade;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Visão turva sem shader: névoa clara que pulsa, mais forte nas bordas. */
@Mod.EventBusSubscriber(modid = Observador.ID, value = Dist.CLIENT)
public class Tela {
    @SubscribeEvent
    public static void nevoa(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        int s = Rede.sanidadeCliente;
        if (mc.player != null && System.currentTimeMillis() < Rede.sustoAte) {
            GuiGraphics tela = event.getGuiGraphics();
            int larg = mc.getWindow().getGuiScaledWidth();
            int alt = mc.getWindow().getGuiScaledHeight();
            int lado = alt + 20;
            int treme = (int) (System.currentTimeMillis() / 40 % 3) * 4 - 4;
            tela.fill(0, 0, larg, alt, 0xF0000000);
            tela.blit(new net.minecraft.resources.ResourceLocation(Observador.ID, "textures/gui/rosto.png"),
                    (larg - lado) / 2 + treme, -10, lado, lado, 0F, 0F, 32, 32, 32, 32);
        }
        if (mc.player == null || s < Sanidade.ALTA
                || mc.player.isCreative() || mc.player.isSpectator()) return;

        GuiGraphics g = event.getGuiGraphics();
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        float forca = (s - Sanidade.ALTA) / (float) (100 - Sanidade.ALTA);
        float onda = (float) Math.sin(System.currentTimeMillis() % 100000L / 500.0);

        // véu leve na tela toda
        g.fill(0, 0, w, h, cor((int) (18 + forca * 22 + onda * 10)));

        // bordas mais embaçadas
        int borda = (int) (h * (0.22F + forca * 0.12F + onda * 0.03F));
        int alfa = (int) (90 + forca * 60);
        g.fillGradient(0, 0, w, borda, cor(alfa), cor(0));
        g.fillGradient(0, h - borda, w, h, cor(0), cor(alfa));
        for (int i = 0; i < 12; i++) {
            int x1 = i * borda / 12;
            int x2 = (i + 1) * borda / 12;
            int c = cor(alfa * (12 - i) / 16);
            g.fill(x1, 0, x2, h, c);
            g.fill(w - x2, 0, w - x1, h, c);
        }
    }

    private static int cor(int alfa) {
        return (alfa << 24) | 0x9A9AA8;
    }

    @SubscribeEvent
    public static void sair(ClientPlayerNetworkEvent.LoggingOut event) {
        Rede.sanidadeCliente = 0;
    }
}
