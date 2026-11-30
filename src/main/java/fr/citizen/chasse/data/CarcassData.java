package fr.citizen.chasse.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.citizen.chasse.CitizenChasse;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Optional;

/**
 * Tout ce qu'il faut savoir sur une carcasse, qu'elle soit au sol,
 * dans l'inventaire ou sur la table de boucher.
 *
 * @param entityType id de l'animal (ex. minecraft:sheep)
 * @param weight     poids en kg
 * @param gutted     vidée ou non
 * @param cuts       coups de couteau de découpe déjà donnés
 * @param meatItem   id de l'objet viande que donne la bête
 * @param look       NBT d'apparence (couleur du mouton, robe du cheval...)
 * @param width      largeur de l'animal vivant
 * @param height     hauteur de l'animal vivant
 */
public record CarcassData(String entityType, float weight, boolean gutted, int cuts, String meatItem,
                          CompoundTag look, float width, float height) {

    public static final Codec<CarcassData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("entity").forGetter(CarcassData::entityType),
            Codec.FLOAT.fieldOf("weight").forGetter(CarcassData::weight),
            Codec.BOOL.optionalFieldOf("gutted", false).forGetter(CarcassData::gutted),
            Codec.INT.optionalFieldOf("cuts", 0).forGetter(CarcassData::cuts),
            Codec.STRING.optionalFieldOf("meat", CitizenChasse.MODID + ":raw_game_meat").forGetter(CarcassData::meatItem),
            CompoundTag.CODEC.optionalFieldOf("look", new CompoundTag()).forGetter(CarcassData::look),
            Codec.FLOAT.optionalFieldOf("width", 0.9f).forGetter(CarcassData::width),
            Codec.FLOAT.optionalFieldOf("height", 0.9f).forGetter(CarcassData::height)
    ).apply(i, CarcassData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CarcassData> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public CarcassData withGutted() {
        return new CarcassData(entityType, weight, true, cuts, meatItem, look, width, height);
    }

    public CarcassData withCuts(int newCuts) {
        return new CarcassData(entityType, weight, gutted, newCuts, meatItem, look, width, height);
    }

    public Optional<EntityType<?>> type() {
        return EntityType.byString(entityType);
    }

    public Component speciesName() {
        return type().<Component>map(EntityType::getDescription).orElse(Component.literal(entityType));
    }

    public Item meat() {
        ResourceLocation rl = ResourceLocation.tryParse(meatItem);
        Item item = rl == null ? Items.AIR : BuiltInRegistries.ITEM.get(rl);
        if (item == Items.AIR) {
            item = BuiltInRegistries.ITEM.get(CitizenChasse.id("raw_game_meat"));
        }
        return item;
    }

    public CompoundTag save() {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow();
    }

    public static Optional<CarcassData> load(CompoundTag tag) {
        return CODEC.parse(NbtOps.INSTANCE, tag).result();
    }
}
