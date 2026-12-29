package com.observador;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Desenha as construções. */
public class Estrutura extends Feature<NoneFeatureConfiguration> {
    public enum Tipo { HOSPITAL, VILA, CAPELA, MINA, CABANA, MANSAO, ESCOLA, CEMITERIO, FAROL,
        TORRE_RADIO, POCO, DELEGACIA, NECROTERIO, ACAMPAMENTO, CELEIRO, ESTACAO, TUMULO }

    private final Tipo tipo;

    public Estrutura(boolean capela) {
        this(capela ? Tipo.CAPELA : Tipo.CABANA);
    }

    private Estrutura(Tipo tipo) {
        super(NoneFeatureConfiguration.CODEC);
        this.tipo = tipo;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        return construir(ctx.level(), ctx.origin(), tipo, ctx.random());
    }

    /** "canto" é o canto noroeste; a altura é calculada pelo terreno. */
    public static boolean construir(WorldGenLevel level, BlockPos canto, Tipo tipo, RandomSource r) {
        int x = canto.getX();
        int z = canto.getZ();
        BlockPos chao = chao(level, x + 8, z + 8);
        if (!level.getBlockState(chao).getFluidState().isEmpty()) return false;
        BlockPos o = new BlockPos(x, chao.getY(), z);
        switch (tipo) {
            case HOSPITAL -> hospital(level, o, r);
            case VILA -> vila(level, o, r);
            case CAPELA -> capela(level, o, r);
            case MINA -> mina(level, o, r);
            case CABANA -> cabana(level, o, r);
            case MANSAO -> mansao(level, o, r);
            case ESCOLA -> escola(level, o, r);
            case CEMITERIO -> cemiterio(level, o, r);
            case FAROL -> farol(level, o, r);
            case TORRE_RADIO -> torreRadio(level, o, r);
            case POCO -> poco(level, o, r);
            case DELEGACIA -> delegacia(level, o, r);
            case NECROTERIO -> necroterio(level, o, r);
            case ACAMPAMENTO -> acampamento(level, o, r);
            case CELEIRO -> celeiro(level, o, r);
            case ESTACAO -> estacao(level, o, r);
            case TUMULO -> tumulo(level, o, r);
        }
        return true;
    }

    private static BlockPos chao(WorldGenLevel level, int x, int z) {
        BlockPos p = new BlockPos(x, level.getHeight(level instanceof net.minecraft.server.level.ServerLevel
                ? Heightmap.Types.WORLD_SURFACE : Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1, z);
        while (p.getY() > level.getMinBuildHeight() + 1) {
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && !s.is(BlockTags.LEAVES) && !s.is(BlockTags.LOGS)
                    && !(s.canBeReplaced() && s.getFluidState().isEmpty())) break;
            p = p.below();
        }
        return p;
    }

    private static void set(WorldGenLevel level, BlockPos p, Block b) {
        level.setBlock(p, b.defaultBlockState(), 2);
    }

    private static void cubo(WorldGenLevel level, BlockPos o, int x1, int y1, int z1,
                             int x2, int y2, int z2, Block b) {
        for (int x = x1; x <= x2; x++)
            for (int y = y1; y <= y2; y++)
                for (int z = z1; z <= z2; z++) set(level, o.offset(x, y, z), b);
    }

    /** Sala com alicerce, piso, paredes, janelas, telhado e porta ao norte. */
    private static void sala(WorldGenLevel level, BlockPos o, int larg, int prof, int alt, Block parede,
                             Block rachada, Block coluna, Block piso, Block teto, Block vidro, RandomSource r) {
        cubo(level, o, 0, -4, 0, larg - 1, -1, prof - 1, Blocks.COBBLESTONE);
        cubo(level, o, 0, 0, 0, larg - 1, 0, prof - 1, piso);
        cubo(level, o, 0, 1, 0, larg - 1, alt + 4, prof - 1, Blocks.AIR);
        for (int x = 0; x < larg; x++) {
            for (int z = 0; z < prof; z++) {
                boolean bx = x == 0 || x == larg - 1;
                boolean bz = z == 0 || z == prof - 1;
                if (bx || bz) {
                    boolean pilar = (bx && bz) || (bz && x % 5 == 0) || (bx && z % 5 == 0);
                    for (int y = 1; y <= alt; y++) {
                        boolean janela = !pilar && (y == 2 || y == 3) && (x + z) % 3 == 0;
                        Block b = pilar ? coluna : janela ? vidro : r.nextInt(5) == 0 ? rachada : parede;
                        if (janela && r.nextInt(4) == 0) b = Blocks.AIR;
                        set(level, o.offset(x, y, z), b);
                    }
                }
                if (r.nextInt(14) != 0) set(level, o.offset(x, alt + 1, z), teto);
                if (bx || bz) set(level, o.offset(x, alt + 2, z), teto);
            }
        }
        porta(level, o.offset(larg / 2, 1, 0));
    }

