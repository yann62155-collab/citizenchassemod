package fr.citizen.chasse.fishing;

import com.mojang.serialization.MapCodec;
import fr.citizen.chasse.HuntConfig;
import fr.citizen.chasse.ModRegistry;
import fr.citizen.chasse.item.KnifeItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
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
 * Table de poissonnier.
 * Clic droit avec des poissons : on les pose (toute la pile).
 * Clic droit avec le couteau à fileter : un poisson est taillé en filets.
 * Accroupi + main vide : on reprend les poissons.
 */
public class FishTableBlock extends BaseEntityBlock {
    public static final MapCodec<FishTableBlock> CODEC = simpleCodec(FishTableBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 12, 0, 16, 16, 16),
            Block.box(1, 0, 1, 4, 12, 4),
            Block.box(12, 0, 1, 15, 12, 4),
            Block.box(1, 0, 12, 4, 12, 15),
            Block.box(12, 0, 12, 15, 12, 15));

    public FishTableBlock(Properties properties) {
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
        return new FishTableBlockEntity(pos, state);
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                           InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FishTableBlockEntity table)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        ItemStack onTable = table.getFish();

        // Couteau à fileter
        if (stack.getItem() instanceof FilletKnifeItem) {
            if (onTable.isEmpty()) {
                if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.citizenchasse.fish_table_empty"), true);
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if (player.getCooldowns().isOnCooldown(stack.getItem())) return ItemInteractionResult.CONSUME;
            if (!level.isClientSide) {
                fillet((ServerLevel) level, pos, player, hand, stack, table, onTable);
                player.getCooldowns().addCooldown(stack.getItem(), Math.max(1, HuntConfig.KNIFE_COOLDOWN_TICKS.get() / 2));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // Mauvais couteau
        if (stack.getItem() instanceof KnifeItem) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.citizenchasse.wrong_knife_fish"), true);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // Poser des poissons
        if (FishingLogic.filletFor(stack) != null) {
            if (!onTable.isEmpty() && !ItemStack.isSameItemSameComponents(onTable, stack)) {
                if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.citizenchasse.fish_table_busy"), true);
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            int space = stack.getMaxStackSize() - onTable.getCount();
            if (space <= 0) return ItemInteractionResult.sidedSuccess(level.isClientSide);
            if (!level.isClientSide) {
                int move = Math.min(space, stack.getCount());
                ItemStack newStack = onTable.isEmpty() ? stack.copyWithCount(move) : onTable.copyWithCount(onTable.getCount() + move);
                table.setFish(newStack);
                if (!player.getAbilities().instabuild) stack.shrink(move);
                level.playSound(null, pos, SoundEvents.COD_FLOP, SoundSource.BLOCKS, 0.8f, 1f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (stack.is(net.minecraft.world.item.Items.PUFFERFISH)) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.citizenchasse.not_filletable"), true);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private void fillet(ServerLevel level, BlockPos pos, Player player, InteractionHand hand, ItemStack knife,
                        FishTableBlockEntity table, ItemStack onTable) {
        FishingLogic.Fillet fillet = FishingLogic.filletFor(onTable);
        if (fillet == null) return;
        double x = pos.getX() + 0.5, y = pos.getY() + 1.05, z = pos.getZ() + 0.5;
        Containers.dropItemStack(level, x, y, z, new ItemStack(fillet.item(), fillet.count()));
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, onTable.copyWithCount(1)), x, y, z,
                8, 0.2, 0.05, 0.2, 0.05);
        level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.8f, 1.3f);

        ItemStack rest = onTable.copy();
        rest.shrink(1);
        table.setFish(rest);
        player.displayClientMessage(Component.translatable("message.citizenchasse.filleted",
                fillet.count(), fillet.item().getDescription(), rest.getCount()), true);
        knife.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FishTableBlockEntity table) || table.getFish().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.citizenchasse.hint_fillet"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            ItemStack fish = table.getFish().copy();
            if (!player.getInventory().add(fish)) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, fish);
            }
            table.setFish(ItemStack.EMPTY);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FishTableBlockEntity table
                && !table.getFish().isEmpty()) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, table.getFish());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
