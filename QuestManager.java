package com.shatteredpixel.shatteredpixeldungeon.skyrim;

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuestManager implements Bundlable {

    public enum Status {
        NOT_STARTED, ACTIVE, COMPLETED, FAILED
    }

    public static class Quest implements Bundlable {
        public String id;
        public String title;
        public TamrielWorld.ProvinceId province;
        public boolean isMainStory;
        public int stage = 0;
        public Status status = Status.NOT_STARTED;

        public Quest() {}

        public Quest(String id, String title, TamrielWorld.ProvinceId province, boolean isMainStory) {
            this.id = id;
            this.title = title;
            this.province = province;
            this.isMainStory = isMainStory;
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            bundle.put("id", id);
            bundle.put("title", title);
            bundle.put("province", province.name());
            bundle.put("main", isMainStory);
            bundle.put("stage", stage);
            bundle.put("status", status.name());
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            id = bundle.getString("id");
            title = bundle.getString("title");
            province = TamrielWorld.ProvinceId.valueOf(bundle.getString("province"));
            isMainStory = bundle.getBoolean("main");
            stage = bundle.getInt("stage");
            status = Status.valueOf(bundle.getString("status"));
        }
    }

    private final Map<String, Quest> quests = new HashMap<>();

    public QuestManager() {
        Quest q1 = new Quest("skyrim_mq_01", "На свободу (Хелген -> Ривервуд)", TamrielWorld.ProvinceId.SKYRIM, true);
        q1.status = Status.ACTIVE;
        q1.stage = 10;
        quests.put(q1.id, q1);

        Quest q2 = new Quest("skyrim_mq_02", "Ветреный Пик", TamrielWorld.ProvinceId.SKYRIM, true);
        quests.put(q2.id, q2);
    }

    public List<Quest> getQuestsForProvince(TamrielWorld.ProvinceId province) {
        List<Quest> result = new ArrayList<>();
        for (Quest q : quests.values()) {
            if (q.province == province) result.add(q);
        }
        return result;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put("count", quests.size());
        int i = 0;
        for (Quest q : quests.values()) {
            bundle.put("q_" + i++, q);
        }
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        quests.clear();
        int count = bundle.getInt("count");
        for (int i = 0; i < count; i++) {
            Quest q = (Quest) bundle.get("q_" + i);
            if (q != null) quests.put(q.id, q);
        }
    }
}
