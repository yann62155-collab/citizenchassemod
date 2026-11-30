package fr.citizen.chasse;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;

import java.util.Locale;

/** Règles de la chasse : quels animaux, quel poids, combien de viande. */
public final class HuntLogic {

    /** Vrai si cet animal suit les règles de chasse (poids + carcasse). */
    public static boolean isHuntable(Entity entity) {
        if (!(entity instanceof Animal)) return false;
        EntityType<?> type = entity.getType();
        if (type.is(EntityTypeTags.UNDEAD)) return false;
        return !HuntConfig.excluded().contains(typeId(type));
    }

    public static String typeId(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
    }

    /** Retourne le poids de l'animal, en l'attribuant si besoin. */
    public static float getOrAssignWeight(Animal animal) {
        float w = animal.getData(ModRegistry.WEIGHT);
        if (w <= 0f) {
            w = rollWeight(animal);
            animal.setData(ModRegistry.WEIGHT, w);
        }
        return w;
    }

    /**
     * Tire un poids dans la fourchette de l'espèce.
     * La courbe r^exposant rend les gros poids rares : avec l'exposant 3,
     * la moitié des bêtes sont dans le premier huitième de la fourchette.
     */
    public static float rollWeight(Animal animal) {
        return rollWeight(animal.getType(), animal.getBbWidth(), animal.getBbHeight(), animal.getRandom());
    }

    /** Même tirage, sans animal vivant (ex. lapin pris au piège). */
    public static float rollWeight(EntityType<?> type, float width, float height, RandomSource random) {
        HuntConfig.Range range = HuntConfig.species().get(typeId(type));
        float floor = HuntConfig.MIN_WEIGHT.get().floatValue();
        float min;
        float max;
        if (range != null) {
            min = range.min();
            max = range.max();
        } else {
            // Animal inconnu (autre mod...) : poids déduit de sa taille.
            float volume = width * width * height;
            min = floor + volume * 25f;
            max = min * 1.8f;
        }
        min = Math.max(min, floor);
        max = Math.max(max, min);
        double r = Math.pow(random.nextDouble(), HuntConfig.RARITY_EXPONENT.get());
        float w = (float) (min + (max - min) * r);
        return Math.round(w * 10f) / 10f;
    }

    /** 2 morceaux au poids minimum, +1 par tranche de 2 kg au-dessus (valeurs configurables). */
    public static int meatPieces(float weight) {
        float floor = HuntConfig.MIN_WEIGHT.get().floatValue();
        double perPiece = HuntConfig.KG_PER_EXTRA_PIECE.get();
        int base = HuntConfig.BASE_PIECES.get();
        int extra = (int) Math.floor(Math.max(0f, weight - floor) / perPiece);
        return Math.max(base, base + extra);
    }

    public static int cutsNeeded(float weight) {
        return Math.max(1, Mth.ceil(weight / HuntConfig.KG_PER_CUT.get()));
    }

    public static int offalCount(float weight) {
        return 1 + (int) Math.floor(weight / HuntConfig.KG_PER_OFFAL.get());
    }

    public static String formatWeight(float weight) {
        return String.format(Locale.FRANCE, "%.1f kg", weight);
    }

    private HuntLogic() {}
}
