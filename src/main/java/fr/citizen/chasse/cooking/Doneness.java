package fr.citizen.chasse.cooking;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public enum Doneness {
    BLEU("bleu", ChatFormatting.DARK_PURPLE, 0.6f, 0.5f, MobEffects.DAMAGE_BOOST, 60 * 20),
    SAIGNANT("saignant", ChatFormatting.RED, 0.8f, 0.7f, MobEffects.MOVEMENT_SPEED, 90 * 20),
    A_POINT("a_point", ChatFormatting.GOLD, 1.0f, 0.8f, MobEffects.REGENERATION, 10 * 20),
    BIEN_CUIT("bien_cuit", ChatFormatting.DARK_GREEN, 0.9f, 0.9f, MobEffects.ABSORPTION, 120 * 20);

    public final String key;
    public final ChatFormatting color;
    public final float nutritionFactor;
    public final float saturation;
    public final Holder<MobEffect> bonus;
    public final int bonusTicks;

    Doneness(String key, ChatFormatting color, float nutritionFactor, float saturation,
             Holder<MobEffect> bonus, int bonusTicks) {
        this.key = key;
        this.color = color;
        this.nutritionFactor = nutritionFactor;
        this.saturation = saturation;
        this.bonus = bonus;
        this.bonusTicks = bonusTicks;
    }

    public MobEffectInstance bonusEffect() {
        return new MobEffectInstance(bonus, bonusTicks, 0);
    }

    public static Doneness byIndex(int i) {
        Doneness[] all = values();
        return all[Math.max(0, Math.min(all.length - 1, i))];
    }
}
