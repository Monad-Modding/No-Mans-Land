package com.farcr.nomansland.client.event;

import com.farcr.nomansland.NoMansLand;
import com.farcr.nomansland.client.handler.CarvingClientHandler;
import com.farcr.nomansland.client.handler.InvertedBellClientHandler;
import com.farcr.nomansland.client.renderer.DialogueRenderer;
import com.farcr.nomansland.client.renderer.FriendMoonRenderer;
import com.farcr.nomansland.client.renderer.dreams.ClientDreamRenderer;
import com.farcr.nomansland.common.dreams.dreamtypes.MoonlightDreamType;
import com.farcr.nomansland.common.extension.LivingEntityExtension;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = NoMansLand.MODID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onClientLogOut(ClientPlayerNetworkEvent.LoggingOut event) {
        FriendMoonRenderer.destroy();
        ClientDreamRenderer.destroy();
        DialogueRenderer.setCurrentState(null);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) FriendMoonRenderer.getInstance().tickClientState();
        if (mc.player == null) return;
        InvertedBellClientHandler.instance.tick();
        CarvingClientHandler.instance.tick();
    }

    @SubscribeEvent
    public static void onClickEvent(InputEvent.InteractionKeyMappingTriggered event) {
        if (((LivingEntityExtension)Minecraft.getInstance().player).nml$getBellParalysis() > 0) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    @SubscribeEvent
    public static void calculatePlayerTurn(CalculatePlayerTurnEvent event) {
        if (ClientDreamRenderer.getInstance().dreamShouldRender()
        && ClientDreamRenderer.getInstance().getDreamClientInstance()
            instanceof MoonlightDreamType.MoonlightDreamTypeInstance moonlightDreamType
        && moonlightDreamType.moonPresenceTime > 0)
            event.setCinematicCameraEnabled(true);
    }

    @SubscribeEvent
    public static void renderLevelStage(RenderLevelStageEvent event) {
        if(event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES && CarvingClientHandler.instance.isChiseling()) {
            CarvingClientHandler.instance.render(event.getPoseStack(), event.getLevelRenderer(), event.getCamera(), event.getPartialTick());
        }
    }

    @SubscribeEvent
    public static void playerAttack(PlayerInteractEvent.LeftClickBlock event) {
        if(event.getLevel().isClientSide() && CarvingClientHandler.instance.isChiseling()) {
            CarvingClientHandler.instance.clear();
        }
    }

    @SubscribeEvent
    public static void playerAttack(PlayerInteractEvent.LeftClickEmpty event) {
        if(CarvingClientHandler.instance.isChiseling()) {
            CarvingClientHandler.instance.clear();
        }
    }

}
