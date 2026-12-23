package fr.citizen.chasse.cooking;

import fr.citizen.chasse.HuntConfig;
import fr.citizen.chasse.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Four à bois : 1 entrée, 1 combustible (bois), 1 sortie. Chaque passage avance la cuisson d'un cran. */
public class WoodOvenBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT = 0;
    public static final int FUEL = 1;
    public static final int OUTPUT = 2;

    private final SimpleContainer items = new SimpleContainer(3);
    private int burn;
    private int burnMax;
    private int progress;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> burn;
                case 1 -> burnMax;
                case 2 -> progress;
                default -> total();
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 4;
        }
    };

    public WoodOvenBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.WOOD_OVEN_BE.get(), pos, state);
        items.addListener(c -> setChanged());
    }

    private static int total() {
        return HuntConfig.OVEN_SECONDS.get() * 20;
    }

    public SimpleContainer items() {
        return items;
    }

    private boolean canProcess() {
        ItemStack result = CookingLogic.ovenResult(items.getItem(INPUT));
        if (result.isEmpty()) return false;
        ItemStack out = items.getItem(OUTPUT);
        if (out.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(out, result) && out.getCount() < out.getMaxStackSize();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WoodOvenBlockEntity oven) {
        boolean wasLit = oven.burn > 0;
        boolean can = oven.canProcess();
        if (oven.burn <= 0 && can) {
            ItemStack fuel = oven.items.getItem(FUEL);
            if (fuel.is(ModRegistry.WOOD_FUEL_TAG)) {
                oven.burnMax = oven.burn = Math.max(200, fuel.getBurnTime(RecipeType.SMELTING));
                fuel.shrink(1);
                oven.items.setChanged();
            }
        }
        if (oven.burn > 0) {
            oven.burn--;
            if (can) {
                if (++oven.progress >= total()) {
                    ItemStack result = CookingLogic.ovenResult(oven.items.getItem(INPUT));
                    ItemStack out = oven.items.getItem(OUTPUT);
                    if (out.isEmpty()) oven.items.setItem(OUTPUT, result);
                    else out.grow(1);
                    oven.items.getItem(INPUT).shrink(1);
                    oven.items.setChanged();
                    oven.progress = 0;
                }
            } else {
                oven.progress = 0;
            }
        } else if (oven.progress > 0) {
            oven.progress = Math.max(0, oven.progress - 2);
        }
        boolean lit = oven.burn > 0;
        if (wasLit != lit || state.getValue(WoodOvenBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(WoodOvenBlock.LIT, lit), 3);
        }
        if (lit) oven.setChanged();
    }

    public void dropContents() {
        if (level != null) Containers.dropContents(level, worldPosition, items);
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new WoodOvenMenu(id, inventory, items, data, ContainerLevelAccess.create(level, worldPosition));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items.getItems(), registries);
        tag.putInt("Burn", burn);
        tag.putInt("BurnMax", burnMax);
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.getItems().replaceAll(s -> ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items.getItems(), registries);
        burn = tag.getInt("Burn");
        burnMax = tag.getInt("BurnMax");
        progress = tag.getInt("Progress");
    }
}
