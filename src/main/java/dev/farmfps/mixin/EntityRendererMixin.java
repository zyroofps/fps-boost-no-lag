package dev.farmfps.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.farmfps.Optimizer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
class EntityRendererMixin {
	@Inject(method = "getShadowRadius", at = @At("HEAD"), cancellable = true)
	private void farmfps$noItemShadow(CallbackInfoReturnable<Float> cir, @Local(argsOnly = true) EntityRenderState state) {
		if (state instanceof ItemEntityRenderState && Optimizer.skipShadow(state.x, state.y, state.z)) {
			cir.setReturnValue(0.0F);
		}
	}
}
