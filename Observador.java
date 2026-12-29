package com.observador;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Observador.ID)
public class Observador {
    public static final String ID = "observador";

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ID);

    public static final RegistryObject<EntityType<WatcherEntity>> WATCHER =
            ENTITIES.register("observador", () -> EntityType.Builder
                    .of(WatcherEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 2.4F)
                    .clientTrackingRange(8)
                    .build(ID + ":observador"));

    private static <T extends Assombro> RegistryObject<EntityType<T>> entidade(
            String nome, EntityType.EntityFactory<T> fabrica) {
        return ENTITIES.register(nome, () -> EntityType.Builder.of(fabrica, MobCategory.MONSTER)
                .sized(0.6F, 1.95F).clientTrackingRange(8).build(ID + ":" + nome));
    }

    private static RegistryObject<Item> ovo(String nome, RegistryObject<? extends EntityType<? extends Mob>> tipo,
                                           int cor) {
        return ITEMS.register(nome + "_spawn_egg",
                () -> new ForgeSpawnEggItem(tipo, 0x101010, cor, new Item.Properties()));
    }

    public static final RegistryObject<EntityType<Sussurrador>> SUSSURRADOR = entidade("sussurrador", Sussurrador::new);
    public static final RegistryObject<EntityType<Mineiro>> MINEIRO = entidade("mineiro", Mineiro::new);
    public static final RegistryObject<EntityType<Imitador>> IMITADOR = entidade("imitador", Imitador::new);
    public static final RegistryObject<EntityType<Enfermeira>> ENFERMEIRA = entidade("enfermeira", Enfermeira::new);
    public static final RegistryObject<EntityType<Enforcado>> ENFORCADO = entidade("enforcado", Enforcado::new);
    public static final RegistryObject<EntityType<FilhoMina>> FILHO = entidade("filho", FilhoMina::new);
    public static final RegistryObject<EntityType<Noiva>> NOIVA = entidade("noiva", Noiva::new);
    public static final RegistryObject<EntityType<Augusto>> AUGUSTO = entidade("augusto", Augusto::new);
    public static final RegistryObject<EntityType<Vulto>> VULTO = entidade("vulto", Vulto::new);

    public static final RegistryObject<Item> EGG = ITEMS.register("observador_spawn_egg",
            () -> new ForgeSpawnEggItem(WATCHER, 0x050505, 0xEEEEEE, new Item.Properties()));

    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, ID);

    public static final RegistryObject<Item> REMEDIO = ITEMS.register("remedio",
            () -> new RemedioItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<SoundEvent> SUSSURRO = SOUNDS.register("sussurro",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, "sussurro")));

    public static final RegistryObject<Item> OVO_SUSSURRADOR = ovo("sussurrador", SUSSURRADOR, 0x8899AA);
    public static final RegistryObject<Item> OVO_MINEIRO = ovo("mineiro", MINEIRO, 0xC9A227);
    public static final RegistryObject<Item> OVO_IMITADOR = ovo("imitador", IMITADOR, 0x3377CC);
    public static final RegistryObject<Item> OVO_VULTO = ovo("vulto", VULTO, 0x333333);
    public static final RegistryObject<Item> PAGINA_1 = ITEMS.register("pagina_1",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PAGINA_2 = ITEMS.register("pagina_2",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PAGINA_3 = ITEMS.register("pagina_3",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PAGINA_4 = ITEMS.register("pagina_4",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> OVO_ENFERMEIRA = ovo("enfermeira", ENFERMEIRA, 15658734);
    public static final RegistryObject<Item> OVO_ENFORCADO = ovo("enforcado", ENFORCADO, 6715221);
    public static final RegistryObject<Item> OVO_FILHO = ovo("filho", FILHO, 8934707);
    public static final RegistryObject<Item> OVO_NOIVA = ovo("noiva", NOIVA, 14540287);
    public static final RegistryObject<Item> OVO_AUGUSTO = ovo("augusto", AUGUSTO, 11175936);
    public static final RegistryObject<Item> CONTRATO = ITEMS.register("contrato",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> OURO_AUGUSTO = ITEMS.register("ouro_augusto",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PRONTUARIO = ITEMS.register("prontuario",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ALIANCA = ITEMS.register("alianca",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BRINQUEDO = ITEMS.register("brinquedo",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> LANTERNA = ITEMS.register("lanterna",
            () -> new LanternaItem(new Item.Properties().durability(30)));
    public static final RegistryObject<Item> RADIO = ITEMS.register("radio",
            () -> new RadioItem(new Item.Properties().stacksTo(1)));

    static {
        FEATURES.register("sitios", Sitios::new);
        FEATURES.register("cabana", () -> new Estrutura(false));
        FEATURES.register("capela", () -> new Estrutura(true));
    }

    public Observador() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        SOUNDS.register(bus);
        FEATURES.register(bus);
        Rede.registrar();
        MinecraftForge.EVENT_BUS.register(new Sanidade());
        MinecraftForge.EVENT_BUS.register(new Eventos());
        MinecraftForge.EVENT_BUS.register(new Mecanicas());
        MinecraftForge.EVENT_BUS.register(new Final());
        MinecraftForge.EVENT_BUS.register(new Comandos());
        bus.addListener(this::attributes);
        bus.addListener(this::creativeTab);
        MinecraftForge.EVENT_BUS.register(new Haunting());
    }

    private void attributes(EntityAttributeCreationEvent event) {
        event.put(WATCHER.get(), WatcherEntity.attributes().build());
        event.put(SUSSURRADOR.get(), atributos(30, 0.28, 6));
        event.put(MINEIRO.get(), atributos(30, 0.3, 5));
        event.put(IMITADOR.get(), atributos(24, 0.3, 6));
        event.put(VULTO.get(), atributos(10, 0, 0));
        event.put(ENFERMEIRA.get(), atributos(30, 0.3, 6));
        event.put(ENFORCADO.get(), atributos(30, 0.32, 7));
        event.put(FILHO.get(), atributos(12, 0.36, 3));
        event.put(NOIVA.get(), atributos(40, 0.33, 7));
        event.put(AUGUSTO.get(), atributos(20, 0.25, 0));
    }

    private static AttributeSupplier atributos(double vida, double velocidade, double dano) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, vida)
                .add(Attributes.MOVEMENT_SPEED, velocidade)
                .add(Attributes.ATTACK_DAMAGE, dano)
                .add(Attributes.FOLLOW_RANGE, 32)
                .build();
    }

    private void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(EGG);
            event.accept(OVO_SUSSURRADOR);
            event.accept(OVO_MINEIRO);
            event.accept(OVO_IMITADOR);
            event.accept(OVO_VULTO);
            event.accept(OVO_ENFERMEIRA);
            event.accept(OVO_ENFORCADO);
            event.accept(OVO_FILHO);
            event.accept(OVO_NOIVA);
            event.accept(OVO_AUGUSTO);
            event.accept(CONTRATO);
            event.accept(OURO_AUGUSTO);
            event.accept(PRONTUARIO);
            event.accept(ALIANCA);
            event.accept(BRINQUEDO);
            event.accept(RADIO);
            event.accept(LANTERNA);
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) event.accept(REMEDIO);
    }
}
