package com.spareganger.client.render;

import com.spareganger.Spareganger;
import net.minecraft.client.model.PlayerModel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/** Pendant l'incubation, n'affiche que les parties du corps déjà formées. */
@EventBusSubscriber(modid = Spareganger.MOD_ID, value = Dist.CLIENT)
public final class BuildRenderHandler {
    private BuildRenderHandler() {
    }

    @SubscribeEvent
    public static void onRenderPre(RenderLivingEvent.Pre<?, ?> event) {
        if (!(event.getEntity() instanceof DisplayPlayer player) || player.buildProgress < 0.0F
                || !(event.getRenderer().getModel() instanceof PlayerModel<?> model)) {
            return;
        }
        // Ordre de formation : jambes, torse, bras, tête (6 étapes égales).
        float p = player.buildProgress * 6.0F;
        boolean rightLeg = p > 0;
        boolean leftLeg = p > 1;
        boolean body = p > 2;
        boolean rightArm = p > 3;
        boolean leftArm = p > 4;
        boolean head = p > 5;
        model.rightLeg.visible = rightLeg;
        model.rightPants.visible = rightLeg;
        model.leftLeg.visible = leftLeg;
        model.leftPants.visible = leftLeg;
        model.body.visible = body;
        model.jacket.visible = body;
        model.rightArm.visible = rightArm;
        model.rightSleeve.visible = rightArm;
        model.leftArm.visible = leftArm;
        model.leftSleeve.visible = leftArm;
        model.head.visible = head;
        model.hat.visible = head;
    }
}
