package com.observador;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Rede {
    public static final SimpleChannel CANAL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Observador.ID, "rede"), () -> "1", "1"::equals, "1"::equals);

    /** Valor recebido pelo cliente. */
    public static volatile int sanidadeCliente;

    public record Pacote(int valor) {}

    public record Susto() {}

    /** Momento (ms) até o qual o rosto fica na tela do cliente. */
    public static volatile long sustoAte;

    public static void registrar() {
        CANAL.registerMessage(1, Susto.class, (p, buf) -> {}, buf -> new Susto(), (p, ctx) -> {
            ctx.get().enqueueWork(() -> sustoAte = System.currentTimeMillis() + 600);
            ctx.get().setPacketHandled(true);
        });
        CANAL.registerMessage(0, Pacote.class,
                (p, buf) -> buf.writeVarInt(p.valor()),
                buf -> new Pacote(buf.readVarInt()),
                (p, ctx) -> {
                    ctx.get().enqueueWork(() -> sanidadeCliente = p.valor());
                    ctx.get().setPacketHandled(true);
                });
    }
}