    private static void porta(WorldGenLevel level, BlockPos p) {
        BlockState porta = Blocks.DARK_OAK_DOOR.defaultBlockState();
        level.setBlock(p, porta, 2);
        level.setBlock(p.above(), porta.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
    }

    private static void cama(WorldGenLevel level, BlockPos pe) {
        BlockState cama = Blocks.WHITE_BED.defaultBlockState()
                .setValue(BedBlock.FACING, net.minecraft.core.Direction.SOUTH);
        level.setBlock(pe, cama, 2);
        level.setBlock(pe.south(), cama.setValue(BedBlock.PART, BedPart.HEAD), 2);
    }

    private static void lampada(WorldGenLevel level, BlockPos p) {
        level.setBlock(p, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), 2);
    }

    private static void bau(WorldGenLevel level, BlockPos p, ItemStack... itens) {
        set(level, p, Blocks.CHEST);
        if (level.getBlockEntity(p) instanceof ChestBlockEntity c) {
            for (int i = 0; i < itens.length; i++) c.setItem(10 + i * 2, itens[i]);
        }
    }

    private static void hospital(WorldGenLevel level, BlockPos o, RandomSource r) {
        sala(level, o, 25, 19, 5, Blocks.WHITE_CONCRETE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.STONE_BRICKS,
                Blocks.SMOOTH_STONE, Blocks.STONE_BRICKS, Blocks.GLASS, r);
        // corredor central e quartos
        for (int z = 6; z <= 17; z++) {
            cubo(level, o, 9, 1, z, 9, 5, z, Blocks.WHITE_CONCRETE);
            cubo(level, o, 15, 1, z, 15, 5, z, Blocks.WHITE_CONCRETE);
        }
        for (int z : new int[] {8, 14}) {
            cubo(level, o, 9, 1, z, 9, 2, z, Blocks.AIR);
            cubo(level, o, 15, 1, z, 15, 2, z, Blocks.AIR);
        }
        cubo(level, o, 1, 1, 11, 8, 5, 11, Blocks.WHITE_CONCRETE);
        cubo(level, o, 16, 1, 11, 23, 5, 11, Blocks.WHITE_CONCRETE);
        for (int x : new int[] {2, 5, 18, 21}) {
            cama(level, o.offset(x, 1, 8));
            cama(level, o.offset(x, 1, 14));
            set(level, o.offset(x + 1, 1, 9), Blocks.CAULDRON);
        }
        // recepção
        cubo(level, o, 8, 1, 4, 10, 1, 4, Blocks.SMOOTH_QUARTZ);
        set(level, o.offset(9, 2, 4), Blocks.CANDLE);
        cubo(level, o, 1, 1, 1, 1, 3, 4, Blocks.BOOKSHELF);
        set(level, o.offset(22, 1, 2), Blocks.BREWING_STAND);
        for (int x : new int[] {4, 12, 20}) {
            lampada(level, o.offset(x, 5, 4));
            lampada(level, o.offset(x, 5, 13));
        }
        for (int i = 0; i < 25; i++) {
            set(level, o.offset(1 + r.nextInt(23), 4 + r.nextInt(2), 1 + r.nextInt(17)), Blocks.COBWEB);
        }
        habitar(level, o.offset(12, 1, 9), Observador.ENFERMEIRA.get());
        // cruz vermelha acima da entrada
        cubo(level, o, 12, 6, 0, 12, 10, 0, Blocks.RED_CONCRETE);
        cubo(level, o, 10, 8, 0, 14, 8, 0, Blocks.RED_CONCRETE);
        bau(level, o.offset(12, 1, 17), new ItemStack(Observador.PAGINA_1.get()).setHoverName(Historia.nome(1)),
                new ItemStack(Observador.REMEDIO.get(), 4), Historia.confissao());
    }

