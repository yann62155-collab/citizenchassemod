package fr.citizen.chasse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.citizen.chasse.data.CarcassData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Dessine l'animal mort couché sur le flanc, en réutilisant le vrai modèle
 * de l'animal (marche donc avec les animaux de n'importe quel mod).
 */
public final class DummyRenderer {

    /** Crée (ou récupère en cache) l'animal factice correspondant à la carcasse. */
    @Nullable
    public static Entity getDummy(CarcassData data, Level level, @Nullable Entity cached, @Nullable String cachedKey,
                                  java.util.function.BiConsumer<Entity, String> store) {
        String key = data.entityType() + "|" + data.look().hashCode();
        if (cached != null && key.equals(cachedKey)) return cached;
        Entity dummy = data.type().map(t -> t.create(level)).orElse(null);
        if (dummy != null) {
            try {
                dummy.load(data.look().copy());
            } catch (Exception ignored) {
                // apparence par défaut si le NBT ne se charge pas
            }
            dummy.setYRot(0f);
            dummy.yRotO = 0f;
            dummy.setXRot(0f);
            if (dummy instanceof LivingEntity living) {
                living.yBodyRot = living.yBodyRotO = 0f;
                living.yHeadRot = living.yHeadRotO = 0f;
                living.deathTime = 0;
                living.hurtTime = 0;
            }
        }
        store.accept(dummy, key);
        return dummy;
    }

    /** Rend l'animal couché. L'origine du PoseStack doit être au sol, au centre. */
    public static void renderLying(Entity dummy, CarcassData data, float yaw, float partialTick,
                                   PoseStack pose, MultiBufferSource buffers, int light) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        float w = data.width();
        float h = data.height();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.translate(h / 2f, w / 2f, 0f);
        pose.mulPose(Axis.ZP.rotationDegrees(90f));
        try {
            dispatcher.getRenderer(dummy).render(dummy, 0f, partialTick, pose, buffers, light);
        } catch (Exception ignored) {
            // certains modèles d'autres mods peuvent refuser d'être rendus hors du monde
        }
        pose.popPose();
    }

    private DummyRenderer() {}
}
