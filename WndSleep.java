package com.shatteredpixel.shatteredpixeldungeon.skyrim;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

public class WndSleep extends Window {

    private static final int WIDTH = 132;
    private static final int MARGIN = 4;

    public WndSleep(boolean nearFireOrBed) {
        super();
        float pos = MARGIN;
        RenderedTextBlock title = PixelScene.renderTextBlock(
                nearFireOrBed ? "Отдых и сохранение" : "Привал", 9);
        title.hardlight(TITLE_COLOR);
        title.setPos((WIDTH - title.width()) / 2f, pos);
        add(title);
        pos = title.bottom() + MARGIN * 2;

        for (int h : new int[]{1, 4, 8, 12}) {
            RedButton btn = new RedButton("Спать " + h + " ч.", 7) {
                @Override
                protected void onClick() {
                    SkyrimHooks.onPlayerSleep(h, nearFireOrBed);
                    if (Dungeon.hero != null) {
                        Dungeon.hero.HP = Math.min(Dungeon.hero.HT, Dungeon.hero.HP + h * 15);
                        Dungeon.hero.spend(h * 10f);
                        Dungeon.hero.busy();
                    }
                    hide();
                }
            };
            btn.setRect(MARGIN, pos, WIDTH - MARGIN * 2, 18);
            add(btn);
            pos += 21;
        }
        resize(WIDTH, (int) pos + MARGIN);
    }
}
