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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

/** Dessine le clone debout dans sa cabine, et sa formation (hologramme et vitre ; le gel est dans le modèle du bloc). */
public class PodRenderer implements BlockEntityRenderer<PodBlockEntity> {
    private static final float FLOOR_HEIGHT = 2.0F / 16.0F;
    private static final float SCALE = 0.92F;
    /** Hauteur du clone (en unités locales, avant mise à l'échelle) parcourue par l'impression. */
    private static final float CLONE_HEIGHT = 1.9F;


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
        if (shell == null && !building) {
            displays.remove(pod);
            renderGlassAndGel(cabinFacing, poseStack, buffer);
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

        Direction facing = pod.getBlockState().getValue(PodBlock.FACING);
        player.setFacing(facing.toYRot());

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        poseStack.pushPose();
        poseStack.translate(0.5, FLOOR_HEIGHT, 0.5);
        poseStack.scale(SCALE, SCALE, SCALE);
        dispatcher.setRenderShadow(false);
        if (building) {
            // Impression 3D : partie déjà imprimée = peau réelle, opaque ; reste à imprimer = fantôme holographique.
            org.joml.Vector3f limit = poseStack.last().pose()
                    .transformPosition(0.0F, progress * CLONE_HEIGHT, 0.0F, new org.joml.Vector3f());
            player.hologram = false;
            dispatcher.render(player, 0.0, 0.0, 0.0, 0.0F, partialTick, poseStack,
                    new PrintBuffer(buffer, limit.y(), true, null), packedLight);
            player.hologram = true;
            dispatcher.render(player, 0.0, 0.0, 0.0, 0.0F, partialTick, poseStack,
                    new PrintBuffer(buffer, limit.y(), false, new float[]{0.45F, 1.0F, 0.95F, 0.28F}), 0xF000F0);
            player.hologram = false;
        } else {
            dispatcher.render(player, 0.0, 0.0, 0.0, 0.0F, partialTick, poseStack, buffer, packedLight);
        }
        dispatcher.setRenderShadow(true);
        poseStack.popPose();
        renderGlassAndGel(cabinFacing, poseStack, buffer);
    }

    /**
     * Vitre de la cabine (le gel est dessiné par le modèle du bloc, état gel=true).
     * Dessinés en couleur unie sans écriture de profondeur : ils se mélangent au clone quel que soit l'ordre de rendu.
     */
    private static void renderGlassAndGel(Direction facing, PoseStack poseStack, MultiBufferSource buffer) {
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
        poseStack.popPose();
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
