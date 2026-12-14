package com.dermannico.placethrough.mixin;

import com.dermannico.placethrough.modules.PlaceThroughModule;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GameRenderer.class, priority = 1100)
public abstract class GameRendererMixin {

    @Inject(method = "findCrosshairTarget", at = @At("RETURN"), cancellable = true)
    private void onFindCrosshairTarget(Entity camera, double blockInteractionRange, double entityInteractionRange, float tickProgress, CallbackInfoReturnable<HitResult> cir) {
        HitResult original = cir.getReturnValue();
        if (!(original instanceof EntityHitResult entityHit)) return;

        PlaceThroughModule module = Modules.get().get(PlaceThroughModule.class);
        if (module == null || !module.shouldIgnoreEntity(entityHit.getEntity())) return;

        double safeRange = module.getEffectiveBlockRange(blockInteractionRange);
        HitResult blockHit = camera.raycast(safeRange, tickProgress, false);

        if (blockHit instanceof BlockHitResult) {
            cir.setReturnValue(blockHit);
        }
    }
}
