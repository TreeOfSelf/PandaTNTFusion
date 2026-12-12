package me.TreeOfSelf.PandaTNTFusion;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

// A projectile's hit check walks its whole move every tick and loads (or generates) each chunk on the way on the
// main thread. At pearl cannon speeds that is thousands of chunks in one tick. Instead, a fast projectile whose path
// crosses unloaded chunks waits in place while they load in the background, then moves exactly as vanilla.
// Paths needing more than MaxProjectileChunkLoads chunks would run the server out of memory, so those are removed.
public class FastProjectileGuard {
	public static boolean shouldWait(Entity entity) {
		if (!(entity.level() instanceof ServerLevel level)) return false;
		Vec3 v = entity.getDeltaMovement();
		double speed = v.length();
		if (speed <= PandaTNTConfig.FastProjectileSpeed) return false;
		ServerChunkCache chunks = level.getChunkSource();
		double minY = level.getMinY() - 2, maxY = level.getMaxY() + 2;
		Vec3 from = entity.position();
		int steps = (int) Math.ceil(speed);
		LongOpenHashSet seen = new LongOpenHashSet();
		LongArrayList path = new LongArrayList();
		int missing = 0;
		for (int i = 0; i <= steps; i++) {
			double t = (double) i / steps;
			double y = from.y + v.y * t;
			// above or below the world nothing is loaded for the hit check
			if (y < minY || y > maxY) continue;
			double x = from.x + v.x * t, z = from.z + v.z * t;
			// corners one block out, so a path that grazes a chunk edge still counts that chunk
			for (int c = 0; c < 4; c++) {
				int cx = ((int) Math.floor(x + ((c & 1) == 0 ? -1 : 1))) >> 4;
				int cz = ((int) Math.floor(z + ((c & 2) == 0 ? -1 : 1))) >> 4;
				long key = ChunkPos.pack(cx, cz);
				if (!seen.add(key)) continue;
				path.add(key);
				if (chunks.getChunkNow(cx, cz) == null && ++missing > PandaTNTConfig.MaxProjectileChunkLoads) {
					entity.discard();
					return true;
				}
			}
		}
		if (missing == 0) return false;
		// keep the whole path loaded (not just the missing part) until the projectile can move
		for (int i = 0; i < path.size(); i++) {
			long key = path.getLong(i);
			chunks.addTicketWithRadius(TicketType.PLAYER_SPAWN, new ChunkPos(ChunkPos.getX(key), ChunkPos.getZ(key)), 0);
		}
		return true;
	}
}