    private static void casa(WorldGenLevel level, BlockPos o, RandomSource r) {
        sala(level, o, 9, 8, 4, Blocks.SPRUCE_PLANKS, Blocks.OAK_PLANKS, Blocks.STRIPPED_SPRUCE_LOG,
                Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.GLASS, r);
        cubo(level, o, 1, 6, 1, 7, 6, 6, Blocks.DARK_OAK_PLANKS);
        cama(level, o.offset(1, 1, 4));
        set(level, o.offset(7, 1, 6), Blocks.CRAFTING_TABLE);
        set(level, o.offset(6, 1, 6), Blocks.FURNACE);
        set(level, o.offset(7, 1, 2), Blocks.BOOKSHELF);
        set(level, o.offset(6, 3, 1), Blocks.COBWEB);
        lampada(level, o.offset(4, 4, 4));
    }

    private static void vila(WorldGenLevel level, BlockPos o, RandomSource r) {
        casa(level, o, r);
        casa(level, o.offset(18, 0, 0), r);
        casa(level, o.offset(9, 0, 18), r);
        // praça com poço
        cubo(level, o, 0, -2, 9, 26, -1, 16, Blocks.DIRT);
        cubo(level, o, 0, 0, 9, 26, 0, 16, Blocks.GRAVEL);
        cubo(level, o, 0, 1, 9, 26, 5, 16, Blocks.AIR);
        cubo(level, o, 11, 1, 11, 15, 1, 15, Blocks.MOSSY_COBBLESTONE);
        cubo(level, o, 12, 1, 12, 14, 1, 14, Blocks.WATER);
        for (int x : new int[] {11, 15}) cubo(level, o, x, 2, 11, x, 3, 11, Blocks.SPRUCE_LOG);
        cubo(level, o, 11, 4, 11, 15, 4, 11, Blocks.SPRUCE_PLANKS);
        for (int x : new int[] {3, 22}) {
            cubo(level, o, x, 1, 12, x, 3, 12, Blocks.SPRUCE_LOG);
            set(level, o.offset(x, 4, 12), Blocks.SOUL_LANTERN);
        }
        bau(level, o.offset(22, 1, 6), new ItemStack(Observador.PAGINA_2.get()).setHoverName(Historia.nome(2)),
                new ItemStack(Observador.REMEDIO.get(), 2), Historia.carta());
    }

    private static void capela(WorldGenLevel level, BlockPos o, RandomSource r) {
        sala(level, o, 13, 21, 8, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.DEEPSLATE_BRICKS,
                Blocks.POLISHED_ANDESITE, Blocks.DEEPSLATE_TILES, Blocks.RED_STAINED_GLASS, r);
        // torre
        cubo(level, o, 4, 10, 0, 8, 17, 4, Blocks.STONE_BRICKS);
        cubo(level, o, 5, 10, 1, 7, 16, 3, Blocks.AIR);
        cubo(level, o, 5, 14, 0, 7, 15, 0, Blocks.AIR);
        set(level, o.offset(6, 16, 2), Blocks.BELL);
        cubo(level, o, 5, 18, 1, 7, 18, 3, Blocks.DEEPSLATE_TILES);
        cubo(level, o, 6, 19, 2, 6, 21, 2, Blocks.DEEPSLATE_TILES);
        // bancos
        for (int z = 4; z <= 13; z += 3) {
            cubo(level, o, 2, 1, z, 4, 1, z, Blocks.DARK_OAK_SLAB);
            cubo(level, o, 8, 1, z, 10, 1, z, Blocks.DARK_OAK_SLAB);
        }
        cubo(level, o, 6, 0, 1, 6, 0, 16, Blocks.RED_WOOL);
        // altar do final
        cubo(level, o, 4, 1, 17, 8, 1, 19, Blocks.POLISHED_DEEPSLATE);
        set(level, o.offset(6, 2, 18), Blocks.CRYING_OBSIDIAN);
        set(level, o.offset(4, 2, 18), Blocks.CANDLE);
        set(level, o.offset(8, 2, 18), Blocks.CANDLE);
        for (int z : new int[] {5, 12}) {
            lampada(level, o.offset(3, 8, z));
            lampada(level, o.offset(9, 8, z));
        }
        // cemitério ao lado
        for (int x = 15; x <= 21; x += 3) {
            for (int z = 3; z <= 15; z += 4) {
                BlockPos g = chao(level, o.getX() + x, o.getZ() + z);
                set(level, g.above(), Blocks.MOSSY_COBBLESTONE_WALL);
                set(level, g.south(), Blocks.COARSE_DIRT);
            }
        }
        bau(level, o.offset(2, 1, 19), Historia.confissao(), new ItemStack(Observador.REMEDIO.get(), 2));
    }

