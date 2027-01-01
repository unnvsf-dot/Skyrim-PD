package com.shatteredpixel.shatteredpixeldungeon.skyrim;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

public class SkyrimHooks {

    public static TamrielWorld tamriel = new TamrielWorld();
    public static QuestManager quests = new QuestManager();
    public static SkyrimPlayer player = new SkyrimPlayer();
    public static SurvivalSystem survival = new SurvivalSystem();

    public static void initNewGame() {
        tamriel = new TamrielWorld();
        quests = new QuestManager();
        player = new SkyrimPlayer();
        survival = new SurvivalSystem();
        syncDangerLevel();
    }

    public static void syncDangerLevel() {
        int localDanger = tamriel.getActiveMap().currentRegion().biome.dangerLevel;
        Dungeon.depth = localDanger + tamriel.currentProvince.baseLevelOffset - 1;
    }

    public static void onEdgeCrossed(int dx, int dy) {
        if (tamriel.getActiveMap().movePlayer(dx, dy)) {
            syncDangerLevel();
            WorldMap.Region r = tamriel.getActiveMap().currentRegion();
            String place = r.settlementName != null ? r.settlementName : r.biome.displayName;
            GLog.i("Вы вошли в регион: %s", place);
        }
    }

    public static void onPlayerSleep(int hours, boolean nearFireOrBed) {
        int temp = tamriel.getActiveMap().currentRegion().biome.baseTempCelsius;
        survival.sleep(hours, nearFireOrBed, temp);
        player.restFully();
        SaveCheckpointManager.saveAtSleepCheckpoint(tamriel, quests, player, survival);
        GLog.p("Вы проспали %d ч. Игра сохранена (%s).", hours, survival.getFormattedTime());
    }

    public static void applyAppearance(HeroSprite sprite) {
        if (sprite != null) {
            sprite.tint(player.skinColorTint, 0.2f);
        }
    }

    public static boolean tryLoadLastCheckpoint() {
        Bundle b = SaveCheckpointManager.loadCheckpoint();
        if (b == null) return false;
        if (b.contains("tamriel")) tamriel = (TamrielWorld) b.get("tamriel");
        if (b.contains("quests")) quests = (QuestManager) b.get("quests");
        player = (SkyrimPlayer) b.get("player");
        survival = (SurvivalSystem) b.get("survival");
        Dungeon.depth = b.getInt("depth");
        return true;
    }
}
