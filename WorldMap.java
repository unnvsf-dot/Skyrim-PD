package com.shatteredpixel.shatteredpixeldungeon.skyrim;

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

public class WorldMap implements Bundlable {

    public static final int WIDTH = 16;
    public static final int HEIGHT = 16;

    public enum Biome {
        PLAINS(1, 15, "Равнины Вайтрана"),
        FOREST(2, 12, "Хвойный лес"),
        TUNDRA(3, 5, "Северная тундра"),
        SNOW_MOUNTAINS(4, -10, "Снежные горы"),
        SWAMP(3, 10, "Болота"),
        ASHLANDS(5, 22, "Скалистое нагорье");

        public final int dangerLevel;
        public final int baseTempCelsius;
        public final String displayName;

        Biome(int dangerLevel, int baseTempCelsius, String displayName) {
            this.dangerLevel = dangerLevel;
            this.baseTempCelsius = baseTempCelsius;
            this.displayName = displayName;
        }
    }

    public static class Region implements Bundlable {
        public int x, y;
        public Biome biome = Biome.PLAINS;
        public String settlementName = null;
        public boolean discovered = false;
        public boolean isCity = false;

        public Region() {}

        public Region(int x, int y, Biome biome) {
            this.x = x;
            this.y = y;
            this.biome = biome;
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            bundle.put("x", x);
            bundle.put("y", y);
            bundle.put("biome", biome.name());
            bundle.put("discovered", discovered);
            bundle.put("isCity", isCity);
            if (settlementName != null) bundle.put("settlement", settlementName);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            x = bundle.getInt("x");
            y = bundle.getInt("y");
            biome = Biome.valueOf(bundle.getString("biome"));
            discovered = bundle.getBoolean("discovered");
            isCity = bundle.getBoolean("isCity");
            settlementName = bundle.contains("settlement") ? bundle.getString("settlement") : null;
        }
    }

    public Region[][] grid = new Region[WIDTH][HEIGHT];
    public int playerWorldX = 8;
    public int playerWorldY = 8;

    public WorldMap() {
        generateDefaultTamriel();
    }

    private void generateDefaultTamriel() {
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                Biome b;
                if (y <= 3) b = Biome.SNOW_MOUNTAINS;
                else if (y <= 6) b = Biome.TUNDRA;
                else if (x <= 4 && y >= 10) b = Biome.SWAMP;
                else if (x >= 11) b = Biome.FOREST;
                else b = Biome.PLAINS;
                grid[x][y] = new Region(x, y, b);
            }
        }

        placeCity(8, 8, "Вайтран", Biome.PLAINS, true);
        placeCity(9, 10, "Ривервуд", Biome.FOREST, false);
        placeCity(11, 2, "Винтерхолд", Biome.SNOW_MOUNTAINS, true);
        placeCity(2, 3, "Солитьюд", Biome.SNOW_MOUNTAINS, true);
        placeCity(14, 13, "Рифтен", Biome.FOREST, true);
        placeCity(2, 11, "Маркарт", Biome.ASHLANDS, true);

        grid[playerWorldX][playerWorldY].discovered = true;
    }

    private void placeCity(int x, int y, String name, Biome biome, boolean majorCity) {
        Region r = new Region(x, y, biome);
        r.settlementName = name;
        r.isCity = majorCity;
        grid[x][y] = r;
    }

    public Region currentRegion() {
        return grid[playerWorldX][playerWorldY];
    }

    public boolean movePlayer(int dx, int dy) {
        int nx = playerWorldX + dx;
        int ny = playerWorldY + dy;
        if (nx < 0 || ny < 0 || nx >= WIDTH || ny >= HEIGHT) return false;
        playerWorldX = nx;
        playerWorldY = ny;
        grid[nx][ny].discovered = true;
        return true;
    }

    public boolean fastTravelTo(int targetX, int targetY, SurvivalSystem survival) {
        if (targetX < 0 || targetY < 0 || targetX >= WIDTH || targetY >= HEIGHT) return false;
        Region target = grid[targetX][targetY];
        if (!target.discovered || target.settlementName == null) return false;

        int distance = Math.abs(targetX - playerWorldX) + Math.abs(targetY - playerWorldY);
        int hoursPassed = Math.max(2, distance * 2);

        playerWorldX = targetX;
        playerWorldY = targetY;

        if (survival != null) {
            survival.advanceHours(hoursPassed, target.biome.baseTempCelsius);
        }
        return true;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put("px", playerWorldX);
        bundle.put("py", playerWorldY);
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                bundle.put("r_" + x + "_" + y, grid[x][y]);
            }
        }
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        playerWorldX = bundle.getInt("px");
        playerWorldY = bundle.getInt("py");
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                String key = "r_" + x + "_" + y;
                if (bundle.contains(key)) {
                    grid[x][y] = (Region) bundle.get(key);
                }
            }
        }
    }
}
