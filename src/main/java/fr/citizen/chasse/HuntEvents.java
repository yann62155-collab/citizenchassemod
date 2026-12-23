package fr.citizen.chasse;

import fr.citizen.chasse.data.CarcassData;
import fr.citizen.chasse.entity.CarcassEntity;
import fr.citizen.chasse.network.WeightSyncPayload;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Iterator;

@EventBusSubscriber(modid = CitizenChasse.MODID)
public final class HuntEvents {

    /** Chaque animal reçoit un poids dès qu'il apparaît dans le monde. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide) return;
        if (event.getEntity() instanceof Animal animal && HuntLogic.isHuntable(animal)) {
            HuntLogic.getOrAssignWeight(animal);
        }
    }

    /** Quand un joueur commence à voir un animal, on lui envoie son poids. */
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getTarget() instanceof Animal animal
                && HuntLogic.isHuntable(animal)) {
            float w = HuntLogic.getOrAssignWeight(animal);
            PacketDistributor.sendToPlayer(player, new WeightSyncPayload(animal.getId(), w));
        }
    }

    /** À la mort : la viande ne tombe plus, une carcasse reste au sol à la place. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Animal animal)) return;
        Level level = animal.level();
        if (level.isClientSide || animal.isBaby() || !HuntLogic.isHuntable(animal)) return;

        String meat = null;
        Iterator<ItemEntity> it = event.getDrops().iterator();
        while (it.hasNext()) {
            ItemStack s = it.next().getItem();
            if (isMeat(s)) {
                if (meat == null) meat = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
                it.remove(); // la viande viendra de la découpe
            }
        }
        if (meat == null) meat = ModRegistry.RAW_GAME_MEAT.getId().toString();

        float weight = HuntLogic.getOrAssignWeight(animal);
        CarcassData data = new CarcassData(HuntLogic.typeId(animal.getType()), weight, false, 0, meat,
                lookTag(animal), animal.getBbWidth(), animal.getBbHeight());
        level.addFreshEntity(CarcassEntity.create(level, data, animal.position(), animal.getYRot()));
    }

    private static boolean isMeat(ItemStack s) {
        return s.is(ItemTags.MEAT) || s.is(Tags.Items.FOODS_RAW_MEAT) || s.is(Tags.Items.FOODS_COOKED_MEAT);
    }

    /** NBT d'apparence de l'animal (couleur, robe, variante) sans l'inventaire ni le cerveau. */
    private static CompoundTag lookTag(Animal animal) {
        CompoundTag tag = animal.saveWithoutId(new CompoundTag());
        for (String key : new String[]{"Items", "Inventory", "Brain", "Attributes", "Passengers", "leash", "Leash",
                "UUID", "Pos", "Motion", "Rotation", "ActiveEffects", "active_effects", "HandItems", "ArmorItems",
                "neoforge:attachments", "NeoForgeData", "Owner", "LoveCause", "DeathTime", "HurtTime", "Fire", "CustomName", "CustomNameVisible"}) {
            tag.remove(key);
        }
        tag.putShort("DeathTime", (short) 0);
        tag.putShort("HurtTime", (short) 0);
        tag.putFloat("Health", 1f);
        return tag;
    }

    private HuntEvents() {}
}
