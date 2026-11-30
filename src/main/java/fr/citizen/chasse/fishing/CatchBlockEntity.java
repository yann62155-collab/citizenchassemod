package fr.citizen.chasse.fishing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Base commune des blocs qui « attrapent » tout seuls (filet, supports de canne, piège à lapin).
 * Contenu : d'abord les cases d'outil (cannes ou appâts), puis les cases de prises.
 * Peut s'user (filet, piège) : il disparaît quand l'usure tombe à 0.
 */
public abstract class CatchBlockEntity extends BlockEntity implements MenuProvider {
    public static final int STATUS_OK = 0;
    public static final int STATUS_NO_WATER = 1;
    public static final int STATUS_FULL = 2;
    public static final int STATUS_NO_ROD = 3;
    public static final int STATUS_NO_BAIT = 4;
    public static final int STATUS_NOISE = 5;
    public static final int STATUS_BAD_GROUND = 6;

    protected final int toolSlots;
    protected final int outputSlots;
    protected final int slotKind;
    protected final SimpleContainer items;
    protected int status = STATUS_OK;
    protected int tickCounter;
    protected int secondsLeft;
    protected int uses = -1;      // -1 = neuf
    protected boolean wornOut;

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> usesLeft();
                case 1 -> maxUses();
                default -> status;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 3;
        }
    };

    protected CatchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                               int toolSlots, int outputSlots, int slotKind) {
        super(type, pos, state);
        this.toolSlots = toolSlots;
        this.outputSlots = outputSlots;
        this.slotKind = slotKind;
        this.items = new SimpleContainer(toolSlots + outputSlots);
        this.items.addListener(c -> {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        });
    }

    public int toolSlots() {
        return toolSlots;
    }

    public SimpleContainer items() {
        return items;
    }

    /** Écrit ce dont le client a besoin pour construire le menu. */
    public void writeMenuData(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(toolSlots);
        buf.writeVarInt(outputSlots);
        buf.writeVarInt(slotKind);
    }

    // ---------- Usure ----------

    /** Nombre de prises total avant de casser ; -1 = ne s'use pas. */
    protected int maxUses() {
        return -1;
    }

    public int usesLeft() {
        int max = maxUses();
        if (max < 0) return -1;
        return uses < 0 ? max : uses;
    }

    public int maxUsesPublic() {
        return maxUses();
    }

    public void setUses(int uses) {
        this.uses = uses;
        setChanged();
    }

    public boolean isWornOut() {
        return wornOut;
    }

    /** Consomme une utilisation ; renvoie vrai si l'objet vient de casser. */
    protected boolean consumeUse() {
        if (maxUses() < 0) return false;
        uses = usesLeft() - 1;
        setChanged();
        if (uses <= 0) {
            wornOut = true;
            return true;
        }
        return false;
    }

    // ---------- Appâts ----------

    protected boolean hasBait() {
        return FishingMenu.isValidTool(slotKind, items.getItem(0));
    }

    protected void consumeBait() {
        ItemStack bait = items.getItem(0);
        bait.shrink(1);
        items.setChanged();
    }

    // ---------- Prises ----------

    protected boolean hasOutputSpace() {
        for (int i = toolSlots; i < items.getContainerSize(); i++) {
            if (items.getItem(i).isEmpty()) return true;
        }
        return false;
    }

    protected boolean hasAnyCatch() {
        for (int i = toolSlots; i < items.getContainerSize(); i++) {
            if (!items.getItem(i).isEmpty()) return true;
        }
        return false;
    }

    /** Range les prises ; ce qui ne rentre pas tombe par terre. */
    protected void storeCatch(List<ItemStack> loot) {
        for (ItemStack stack : loot) {
            ItemStack rest = stack.copy();
            for (int i = toolSlots; i < items.getContainerSize() && !rest.isEmpty(); i++) {
                ItemStack slot = items.getItem(i);
                if (slot.isEmpty()) {
                    items.setItem(i, rest);
                    rest = ItemStack.EMPTY;
                } else if (ItemStack.isSameItemSameComponents(slot, rest) && slot.getCount() < slot.getMaxStackSize()) {
                    int move = Math.min(rest.getCount(), slot.getMaxStackSize() - slot.getCount());
                    slot.grow(move);
                    rest.shrink(move);
                    items.setChanged();
                }
            }
            if (!rest.isEmpty() && level != null) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                        worldPosition.getZ() + 0.5, rest);
            }
        }
    }

    public void dropContents() {
        if (level != null) Containers.dropContents(level, worldPosition, items);
    }

    protected void setStatus(int newStatus) {
        this.status = newStatus;
    }

    /** Compte à rebours en secondes ; renvoie vrai quand c'est l'heure d'une prise. */
    protected boolean countdown(int minSeconds, int maxSeconds) {
        if (secondsLeft <= 0 && level != null) {
            secondsLeft = FishingLogic.randomDelaySeconds(level.random, minSeconds, maxSeconds);
        }
        secondsLeft--;
        setChanged();
        return secondsLeft <= 0;
    }

    // ---------- Menu ----------

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new FishingMenu(id, inventory, items, toolSlots, outputSlots, slotKind, data,
                ContainerLevelAccess.create(level, worldPosition));
    }

    // ---------- Sauvegarde ----------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items.getItems(), registries);
        tag.putInt("Uses", uses);
        tag.putInt("SecondsLeft", secondsLeft);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.getItems().replaceAll(s -> ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items.getItems(), registries);
        uses = tag.contains("Uses") ? tag.getInt("Uses") : -1;
        secondsLeft = tag.getInt("SecondsLeft");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
