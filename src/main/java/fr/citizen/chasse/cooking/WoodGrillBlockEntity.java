package fr.citizen.chasse.cooking;

import fr.citizen.chasse.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class WoodGrillBlockEntity extends BlockEntity {
    public static final int SPOTS = 4;
    public static final int MAX_FUEL = 20 * 60 * 5;

    private final NonNullList<ItemStack> meats = NonNullList.withSize(SPOTS, ItemStack.EMPTY);
    private final int[] cookTicks = new int[SPOTS];
    private int fuel;

    public WoodGrillBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.WOOD_GRILL_BE.get(), pos, state);
    }

    public ItemStack meat(int spot) {
        return meats.get(spot);
    }

    public int cookTicks(int spot) {
        return cookTicks[spot];
    }

    public int fuel() {
        return fuel;
    }

    public boolean addFuel(int ticks) {
        if (fuel >= MAX_FUEL) return false;
        fuel = Math.min(MAX_FUEL, fuel + ticks);
        sync();
        return true;
    }

    public boolean place(int spot, ItemStack raw) {
        int target = meats.get(spot).isEmpty() ? spot : firstFree();
        if (target < 0) return false;
        meats.set(target, raw.copyWithCount(1));
        cookTicks[target] = 0;
        sync();
        return true;
    }

    private int firstFree() {
        for (int i = 0; i < SPOTS; i++) if (meats.get(i).isEmpty()) return i;
        return -1;
    }

    /** Retire la viande de l'emplacement visé (ou la plus proche) et renvoie le résultat cuit. */
    public ItemStack take(int spot) {
        int target = !meats.get(spot).isEmpty() ? spot : -1;
        if (target < 0) {
            for (int i = 0; i < SPOTS; i++) if (!meats.get(i).isEmpty()) { target = i; break; }
        }
        if (target < 0) return ItemStack.EMPTY;
        ItemStack result = CookingLogic.grillResult(meats.get(target), cookTicks[target]);
        meats.set(target, ItemStack.EMPTY);
        cookTicks[target] = 0;
        sync();
        return result;
    }

    public void dropAll() {
        if (level == null) return;
        for (int i = 0; i < SPOTS; i++) {
            if (!meats.get(i).isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                        worldPosition.getZ() + 0.5, CookingLogic.grillResult(meats.get(i), cookTicks[i]));
                meats.set(i, ItemStack.EMPTY);
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WoodGrillBlockEntity grill) {
        boolean lit = grill.fuel > 0;
        boolean anyMeat = false;
        if (lit) {
            grill.fuel--;
            for (int i = 0; i < SPOTS; i++) {
                if (!grill.meats.get(i).isEmpty()) {
                    grill.cookTicks[i]++;
                    anyMeat = true;
                }
            }
        }
        if (state.getValue(WoodGrillBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(WoodGrillBlock.LIT, lit), 3);
        }
        if (lit && anyMeat && level.getGameTime() % 20 == 0) {
            ServerLevel server = (ServerLevel) level;
            server.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5,
                    3, 0.25, 0.05, 0.25, 0.01);
            if (level.random.nextInt(3) == 0) {
                level.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.8f, 1.2f);
            }
            grill.sync();
        }
        if (lit) grill.setChanged();
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, meats, registries);
        tag.putIntArray("Cook", cookTicks);
        tag.putInt("Fuel", fuel);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int i = 0; i < SPOTS; i++) meats.set(i, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, meats, registries);
        int[] saved = tag.getIntArray("Cook");
        for (int i = 0; i < SPOTS; i++) cookTicks[i] = i < saved.length ? saved[i] : 0;
        fuel = tag.getInt("Fuel");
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
