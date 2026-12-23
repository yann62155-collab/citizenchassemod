package fr.citizen.chasse.trap;

import fr.citizen.chasse.HuntConfig;
import fr.citizen.chasse.HuntLogic;
import fr.citizen.chasse.ModRegistry;
import fr.citizen.chasse.data.CarcassData;
import fr.citizen.chasse.fishing.CatchBlockEntity;
import fr.citizen.chasse.fishing.FishingMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Piège à lapin : avec un appât (carotte, carotte dorée, pissenlit), un lapin finit par s'y faire prendre.
 * La prise est une carcasse de lapin (avec son poids), à vider et découper sur la table de boucher,
 * plus sa peau (et parfois une patte de lapin). Le piège s'use à chaque prise.
 */
public class RabbitTrapBlockEntity extends CatchBlockEntity {

    public RabbitTrapBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.RABBIT_TRAP_BE.get(), pos, state, 1, 3, FishingMenu.KIND_RABBIT_BAIT);
        this.items.addListener(c -> updateClosedState());
    }

    @Override
    protected int maxUses() {
        return HuntConfig.TRAP_USES.get();
    }

    /** La porte du piège est fermée tant qu'il y a une prise dedans. */
    private void updateClosedState() {
        if (level == null || level.isClientSide) return;
        BlockState state = getBlockState();
        if (!state.hasProperty(RabbitTrapBlock.CLOSED)) return;
        boolean closed = hasAnyCatch();
        if (state.getValue(RabbitTrapBlock.CLOSED) != closed) {
            level.setBlock(worldPosition, state.setValue(RabbitTrapBlock.CLOSED, closed), 3);
        }
    }

    /** Sol naturel, à l'air libre. */
    public static boolean goodGround(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        boolean natural = below.is(BlockTags.DIRT) || below.is(BlockTags.SAND) || below.is(Blocks.SNOW_BLOCK)
                || below.is(Blocks.GRAVEL);
        return natural && level.getBrightness(LightLayer.SKY, pos) >= 8;
    }

    private static boolean playerNearby(Level level, BlockPos pos) {
        int radius = HuntConfig.TRAP_QUIET_RADIUS.get();
        if (radius <= 0) return false;
        return level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, radius,
                p -> !p.isSpectator()) != null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RabbitTrapBlockEntity trap) {
        if (++trap.tickCounter % 20 != 0) return;
        if (!goodGround(level, pos)) {
            trap.setStatus(STATUS_BAD_GROUND);
            return;
        }
        if (!trap.hasBait()) {
            trap.setStatus(STATUS_NO_BAIT);
            return;
        }
        if (trap.hasAnyCatch() || !trap.hasOutputSpace()) {
            // un lapin pris bloque le piège jusqu'à ce qu'on le vide
            trap.setStatus(STATUS_FULL);
            return;
        }
        if (playerNearby(level, pos)) {
            trap.setStatus(STATUS_NOISE);
            return;
        }
        trap.setStatus(STATUS_OK);
        if (!trap.countdown(HuntConfig.TRAP_MIN_SECONDS.get(), HuntConfig.TRAP_MAX_SECONDS.get())) return;

        ServerLevel server = (ServerLevel) level;
        trap.consumeBait();
        trap.storeCatch(rabbitCatch(server, pos));
        server.playSound(null, pos, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1f, 0.8f);
        server.playSound(null, pos, SoundEvents.RABBIT_HURT, SoundSource.NEUTRAL, 0.6f, 1f);

        if (trap.consumeUse()) {
            trap.dropContents();
            server.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1f, 0.7f);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    /** Carcasse de lapin (poids tiré comme un lapin chassé) + peau, parfois une patte. */
    private static List<ItemStack> rabbitCatch(ServerLevel level, BlockPos pos) {
        RandomSource random = level.random;
        EntityType<?> type = EntityType.RABBIT;
        float width = type.getWidth();
        float height = type.getHeight();
        float weight = HuntLogic.rollWeight(type, width, height, random);

        CompoundTag look = new CompoundTag();
        look.putInt("RabbitType", rabbitVariant(level.getBiome(pos), pos, random));
        look.putFloat("Health", 1f);

        CarcassData data = new CarcassData(HuntLogic.typeId(type), weight, false, 0,
                "minecraft:rabbit", look, width, height);
        ItemStack carcass = new ItemStack(ModRegistry.CARCASS.get());
        carcass.set(ModRegistry.CARCASS_DATA.get(), data);

        List<ItemStack> loot = new ArrayList<>();
        loot.add(carcass);
        loot.add(new ItemStack(Items.RABBIT_HIDE));
        if (random.nextFloat() < 0.1f) loot.add(new ItemStack(Items.RABBIT_FOOT));
        return loot;
    }

    /** Pelage selon le biome, comme les lapins sauvages vanilla. */
    private static int rabbitVariant(Holder<Biome> biome, BlockPos pos, RandomSource random) {
        if (biome.is(Biomes.DESERT)) return 4;                                            // doré
        if (biome.value().coldEnoughToSnow(pos)) return random.nextInt(100) < 80 ? 1 : 3; // blanc / tacheté
        int r = random.nextInt(100);
        return r < 50 ? 0 : (r < 90 ? 5 : 2);                                 // brun, poivre et sel, noir
    }
}
