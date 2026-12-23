package fr.citizen.chasse.fishing;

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
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;

/**
 * Menu commun : filet de pêche (1 case d'appât), supports de canne (2 ou 4 cannes),
 * piège à lapin (1 case d'appât) + les cases de prises.
 */
public class FishingMenu extends AbstractContainerMenu {
    public static final int KIND_ROD = 0;
    public static final int KIND_FISH_BAIT = 1;
    public static final int KIND_RABBIT_BAIT = 2;

    public static final int TOOL_ROW_Y = 20;
    public static final int OUTPUT_ROW_Y = 52;

    private final Container container;
    private final int toolSlots;
    private final int outputSlots;
    private final int kind;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    /** L'objet est-il accepté dans une case d'outil de ce type ? */
    public static boolean isValidTool(int kind, ItemStack stack) {
        if (stack.isEmpty()) return false;
        return switch (kind) {
            case KIND_ROD -> stack.getItem() instanceof FishingRodItem;
            case KIND_FISH_BAIT -> stack.is(ModRegistry.FISH_BAIT_TAG);
            case KIND_RABBIT_BAIT -> stack.is(ModRegistry.RABBIT_BAIT_TAG);
            default -> false;
        };
    }

    /** Côté client : construit depuis le réseau. */
    public static FishingMenu fromNetwork(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        int tools = buf.readVarInt();
        int outputs = buf.readVarInt();
        int kind = buf.readVarInt();
        return new FishingMenu(id, inventory, new SimpleContainer(tools + outputs), tools, outputs, kind,
                new SimpleContainerData(3), ContainerLevelAccess.NULL);
    }

    public FishingMenu(int id, Inventory inventory, Container container, int toolSlots, int outputSlots, int kind,
                       ContainerData data, ContainerLevelAccess access) {
        super(ModRegistry.FISHING_MENU.get(), id);
        this.container = container;
        this.toolSlots = toolSlots;
        this.outputSlots = outputSlots;
        this.kind = kind;
        this.data = data;
        this.access = access;
        container.startOpen(inventory.player);

        // Cannes : centrées. Appât : à gauche (l'usure s'affiche à côté).
        int toolStartX = kind == KIND_ROD ? 89 - toolSlots * 9 : 8;
        for (int i = 0; i < toolSlots; i++) {
            addSlot(new Slot(container, i, toolStartX + i * 18, TOOL_ROW_Y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return isValidTool(FishingMenu.this.kind, stack);
                }

                @Override
                public int getMaxStackSize() {
                    return FishingMenu.this.kind == KIND_ROD ? 1 : 64;
                }
            });
        }
        int outputStartX = 89 - outputSlots * 9;
        for (int i = 0; i < outputSlots; i++) {
            addSlot(new Slot(container, toolSlots + i, outputStartX + i * 18, OUTPUT_ROW_Y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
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

    public int toolSlots() {
        return toolSlots;
    }

    public int kind() {
        return kind;
    }

    public int usesLeft() {
        return data.get(0);
    }

    public int maxUses() {
        return data.get(1);
    }

    public int status() {
        return data.get(2);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            int containerEnd = toolSlots + outputSlots;
            if (index < containerEnd) {
                if (!moveItemStackTo(stack, containerEnd, containerEnd + 36, true)) return ItemStack.EMPTY;
            } else if (toolSlots > 0 && isValidTool(kind, stack)) {
                if (!moveItemStackTo(stack, 0, toolSlots, false)) return ItemStack.EMPTY;
            } else {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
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
