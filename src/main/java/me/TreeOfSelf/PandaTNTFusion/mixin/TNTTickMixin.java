package me.TreeOfSelf.PandaTNTFusion.mixin;

import me.TreeOfSelf.PandaTNTFusion.ExplosionBudget;
import net.minecraft.world.entity.item.PrimedTnt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PrimedTnt.class)
public class TNTTickMixin {
	// Fuse is out: over this tick's explosion budget, stay primed (fuse at 0) and try again next tick
	@Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/PrimedTnt;discard()V"), cancellable = true)
	private void pandaTNTFusion$budget(CallbackInfo ci) {
		if (!ExplosionBudget.tryExplode((PrimedTnt) (Object) this)) ci.cancel();
	}
}
