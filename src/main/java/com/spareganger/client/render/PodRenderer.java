package com.spareganger.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.spareganger.block.PodBlock;
import com.spareganger.block.entity.PodBlockEntity;
import com.spareganger.shell.ShellData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

/** Dessine le clone debout dans sa cabine, et sa formation (cuve de gel, hologramme, ligne de scan). */
public class PodRenderer implements BlockEntityRenderer<PodBlockEntity> {
    private static final float FLOOR_HEIGHT = 2.0F / 16.0F;
    private static final float SCALE = 0.92F;
    /** Hauteur (en blocs) parcourue par la ligne de scan : taille du clone dans la cabine. */
    private static final float SCAN_RANGE = 1.8F * SCALE;

    private static final ResourceLocation GEL_SPRITE = ResourceLocation.fromNamespaceAndPath("spareganger", "block/biological_gel_still");
    private static final ResourceLocation WHITE_SPRITE = ResourceLocation.withDefaultNamespace("block/white_concrete");

    private record Display(Object source, boolean building, DisplayPlayer player) {
    }

    private final Map<PodBlockEntity, Display> displays = new WeakHashMap<>();

    public PodRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PodBlockEntity pod, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        ShellData shell = pod.getShell();
        boolean building = shell == null && pod.isIncubating();
        ClientLevel level = Minecraft.getInstance().level;
        if ((shell == null && !building) || level == null) {
            displays.remove(pod);
            return;
        }

        Display display = displays.get(pod);
        Object source = building ? pod.getDna() : shell;
        boolean reuse = display != null && display.building() == building
                && (building ? Objects.equals(display.source(), source) : display.source() == source);
        if (!reuse) {
            DisplayPlayer created = building
                    ? new DisplayPlayer(level, pod.getDna().gameProfile())
                    : createPlayer(shell, level);
            display = new Display(source, building, created);
            displays.put(pod, display);
        }
        DisplayPlayer player = display.player();
        float progress = building ? (float) pod.getProgress() / PodBlockEntity.INCUBATION_TICKS : -1.0F;
        player.buildProgress = progress;
        player.hologram = building;

        Direction facing = pod.getBlockState().getValue(PodBlock.FACING);
        player.setFacing(facing.toYRot());

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        poseStack.pushPose();
        poseStack.translate(0.5, FLOOR_HEIGHT, 0.5);
        poseStack.scale(SCALE, SCALE, SCALE);
        dispatcher.setRenderShadow(false);
        MultiBufferSource entityBuffer = building
                ? new HologramBuffer(buffer, 0.55F, 1.0F, 0.9F, 0.35F + 0.4F * progress)
                : buffer;
        dispatcher.render(player, 0.0, 0.0, 0.0, 0.0F, partialTick, poseStack, entityBuffer,
                building ? 0xF000F0 : packedLight);
        dispatcher.setRenderShadow(true);
        poseStack.popPose();

        if (building) {
            renderTank(facing, progress, poseStack, buffer);
        }
    }

    /** Cuve de gel qui se remplit, et ligne de scan lumineuse qui monte avec l'avancement. */
    private static void renderTank(Direction facing, float progress, PoseStack poseStack, MultiBufferSource buffer) {
        var atlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        TextureAtlasSprite gel = atlas.apply(GEL_SPRITE);
        TextureAtlasSprite white = atlas.apply(WHITE_SPRITE);
        VertexConsumer vc = buffer.getBuffer(RenderType.translucent());
        int light = 0xF000F0;

        poseStack.pushPose();
        float blockYaw = (facing.toYRot() + 180.0F) % 360.0F; // même rotation que le modèle du bloc
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(-blockYaw));
        poseStack.translate(-0.5, 0.0, -0.5);
        Matrix4f m = poseStack.last().pose();
        PoseStack.Pose pose = poseStack.last();

        float x0 = 2 / 16F, x1 = 14 / 16F, z0 = 1.6F / 16F, z1 = 13.9F / 16F;
        // Le gel monte pendant les 40 premiers % puis reste au niveau du torse.
        float level = FLOOR_HEIGHT + Math.min(1.0F, progress / 0.4F) * 1.05F;
        box(vc, pose, x0, FLOOR_HEIGHT, z0, x1, level, z1, gel, 0.35F, 1.0F, 0.45F, 0.55F, light);

        float scan = FLOOR_HEIGHT + progress * SCAN_RANGE;
        float e = 0.012F;
        box(vc, pose, x0, scan - e, z0, x1, scan + e, z1, white, 0.3F, 1.0F, 0.95F, 0.7F, light);
        poseStack.popPose();
    }

    private static void box(VertexConsumer vc, PoseStack.Pose pose, float x0, float y0, float z0,
                            float x1, float y1, float z1, TextureAtlasSprite sprite,
                            float r, float g, float b, float a, int light) {
        // haut
        quad(vc, pose, sprite, r, g, b, a, light, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        // bas
        quad(vc, pose, sprite, r, g, b, a, light, 0, -1, 0, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1);
        // côtés
        quad(vc, pose, sprite, r, g, b, a, light, 0, 0, -1, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        quad(vc, pose, sprite, r, g, b, a, light, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(vc, pose, sprite, r, g, b, a, light, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(vc, pose, sprite, r, g, b, a, light, 1, 0, 0, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose pose, TextureAtlasSprite sprite,
                             float r, float g, float b, float a, int light, float nx, float ny, float nz,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        float u0 = sprite.getU0(), u1 = sprite.getU1(), v0 = sprite.getV0(), v1 = sprite.getV1();
        vertex(vc, pose, ax, ay, az, u0, v1, r, g, b, a, light, nx, ny, nz);
        vertex(vc, pose, bx, by, bz, u0, v0, r, g, b, a, light, nx, ny, nz);
        vertex(vc, pose, cx, cy, cz, u1, v0, r, g, b, a, light, nx, ny, nz);
        vertex(vc, pose, dx, dy, dz, u1, v1, r, g, b, a, light, nx, ny, nz);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v,
                               float r, float g, float b, float a, int light, float nx, float ny, float nz) {
        vc.addVertex(pose, x, y, z).setColor(r, g, b, a).setUv(u, v).setLight(light).setNormal(pose, nx, ny, nz);
    }

    /** La cabine fait 2 blocs de haut : le clone dépasse du bloc de la moitié basse. */
    public net.minecraft.world.phys.AABB getRenderBoundingBox(PodBlockEntity pod) {
        return new net.minecraft.world.phys.AABB(pod.getBlockPos()).expandTowards(0, 1, 0);
    }

    private static DisplayPlayer createPlayer(ShellData shell, ClientLevel level) {
        DisplayPlayer player = new DisplayPlayer(level, shell.owner().gameProfile());
        player.setItemSlot(EquipmentSlot.FEET, shell.stackAt(ShellData.BOOTS).copy());
        player.setItemSlot(EquipmentSlot.LEGS, shell.stackAt(ShellData.LEGGINGS).copy());
        player.setItemSlot(EquipmentSlot.CHEST, shell.stackAt(ShellData.CHESTPLATE).copy());
        player.setItemSlot(EquipmentSlot.HEAD, shell.stackAt(ShellData.HELMET).copy());
        player.setItemSlot(EquipmentSlot.OFFHAND, shell.stackAt(ShellData.OFFHAND).copy());
        player.setItemSlot(EquipmentSlot.MAINHAND, shell.stackAt(shell.selectedSlot()).copy());
        return player;
    }
}
