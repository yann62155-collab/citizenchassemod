package fr.citizen.chasse.fishing;

import fr.citizen.chasse.HuntConfig;
import fr.citizen.chasse.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Règles de la pêche : eau, prises, filets. */
public final class FishingLogic {

    /** Résultat de la découpe d'un poisson : quel filet et combien. */
    public record Fillet(Item item, int count) {}

    /** Quel filet donne ce poisson ? null = pas un poisson à fileter. */
    @Nullable
    public static Fillet filletFor(ItemStack fish) {
        if (fish.isEmpty()) return null;
        if (fish.is(Items.COD)) return new Fillet(ModRegistry.RAW_COD_FILLET.get(), HuntConfig.COD_FILLETS.get());
        if (fish.is(Items.SALMON)) return new Fillet(ModRegistry.RAW_SALMON_FILLET.get(), HuntConfig.SALMON_FILLETS.get());
        if (fish.is(Items.PUFFERFISH)) return null; // toxique : reste un ingrédient d'alchimie
        if (fish.is(Items.TROPICAL_FISH) || fish.is(Tags.Items.FOODS_RAW_FISH)) {
            if (fish.is(ModRegistry.RAW_COD_FILLET.get()) || fish.is(ModRegistry.RAW_SALMON_FILLET.get())
                    || fish.is(ModRegistry.RAW_FISH_FILLET.get())) {
                return null;
            }
            return new Fillet(ModRegistry.RAW_FISH_FILLET.get(), HuntConfig.OTHER_FILLETS.get());
        }
        return null;
    }

    /** Compte l'eau dans un cube de rayon donné autour d'un point. */
    public static int countWater(Level level, BlockPos center, int radiusXZ, int down, int up) {
        int count = 0;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = -radiusXZ; dx <= radiusXZ; dx++) {
            for (int dz = -radiusXZ; dz <= radiusXZ; dz++) {
                for (int dy = -down; dy <= up; dy++) {
                    m.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (level.getFluidState(m).is(FluidTags.WATER)) count++;
                }
            }
        }
        return count;
    }

    /** Le filet doit être dans l'eau, avec assez d'eau autour. */
    public static boolean netHasWater(Level level, BlockPos pos) {
        if (!level.getFluidState(pos).is(FluidTags.WATER)) return false;
        return countWater(level, pos, 2, 2, 0) >= HuntConfig.NET_MIN_WATER.get();
    }

    /** Le support de canne doit être face à l'eau (zone 5x5 devant lui, sur 2 de profondeur). */
    public static boolean rodHolderHasWater(Level level, BlockPos pos, Direction facing) {
        BlockPos center = pos.relative(facing, 3);
        return countWater(level, center, 2, 2, 0) >= HuntConfig.ROD_MIN_WATER.get();
    }

    public static int randomDelaySeconds(RandomSource random, int min, int max) {
        if (max < min) max = min;
        return min + random.nextInt(max - min + 1);
    }

    /** Tire une prise dans une table de butin de pêche vanilla. */
    public static List<ItemStack> roll(ServerLevel level, BlockPos pos, ItemStack tool, ResourceKey<LootTable> table) {
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, tool)
                .create(LootContextParamSets.FISHING);
        return level.getServer().reloadableRegistries().getLootTable(table).getRandomItems(params);
    }

    private FishingLogic() {}
}
