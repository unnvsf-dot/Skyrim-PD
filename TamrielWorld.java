package com.shatteredpixel.shatteredpixeldungeon.skyrim;

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.EnumMap;
import java.util.Map;

public class TamrielWorld implements Bundlable {

    public enum ProvinceId {
        SKYRIM("Скайрим", true, 1),
        CYRODIIL("Сиродиил", false, 10),
        MORROWIND("Морровинд", false, 15),
        HAMMERFELL("Хаммерфелл", false, 12),
        HIGH_ROCK("Хай Рок", false, 10),
        SUMMERSET("Саммерсет", false, 20),
        VALENWOOD("Валенвуд", false, 14),
        ELSWEYR("Эльсвейр", false, 14),
        BLACK_MARSH("Чернотопье", false, 18);

        public final String displayName;
        public final boolean releasedInBuild;
        public final int baseLevelOffset;

        ProvinceId(String displayName, boolean releasedInBuild, int baseLevelOffset) {
            this.displayName = displayName;
            this.releasedInBuild = releasedInBuild;
            this.baseLevelOffset = baseLevelOffset;
        }
    }

    public ProvinceId currentProvince = ProvinceId.SKYRIM;
    private final Map<ProvinceId, WorldMap> provinceMaps = new EnumMap<>(ProvinceId.class);

    public TamrielWorld() {
        provinceMaps.put(ProvinceId.SKYRIM, new WorldMap());
    }

    public WorldMap getActiveMap() {
        WorldMap map = provinceMaps.get(currentProvince);
        if (map == null) {
            map = new WorldMap();
            provinceMaps.put(currentProvince, map);
        }
        return map;
    }

    public boolean travelToProvince(ProvinceId target, int entryX, int entryY, SurvivalSystem survival) {
        if (!target.releasedInBuild) return false;
        currentProvince = target;
        WorldMap map = getActiveMap();
        map.playerWorldX = Math.max(0, Math.min(WorldMap.WIDTH - 1, entryX));
        map.playerWorldY = Math.max(0, Math.min(WorldMap.HEIGHT - 1, entryY));
        map.currentRegion().discovered = true;
        if (survival != null) {
            survival.advanceHours(48, map.currentRegion().biome.baseTempCelsius);
        }
        return true;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put("currentProvince", currentProvince.name());
        for (Map.Entry<ProvinceId, WorldMap> entry : provinceMaps.entrySet()) {
            bundle.put("prov_" + entry.getKey().name(), entry.getValue());
        }
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        currentProvince = ProvinceId.valueOf(bundle.getString("currentProvince"));
        provinceMaps.clear();
        for (ProvinceId id : ProvinceId.values()) {
            String key = "prov_" + id.name();
            if (bundle.contains(key)) {
                provinceMaps.put(id, (WorldMap) bundle.get(key));
            }
        }
        if (!provinceMaps.containsKey(ProvinceId.SKYRIM)) {
            provinceMaps.put(ProvinceId.SKYRIM, new WorldMap());
        }
    }
}
