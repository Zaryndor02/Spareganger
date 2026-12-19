package com.spareganger.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.spareganger.block.PodBlock;
import com.spareganger.block.entity.PodBlockEntity;
import com.spareganger.shell.ShellData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.Map;
import java.util.WeakHashMap;

/** Dessine le clone debout dans sa cabine. */
public class PodRenderer implements BlockEntityRenderer<PodBlockEntity> {
    private static final float FLOOR_HEIGHT = 2.0F / 16.0F;
    private static final float SCALE = 0.92F;

    private record Display(ShellData source, DisplayPlayer player) {
    }

    private final Map<PodBlockEntity, Display> displays = new WeakHashMap<>();

    public PodRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PodBlockEntity pod, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        ShellData shell = pod.getShell();
        ClientLevel level = Minecraft.getInstance().level;
        if (shell == null || level == null) {
            displays.remove(pod);
            return;
        }

        Display display = displays.get(pod);
        if (display == null || display.source() != shell) {
            display = new Display(shell, createPlayer(shell, level));
            displays.put(pod, display);
        }

        Direction facing = pod.getBlockState().getValue(PodBlock.FACING);
        display.player().setFacing(facing.toYRot());

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        poseStack.pushPose();
        poseStack.translate(0.5, FLOOR_HEIGHT, 0.5);
        poseStack.scale(SCALE, SCALE, SCALE);
        dispatcher.setRenderShadow(false);
        dispatcher.render(display.player(), 0.0, 0.0, 0.0, 0.0F, partialTick, poseStack, buffer, packedLight);
        dispatcher.setRenderShadow(true);
        poseStack.popPose();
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
