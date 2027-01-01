package com.shatteredpixel.shatteredpixeldungeon.skyrim;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.watabou.utils.Random;

public class SkyrimMobSpawner {

    public static Mob createMobForCurrentRegion() {
        WorldMap.Region region = SkyrimHooks.tamriel.getActiveMap().currentRegion();
        boolean night = SkyrimHooks.survival.isNight();

        switch (region.biome) {
            case SNOW_MOUNTAINS:
                return night ? new Wraith() : (Random.Float() < 0.6f ? new Skeleton() : new Brute());
            case TUNDRA:
                return Random.Float() < 0.5f ? new Skeleton() : new Bat();
            case FOREST:
                return Random.Float() < 0.6f ? new Rat() : new Brute();
            case SWAMP:
                return Random.Float() < 0.5f ? new Bat() : new Wraith();
            case ASHLANDS:
                return Random.Float() < 0.5f ? new Brute() : new Skeleton();
            case PLAINS:
            default:
                return night ? new Skeleton() : new Rat();
        }
    }
}
