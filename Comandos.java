package com.observador;

import com.mojang.brigadier.context.CommandContext;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** /observador achar <tipo>  e  /observador construir <tipo> */
public class Comandos {
    @SubscribeEvent
    public void registrar(RegisterCommandsEvent event) {
        var achar = Commands.literal("achar");
        var construir = Commands.literal("construir");
        for (Estrutura.Tipo tipo : Estrutura.Tipo.values()) {
            String nome = tipo.name().toLowerCase(Locale.ROOT);
            achar.then(Commands.literal(nome).executes(c -> achar(c, tipo)));
            construir.then(Commands.literal(nome).executes(c -> construir(c, tipo)));
        }
        event.getDispatcher().register(Commands.literal("observador")
                .requires(s -> s.hasPermission(2)).then(achar).then(construir));
    }

    public static ChunkPos maisPerto(long semente, BlockPos aqui, Estrutura.Tipo tipo) {
        int rx = Math.floorDiv(aqui.getX() >> 4, Sitios.REGIAO);
        int rz = Math.floorDiv(aqui.getZ() >> 4, Sitios.REGIAO);
        ChunkPos melhor = null;
        double menor = Double.MAX_VALUE;
        for (int x = rx - 15; x <= rx + 15; x++) {
            for (int z = rz - 15; z <= rz + 15; z++) {
                Sitios.Sitio s = Sitios.sitio(semente, x, z);
                if (s.tipo() != tipo) continue;
                double dx = s.chunk().getMinBlockX() - aqui.getX();
                double dz = s.chunk().getMinBlockZ() - aqui.getZ();
                if (dx * dx + dz * dz < menor) {
                    menor = dx * dx + dz * dz;
                    melhor = s.chunk();
                }
            }
        }
        return melhor;
    }

    private static int achar(CommandContext<CommandSourceStack> c, Estrutura.Tipo tipo) {
        BlockPos aqui = BlockPos.containing(c.getSource().getPosition());
        long semente = c.getSource().getLevel().getSeed();
        ChunkPos melhor = maisPerto(semente, aqui, tipo);
        if (melhor == null) return 0;
        int x = melhor.getMinBlockX() + 8;
        int z = melhor.getMinBlockZ() - 3;
        c.getSource().sendSuccess(() -> Component.literal(
                "Procure perto de: /tp @s " + x + " 150 " + z + " (cuidado com a queda)"), false);
        return 1;
    }

    private static int construir(CommandContext<CommandSourceStack> c, Estrutura.Tipo tipo) {
        BlockPos aqui = BlockPos.containing(c.getSource().getPosition());
        var level = c.getSource().getLevel();
        Estrutura.construir(level, aqui.offset(3, 0, 3), tipo, level.getRandom());
        return 1;
    }
}
