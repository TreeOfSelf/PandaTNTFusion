![image](https://github.com/user-attachments/assets/5895d5ba-241b-4dd0-962e-4c07163599d9)

# PandaTNTFusion

## Description

Attempts to combine TNT explosions in areas with lots of TNT explosions happening at once. This prevents the server from lagging very badly or crashing with large TNT explosions. This does make it so explosions do not have entirely vanilla behavior when the amount of explosions in an area exceeds the configured max amount of TNT primed.

## Configuration

Under ./config/PandaTNTFusion.json

```
{
  "MaxTNTPrimed": 200,
  "BigBlastTNT": 16,
  "BigBlastRadius": 16,
  "HardMaxTNTPrimed": 400,
  "MaxExplosionWorkPerTick": 100000,
  "FastProjectileSpeed": 32.0,
  "MaxProjectileChunkLoads": 4096
}
```
- `MaxTNTPrimed`: primed TNT in the world before chained blasts start combining into nearby TNT
- `BigBlastTNT` / `BigBlastRadius`: over `MaxTNTPrimed`, only blasts with this much TNT this close get combined
- `HardMaxTNTPrimed`: past this, every chained blast gets combined
- `MaxExplosionWorkPerTick`: TNT explosion work allowed in one tick, counted as entities in reach of each blast. Once it is used up, the rest of the TNT due that tick waits for the next one. Thousands of TNT going off in one tick no longer freezes or crashes the server; anything under the limit (about 300 stacked TNT) explodes exactly as vanilla
- `FastProjectileSpeed`: projectiles faster than this (blocks per tick) whose path crosses unloaded chunks wait in place while those chunks load in the background, then move exactly as vanilla, instead of loading every chunk on the way in one tick
- `MaxProjectileChunkLoads`: a fast projectile whose path needs more unloaded chunks than this is removed, since loading that many at once runs the server out of memory

## Try it out
`hardcoreanarchy.gay`   (Deathban Anarchy)  
`sky.hardcoreanarchy.gay`   (Skyblock Anarchy)

## Support

[Support discord here!]( https://discord.gg/3tP3Tqu983)

## License

[CC0](https://creativecommons.org/public-domain/cc0/)
