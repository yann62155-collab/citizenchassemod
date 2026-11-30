package fr.citizen.chasse.entity;

import fr.citizen.chasse.HuntConfig;
import fr.citizen.chasse.ModRegistry;
import fr.citizen.chasse.data.CarcassData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** La bête morte, couchée au sol. Se ramasse avec la touche Alt. */
public class CarcassEntity extends Entity {
    private static final EntityDataAccessor<CompoundTag> DATA = SynchedEntityData.defineId(CarcassEntity.class, EntityDataSerializers.COMPOUND_TAG);

    private int age;

    /** Cache client : animal factice utilisé pour le rendu. */
    @Nullable public Entity renderDummy;
    @Nullable public String renderDummyKey;

    public CarcassEntity(EntityType<? extends CarcassEntity> type, Level level) {
        super(type, level);
    }

    public static CarcassEntity create(Level level, CarcassData data, Vec3 pos, float yaw) {
        CarcassEntity e = new CarcassEntity(ModRegistry.CARCASS_ENTITY.get(), level);
        e.setCarcass(data);
        e.moveTo(pos.x, pos.y, pos.z, yaw, 0f);
        return e;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA, new CompoundTag());
    }

    @Nullable
    public CarcassData getCarcass() {
        CompoundTag tag = this.entityData.get(DATA);
        if (tag != cachedTag) {
            cachedTag = tag;
            cachedData = tag.isEmpty() ? null : CarcassData.load(tag).orElse(null);
        }
        return cachedData;
    }

    @Nullable private CompoundTag cachedTag;
    @Nullable private CarcassData cachedData;

    public void setCarcass(CarcassData data) {
        this.entityData.set(DATA, data.save());
        this.refreshDimensions();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA.equals(key)) this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        CarcassData d = getCarcass();
        if (d == null) return super.getDimensions(pose);
        float length = Math.max(0.5f, Math.max(d.width(), d.height()));
        float thick = Math.max(0.3f, d.width() * 0.8f);
        return EntityDimensions.scalable(Math.min(length, 2.5f), Math.min(thick, 1.5f));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isNoGravity()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        double friction = this.onGround() ? 0.5 : 0.98;
        this.setDeltaMovement(this.getDeltaMovement().multiply(friction, 0.98, friction));

        if (!this.level().isClientSide) {
            if (this.isInLava()) {
                this.discard();
                return;
            }
            age++;
            int lifetimeMinutes = HuntConfig.CARCASS_LIFETIME_MINUTES.get();
            if (lifetimeMinutes > 0 && age > lifetimeMinutes * 60 * 20) {
                this.discard();
            }
        }
    }

    /** Clic droit : on rappelle la bonne touche. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.level().isClientSide) {
            player.displayClientMessage(Component.translatable("message.citizenchasse.use_alt"), true);
        }
        return InteractionResult.SUCCESS;
    }

    public ItemStack toItem() {
        ItemStack stack = new ItemStack(ModRegistry.CARCASS.get());
        CarcassData d = getCarcass();
        if (d != null) stack.set(ModRegistry.CARCASS_DATA.get(), d);
        return stack;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Carcass")) {
            CarcassData.load(tag.getCompound("Carcass")).ifPresent(this::setCarcass);
        }
        this.age = tag.getInt("CarcassAge");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        CarcassData d = getCarcass();
        if (d != null) tag.put("Carcass", d.save());
        tag.putInt("CarcassAge", age);
    }
}
