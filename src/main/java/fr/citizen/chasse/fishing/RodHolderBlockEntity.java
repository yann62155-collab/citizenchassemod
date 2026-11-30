package fr.citizen.chasse.fishing;

import fr.citizen.chasse.HuntConfig;
import fr.citizen.chasse.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/** Support de canne : chaque canne posée pêche toute seule et s'use à chaque prise. */
public class RodHolderBlockEntity extends CatchBlockEntity {
    private final int[] rodSeconds;

    public RodHolderBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.ROD_HOLDER_BE.get(), pos, state,
                state.getBlock() instanceof RodHolderBlock holder ? holder.rodSlots() : 2, 9, FishingMenu.KIND_ROD);
        this.rodSeconds = new int[toolSlots];
    }

    public ItemStack getRod(int slot) {
        return items.getItem(slot);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RodHolderBlockEntity holder) {
        if (++holder.tickCounter % 20 != 0) return;
        Direction facing = state.getValue(RodHolderBlock.FACING);
        boolean anyRod = false;
        for (int i = 0; i < holder.toolSlots; i++) {
            if (holder.items.getItem(i).getItem() instanceof FishingRodItem) anyRod = true;
        }
        if (!anyRod) {
            holder.setStatus(STATUS_NO_ROD);
            return;
        }
        if (!FishingLogic.rodHolderHasWater(level, pos, facing)) {
            holder.setStatus(STATUS_NO_WATER);
            return;
        }
        if (!holder.hasOutputSpace()) {
            holder.setStatus(STATUS_FULL);
            return;
        }
        holder.setStatus(STATUS_OK);

        ServerLevel server = (ServerLevel) level;
        for (int i = 0; i < holder.toolSlots; i++) {
            ItemStack rod = holder.items.getItem(i);
            if (!(rod.getItem() instanceof FishingRodItem)) {
                holder.rodSeconds[i] = 0;
                continue;
            }
            if (holder.rodSeconds[i] <= 0) {
                holder.rodSeconds[i] = FishingLogic.randomDelaySeconds(level.random,
                        HuntConfig.ROD_MIN_SECONDS.get(), HuntConfig.ROD_MAX_SECONDS.get());
            }
            if (--holder.rodSeconds[i] > 0) continue;

            holder.storeCatch(FishingLogic.roll(server, pos, rod, BuiltInLootTables.FISHING));
            rod.hurtAndBreak(1, server, (ServerPlayer) null, item -> {});
            holder.items.setChanged();
            BlockPos splash = pos.relative(facing, 3);
            server.playSound(null, splash, SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.BLOCKS, 0.5f, 1.0f);
            server.sendParticles(ParticleTypes.FISHING, splash.getX() + 0.5, splash.getY() + 0.9,
                    splash.getZ() + 0.5, 6, 0.3, 0.05, 0.3, 0.05);
        }
        holder.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putIntArray("RodSeconds", rodSeconds);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int[] saved = tag.getIntArray("RodSeconds");
        System.arraycopy(saved, 0, rodSeconds, 0, Math.min(saved.length, rodSeconds.length));
    }
}
