package fr.citizen.chasse;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Configuration serveur : world/serverconfig/citizenchasse-server.toml
 * (modifiable à chaud, rechargée automatiquement).
 */
public final class HuntConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue MIN_WEIGHT;
    public static final ModConfigSpec.IntValue BASE_PIECES;
    public static final ModConfigSpec.DoubleValue KG_PER_EXTRA_PIECE;
    public static final ModConfigSpec.DoubleValue RARITY_EXPONENT;
    public static final ModConfigSpec.DoubleValue KG_PER_CUT;
    public static final ModConfigSpec.DoubleValue KG_PER_OFFAL;
    public static final ModConfigSpec.IntValue CARCASS_LIFETIME_MINUTES;
    public static final ModConfigSpec.IntValue KNIFE_COOLDOWN_TICKS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SPECIES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXCLUDED;
    public static final ModConfigSpec.IntValue NET_USES;
    public static final ModConfigSpec.IntValue NET_MIN_SECONDS;
    public static final ModConfigSpec.IntValue NET_MAX_SECONDS;
    public static final ModConfigSpec.IntValue NET_MIN_WATER;
    public static final ModConfigSpec.IntValue ROD_MIN_SECONDS;
    public static final ModConfigSpec.IntValue ROD_MAX_SECONDS;
    public static final ModConfigSpec.IntValue ROD_MIN_WATER;
    public static final ModConfigSpec.IntValue TRAP_USES;
    public static final ModConfigSpec.IntValue TRAP_MIN_SECONDS;
    public static final ModConfigSpec.IntValue TRAP_MAX_SECONDS;
    public static final ModConfigSpec.IntValue TRAP_QUIET_RADIUS;
    public static final ModConfigSpec.IntValue GRILL_BLEU;
    public static final ModConfigSpec.IntValue GRILL_SAIGNANT;
    public static final ModConfigSpec.IntValue GRILL_A_POINT;
    public static final ModConfigSpec.IntValue GRILL_BIEN_CUIT;
    public static final ModConfigSpec.IntValue GRILL_BURNT;
    public static final ModConfigSpec.IntValue GRILL_WHITE;
    public static final ModConfigSpec.IntValue OVEN_SECONDS;
    public static final ModConfigSpec.IntValue COD_FILLETS;
    public static final ModConfigSpec.IntValue SALMON_FILLETS;
    public static final ModConfigSpec.IntValue OTHER_FILLETS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Poids et viande").push("weight");
        MIN_WEIGHT = b.comment("Poids minimum de n'importe quelle bete (kg)")
                .defineInRange("minWeight", 30.0, 1.0, 10000.0);
        BASE_PIECES = b.comment("Nombre de morceaux de viande au poids minimum")
                .defineInRange("basePieces", 2, 1, 64);
        KG_PER_EXTRA_PIECE = b.comment("+1 morceau de viande par tranche de X kg au-dessus du minimum")
                .defineInRange("kgPerExtraPiece", 2.0, 0.1, 1000.0);
        RARITY_EXPONENT = b.comment("Rarete des gros poids : 1 = uniforme, 3 = gros poids rares, 5 = tres rares")
                .defineInRange("rarityExponent", 3.0, 1.0, 10.0);
        SPECIES = b.comment("Fourchette de poids par espece : \"id_entite;min;max\" (kg).",
                        "Les animaux absents de la liste recoivent un poids calcule selon leur taille.")
                .defineListAllowEmpty("species", List.of(
                        "minecraft:chicken;30;34",
                        "minecraft:rabbit;30;33",
                        "minecraft:parrot;30;31",
                        "minecraft:cat;30;33",
                        "minecraft:ocelot;30;34",
                        "minecraft:fox;30;38",
                        "minecraft:frog;30;31",
                        "minecraft:axolotl;30;31",
                        "minecraft:armadillo;30;40",
                        "minecraft:wolf;32;55",
                        "minecraft:goat;32;60",
                        "minecraft:sheep;35;75",
                        "minecraft:turtle;35;90",
                        "minecraft:pig;40;110",
                        "minecraft:strider;40;80",
                        "minecraft:cow;60;150",
                        "minecraft:mooshroom;60;150",
                        "minecraft:llama;70;140",
                        "minecraft:trader_llama;70;140",
                        "minecraft:panda;80;160",
                        "minecraft:donkey;80;160",
                        "minecraft:mule;100;200",
                        "minecraft:hoglin;120;220",
                        "minecraft:polar_bear;120;250",
                        "minecraft:horse;120;250",
                        "minecraft:camel;150;260",
                        "minecraft:sniffer;200;400"
                ), () -> "minecraft:cow;60;150", o -> o instanceof String s && parseSpecies(s) != null);
        EXCLUDED = b.comment("Animaux qui gardent le comportement vanilla (pas de carcasse, pas de poids)")
                .defineListAllowEmpty("excluded", List.of("minecraft:bee"), () -> "minecraft:bee", o -> o instanceof String);
        b.pop();

        b.comment("Boucherie").push("butchery");
        KG_PER_CUT = b.comment("Nombre de coups de couteau pour decouper : 1 coup par tranche de X kg (minimum 1)")
                .defineInRange("kgPerCut", 25.0, 1.0, 10000.0);
        KG_PER_OFFAL = b.comment("Abats obtenus en vidant : 1 + 1 par tranche de X kg")
                .defineInRange("kgPerOffal", 50.0, 1.0, 10000.0);
        KNIFE_COOLDOWN_TICKS = b.comment("Delai entre deux coups de couteau (ticks, 20 = 1 seconde)")
                .defineInRange("knifeCooldownTicks", 10, 0, 200);
        b.pop();

        b.comment("Carcasses au sol").push("carcass");
        CARCASS_LIFETIME_MINUTES = b.comment("Duree avant qu'une carcasse laissee au sol pourrisse et disparaisse (minutes, 0 = jamais)")
                .defineInRange("lifetimeMinutes", 30, 0, 100000);
        b.pop();

        b.comment("Peche").push("fishing");
        NET_USES = b.comment("Nombre de prises avant que le filet ne casse")
                .defineInRange("netUses", 64, 1, 100000);
        NET_MIN_SECONDS = b.comment("Temps minimum entre deux prises du filet (secondes)")
                .defineInRange("netMinSeconds", 60, 1, 100000);
        NET_MAX_SECONDS = b.comment("Temps maximum entre deux prises du filet (secondes)")
                .defineInRange("netMaxSeconds", 180, 1, 100000);
        NET_MIN_WATER = b.comment("Blocs d'eau minimum autour du filet (rayon 2)")
                .defineInRange("netMinWater", 12, 1, 124);
        ROD_MIN_SECONDS = b.comment("Temps minimum entre deux prises pour une canne posee (secondes)")
                .defineInRange("rodMinSeconds", 40, 1, 100000);
        ROD_MAX_SECONDS = b.comment("Temps maximum entre deux prises pour une canne posee (secondes)")
                .defineInRange("rodMaxSeconds", 120, 1, 100000);
        ROD_MIN_WATER = b.comment("Blocs d'eau minimum devant le support de canne (zone 5x5 sur 2 de profondeur)")
                .defineInRange("rodMinWater", 8, 1, 50);
        COD_FILLETS = b.comment("Filets obtenus par cabillaud").defineInRange("codFillets", 2, 1, 64);
        SALMON_FILLETS = b.comment("Filets obtenus par saumon").defineInRange("salmonFillets", 3, 1, 64);
        OTHER_FILLETS = b.comment("Filets obtenus pour les autres poissons").defineInRange("otherFillets", 1, 1, 64);
        b.pop();

        b.comment("Piege a lapin").push("trap");
        TRAP_USES = b.comment("Nombre de prises avant que le piege ne casse")
                .defineInRange("trapUses", 32, 1, 100000);
        TRAP_MIN_SECONDS = b.comment("Temps minimum entre deux prises (secondes)")
                .defineInRange("trapMinSeconds", 120, 1, 100000);
        TRAP_MAX_SECONDS = b.comment("Temps maximum entre deux prises (secondes)")
                .defineInRange("trapMaxSeconds", 300, 1, 100000);
        TRAP_QUIET_RADIUS = b.comment("Aucun joueur ne doit etre a moins de X blocs du piege pour qu'un lapin s'approche (0 = desactive)")
                .defineInRange("trapQuietRadius", 6, 0, 64);
        b.pop();

        b.comment("Cuisson (grill a feu de bois et four a bois)").push("cooking");
        GRILL_BLEU = b.comment("Grill : secondes avant qu'une viande rouge soit bleue")
                .defineInRange("grillBleu", 15, 1, 3600);
        GRILL_SAIGNANT = b.comment("Grill : secondes avant saignant").defineInRange("grillSaignant", 25, 1, 3600);
        GRILL_A_POINT = b.comment("Grill : secondes avant a point").defineInRange("grillAPoint", 35, 1, 3600);
        GRILL_BIEN_CUIT = b.comment("Grill : secondes avant bien cuit").defineInRange("grillBienCuit", 45, 1, 3600);
        GRILL_BURNT = b.comment("Grill : secondes avant que la viande soit carbonisee").defineInRange("grillCarbonise", 65, 1, 3600);
        GRILL_WHITE = b.comment("Grill : secondes pour cuire porc, poulet, lapin et filets de poisson")
                .defineInRange("grillViandeBlanche", 30, 1, 3600);
        OVEN_SECONDS = b.comment("Four a bois : secondes par passage (chaque passage avance la cuisson d'un cran)")
                .defineInRange("fourSecondes", 10, 1, 3600);
        b.pop();

        SPEC = b.build();
    }

    public record Range(float min, float max) {}

    private static Map<String, Range> speciesCache;
    private static Set<String> excludedCache;

    public static synchronized void invalidateCache() {
        speciesCache = null;
        excludedCache = null;
    }

    public static synchronized Map<String, Range> species() {
        if (speciesCache == null) {
            Map<String, Range> map = new HashMap<>();
            for (String s : SPECIES.get()) {
                Object[] parsed = parseSpecies(s);
                if (parsed != null) map.put((String) parsed[0], (Range) parsed[1]);
            }
            speciesCache = map;
        }
        return speciesCache;
    }

    public static synchronized Set<String> excluded() {
        if (excludedCache == null) {
            excludedCache = new HashSet<>();
            for (String s : EXCLUDED.get()) excludedCache.add(s.trim());
        }
        return excludedCache;
    }

    private static Object[] parseSpecies(String s) {
        String[] parts = s.split(";");
        if (parts.length != 3) return null;
        try {
            float min = Float.parseFloat(parts[1].trim());
            float max = Float.parseFloat(parts[2].trim());
            if (min <= 0 || max < min) return null;
            return new Object[]{parts[0].trim(), new Range(min, max)};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private HuntConfig() {}
}
