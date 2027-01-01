package com.shatteredpixel.shatteredpixeldungeon.skyrim;

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.EnumMap;
import java.util.Map;

public class SkyrimPlayer implements Bundlable {

    public enum Race {
        NORD("Норд", 0xFFE6C8B4, 15, 0),
        IMPERIAL("Имперец", 0xFFD9B296, 10, 10),
        DARK_ELF("Данмер", 0xFF6B7080, 0, 15),
        KHAJIIT("Каджит", 0xFFC29B61, 5, 5),
        ARGONIAN("Аргонианин", 0xFF4F7A65, 5, 5),
        BRETON("Бретон", 0xFFDEC3AF, 0, 20);

        public final String displayName;
        public final int defaultSkinTint;
        public final int frostResistPct;
        public final int magicResistPct;

        Race(String displayName, int defaultSkinTint, int frostResistPct, int magicResistPct) {
            this.displayName = displayName;
            this.defaultSkinTint = defaultSkinTint;
            this.frostResistPct = frostResistPct;
            this.magicResistPct = magicResistPct;
        }
    }

    public enum Skill {
        ONE_HANDED, TWO_HANDED, ARCHERY, BLOCK, HEAVY_ARMOR, LIGHT_ARMOR,
        SNEAK, ALCHEMY, SMITHING, DESTRUCTION, RESTORATION, ILLUSION
    }

    public Race race = Race.NORD;
    public int skinColorTint = 0xFFE6C8B4;
    public int hairColorTint = 0xFF4A3525;
    public int hairStyleIndex = 0;
    public String characterName = "Довакин";

    public int maxMagicka = 100;
    public int magicka = 100;
    public int maxStamina = 100;
    public int stamina = 100;

    public int level = 1;
    public int perkPoints = 0;
    public int xpTowardLevel = 0;

    private final Map<Skill, Integer> skillLevels = new EnumMap<>(Skill.class);
    private final Map<Skill, Float> skillProgress = new EnumMap<>(Skill.class);

    public SkyrimPlayer() {
        for (Skill s : Skill.values()) {
            skillLevels.put(s, 15);
            skillProgress.put(s, 0f);
        }
    }

    public boolean gainSkillXp(Skill skill, float amount) {
        int current = skillLevels.get(skill);
        if (current >= 100) return false;

        float progress = skillProgress.get(skill) + amount;
        float needed = 100f + current * 10f;

        if (progress >= needed) {
            skillLevels.put(skill, current + 1);
            skillProgress.put(skill, progress - needed);
            xpTowardLevel += current;
            if (xpTowardLevel >= level * 100) {
                xpTowardLevel = 0;
                level++;
                perkPoints++;
            }
            return true;
        } else {
            skillProgress.put(skill, progress);
            return false;
        }
    }

    public int getSkill(Skill skill) {
        return skillLevels.get(skill);
    }

    public void restFully() {
        magicka = maxMagicka;
        stamina = maxStamina;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put("race", race.name());
        bundle.put("skinTint", skinColorTint);
        bundle.put("hairTint", hairColorTint);
        bundle.put("hairStyle", hairStyleIndex);
        bundle.put("name", characterName);
        bundle.put("maxMagicka", maxMagicka);
        bundle.put("magicka", magicka);
        bundle.put("maxStamina", maxStamina);
        bundle.put("stamina", stamina);
        bundle.put("level", level);
        bundle.put("perkPoints", perkPoints);
        bundle.put("xpTowardLevel", xpTowardLevel);
        for (Skill s : Skill.values()) {
            bundle.put("sk_lvl_" + s.name(), skillLevels.get(s));
            bundle.put("sk_xp_" + s.name(), skillProgress.get(s));
        }
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        race = Race.valueOf(bundle.getString("race"));
        skinColorTint = bundle.getInt("skinTint");
        hairColorTint = bundle.getInt("hairTint");
        hairStyleIndex = bundle.getInt("hairStyle");
        characterName = bundle.getString("name");
        maxMagicka = bundle.getInt("maxMagicka");
        magicka = bundle.getInt("magicka");
        maxStamina = bundle.getInt("maxStamina");
        stamina = bundle.getInt("stamina");
        level = bundle.getInt("level");
        perkPoints = bundle.getInt("perkPoints");
        xpTowardLevel = bundle.getInt("xpTowardLevel");
        for (Skill s : Skill.values()) {
            skillLevels.put(s, bundle.getInt("sk_lvl_" + s.name()));
            skillProgress.put(s, bundle.getFloat("sk_xp_" + s.name()));
        }
    }
}
