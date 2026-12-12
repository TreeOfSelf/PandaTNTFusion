package me.TreeOfSelf.PandaTNTFusion;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.AABB;

// Each blast checks every entity in reach, so N stacked TNT cost N*N. Count that work per tick and hold back
// whatever TNT is left once the budget is spent; it explodes on a later tick instead of all in one frozen tick.
public class ExplosionBudget {
	private static int tick = Integer.MIN_VALUE;
	private static long used;

	public static boolean tryExplode(PrimedTnt tnt) {
		if (!(tnt.level() instanceof ServerLevel level)) return true;
		int now = level.getServer().getTickCount();
		if (now != tick) {
			tick = now;
			used = 0;
		}
		if (used >= PandaTNTConfig.MaxExplosionWorkPerTick) return false;
		double r = ((TNTEntityAccess) tnt).pandaTNTFusion$getPower() * 2.0 + 1.0;
		AABB box = new AABB(tnt.getX() - r, tnt.getY() - r, tnt.getZ() - r, tnt.getX() + r, tnt.getY() + r, tnt.getZ() + r);
		used += level.getEntities((Entity) null, box, e -> true).size();
		return true;
	}
}
