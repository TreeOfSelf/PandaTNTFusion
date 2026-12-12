package me.TreeOfSelf.PandaTNTFusion.mixin;

import me.TreeOfSelf.PandaTNTFusion.FastProjectileGuard;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public class ArrowGuardMixin {
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void pandaTNTFusion$waitForChunks(CallbackInfo ci) {
		if (FastProjectileGuard.shouldWait((AbstractArrow) (Object) this)) ci.cancel();
	}
}
