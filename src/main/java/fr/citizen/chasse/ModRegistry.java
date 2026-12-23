package fr.citizen.chasse;

import com.mojang.serialization.Codec;
import fr.citizen.chasse.block.ButcherTableBlock;
import fr.citizen.chasse.block.ButcherTableBlockEntity;
import fr.citizen.chasse.cooking.WoodGrillBlock;
import fr.citizen.chasse.cooking.WoodGrillBlockEntity;
import fr.citizen.chasse.cooking.WoodOvenBlock;
import fr.citizen.chasse.cooking.WoodOvenBlockEntity;
import fr.citizen.chasse.cooking.WoodOvenMenu;
import fr.citizen.chasse.data.CarcassData;
import fr.citizen.chasse.entity.CarcassEntity;
import fr.citizen.chasse.fishing.FilletKnifeItem;
import fr.citizen.chasse.fishing.FishTableBlock;
import fr.citizen.chasse.fishing.FishTableBlockEntity;
import fr.citizen.chasse.fishing.FishingMenu;
import fr.citizen.chasse.fishing.FishingNetBlock;
import fr.citizen.chasse.fishing.FishingNetBlockEntity;
import fr.citizen.chasse.fishing.RodHolderBlock;
import fr.citizen.chasse.fishing.RodHolderBlockEntity;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import fr.citizen.chasse.item.CarcassItem;
import fr.citizen.chasse.item.KnifeItem;
import fr.citizen.chasse.item.WearableBlockItem;
import fr.citizen.chasse.trap.RabbitTrapBlock;
import fr.citizen.chasse.trap.RabbitTrapBlockEntity;
import net.minecraft.tags.TagKey;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModRegistry {
    private static final String MODID = CitizenChasse.MODID;

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    // ---- Poids d'un animal vivant (sauvegardé avec l'entité). 0 = pas encore attribué.
    public static final Supplier<AttachmentType<Float>> WEIGHT = ATTACHMENTS.register("weight",
            () -> AttachmentType.builder(() -> 0f).serialize(Codec.FLOAT).build());

    // ---- Données d'une carcasse portée dans l'inventaire
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CarcassData>> CARCASS_DATA = COMPONENTS.register("carcass",
            () -> DataComponentType.<CarcassData>builder()
                    .persistent(CarcassData.CODEC)
                    .networkSynchronized(CarcassData.STREAM_CODEC)
                    .build());

    // ---- Usure restante d'un filet de pêche ramassé
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> NET_USES = COMPONENTS.register("net_uses",
            () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_INT)
                    .build());

    // ---- Blocs
    public static final DeferredBlock<ButcherTableBlock> BUTCHER_TABLE = BLOCKS.register("butcher_table",
            () -> new ButcherTableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5f)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final DeferredItem<BlockItem> BUTCHER_TABLE_ITEM = ITEMS.registerSimpleBlockItem("butcher_table", BUTCHER_TABLE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ButcherTableBlockEntity>> BUTCHER_TABLE_BE =
            BLOCK_ENTITIES.register("butcher_table",
                    () -> BlockEntityType.Builder.of(ButcherTableBlockEntity::new, BUTCHER_TABLE.get()).build(null));

    // ---- Pêche : blocs
    public static final DeferredBlock<FishingNetBlock> FISHING_NET = BLOCKS.register("fishing_net",
            () -> new FishingNetBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOL).strength(0.5f).sound(SoundType.WOOL).noOcclusion().noCollission()));

    public static final DeferredBlock<RodHolderBlock> ROD_HOLDER_SMALL = BLOCKS.register("rod_holder_small",
            () -> new RodHolderBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion(), 2));

    public static final DeferredBlock<RodHolderBlock> ROD_HOLDER_LARGE = BLOCKS.register("rod_holder_large",
            () -> new RodHolderBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion(), 4));

    public static final DeferredBlock<FishTableBlock> FISH_TABLE = BLOCKS.register("fish_table",
            () -> new FishTableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion()));

    public static final DeferredItem<WearableBlockItem> FISHING_NET_ITEM = ITEMS.register("fishing_net",
            () -> new WearableBlockItem(FISHING_NET.get(), new Item.Properties().stacksTo(16),
                    () -> HuntConfig.NET_USES.get(), 64, "tooltip.citizenchasse.net.hint"));
    public static final DeferredItem<BlockItem> ROD_HOLDER_SMALL_ITEM = ITEMS.registerSimpleBlockItem("rod_holder_small", ROD_HOLDER_SMALL);
    public static final DeferredItem<BlockItem> ROD_HOLDER_LARGE_ITEM = ITEMS.registerSimpleBlockItem("rod_holder_large", ROD_HOLDER_LARGE);
    public static final DeferredItem<BlockItem> FISH_TABLE_ITEM = ITEMS.registerSimpleBlockItem("fish_table", FISH_TABLE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FishingNetBlockEntity>> FISHING_NET_BE =
            BLOCK_ENTITIES.register("fishing_net",
                    () -> BlockEntityType.Builder.of(FishingNetBlockEntity::new, FISHING_NET.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RodHolderBlockEntity>> ROD_HOLDER_BE =
            BLOCK_ENTITIES.register("rod_holder",
                    () -> BlockEntityType.Builder.of(RodHolderBlockEntity::new, ROD_HOLDER_SMALL.get(), ROD_HOLDER_LARGE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FishTableBlockEntity>> FISH_TABLE_BE =
            BLOCK_ENTITIES.register("fish_table",
                    () -> BlockEntityType.Builder.of(FishTableBlockEntity::new, FISH_TABLE.get()).build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<FishingMenu>> FISHING_MENU = MENUS.register("fishing",
            () -> IMenuTypeExtension.create(FishingMenu::fromNetwork));

    // ---- Piège à lapin
    public static final DeferredBlock<RabbitTrapBlock> RABBIT_TRAP = BLOCKS.register("rabbit_trap",
            () -> new RabbitTrapBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<WearableBlockItem> RABBIT_TRAP_ITEM = ITEMS.register("rabbit_trap",
            () -> new WearableBlockItem(RABBIT_TRAP.get(), new Item.Properties().stacksTo(16),
                    () -> HuntConfig.TRAP_USES.get(), 32, "tooltip.citizenchasse.trap.hint"));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RabbitTrapBlockEntity>> RABBIT_TRAP_BE =
            BLOCK_ENTITIES.register("rabbit_trap",
                    () -> BlockEntityType.Builder.of(RabbitTrapBlockEntity::new, RABBIT_TRAP.get()).build(null));

    // ---- Appâts (modifiables par datapack via les tags)
    public static final TagKey<Item> FISH_BAIT_TAG = TagKey.create(Registries.ITEM, CitizenChasse.id("fish_bait"));
    public static final TagKey<Item> RABBIT_BAIT_TAG = TagKey.create(Registries.ITEM, CitizenChasse.id("rabbit_bait"));

    public static final DeferredItem<Item> FISH_BAIT = ITEMS.register("fish_bait",
            () -> new Item(new Item.Properties()));

    // ---- Cuisson
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> DONENESS = COMPONENTS.register("doneness",
            () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_INT)
                    .build());

    public static final TagKey<Item> WOOD_FUEL_TAG = TagKey.create(Registries.ITEM, CitizenChasse.id("wood_fuel"));

    public static final DeferredBlock<WoodGrillBlock> WOOD_GRILL = BLOCKS.register("wood_grill",
            () -> new WoodGrillBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE).strength(2.0f).sound(SoundType.STONE).noOcclusion()
                    .lightLevel(state -> state.getValue(WoodGrillBlock.LIT) ? 13 : 0)));
    public static final DeferredItem<BlockItem> WOOD_GRILL_ITEM = ITEMS.registerSimpleBlockItem("wood_grill", WOOD_GRILL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodGrillBlockEntity>> WOOD_GRILL_BE =
            BLOCK_ENTITIES.register("wood_grill",
                    () -> BlockEntityType.Builder.of(WoodGrillBlockEntity::new, WOOD_GRILL.get()).build(null));

    public static final DeferredBlock<WoodOvenBlock> WOOD_OVEN = BLOCKS.register("wood_oven",
            () -> new WoodOvenBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED).strength(3.0f).sound(SoundType.STONE)
                    .lightLevel(state -> state.getValue(WoodOvenBlock.LIT) ? 12 : 0)));
    public static final DeferredItem<BlockItem> WOOD_OVEN_ITEM = ITEMS.registerSimpleBlockItem("wood_oven", WOOD_OVEN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodOvenBlockEntity>> WOOD_OVEN_BE =
            BLOCK_ENTITIES.register("wood_oven",
                    () -> BlockEntityType.Builder.of(WoodOvenBlockEntity::new, WOOD_OVEN.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<WoodOvenMenu>> WOOD_OVEN_MENU = MENUS.register("wood_oven",
            () -> IMenuTypeExtension.create(WoodOvenMenu::fromNetwork));

    public static final DeferredItem<Item> BURNT_MEAT = ITEMS.register("burnt_meat",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(1).saturationModifier(0.1f)
                    .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 200, 0), 0.8f)
                    .build())));

    // ---- Pêche : objets
    public static final DeferredItem<FilletKnifeItem> FILLET_KNIFE = ITEMS.register("fillet_knife",
            () -> new FilletKnifeItem(new Item.Properties().durability(300)));

    public static final DeferredItem<Item> RAW_COD_FILLET = food("raw_cod_fillet", 1, 0.1f);
    public static final DeferredItem<Item> COOKED_COD_FILLET = food("cooked_cod_fillet", 8, 0.6f);
    public static final DeferredItem<Item> RAW_SALMON_FILLET = food("raw_salmon_fillet", 1, 0.1f);
    public static final DeferredItem<Item> COOKED_SALMON_FILLET = food("cooked_salmon_fillet", 8, 0.6f);
    public static final DeferredItem<Item> RAW_FISH_FILLET = food("raw_fish_fillet", 1, 0.1f);
    public static final DeferredItem<Item> COOKED_FISH_FILLET = food("cooked_fish_fillet", 8, 0.6f);

    private static DeferredItem<Item> food(String name, int nutrition, float saturation) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(nutrition).saturationModifier(saturation).build())));
    }

    // ---- Objets
    public static final DeferredItem<KnifeItem> KNIFE = ITEMS.register("knife",
            () -> new KnifeItem(new Item.Properties().durability(250)));

    public static final DeferredItem<CarcassItem> CARCASS = ITEMS.register("carcass",
            () -> new CarcassItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> RAW_GAME_MEAT = ITEMS.register("raw_game_meat",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(3).saturationModifier(0.3f).build())));

    public static final DeferredItem<Item> COOKED_GAME_MEAT = ITEMS.register("cooked_game_meat",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(8).saturationModifier(0.8f).build())));

    public static final DeferredItem<Item> OFFAL = ITEMS.register("offal",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(2).saturationModifier(0.1f)
                    .effect(() -> new MobEffectInstance(MobEffects.HUNGER, 600, 0), 0.6f)
                    .build())));

    // ---- Entité carcasse au sol
    public static final DeferredHolder<EntityType<?>, EntityType<CarcassEntity>> CARCASS_ENTITY = ENTITIES.register("carcass",
            () -> EntityType.Builder.<CarcassEntity>of(CarcassEntity::new, MobCategory.MISC)
                    .sized(1.0f, 0.6f)
                    .clientTrackingRange(8)
                    .updateInterval(5)
                    .fireImmune()
                    .build("carcass"));

    private ModRegistry() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        BLOCK_ENTITIES.register(bus);
        COMPONENTS.register(bus);
        ATTACHMENTS.register(bus);
        MENUS.register(bus);
    }
}
