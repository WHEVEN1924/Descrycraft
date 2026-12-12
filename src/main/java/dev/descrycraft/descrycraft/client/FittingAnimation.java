package dev.descrycraft.descrycraft.client;

import com.mojang.math.Axis;
import dev.descrycraft.descrycraft.Descrycraft;
import dev.descrycraft.descrycraft.network.FitProgress;
import dev.descrycraft.descrycraft.item.DroneModules;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import dev.descrycraft.descrycraft.server.DroneFitting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(modid = Descrycraft.MOD_ID, value = Dist.CLIENT)
public final class FittingAnimation {
    private static LocalPlayer owner;
    private static int flag, start;
    private static ItemStackRenderState outgoing, incoming;

    static boolean active() {
        return owner != null && owner == Minecraft.getInstance().player;
    }

    private static ItemStackRenderState board(int kind) {
        var state = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, DroneModules.moduleStack(kind),
                ItemDisplayContext.NONE, owner.level(), owner, 0);
        return state;
    }

    static void receive(FitProgress packet, IPayloadContext context) {
        var player = Minecraft.getInstance().player;
        owner = player;
        if (player == null || packet.ticks() >= DroneFitting.DURATION) {
            owner = null;
            return;
        }
        start = player.tickCount - packet.ticks();
        flag = packet.flag();
        outgoing = board(DroneModules.of(owner.getMainHandItem()) & DroneModules.PAYLOADS);
        incoming = board(flag);
    }

    static void tick() {
        var mc = Minecraft.getInstance();
        if (owner != null && (owner != mc.player || !owner.isAlive() || owner.tickCount - start > 220
                || !DroneFitting.eligible(owner.getMainHandItem()))) owner = null;
        while (KeyMappings.FIT.consumeClick()) {
            if (owner == null && mc.player != null && mc.gui.screen() == null && !DroneController.isLinked()
                    && !mc.player.isSpectator() && DroneFitting.eligible(mc.player.getMainHandItem())) {
                mc.gui.setScreen(new FittingWheel(mc.player));
            }
        }
    }

    static void hud(GuiGraphicsExtractor g) {
        if (owner == null || owner != Minecraft.getInstance().player) return;
        int elapsed = Math.clamp(owner.tickCount - start, 0, DroneFitting.DURATION);
        int x = g.guiWidth() / 2, y = g.guiHeight() - 68;
        g.fill(x - 61, y - 3, x + 61, y + 15, 0xCA08121A);
        g.fill(x - 60, y + 11, x - 60 + elapsed * 120 / DroneFitting.DURATION, y + 14, 0xFF66DFDD);
        g.centeredText(Minecraft.getInstance().font, Component.translatable("fit.descrycraft.progress",
                FittingWheel.name(flag), (DroneFitting.DURATION - elapsed + 19) / 20), x, y, -1);
    }

    private static float ease(float t) {
        t = Math.clamp(t, 0F, 1F);
        return t * t * (3 - 2 * t);
    }

    @SubscribeEvent
    public static void hands(RenderHandEvent event) {
        if (owner == null || owner != Minecraft.getInstance().player || DroneController.isLinked()) return;
        var avatar = event.getPlayerState().avatarRenderState;
        if (avatar == null || !heldVisible()) return;
        event.setCanceled(true);
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        var pose = event.getPoseStack();
        float t = Math.clamp((owner.tickCount - start + event.getPartialTick()) / DroneFitting.DURATION, 0F, 1F);
        float lift = ease(t / 0.12F) * ease((1 - t) / 0.12F);
        float side = owner.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        float reach = ease((t - 0.12F) / 0.08F) * ease((0.87F - t) / 0.08F);
        float withdraw = ease((t - 0.34F) / 0.1F) * ease((0.60F - t) / 0.1F);
        float press = reach * (1 - withdraw) * (float) Math.sin(t * Math.PI * 20);
        pose.pushPose();
        pose.translate(side * (0.40F - lift * 0.35F), -0.34F + lift * 0.11F, -0.82F);
        pose.rotateDegrees(Axis.XP, 23 + 12 * lift);
        pose.rotateDegrees(Axis.YP, side * (-28 + lift * 28 + 12 * withdraw));
        pose.rotateDegrees(Axis.ZP, side * (-7 + 7 * lift + 3 * press));
        pose.scale(0.57F, 0.57F, 0.57F);
        HeldDroneModel.draw(true, pose, event.getSubmitNodeCollector(), event.getPackedLight(), OverlayTexture.NO_OVERLAY);
        pose.popPose();
        // At mid-cycle the working hand dips below the frame to exchange the two item models.
        if (t > 0.28F && t < 0.68F) {
            float reveal = ease((t - 0.28F) / 0.055F) * ease((0.68F - t) / 0.065F);
            float carry = ease((t - 0.30F) / 0.17F) * ease((0.66F - t) / 0.16F);
            pose.pushPose();
            pose.translate(-side * (0.05F + 0.22F * carry), -0.14F - 0.43F * carry, -0.61F);
            pose.rotateDegrees(Axis.YP, side * (15 + 18 * carry));
            pose.rotateDegrees(Axis.XP, 32 - 24 * carry);
            float size = 0.16F * reveal;
            pose.scale(size, size, size);
            (t < 0.49F ? outgoing : incoming).submit(pose, event.getSubmitNodeCollector(),
                    event.getPackedLight(), OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        if (avatar.isInvisible) return;
        AvatarRenderer<?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(avatar);
        var skin = avatar.skin.body().texturePath();
        for (int hand : new int[]{1, -1}) {
            boolean working = hand != side;
            float inward = working ? reach * (1 - withdraw) : 0;
            pose.pushPose();
            pose.translate(hand * (0.15F - inward * 0.23F), -0.58F + lift * 0.30F
                    + (working ? 0.12F * inward + 0.035F * press - 0.28F * withdraw : 0), -0.73F);
            pose.rotateDegrees(Axis.XP, -50);
            pose.rotateDegrees(Axis.YP, 182);
            pose.rotateDegrees(Axis.XP, 45);
            pose.rotateDegrees(Axis.ZP, hand * (-41 + inward * 18));
            pose.translate(hand * 0.3F, -1.1F, 0.45F);
            if (hand > 0) renderer.renderRightHand(pose, event.getSubmitNodeCollector(), event.getPackedLight(), skin, avatar.showRightSleeve);
            else renderer.renderLeftHand(pose, event.getSubmitNodeCollector(), event.getPackedLight(), skin, avatar.showLeftSleeve);
            pose.popPose();
        }
    }

    private static boolean heldVisible() {
        return DroneMeshes.isReady() && DroneFitting.eligible(owner.getMainHandItem());
    }
}
