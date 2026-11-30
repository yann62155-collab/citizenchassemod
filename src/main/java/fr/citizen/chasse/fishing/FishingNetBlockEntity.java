package fr.citizen.chasse.fishing;

import fr.citizen.chasse.HuntConfig;
import fr.citizen.chasse.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/** Filet posé dans l'eau : avec un appât, il attrape des poissons tout seul et s'use à chaque prise. */
public class FishingNetBlockEntity extends CatchBlockEntity {

    public FishingNetBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.FISHING_NET_BE.get(), pos, state, 1, 9, FishingMenu.KIND_FISH_BAIT);
    }

    @Override
    protected int maxUses() {
        return HuntConfig.NET_USES.get();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FishingNetBlockEntity net) {
        if (++net.tickCounter % 20 != 0) return;
        if (!FishingLogic.netHasWater(level, pos)) {
            net.setStatus(STATUS_NO_WATER);
            return;
        }
        if (!net.hasBait()) {
            net.setStatus(STATUS_NO_BAIT);
            return;
        }
        if (!net.hasOutputSpace()) {
            net.setStatus(STATUS_FULL);
            return;
        }
        net.setStatus(STATUS_OK);
        if (!net.countdown(HuntConfig.NET_MIN_SECONDS.get(), HuntConfig.NET_MAX_SECONDS.get())) return;

        ServerLevel server = (ServerLevel) level;
        net.consumeBait();
        net.storeCatch(FishingLogic.roll(server, pos, new ItemStack(ModRegistry.FISHING_NET_ITEM.get()),
                BuiltInLootTables.FISHING_FISH));
        server.playSound(null, pos, SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.BLOCKS, 0.6f, 1.0f);
        server.sendParticles(ParticleTypes.FISHING, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                8, 0.3, 0.05, 0.3, 0.05);

        if (net.consumeUse()) {
            // Le filet est usé : il se déchire, son contenu tombe.
            net.dropContents();
            server.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1f, 0.6f);
            BlockState after = state.getFluidState().isEmpty() ? Blocks.AIR.defaultBlockState()
                    : Blocks.WATER.defaultBlockState();
            level.setBlock(pos, after, 3);
        }
    }
}