    private static void mina(WorldGenLevel level, BlockPos o, RandomSource r) {
        // entrada de madeira
        cubo(level, o, 4, 0, 0, 10, 0, 6, Blocks.COARSE_DIRT);
        cubo(level, o, 4, 1, 0, 10, 6, 6, Blocks.AIR);
        for (int x : new int[] {5, 9}) cubo(level, o, x, 1, 3, x, 4, 3, Blocks.SPRUCE_LOG);
        cubo(level, o, 5, 5, 3, 9, 5, 3, Blocks.SPRUCE_LOG);
        set(level, o.offset(4, 1, 2), Blocks.BARREL);
        // escada descendo
        int fundo = 0;
        for (int i = 0; i < 18 && o.getY() - i > level.getMinBuildHeight() + 8; i++) {
            int z = 4 + i;
            fundo = -i;
            cubo(level, o, 5, -i - 1, z, 9, -i + 4, z, Blocks.STONE);
            cubo(level, o, 6, -i, z, 8, -i + 3, z, Blocks.AIR);
            if (i % 5 == 2) moldura(level, o.offset(0, -i, z));
        }
        // galeria no fundo, com trilhos
        for (int z = 22; z <= 29; z++) {
            cubo(level, o, 1, fundo - 1, z, 15, fundo + 4, z, Blocks.STONE);
            cubo(level, o, 2, fundo, z, 14, fundo + 3, z, Blocks.AIR);
        }
        for (int z = 22; z <= 28; z++) set(level, o.offset(7, fundo, z), Blocks.RAIL);
        moldura(level, o.offset(0, fundo, 23));
        moldura(level, o.offset(0, fundo, 27));
        for (int i = 0; i < 14; i++) {
            set(level, o.offset(2 + r.nextInt(13), fundo + 2 + r.nextInt(2), 22 + r.nextInt(8)), Blocks.COBWEB);
        }
        for (int i = 0; i < 8; i++) {
            set(level, o.offset(2 + r.nextInt(13), fundo - 1, 22 + r.nextInt(8)), Blocks.IRON_ORE);
        }
        set(level, o.offset(3, fundo, 28), Blocks.SKELETON_SKULL);
        bau(level, o.offset(13, fundo, 28), new ItemStack(Observador.PAGINA_3.get()).setHoverName(Historia.nome(3)),
                new ItemStack(Observador.REMEDIO.get(), 2), Historia.diario());
    }

    private static void moldura(WorldGenLevel level, BlockPos p) {
        cubo(level, p, 6, 0, 0, 6, 3, 0, Blocks.SPRUCE_LOG);
        cubo(level, p, 8, 0, 0, 8, 3, 0, Blocks.SPRUCE_LOG);
        set(level, p.offset(7, 3, 0), Blocks.SPRUCE_PLANKS);
    }

    private static void cabana(WorldGenLevel level, BlockPos o, RandomSource r) {
        casa(level, o.offset(3, 0, 3), r);
        set(level, o.offset(10, 1, 8), Blocks.BREWING_STAND);
        bau(level, o.offset(8, 1, 9), new ItemStack(Observador.PAGINA_4.get()).setHoverName(Historia.nome(4)),
                Historia.diario(), new ItemStack(Observador.REMEDIO.get(), 2));
    }

