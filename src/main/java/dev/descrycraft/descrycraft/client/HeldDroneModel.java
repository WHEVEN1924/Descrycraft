package dev.descrycraft.descrycraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.descrycraft.descrycraft.Descrycraft;
import dev.descrycraft.descrycraft.item.DroneModules;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Share the entity mesh and reload lifecycle, with the rotors parked. */
public final class HeldDroneModel implements SpecialModelRenderer<Boolean> {
    public static void register(RegisterSpecialModelRendererEvent event) {
        event.register(Identifier.fromNamespaceAndPath(Descrycraft.MOD_ID, "held_drone"), Definition.CODEC);
    }

    public record Definition() implements SpecialModelRenderer.Unbaked<Boolean> {
        static final MapCodec<Definition> CODEC = MapCodec.unit(new Definition());

        @Override
        public MapCodec<Definition> type() {
            return CODEC;
        }

        @Override
        public HeldDroneModel bake(BakingContext context) {
            return new HeldDroneModel();
        }
    }

    @Override
    public Boolean extractArgument(ItemStack stack) {
        return DroneModules.attackHull(stack);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (float x : new float[]{0, 1}) for (float z : new float[]{0, 1}) {
            output.accept(new Vector3f(x, 0.28F, z));
            output.accept(new Vector3f(x, 0.72F, z));
        }
    }

    @Override
    public void submit(Boolean attack, PoseStack pose, SubmitNodeCollector nodes, int light, int overlay,
                       boolean foil, int outline) {
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        draw(Boolean.TRUE.equals(attack), pose, nodes, light, overlay);
        pose.popPose();
    }

    static void draw(boolean attack, PoseStack pose, SubmitNodeCollector nodes, int light, int overlay) {
        var meshes = DroneMeshes.meshes();
        if (meshes == null) return;
        DroneRenderer.drawParts(pose, nodes, meshes.body(), RenderTypes.entityCutout(DroneMeshes.BODY_TEXTURE),
                light, overlay, Map.of());
        DroneRenderer.drawParts(pose, nodes, meshes.glow(), RenderTypes.eyes(
                attack ? DroneMeshes.RED_GLOW_TEXTURE : DroneMeshes.GLOW_TEXTURE),
                LightCoordsUtil.FULL_BRIGHT, overlay, Map.of());
    }
}
