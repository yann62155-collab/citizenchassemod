package fr.citizen.chasse;

import fr.citizen.chasse.network.ModNetwork;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(CitizenChasse.MODID)
public class CitizenChasse {
    public static final String MODID = "citizenchasse";

    public CitizenChasse(IEventBus modBus, ModContainer container) {
        ModRegistry.register(modBus);
        modBus.addListener(ModNetwork::register);
        modBus.addListener(this::addCreative);
        modBus.addListener(this::rawFishNotEdible);
        modBus.addListener((ModConfigEvent.Loading e) -> HuntConfig.invalidateCache());
        modBus.addListener((ModConfigEvent.Reloading e) -> HuntConfig.invalidateCache());
        container.registerConfig(ModConfig.Type.SERVER, HuntConfig.SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    /** Le poisson entier ne se mange plus : il faut le tailler en filets. */
    private void rawFishNotEdible(ModifyDefaultComponentsEvent event) {
        event.modify(Items.COD, b -> b.remove(DataComponents.FOOD));
        event.modify(Items.SALMON, b -> b.remove(DataComponents.FOOD));
        event.modify(Items.TROPICAL_FISH, b -> b.remove(DataComponents.FOOD));

        // Valeurs nutritives RP (1 cuisse de la barre de faim = 2 points)
        // Bœuf cuit : nourrit bien, 5 cuisses
        event.modify(Items.COOKED_BEEF, b -> b.set(DataComponents.FOOD,
                new net.minecraft.world.food.FoodProperties.Builder().nutrition(10).saturationModifier(0.8f).build()));
        // Poulet cuit : bof, 3 cuisses
        event.modify(Items.COOKED_CHICKEN, b -> b.set(DataComponents.FOOD,
                new net.minecraft.world.food.FoodProperties.Builder().nutrition(6).saturationModifier(0.4f).build()));

        // Porc, poulet et lapin crus : intoxication
        event.modify(Items.PORKCHOP, b -> b.set(DataComponents.FOOD, rawWhite(3, 0.3f)));
        event.modify(Items.CHICKEN, b -> b.set(DataComponents.FOOD, rawWhite(2, 0.3f)));
        event.modify(Items.RABBIT, b -> b.set(DataComponents.FOOD, rawWhite(3, 0.3f)));
    }

    private static net.minecraft.world.food.FoodProperties rawWhite(int nutrition, float saturation) {
        return new net.minecraft.world.food.FoodProperties.Builder()
                .nutrition(nutrition).saturationModifier(saturation)
                .effect(() -> new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 120, 0), 0.8f)
                .effect(() -> new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.HUNGER, 600, 0), 1.0f)
                .build();
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModRegistry.KNIFE.get());
            event.accept(ModRegistry.FILLET_KNIFE.get());
            event.accept(ModRegistry.FISHING_NET_ITEM.get());
            event.accept(ModRegistry.FISH_BAIT.get());
            event.accept(ModRegistry.RABBIT_TRAP_ITEM.get());
        } else if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModRegistry.BUTCHER_TABLE_ITEM.get());
            event.accept(ModRegistry.FISH_TABLE_ITEM.get());
            event.accept(ModRegistry.ROD_HOLDER_SMALL_ITEM.get());
            event.accept(ModRegistry.ROD_HOLDER_LARGE_ITEM.get());
            event.accept(ModRegistry.WOOD_GRILL_ITEM.get());
            event.accept(ModRegistry.WOOD_OVEN_ITEM.get());
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModRegistry.RAW_GAME_MEAT.get());
            event.accept(ModRegistry.COOKED_GAME_MEAT.get());
            event.accept(ModRegistry.OFFAL.get());
            event.accept(ModRegistry.BURNT_MEAT.get());
            event.accept(ModRegistry.RAW_COD_FILLET.get());
            event.accept(ModRegistry.COOKED_COD_FILLET.get());
            event.accept(ModRegistry.RAW_SALMON_FILLET.get());
            event.accept(ModRegistry.COOKED_SALMON_FILLET.get());
            event.accept(ModRegistry.RAW_FISH_FILLET.get());
            event.accept(ModRegistry.COOKED_FISH_FILLET.get());
        }
    }
}
