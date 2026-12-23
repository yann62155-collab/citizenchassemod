package fr.citizen.chasse.block;

import com.mojang.serialization.MapCodec;
import fr.citizen.chasse.HuntConfig;
import fr.citizen.chasse.HuntLogic;
import fr.citizen.chasse.ModRegistry;
import fr.citizen.chasse.data.CarcassData;
import fr.citizen.chasse.item.KnifeItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Table de boucher.
 * 1. Clic droit avec une carcasse : on la pose sur la table.
 * 2. Clic droit avec le couteau : on vide la bête (donne des abats).
 * 3. Clic droit avec le couteau (plusieurs fois selon le poids) : on découpe, la viande tombe.
 * Accroupi + main vide : on reprend la carcasse.
 */
public class ButcherTableBlock extends BaseEntityBlock {
    public static final MapCodec<ButcherTableBlock> CODEC = simpleCodec(ButcherTableBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 12, 0, 16, 16, 16),
            Block.box(1, 0, 1, 4, 12, 4),
            Block.box(12, 0, 1, 15, 12, 4),
            Block.box(1, 0, 12, 4, 12, 15),
            Block.box(12, 0, 12, 15, 12, 15));

    public ButcherTableBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ButcherTableBlockEntity(pos, state);
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                           InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ButcherTableBlockEntity table)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        CarcassData onTable = table.getCarcass();

        // Poser une carcasse
        if (stack.is(ModRegistry.CARCASS.get())) {
            CarcassData data = stack.get(ModRegistry.CARCASS_DATA.get());
            if (data == null) return ItemInteractionResult.FAIL;
            if (onTable != null) {
                if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.citizenchasse.table_busy"), true);
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide) {
                table.setCarcass(data);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1f, 0.6f);
                player.displayClientMessage(Component.translatable("message.citizenchasse.placed", data.speciesName(),
                        HuntLogic.formatWeight(data.weight())), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // Travailler au couteau
        if (stack.getItem() instanceof KnifeItem) {
            if (onTable == null) {
                if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.citizenchasse.table_empty"), true);
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            Item knife = stack.getItem();
            if (player.getCooldowns().isOnCooldown(knife)) {
                return ItemInteractionResult.CONSUME;
            }
            if (!level.isClientSide) {
                work((ServerLevel) level, pos, player, hand, stack, table, onTable);
                player.getCooldowns().addCooldown(knife, HuntConfig.KNIFE_COOLDOWN_TICKS.get());
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (stack.getItem() instanceof fr.citizen.chasse.fishing.FilletKnifeItem) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.citizenchasse.wrong_knife_meat"), true);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private void work(ServerLevel level, BlockPos pos, Player player, InteractionHand hand, ItemStack knife,
                      ButcherTableBlockEntity table, CarcassData data) {
        double x = pos.getX() + 0.5, y = pos.getY() + 1.05, z = pos.getZ() + 0.5;
        BlockParticleOption blood = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState());

        if (!data.gutted()) {
            // Étape 1 : vider la bête
            table.setCarcass(data.withGutted());
            int offal = HuntLogic.offalCount(data.weight());
            Containers.dropItemStack(level, x, y, z, new ItemStack(ModRegistry.OFFAL.get(), offal));
            level.playSound(null, pos, SoundEvents.SLIME_BLOCK_BREAK, SoundSource.BLOCKS, 1f, 0.8f);
            level.sendParticles(blood, x, y, z, 25, 0.3, 0.1, 0.3, 0.1);
            player.displayClientMessage(Component.translatable("message.citizenchasse.gutted", data.speciesName()), true);
        } else {
            // Étape 2 : découper
            int needed = HuntLogic.cutsNeeded(data.weight());
            int cuts = data.cuts() + 1;
            level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1f, 0.6f + level.random.nextFloat() * 0.3f);
            level.sendParticles(blood, x, y, z, 10, 0.3, 0.1, 0.3, 0.1);
            if (cuts >= needed) {
                int pieces = HuntLogic.meatPieces(data.weight());
                Item meat = data.meat();
                int left = pieces;
                while (left > 0) {
                    int n = Math.min(left, meat.getDefaultMaxStackSize());
                    Containers.dropItemStack(level, x, y, z, new ItemStack(meat, n));
                    left -= n;
                }
                table.setCarcass(null);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8f, 0.8f);
                player.displayClientMessage(Component.translatable("message.citizenchasse.done", pieces, meat.getDescription()), true);
            } else {
                table.setCarcass(data.withCuts(cuts));
                player.displayClientMessage(Component.translatable("message.citizenchasse.cutting", cuts, needed), true);
            }
        }
        knife.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ButcherTableBlockEntity table) || table.getCarcass() == null) {
            return InteractionResult.PASS;
        }
        CarcassData data = table.getCarcass();
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable(data.gutted()
                        ? "message.citizenchasse.hint_cut" : "message.citizenchasse.hint_gut"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            ItemStack stack = new ItemStack(ModRegistry.CARCASS.get());
            stack.set(ModRegistry.CARCASS_DATA.get(), data.withCuts(0));
            if (!player.getInventory().add(stack)) {
                player.displayClientMessage(Component.translatable("message.citizenchasse.inventory_full"), true);
                return InteractionResult.CONSUME;
            }
            table.setCarcass(null);
            level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1f, 0.7f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ButcherTableBlockEntity table
                && table.getCarcass() != null) {
            ItemStack stack = new ItemStack(ModRegistry.CARCASS.get());
            stack.set(ModRegistry.CARCASS_DATA.get(), table.getCarcass().withCuts(0));
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
