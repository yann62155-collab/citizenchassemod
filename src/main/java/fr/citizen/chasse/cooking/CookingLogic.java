package fr.citizen.chasse.cooking;

import fr.citizen.chasse.HuntConfig;
import fr.citizen.chasse.ModRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Viandes rouges (bœuf, mouton, gibier) : 4 cuissons.
 * Viandes blanches et filets de poisson : une seule cuisson, toujours bien cuits.
 */
public final class CookingLogic {

    public static final int STAGE_RAW = -1;
    public static final int STAGE_BURNT = 4;

    private record RedMeat(Item cooked, int nutrition, String name) {}

    private static Map<Item, RedMeat> red;
    private static Map<Item, Item> white;

    private static Map<Item, RedMeat> red() {
        if (red == null) {
            red = Map.of(
                    Items.BEEF, new RedMeat(Items.COOKED_BEEF, 10, "beef"),
                    Items.MUTTON, new RedMeat(Items.COOKED_MUTTON, 6, "mutton"),
                    ModRegistry.RAW_GAME_MEAT.get(), new RedMeat(ModRegistry.COOKED_GAME_MEAT.get(), 8, "game"));
        }
        return red;
    }

    private static Map<Item, Item> white() {
        if (white == null) {
            white = Map.of(
                    Items.PORKCHOP, Items.COOKED_PORKCHOP,
                    Items.CHICKEN, Items.COOKED_CHICKEN,
                    Items.RABBIT, Items.COOKED_RABBIT,
                    ModRegistry.RAW_COD_FILLET.get(), ModRegistry.COOKED_COD_FILLET.get(),
                    ModRegistry.RAW_SALMON_FILLET.get(), ModRegistry.COOKED_SALMON_FILLET.get(),
                    ModRegistry.RAW_FISH_FILLET.get(), ModRegistry.COOKED_FISH_FILLET.get());
        }
        return white;
    }

    public static boolean isRedRaw(ItemStack stack) {
        return red().containsKey(stack.getItem());
    }

    public static boolean isCookableRaw(ItemStack stack) {
        return isRedRaw(stack) || white().containsKey(stack.getItem());
    }

    @Nullable
    private static RedMeat redByCooked(Item cooked) {
        for (RedMeat m : red().values()) {
            if (m.cooked() == cooked) return m;
        }
        return null;
    }

    @Nullable
    public static Doneness doneness(ItemStack stack) {
        Integer d = stack.get(ModRegistry.DONENESS.get());
        return d == null ? null : Doneness.byIndex(d);
    }

    /** Viande rouge cuite à la cuisson voulue, avec sa valeur nutritive et son bonus. */
    public static ItemStack cookedRed(Item raw, Doneness d, int count) {
        RedMeat meat = red().get(raw);
        if (meat == null) return ItemStack.EMPTY;
        ItemStack out = new ItemStack(meat.cooked(), count);
        apply(out, meat, d);
        return out;
    }

    private static void apply(ItemStack out, RedMeat meat, Doneness d) {
        out.set(ModRegistry.DONENESS.get(), d.ordinal());
        int nutrition = Math.max(1, Math.round(meat.nutrition() * d.nutritionFactor));
        out.set(DataComponents.FOOD, new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(d.saturation)
                .effect(d::bonusEffect, 1.0f)
                .build());
        out.set(DataComponents.ITEM_NAME, Component.translatable("food.citizenchasse." + meat.name() + "." + d.key));
    }

    public static ItemStack burnt(int count) {
        return new ItemStack(ModRegistry.BURNT_MEAT.get(), count);
    }

    // ---------- Grill : le temps passé sur la grille décide de la cuisson ----------

    public static int grillStage(ItemStack raw, int ticks) {
        int s = ticks / 20;
        if (s >= HuntConfig.GRILL_BURNT.get()) return STAGE_BURNT;
        if (isRedRaw(raw)) {
            if (s >= HuntConfig.GRILL_BIEN_CUIT.get()) return Doneness.BIEN_CUIT.ordinal();
            if (s >= HuntConfig.GRILL_A_POINT.get()) return Doneness.A_POINT.ordinal();
            if (s >= HuntConfig.GRILL_SAIGNANT.get()) return Doneness.SAIGNANT.ordinal();
            if (s >= HuntConfig.GRILL_BLEU.get()) return Doneness.BLEU.ordinal();
            return STAGE_RAW;
        }
        return s >= HuntConfig.GRILL_WHITE.get() ? Doneness.BIEN_CUIT.ordinal() : STAGE_RAW;
    }

    public static ItemStack grillResult(ItemStack raw, int ticks) {
        int stage = grillStage(raw, ticks);
        if (stage == STAGE_RAW) return raw.copyWithCount(1);
        if (stage == STAGE_BURNT) return burnt(1);
        if (isRedRaw(raw)) return cookedRed(raw.getItem(), Doneness.byIndex(stage), 1);
        Item cooked = white().get(raw.getItem());
        return cooked == null ? raw.copyWithCount(1) : new ItemStack(cooked);
    }

    /** Ce qu'on voit sur la grille : cru jusqu'à saignant, cuit ensuite. */
    public static ItemStack grillDisplay(ItemStack raw, int ticks) {
        int stage = grillStage(raw, ticks);
        if (stage == STAGE_BURNT) return burnt(1);
        if (stage >= Doneness.A_POINT.ordinal()) {
            if (isRedRaw(raw)) return new ItemStack(red().get(raw.getItem()).cooked());
            Item cooked = white().get(raw.getItem());
            if (cooked != null) return new ItemStack(cooked);
        }
        return raw.copyWithCount(1);
    }

    // ---------- Four : chaque passage avance d'un cran ----------

    public static ItemStack ovenResult(ItemStack input) {
        if (input.isEmpty()) return ItemStack.EMPTY;
        if (isRedRaw(input)) return cookedRed(input.getItem(), Doneness.BLEU, 1);
        Item whiteCooked = white().get(input.getItem());
        if (whiteCooked != null) return new ItemStack(whiteCooked);
        Doneness d = doneness(input);
        RedMeat meat = redByCooked(input.getItem());
        if (d != null && meat != null && d != Doneness.BIEN_CUIT) {
            ItemStack out = new ItemStack(meat.cooked());
            apply(out, meat, Doneness.byIndex(d.ordinal() + 1));
            return out;
        }
        return ItemStack.EMPTY;
    }

    public static Component stageName(int stage) {
        if (stage == STAGE_RAW) return Component.translatable("doneness.citizenchasse.raw");
        if (stage == STAGE_BURNT) return Component.translatable("doneness.citizenchasse.burnt");
        Doneness d = Doneness.byIndex(stage);
        return Component.translatable("doneness.citizenchasse." + d.key).withStyle(d.color);
    }

    private CookingLogic() {}
}
