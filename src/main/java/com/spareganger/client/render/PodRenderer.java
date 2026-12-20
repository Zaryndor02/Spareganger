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
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

/** Dessine le clone debout dans sa cabine, et sa formation (cuve de gel, hologramme, ligne de scan). */
public class PodRenderer implements BlockEntityRenderer<PodBlockEntity> {
    private static final float FLOOR_HEIGHT = 2.0F / 16.0F;
    private static final float SCALE = 0.92F;


    private static final ResourceLocation GEL_SPRITE =
            ResourceLocation.fromNamespaceAndPath("spareganger", "block/biological_gel_still");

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
        if (level == null) {
            return;
        }
        Direction cabinFacing = pod.getBlockState().getValue(PodBlock.FACING);
        boolean gel = shell == null && pod.hasGel();
        if (shell == null && !building) {
            displays.remove(pod);
            renderGlassAndGel(cabinFacing, gel, poseStack, buffer);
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
        player.buildProgress = -1.0F;
        player.hologram = building;

        Direction facing = pod.getBlockState().getValue(PodBlock.FACING);
        player.setFacing(facing.toYRot());

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        poseStack.pushPose();
        poseStack.translate(0.5, FLOOR_HEIGHT, 0.5);
        poseStack.scale(SCALE, SCALE, SCALE);
        dispatcher.setRenderShadow(false);
        // Le clone devient peu à peu opaque et perd sa teinte d'hologramme.
        MultiBufferSource entityBuffer = building
                ? new HologramBuffer(buffer, 0.55F + 0.45F * progress, 1.0F, 0.9F + 0.1F * progress,
                0.06F + 0.94F * progress)
                : buffer;
        dispatcher.render(player, 0.0, 0.0, 0.0, 0.0F, partialTick, poseStack, entityBuffer,
                building ? 0xF000F0 : packedLight);
        dispatcher.setRenderShadow(true);
        poseStack.popPose();
        // Gel et vitre APRÈS le clone : le gel écrit la profondeur et masquerait le clone s'il passait avant.
        renderGlassAndGel(cabinFacing, gel, poseStack, buffer);
    }

    /**
     * Vitre de la cabine, et gel biologique qui la remplit entièrement (si présent).
     * Dessinés en couleur unie sans écriture de profondeur : ils se mélangent au clone quel que soit l'ordre de rendu.
     */
    private static void renderGlassAndGel(Direction facing, boolean gel, PoseStack poseStack, MultiBufferSource buffer) {
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        poseStack.pushPose();
        float blockYaw = (facing.toYRot() + 180.0F) % 360.0F; // même rotation que le modèle du bloc
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(-blockYaw));
        poseStack.translate(-0.5, 0.0, -0.5);
        PoseStack.Pose pose = poseStack.last();

        float top = 1.0F + 13.8F / 16F; // juste sous le plafond de la moitié haute
        // Vitre : un plan fin à l'avant, visible des deux côtés.
        float gz = 1.0F / 16F;
        quad(vc, pose, 0.6F, 0.9F, 1.0F, 0.12F, 2 / 16F, FLOOR_HEIGHT, gz, 14 / 16F, FLOOR_HEIGHT, gz,
                14 / 16F, top, gz, 2 / 16F, top, gz);
        quad(vc, pose, 0.6F, 0.9F, 1.0F, 0.12F, 2 / 16F, top, gz, 14 / 16F, top, gz,
                14 / 16F, FLOOR_HEIGHT, gz, 2 / 16F, FLOOR_HEIGHT, gz);
        if (gel) {
            TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                    .apply(GEL_SPRITE);
            VertexConsumer gelBuffer = buffer.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));
            texturedBox(gelBuffer, pose, sprite, 2 / 16F, FLOOR_HEIGHT, 1.6F / 16F, 14 / 16F, top, 13.9F / 16F);
        }
        poseStack.popPose();
    }

    private static void texturedBox(VertexConsumer vc, PoseStack.Pose pose, TextureAtlasSprite sp,
                                    float x0, float y0, float z0, float x1, float y1, float z1) {
        tq(vc, pose, sp, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        tq(vc, pose, sp, 0, -1, 0, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1);
        tq(vc, pose, sp, 0, 0, -1, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        tq(vc, pose, sp, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        tq(vc, pose, sp, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        tq(vc, pose, sp, 1, 0, 0, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
    }

    private static void tq(VertexConsumer vc, PoseStack.Pose pose, TextureAtlasSprite sp, float nx, float ny, float nz,
                           float ax, float ay, float az, float bx, float by, float bz,
                           float cx, float cy, float cz, float dx, float dy, float dz) {
        float u0 = sp.getU0(), u1 = sp.getU1(), v0 = sp.getV0(), v1 = sp.getV1();
        tv(vc, pose, ax, ay, az, u0, v1, nx, ny, nz);
        tv(vc, pose, bx, by, bz, u0, v0, nx, ny, nz);
        tv(vc, pose, cx, cy, cz, u1, v0, nx, ny, nz);
        tv(vc, pose, dx, dy, dz, u1, v1, nx, ny, nz);
    }

    private static void tv(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v,
                           float nx, float ny, float nz) {
        vc.addVertex(pose, x, y, z).setColor(1.0F, 1.0F, 1.0F, 0.6F).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose, nx, ny, nz);
    }

    private static void box(VertexConsumer vc, PoseStack.Pose pose, float x0, float y0, float z0,
                            float x1, float y1, float z1, float r, float g, float b, float a) {
        quad(vc, pose, r, g, b, a, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0); // haut
        quad(vc, pose, r, g, b, a, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1); // bas
        quad(vc, pose, r, g, b, a, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0); // avant
        quad(vc, pose, r, g, b, a, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1); // arrière
        quad(vc, pose, r, g, b, a, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0); // gauche
        quad(vc, pose, r, g, b, a, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1); // droite
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose pose, float r, float g, float b, float a,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        vc.addVertex(pose, ax, ay, az).setColor(r, g, b, a);
        vc.addVertex(pose, bx, by, bz).setColor(r, g, b, a);
        vc.addVertex(pose, cx, cy, cz).setColor(r, g, b, a);
        vc.addVertex(pose, dx, dy, dz).setColor(r, g, b, a);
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
