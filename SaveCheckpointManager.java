package com.shatteredpixel.shatteredpixeldungeon.skyrim;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;

public class SaveCheckpointManager {

    private static final String CHECKPOINT_FILE = "skyrim_checkpoint.dat";

    public static void saveAtSleepCheckpoint(TamrielWorld tamriel, QuestManager quests, SkyrimPlayer player, SurvivalSystem survival) {
        try {
            Bundle bundle = new Bundle();
            bundle.put("tamriel", tamriel);
            bundle.put("quests", quests);
            bundle.put("player", player);
            bundle.put("survival", survival);
            bundle.put("depth", Dungeon.depth);
            FileUtils.bundleToFile(CHECKPOINT_FILE, bundle);
            Dungeon.saveAll();
        } catch (IOException ignored) {
        }
    }

    public static Bundle loadCheckpoint() {
        try {
            return FileUtils.bundleFromFile(CHECKPOINT_FILE);
        } catch (IOException e) {
            return null;
        }
    }
}
