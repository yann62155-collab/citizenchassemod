package fr.citizen.chasse.client;

import com.mojang.blaze3d.platform.InputConstants;
import fr.citizen.chasse.CitizenChasse;
import fr.citizen.chasse.ModRegistry;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = CitizenChasse.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    /** Touche pour ramasser une carcasse (Alt gauche par défaut, modifiable dans Options > Commandes). */
    public static final KeyMapping CARRY_KEY = new KeyMapping("key.citizenchasse.carry",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "key.categories.citizenchasse");

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(CARRY_KEY);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModRegistry.CARCASS_ENTITY.get(), CarcassRenderer::new);
        event.registerBlockEntityRenderer(ModRegistry.BUTCHER_TABLE_BE.get(), ButcherTableRenderer::new);
        event.registerBlockEntityRenderer(ModRegistry.ROD_HOLDER_BE.get(), RodHolderRenderer::new);
        event.registerBlockEntityRenderer(ModRegistry.FISH_TABLE_BE.get(), FishTableRenderer::new);
        event.registerBlockEntityRenderer(ModRegistry.WOOD_GRILL_BE.get(), WoodGrillRenderer::new);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModRegistry.FISHING_MENU.get(), FishingScreen::new);
        event.register(ModRegistry.WOOD_OVEN_MENU.get(), WoodOvenScreen::new);
    }

    private ClientSetup() {}
}
