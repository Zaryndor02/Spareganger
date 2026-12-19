package com.spareganger.event;

import com.spareganger.Spareganger;
import com.spareganger.registry.ModFluidTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Le gel biologique ralentit les créatures qui s'y trouvent, comme du miel (côté client et serveur). */
@EventBusSubscriber(modid = Spareganger.MOD_ID)
public final class GelSlowdownHandler {
    private static final Vec3 SLOWDOWN = new Vec3(0.7, 0.85, 0.7);

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity living
                && living.isInFluidType(ModFluidTypes.BIOLOGICAL_GEL.get())) {
            living.makeStuckInBlock(Blocks.HONEY_BLOCK.defaultBlockState(), SLOWDOWN);
        }
    }

    private GelSlowdownHandler() {
    }
}
