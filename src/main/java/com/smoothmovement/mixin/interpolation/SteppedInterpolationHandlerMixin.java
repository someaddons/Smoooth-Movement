package com.smoothmovement.mixin.interpolation;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.smoothmovement.config.CommonConfiguration;
import com.smoothmovement.time.ClientLevelDeltaTime;
import net.minecraft.world.entity.AbstractInterpolationHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SteppedInterpolationHandler;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SteppedInterpolationHandler.class)
public abstract class SteppedInterpolationHandlerMixin extends AbstractInterpolationHandler
{
    protected SteppedInterpolationHandlerMixin(final Entity entity, final int interpolationSteps)
    {
        super(entity, interpolationSteps);
    }

    @ModifyExpressionValue(method = "doInterpolate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getRelativeTickSpeed()F"))
    private float adjustPlaybackSpeed(final float ticks)
    {
        if (!entity.isAlive() || !(entity.level() instanceof ClientLevelDeltaTime deltaLevel))
        {
            return ticks;
        }

        if ((entity instanceof LivingEntity && CommonConfiguration.config.getCommonConfig().enableLivingEntitySmoothing)
            || (entity instanceof AbstractMinecart && CommonConfiguration.config.getCommonConfig().enableMinecartSmoothing))
        {
            // Vanilla consumes the weighted path before applying its position, including on the first tick.
            return (float) (ticks / Math.clamp(deltaLevel.getSlownessFactor(), 1.0, 10.0));
        }
        return ticks;
    }
}
