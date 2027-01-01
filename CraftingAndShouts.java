package com.shatteredpixel.shatteredpixeldungeon.skyrim;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;

public class CraftingAndShouts {

    public enum Shout {
        UNRELENTING_FORCE("Фус Ро Да", 25, "Безжалостная сила"),
        FIRE_BREATH("Йол Тор Шул", 35, "Огненное дыхание"),
        ICE_FORM("Ииз Слен Нус", 30, "Ледяная форма");

        public final String dragonWords;
        public final int staminaCost;
        public final String displayName;

        Shout(String dragonWords, int staminaCost, String displayName) {
            this.dragonWords = dragonWords;
            this.staminaCost = staminaCost;
            this.displayName = displayName;
        }
    }

    public static boolean useShout(Shout shout) {
        SkyrimPlayer p = SkyrimHooks.player;
        if (p.stamina < shout.staminaCost) {
            GLog.w("Недостаточно выносливости для крика %s!", shout.dragonWords);
            return false;
        }
        p.stamina -= shout.staminaCost;
        int center = Dungeon.hero.pos;
        Dungeon.hero.sprite.centerEmitter().burst(BlastParticle.FACTORY, 14);
        GLog.p("%s!", shout.dragonWords);

        for (int dir : PathFinder.NEIGHBOURS8) {
            int cell = center + dir;
            if (cell < 0 || cell >= Dungeon.level.length()) continue;
            Char ch = Actor.findChar(cell);
            if (ch != null && ch != Dungeon.hero) {
                if (shout == Shout.UNRELENTING_FORCE) {
                    ch.damage(12 + p.level * 2, shout);
                    Buff.affect(ch, Paralysis.class, 2f);
                } else if (shout == Shout.FIRE_BREATH) {
                    GameScene.add(Blob.seed(cell, 4, Fire.class));
                    ch.damage(10 + p.level * 2, shout);
                } else if (shout == Shout.ICE_FORM) {
                    Buff.affect(ch, Chill.class, 6f);
                    ch.damage(6 + p.level, shout);
                }
                CellEmitter.get(cell).burst(BlastParticle.FACTORY, 5);
            }
        }
        p.gainSkillXp(SkyrimPlayer.Skill.DESTRUCTION, 18f);
        return true;
    }
}
