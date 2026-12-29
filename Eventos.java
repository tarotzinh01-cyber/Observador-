package com.observador;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

public class Eventos {
    private static boolean valido(ServerPlayer p) {
        return !p.isCreative() && !p.isSpectator() && p.isAlive()
                && p.serverLevel().getDifficulty() != Difficulty.PEACEFUL;
    }

    @SubscribeEvent
    public void jogador(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)
                || p.tickCount % 20 != 0 || !valido(p)) return;
        // sorteio a cada segundo: ninguém sabe quando vem
        if (p.getRandom().nextInt(Mecanicas.luaDeSangue(p.serverLevel()) ? 8 : 22) != 0) return;
        RandomSource r = p.getRandom();
        int s = Sanidade.get(p);
        if (s >= 20 && r.nextInt(10) == 0) {
            // só esta pessoa consegue ver o Elias
            criar(p, Observador.WATCHER.get(), 10, w -> {
                w.visivelSo(p.getUUID());
                w.markNatural();
            });
            return;
        }
        if (s >= 40 && r.nextInt(9) == 0) {
            Rede.CANAL.send(PacketDistributor.PLAYER.with(() -> p), new Rede.Susto());
            som(p, SoundEvents.ENDERMAN_SCREAM);
            return;
        }
        if (r.nextInt(6) == 0) {
            if (Sanidade.emCaverna(p)) {
                if (r.nextBoolean()) criar(p, Observador.FILHO.get(), 14, e -> {});
                else criar(p, Observador.ENFORCADO.get(), 10, e -> {});
            } else if (p.serverLevel().isNight()) {
                if (r.nextBoolean()) criar(p, Observador.NOIVA.get(), 20, e -> {});
                else criar(p, Observador.ENFERMEIRA.get(), 18, e -> {});
            }
            return;
        }

        if (Sanidade.emCaverna(p) && r.nextInt(3) == 0) {
            if (r.nextBoolean()) criar(p, Observador.MINEIRO.get(), 14, e -> {});
            else if (s >= 30) criar(p, Observador.SUSSURRADOR.get(), 18, e -> {});
            return;
        }
        if (s >= 40 && r.nextInt(8) == 0) {
            imitar(p);
            return;
        }
        if (s < 30) {
            som(p, r.nextBoolean() ? SoundEvents.AMBIENT_CAVE.value() : SoundEvents.GRAVEL_STEP);
        } else if (s < Sanidade.ALTA) {
            switch (r.nextInt(3)) {
                case 0 -> som(p, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR); // batidas
                case 1 -> apagarTochas(p, 3);
                default -> mensagemFalsa(p);
            }
        } else {
            switch (r.nextInt(3)) {
                case 0 -> vulto(p, 24, false);
                case 1 -> {
                    som(p, Observador.SUSSURRO.get());
                    p.displayClientMessage(Component.literal(
                            "§7§o..." + p.getGameProfile().getName() + "..."), true);
                }
                default -> {
                    vulto(p, 2, true);
                    som(p, SoundEvents.ENDERMAN_SCREAM);
                }
            }
        }
    }

    /** Eventos de grupo, raros. */
    @SubscribeEvent
    public void grupo(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % 6000 != 0) return;
        List<ServerPlayer> lista = event.getServer().getPlayerList().getPlayers()
                .stream().filter(Eventos::valido).toList();
        if (lista.size() < 2 || lista.get(0).getRandom().nextFloat() > 0.35F) return;
        ServerPlayer escolhido = lista.get(lista.get(0).getRandom().nextInt(lista.size()));
        if (escolhido.getRandom().nextBoolean()) {
            for (ServerPlayer p : lista) {
                apagarTochas(p, 20);
                som(p, SoundEvents.WITHER_AMBIENT);
            }
        } else {
            // só a pessoa escolhida consegue ver
            criar(escolhido, Observador.WATCHER.get(), 16, w -> {
                w.visivelSo(escolhido.getUUID());
                w.markNatural();
            });
        }
    }

    @SubscribeEvent
    public void morte(LivingDeathEvent event) {
        if (event.getEntity() instanceof WatcherEntity w && w.isChefe()
                && w.level() instanceof ServerLevel level) {
            Finais.DESCANSO.concluir(level);
        }
    }

    /** Cria a entidade num espaço livre atrás do jogador. */
    private static <T extends Assombro> T criar(ServerPlayer p, EntityType<T> tipo, int dist,
                                                 Consumer<T> antes) {
        ServerLevel level = p.serverLevel();
        if (!level.getEntitiesOfClass(Assombro.class, p.getBoundingBox().inflate(48),
                e -> e.getType() == tipo).isEmpty()) return null;
        Vec3 look = p.getViewVector(1.0F);
        Vec3 dir = new Vec3(-look.x, 0, -look.z).normalize();
        for (int tentativa = 0; tentativa < 12; tentativa++) {
            Vec3 d = dir.yRot((p.getRandom().nextFloat() - 0.5F) * 2F)
                    .scale(dist * (1F - tentativa * 0.05F));
            T e = posicionar(level, tipo, BlockPos.containing(p.position().add(d)), antes);
            if (e != null) return e;
        }
        return null;
    }

    private static <T extends Assombro> T posicionar(ServerLevel level, EntityType<T> tipo, BlockPos alvo,
                                                     Consumer<T> antes) {
        for (int dy = 4; dy >= -4; dy--) {
            BlockPos pos = alvo.above(dy);
            if (!level.getBlockState(pos.below()).isSolidRender(level, pos.below())) continue;
            T e = tipo.create(level);
            if (e == null) return null;
            e.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            if (level.noCollision(e) && !level.containsAnyLiquid(e.getBoundingBox())) {
                antes.accept(e);
                level.addFreshEntity(e);
                return e;
            }
        }
        return null;
    }

    private static void vulto(ServerPlayer p, int dist, boolean susto) {
        ServerLevel level = p.serverLevel();
        Vec3 look = p.getViewVector(1.0F);
        Vec3 frente = new Vec3(look.x, 0, look.z).normalize().scale(dist);
        BlockPos pos = BlockPos.containing(p.position().add(frente));
        posicionar(level, Observador.VULTO.get(), pos, v -> {
            v.visivelSo(p.getUUID()); // só este jogador enxerga
            if (susto) v.susto();
        });
    }

    private static void imitar(ServerPlayer p) {
        List<ServerPlayer> outros = p.server.getPlayerList().getPlayers()
                .stream().filter(o -> o != p).toList();
        ServerPlayer copia = outros.isEmpty() ? p : outros.get(p.getRandom().nextInt(outros.size()));
        criar(p, Observador.IMITADOR.get(), 14, i -> i.copiar(copia));
    }

    private static void mensagemFalsa(ServerPlayer p) {
        for (ServerPlayer o : p.server.getPlayerList().getPlayers()) {
            if (o == p) continue;
            String[] frases = {"vem aqui rapidinho", "você viu isso?", "tô atrás de você", "quem apagou a luz?"};
            p.sendSystemMessage(Component.literal("<" + o.getGameProfile().getName() + "> "
                    + frases[p.getRandom().nextInt(frases.length)]));
            return;
        }
        som(p, SoundEvents.WOODEN_DOOR_OPEN);
    }

    private static void apagarTochas(ServerPlayer p, int maximo) {
        ServerLevel level = p.serverLevel();
        BlockPos c = p.blockPosition();
        int n = 0;
        for (BlockPos pos : BlockPos.betweenClosed(c.offset(-8, -3, -8), c.offset(8, 3, 8))) {
            var e = level.getBlockState(pos);
            if (n < maximo && (e.is(Blocks.TORCH) || e.is(Blocks.WALL_TORCH))) {
                level.destroyBlock(pos.immutable(), true);
                n++;
            }
        }
    }

    private static void som(ServerPlayer p, SoundEvent som) {
        Vec3 look = p.getViewVector(1.0F);
        Vec3 pos = p.position().subtract(look.x * 3, 0, look.z * 3);
        p.connection.send(new ClientboundSoundPacket(
                ForgeRegistries.SOUND_EVENTS.getHolder(som).orElseThrow(), SoundSource.AMBIENT,
                pos.x, pos.y, pos.z, 1.0F, 0.8F, p.getRandom().nextLong()));
    }
}
