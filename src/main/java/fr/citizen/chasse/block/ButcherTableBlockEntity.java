package fr.citizen.chasse.block;

import fr.citizen.chasse.ModRegistry;
import fr.citizen.chasse.data.CarcassData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ButcherTableBlockEntity extends BlockEntity {
    @Nullable private CarcassData carcass;

    /** Cache client pour le rendu de la bête posée sur la table. */
    @Nullable public Entity renderDummy;
    @Nullable public String renderDummyKey;

    public ButcherTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.BUTCHER_TABLE_BE.get(), pos, state);
    }

    @Nullable
    public CarcassData getCarcass() {
        return carcass;
    }

    public void setCarcass(@Nullable CarcassData data) {
        this.carcass = data;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (carcass != null) tag.put("Carcass", carcass.save());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        carcass = tag.contains("Carcass") ? CarcassData.load(tag.getCompound("Carcass")).orElse(null) : null;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (carcass != null) tag.put("Carcass", carcass.save());
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        carcass = tag.contains("Carcass") ? CarcassData.load(tag.getCompound("Carcass")).orElse(null) : null;
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        handleUpdateTag(pkt.getTag(), registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
