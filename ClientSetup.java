package com.observador.client;

import com.observador.WatcherEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.systems.RenderSystem;
import com.observador.Imitador;

import com.observador.Observador;
import com.observador.Rede;
import com.observador.Sanidade;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Observador.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    private static final ResourceLocation CEREBRO =
            new ResourceLocation(Observador.ID, "textures/gui/cerebro_anim.png");
    private static float mostrado;
    private static long ultimo;

    @SubscribeEvent
    public static void hud(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("sanidade", (gui, g, partial, w, h) -> {
            if (Minecraft.getInstance().options.hideGui) return;
            long agora = System.currentTimeMillis();
            float passo = Math.min(1F, (agora - ultimo) / 400F);
            ultimo = agora;
            mostrado += (Rede.sanidadeCliente - mostrado) * passo;
            float f = mostrado / 100F;

            // pulsa mais rápido e treme quanto maior o valor
            double fase = (agora % 100000L) / 1000.0 * (1.5 + f * 9);
            float pulso = mostrado < 1 ? 0F : (float) Math.max(0, Math.sin(fase)) * (0.03F + f * 0.09F);
            float escala = 1.0F + f * 0.5F + pulso;
            float tremor = f > 0.6F ? (float) Math.sin(agora / 23.0) * (f - 0.6F) * 4F : 0F;

            g.pose().pushPose();
            g.pose().translate(30 + tremor, 30, 0);
            g.pose().scale(escala, escala, 1F);
            RenderSystem.enableBlend();
            quadro(g, 0, 1F);                       // cérebro escuro
            quadro(g, 1, Math.min(1F, f * 1.3F));   // ganha cor
            quadro(g, 2, Math.max(0F, (f - 0.3F) * 1.6F) * (0.75F + pulso * 2F)); // veias
            if (f >= 0.9F && agora % 3000 > 250) quadro(g, 3, 1F); // olho
            g.setColor(1F, 1F, 1F, 1F);
            g.pose().popPose();
            g.drawCenteredString(gui.getFont(), Math.round(mostrado) + "%", 30, 56,
                    f >= 0.6F ? 0xFF5555 : 0xFFFFFF);
        });
    }

    private static void quadro(GuiGraphics g, int indice, float alfa) {
        g.setColor(1F, 1F, 1F, Math.min(1F, alfa));
        g.blit(CEREBRO, -16, -16, indice * 32, 0, 32, 32, 128, 32);
    }

    private static final java.util.Set<String> OLHOS =
            java.util.Set.of("vulto", "enforcado", "filho", "noiva", "mineiro", "enfermeira");

    private static final String[] CORPOS = {"sussurrador", "mineiro", "vulto", "enfermeira",
            "enforcado", "filho", "noiva", "augusto"};

    private static ModelLayerLocation camada(String nome) {
        return new ModelLayerLocation(new ResourceLocation(Observador.ID, nome), "main");
    }

    private static <T extends Mob> void humano(EntityRenderersEvent.RegisterRenderers event,
                                               EntityType<T> tipo, String nome, float escala) {
        ResourceLocation tex = new ResourceLocation(Observador.ID, "textures/entity/" + nome + ".png");
        event.registerEntityRenderer(tipo, context -> {
            var desenho = new HumanoidMobRenderer<T, ModeloCorpo<T>>(
                context, new ModeloCorpo<T>(context.bakeLayer(camada(nome)), nome), 0.5F * escala) {
            @Override
            public ResourceLocation getTextureLocation(T entity) {
                return tex;
            }

            @Override
            protected void scale(T entity, com.mojang.blaze3d.vertex.PoseStack pose, float parcial) {
                pose.scale(escala, escala, escala);
            }
        };
            if (OLHOS.contains(nome)) {
                RenderType brilho = RenderType.eyes(new ResourceLocation(Observador.ID,
                        "textures/entity/" + nome + "_olhos.png"));
                desenho.addLayer(new EyesLayer<T, ModeloCorpo<T>>(desenho) {
                    @Override
                    public RenderType renderType() {
                        return brilho;
                    }
                });
            }
            return desenho;
        });
    }

    private static final ModelLayerLocation CORPO =
            new ModelLayerLocation(new ResourceLocation(Observador.ID, "observador"), "main");

    @SubscribeEvent
    public static void camadas(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CORPO, ModeloObservador::criar);
        for (String nome : CORPOS) {
            event.registerLayerDefinition(camada(nome), () -> ModeloCorpo.criar(nome));
        }
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Observador.WATCHER.get(), context -> {
            var desenho = new HumanoidMobRenderer<WatcherEntity, ModeloObservador>(
                    context, new ModeloObservador(context.bakeLayer(CORPO)), 0.5F) {
                @Override
                public ResourceLocation getTextureLocation(WatcherEntity entity) {
                    return new ResourceLocation(Observador.ID, "textures/entity/observador.png");
                }
            };
            desenho.addLayer(new EyesLayer<WatcherEntity, ModeloObservador>(desenho) {
                @Override
                public RenderType renderType() {
                    return RenderType.eyes(new ResourceLocation(Observador.ID, "textures/entity/olhos.png"));
                }
            });
            return desenho;
        });
        humano(event, Observador.SUSSURRADOR.get(), "sussurrador", 1.0F);
        humano(event, Observador.MINEIRO.get(), "mineiro", 1.0F);
        humano(event, Observador.VULTO.get(), "vulto", 1.2F);
        humano(event, Observador.ENFERMEIRA.get(), "enfermeira", 1.0F);
        humano(event, Observador.ENFORCADO.get(), "enforcado", 1.05F);
        humano(event, Observador.FILHO.get(), "filho", 0.55F);
        humano(event, Observador.NOIVA.get(), "noiva", 1.05F);
        humano(event, Observador.AUGUSTO.get(), "augusto", 1.0F);
        event.registerEntityRenderer(Observador.IMITADOR.get(), context ->
                new HumanoidMobRenderer<Imitador, PlayerModel<Imitador>>(
                        context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F) {
                    @Override
                    public ResourceLocation getTextureLocation(Imitador entity) {
                        var conexao = Minecraft.getInstance().getConnection();
                        var info = conexao == null ? null : conexao.getPlayerInfo(entity.copiado());
                        return info != null ? info.getSkinLocation()
                                : DefaultPlayerSkin.getDefaultSkin(entity.copiado());
                    }
                });
    }
}
