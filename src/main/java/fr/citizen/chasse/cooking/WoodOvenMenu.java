package fr.citizen.chasse.cooking;

import fr.citizen.chasse.ModRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class WoodOvenMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    public static WoodOvenMenu fromNetwork(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        return new WoodOvenMenu(id, inventory, new SimpleContainer(3), new SimpleContainerData(4), ContainerLevelAccess.NULL);
    }

    public WoodOvenMenu(int id, Inventory inventory, Container container, ContainerData data, ContainerLevelAccess access) {
        super(ModRegistry.WOOD_OVEN_MENU.get(), id);
        this.container = container;
        this.data = data;
        this.access = access;
        container.startOpen(inventory.player);

        addSlot(new Slot(container, WoodOvenBlockEntity.INPUT, 56, 17) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return !CookingLogic.ovenResult(stack).isEmpty();
            }
        });
        addSlot(new Slot(container, WoodOvenBlockEntity.FUEL, 56, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModRegistry.WOOD_FUEL_TAG);
            }
        });
        addSlot(new Slot(container, WoodOvenBlockEntity.OUTPUT, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
        addDataSlots(data);
    }

    public float burnRatio() {
        int max = data.get(1);
        return max <= 0 ? 0f : (float) data.get(0) / max;
    }

    public float progressRatio() {
        int total = data.get(3);
        return total <= 0 ? 0f : (float) data.get(2) / total;
    }

    public boolean isLit() {
        return data.get(0) > 0;
    }

    public ItemStack input() {
        return slots.get(WoodOvenBlockEntity.INPUT).getItem();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < 3) {
                if (!moveItemStackTo(stack, 3, 39, true)) return ItemStack.EMPTY;
            } else if (stack.is(ModRegistry.WOOD_FUEL_TAG)) {
                if (!moveItemStackTo(stack, 1, 2, false)) return ItemStack.EMPTY;
            } else if (!CookingLogic.ovenResult(stack).isEmpty()) {
                if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
            } else {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5,
                pos.getZ() + 0.5) <= 64.0, true);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }
}
