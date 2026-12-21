package dev.farmfps.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.farmfps.Optimizer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelExtractor.class)
class LevelExtractorMixin {
	@Inject(method = "extractVisibleEntities", at = @At("HEAD"))
	private void farmfps$beginFrame(CallbackInfo ci) {
		Optimizer.beginFrame();
	}

	@Inject(method = "isEntityVisible", at = @At("RETURN"), cancellable = true)
	private void farmfps$cull(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) Entity entity) {
		if (cir.getReturnValueZ() && !Optimizer.shouldDraw(entity)) cir.setReturnValue(false);
	}
}