    private static void telhado(WorldGenLevel level, BlockPos o, int larg, int prof, int y, Block b) {
        for (int i = 0; i <= larg / 2; i++) {
            cubo(level, o, i, y + i, 0, i, y + i, prof - 1, b);
            cubo(level, o, larg - 1 - i, y + i, 0, larg - 1 - i, y + i, prof - 1, b);
        }
    }

    private static <T extends Assombro> void habitar(WorldGenLevel level, BlockPos p,
                                                     net.minecraft.world.entity.EntityType<T> tipo) {
        T e = tipo.create(level.getLevel());
        if (e == null) return;
        e.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0);
        e.setPersistenceRequired();
        level.addFreshEntity(e);
    }

    private static void terreno(WorldGenLevel level, BlockPos o, int larg, int prof, Block piso) {
        cubo(level, o, 0, -4, 0, larg - 1, -1, prof - 1, Blocks.DIRT);
        cubo(level, o, 0, 0, 0, larg - 1, 0, prof - 1, piso);
        cubo(level, o, 0, 1, 0, larg - 1, 8, prof - 1, Blocks.AIR);
    }

    private static ItemStack remedios(int n) {
        return new ItemStack(Observador.REMEDIO.get(), n);
    }

    private static void mansao(WorldGenLevel level, BlockPos o, RandomSource r) {
        sala(level, o, 19, 15, 8, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_DARK_OAK_LOG,
                Blocks.POLISHED_DIORITE, Blocks.DARK_OAK_PLANKS, Blocks.GLASS, r);
        telhado(level, o, 19, 15, 10, Blocks.DEEPSLATE_TILES);
        cubo(level, o, 1, 5, 1, 17, 5, 13, Blocks.SPRUCE_PLANKS);
        cubo(level, o, 8, 1, 2, 10, 1, 11, Blocks.RED_CARPET);
        cubo(level, o, 1, 1, 13, 6, 3, 13, Blocks.BOOKSHELF);
        cubo(level, o, 12, 1, 9, 15, 1, 10, Blocks.DARK_OAK_SLAB);
        lampada(level, o.offset(5, 4, 7));
        lampada(level, o.offset(13, 4, 7));
        bau(level, o.offset(16, 1, 13), new ItemStack(Observador.CONTRATO.get()),
                new ItemStack(Observador.OURO_AUGUSTO.get()), remedios(2));
        habitar(level, o.offset(9, 1, 11), Observador.AUGUSTO.get());
    }

    private static void escola(WorldGenLevel level, BlockPos o, RandomSource r) {
        sala(level, o, 17, 13, 5, Blocks.BRICKS, Blocks.GRANITE, Blocks.STRIPPED_OAK_LOG,
                Blocks.OAK_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.GLASS, r);
        telhado(level, o, 17, 13, 7, Blocks.DARK_OAK_PLANKS);
        for (int x = 3; x <= 12; x += 3) {
            for (int z = 3; z <= 7; z += 2) set(level, o.offset(x, 1, z), Blocks.OAK_SLAB);
        }
        cubo(level, o, 5, 2, 11, 11, 3, 11, Blocks.BLACK_CONCRETE);
        lampada(level, o.offset(8, 5, 6));
        bau(level, o.offset(14, 1, 10), new ItemStack(Observador.BRINQUEDO.get()), remedios(1));
        habitar(level, o.offset(3, 1, 10), Observador.FILHO.get());
    }

    private static void cemiterio(WorldGenLevel level, BlockPos o, RandomSource r) {
        terreno(level, o, 19, 19, Blocks.COARSE_DIRT);
        for (int i = 0; i < 19; i++) {
            if (i == 9) continue;
            for (BlockPos p : new BlockPos[] {o.offset(i, 1, 0), o.offset(i, 1, 18),
                    o.offset(0, 1, i), o.offset(18, 1, i)}) set(level, p, Blocks.COBBLESTONE_WALL);
        }
        for (int x = 3; x <= 15; x += 3) {
            for (int z = 4; z <= 13; z += 3) {
                set(level, o.offset(x, 1, z), r.nextBoolean() ? Blocks.STONE_BRICK_WALL : Blocks.MOSSY_COBBLESTONE_WALL);
                set(level, o.offset(x, 0, z + 1), Blocks.PODZOL);
            }
        }
        cubo(level, o, 3, 1, 16, 3, 4, 16, Blocks.DARK_OAK_LOG);
        set(level, o.offset(9, 1, 16), Blocks.SOUL_LANTERN);
        bau(level, o.offset(14, 1, 16), new ItemStack(Observador.ALIANCA.get()), remedios(1));
        habitar(level, o.offset(9, 1, 14), Observador.NOIVA.get());
    }

    private static void farol(WorldGenLevel level, BlockPos o, RandomSource r) {
        terreno(level, o, 11, 11, Blocks.STONE);
        for (int y = 1; y <= 22; y++) {
            Block b = (y / 4) % 2 == 0 ? Blocks.WHITE_CONCRETE : Blocks.RED_CONCRETE;
            cubo(level, o, 2, y, 2, 8, y, 8, b);
            cubo(level, o, 3, y, 3, 7, y, 7, Blocks.AIR);
        }
        cubo(level, o, 5, 1, 2, 5, 2, 2, Blocks.AIR);
        cubo(level, o, 1, 23, 1, 9, 23, 9, Blocks.STONE_BRICKS);
        set(level, o.offset(5, 24, 5), Blocks.SEA_LANTERN);
        bau(level, o.offset(5, 1, 7), Historia.carta(), remedios(3));
    }

    private static void torreRadio(WorldGenLevel level, BlockPos o, RandomSource r) {
        casa(level, o, r);
        for (int y = 1; y <= 24; y++) {
            set(level, o.offset(13, y, 3), Blocks.IRON_BLOCK);
            if (y % 6 == 0) cubo(level, o, 11, y, 3, 15, y, 3, Blocks.IRON_BLOCK);
        }
        set(level, o.offset(13, 25, 3), Blocks.REDSTONE_BLOCK);
        set(level, o.offset(3, 1, 6), Blocks.JUKEBOX);
        bau(level, o.offset(4, 1, 6), new ItemStack(Observador.RADIO.get()), Historia.carta());
    }

    private static void poco(WorldGenLevel level, BlockPos o, RandomSource r) {
        terreno(level, o, 11, 11, Blocks.GRAVEL);
        for (int y = -16; y <= 1; y++) {
            cubo(level, o, 3, y, 3, 7, y, 7, Blocks.MOSSY_STONE_BRICKS);
            cubo(level, o, 4, y, 4, 6, y, 6, Blocks.AIR);
        }
        cubo(level, o, 4, -16, 4, 6, -16, 6, Blocks.WATER);
        cubo(level, o, 3, 2, 3, 3, 4, 3, Blocks.SPRUCE_LOG);
        cubo(level, o, 7, 2, 7, 7, 4, 7, Blocks.SPRUCE_LOG);
        bau(level, o.offset(8, 1, 8), Historia.diario(), remedios(1));
    }

    private static void delegacia(WorldGenLevel level, BlockPos o, RandomSource r) {
        sala(level, o, 15, 11, 5, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.POLISHED_ANDESITE,
                Blocks.SMOOTH_STONE, Blocks.STONE_BRICKS, Blocks.GLASS, r);
        cubo(level, o, 1, 1, 6, 13, 4, 6, Blocks.IRON_BARS);
        cubo(level, o, 7, 1, 6, 7, 2, 6, Blocks.AIR);
        cubo(level, o, 3, 1, 3, 5, 1, 3, Blocks.DARK_OAK_PLANKS);
        set(level, o.offset(11, 1, 8), Blocks.SKELETON_SKULL);
        lampada(level, o.offset(7, 5, 3));
        bau(level, o.offset(2, 1, 8), Historia.confissao(), remedios(2));
    }

    private static void necroterio(WorldGenLevel level, BlockPos o, RandomSource r) {
        sala(level, o, 13, 13, 4, Blocks.WHITE_CONCRETE, Blocks.DIORITE, Blocks.POLISHED_DIORITE,
                Blocks.SMOOTH_QUARTZ, Blocks.SMOOTH_STONE, Blocks.GLASS, r);
        for (int z = 3; z <= 9; z += 3) {
            cubo(level, o, 2, 1, z, 4, 1, z, Blocks.IRON_BLOCK);
            cubo(level, o, 8, 1, z, 10, 1, z, Blocks.IRON_BLOCK);
        }
        lampada(level, o.offset(6, 4, 6));
        bau(level, o.offset(6, 1, 11), new ItemStack(Observador.PRONTUARIO.get()), remedios(3));
        habitar(level, o.offset(6, 1, 8), Observador.ENFERMEIRA.get());
    }

    private static void acampamento(WorldGenLevel level, BlockPos o, RandomSource r) {
        terreno(level, o, 15, 15, Blocks.PODZOL);
        for (int x : new int[] {1, 9}) {
            for (int i = 0; i <= 2; i++) {
                cubo(level, o, x + i, 1 + i, 2, x + i, 1 + i, 6, Blocks.GREEN_WOOL);
                cubo(level, o, x + 4 - i, 1 + i, 2, x + 4 - i, 1 + i, 6, Blocks.GREEN_WOOL);
            }
        }
        set(level, o.offset(7, 1, 10), Blocks.SOUL_CAMPFIRE);
        set(level, o.offset(5, 1, 10), Blocks.OAK_LOG);
        set(level, o.offset(9, 1, 10), Blocks.OAK_LOG);
        bau(level, o.offset(3, 1, 4), Historia.diario(), remedios(2), new ItemStack(Items.BREAD, 6));
    }

    private static void celeiro(WorldGenLevel level, BlockPos o, RandomSource r) {
        sala(level, o, 13, 15, 6, Blocks.RED_TERRACOTTA, Blocks.RED_CONCRETE, Blocks.STRIPPED_OAK_LOG,
                Blocks.COARSE_DIRT, Blocks.SPRUCE_PLANKS, Blocks.GLASS, r);
        telhado(level, o, 13, 15, 8, Blocks.SPRUCE_PLANKS);
        for (int i = 0; i < 18; i++) {
            set(level, o.offset(1 + r.nextInt(11), 1, 6 + r.nextInt(8)), Blocks.HAY_BLOCK);
        }
        set(level, o.offset(6, 6, 7), Blocks.COBWEB);
        bau(level, o.offset(10, 1, 13), Historia.carta(), remedios(1), new ItemStack(Items.TNT, 1));
        habitar(level, o.offset(6, 5, 7), Observador.ENFORCADO.get());
    }

    private static void estacao(WorldGenLevel level, BlockPos o, RandomSource r) {
        terreno(level, o, 23, 9, Blocks.GRAVEL);
        for (int x = 0; x < 23; x++) set(level, o.offset(x, 1, 2), Blocks.IRON_BARS);
        cubo(level, o, 4, 1, 5, 18, 1, 8, Blocks.SPRUCE_PLANKS);
        for (int x = 4; x <= 18; x += 7) cubo(level, o, x, 2, 8, x, 5, 8, Blocks.SPRUCE_LOG);
        cubo(level, o, 3, 6, 5, 19, 6, 8, Blocks.DEEPSLATE_TILES);
        set(level, o.offset(11, 5, 8), Blocks.GLOWSTONE);
        set(level, o.offset(7, 2, 7), Blocks.BARREL);
        bau(level, o.offset(15, 2, 7), Historia.diario(), remedios(2), new ItemStack(Items.TNT, 1));
    }

    private static void tumulo(WorldGenLevel level, BlockPos o, RandomSource r) {
        terreno(level, o, 13, 13, Blocks.COARSE_DIRT);
        sala(level, o.offset(2, 0, 2), 9, 9, 4, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS,
                Blocks.CHISELED_DEEPSLATE, Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_TILES,
                Blocks.TINTED_GLASS, r);
        cubo(level, o, 5, 1, 6, 7, 1, 7, Blocks.POLISHED_DEEPSLATE);
        set(level, o.offset(4, 1, 8), Blocks.CANDLE);
        set(level, o.offset(8, 1, 8), Blocks.CANDLE);
        bau(level, o.offset(6, 1, 9), Historia.confissao(), remedios(2));
        habitar(level, o.offset(6, 1, 4), Observador.NOIVA.get());
    }
}
