package com.observador;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class Historia {
    public static ItemStack carta() {
        return livro("Carta do Doutor", "Dr. Almeida",
                "Se você chegou à vila, escute: tome o remédio quando começar a ouvir coisas.",
                "Não fique muito tempo nas cavernas. Foi lá que tudo começou.");
    }

    public static Component nome(int pagina) {
        String[] textos = {"o nome dele era Elias", "o desabamento foi abandonado",
                "ninguém voltou para olhar", "leve tudo ao altar da capela"};
        return Component.literal("Página " + pagina + ": " + textos[pagina - 1]);
    }

    public static ItemStack diario() {
        return livro("Diário de Elias", "Elias, minerador",
                "Dia 3. Cavamos fundo demais. Ouvimos passos num túnel sem saída.",
                "Dia 9. O Tomé jura que alguém sussurra o nome dele.",
                "Dia 12. Eu vi. Parado. Quando pisquei, estava mais perto.",
                "Dia 13. NÃO TIRE OS OLHOS DELE. A capela talvez ainda esteja de pé.");
    }

    public static ItemStack confissao() {
        return livro("Confissão", "Dr. Almeida",
                "O remédio não cura nada. Ele só faz a gente parar de ouvir.",
                "O Observador era o primeiro mineiro que deixamos para trás no desabamento.",
                "Ele só quer que alguém olhe para ele. Mas ninguém aguenta olhar por muito tempo.");
    }

    private static ItemStack livro(String titulo, String autor, String... paginas) {
        ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString("title", titulo);
        tag.putString("author", autor);
        ListTag lista = new ListTag();
        for (String p : paginas) {
            lista.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(p))));
        }
        tag.put("pages", lista);
        return stack;
    }
}
