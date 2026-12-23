package com.bantay.barangay;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** All game rules. No Android code here. Distances are in grid cells, time in seconds. */
public class Game {
    public static final int ROWS = 5, COLS = 9;

    // ---------- Defenders ----------
    public static final int PALAY = 0, BAWANG = 1, LOLA = 2, ASIN = 3, SILI = 4, KALAMANSI = 5,
            PAROL = 6, ALBULARYO = 7, TIRADOR = 8, SINIGANG = 9, KAMPANA = 10, BUNTOT = 11;
    public static final int DEFENDERS = 12;
    public static final String[] D_NAME = {"Palay", "Bawang", "Lola Walis", "Asin", "Sili Bomb", "Kalamansi",
            "Parol", "Albularyo", "Tirador", "Sinigang", "Kampana", "Buntot Pagi"};
    public static final int[] D_COST = {50, 50, 75, 100, 125, 150, 125, 125, 175, 200, 150, 225};
    public static final float[] D_HP = {200, 1600, 450, 250, 9999, 250, 300, 250, 250, 300, 400, 600};
    /** Seconds before the same card can be used again. */
    public static final float[] D_RECHARGE = {5, 18, 6, 6, 30, 7, 10, 15, 12, 10, 25, 14};
    public static final String[] D_DESC = {
            "Grows palay, the rice you spend to place defenders.",
            "Tough garlic garland that holds monsters back.",
            "Sweeps nearby monsters with her walis. Ground only.",
            "Throws salt down the lane. Also hits flyers.",
            "Explodes on the 8 tiles around it. One use.",
            "Sour shots that slow monsters down.",
            "Star light that hits flyers and reveals the Multo.",
            "Healer. Restores nearby defenders.",
            "Slingshot: slow but very strong. Also hits flyers.",
            "Lobs hot soup that splashes a group. Ground only.",
            "Church bell that stuns monsters in 3 lanes.",
            "Stingray tail whip. Heavy hits on everything close."};

    // ---------- Monsters ----------
    public static final int ASWANG = 0, TIYANAK = 1, DUWENDE = 2, SIGBIN = 3, MANANANGGAL = 4, KAPRE = 5,
            TIKBALANG = 6, MULTO = 7, SANTELMO = 8, MANGKUKULAM = 9, NUNO = 10, BUNGISNGIS = 11, BAKUNAWA = 12;
    public static final int MONSTERS = 13;
    public static final String[] M_NAME = {"Aswang", "Tiyanak", "Duwende", "Sigbin", "Manananggal", "Kapre",
            "Tikbalang", "Multo", "Santelmo", "Mangkukulam", "Nuno sa Punso", "Bungisngis", "Bakunawa"};
    public static final float[] M_HP = {200, 130, 90, 260, 220, 1300, 420, 260, 300, 320, 500, 2200, 3500};
    public static final float[] M_SPEED = {.17f, .30f, .34f, .28f, .20f, .11f, .27f, .18f, .20f, .15f, .12f, .11f, .040f};
    public static final float[] M_DPS = {45, 30, 20, 50, 0, 80, 55, 40, 90, 35, 40, 0, 90};
    static final int[] M_WEIGHT = {1, 1, 1, 2, 3, 6, 3, 3, 3, 3, 5, 9, 0};
    public static final String[] M_DESC = {
            "The usual night prowler.",
            "Small, crying, and quick.",
            "Tiny and speedy, but weak.",
            "A fast creature that walks backward.",
            "Flies over your defenders. Use Asin, Parol or Tirador.",
            "Cigar-smoking tree giant. Very tough.",
            "Leaps over the first defender it meets.",
            "Fades away and cannot be hurt, unless a Parol is in its lane.",
            "Fireball spirit. Burns fast and cannot be slowed.",
            "Curses your defenders from a distance.",
            "Old mound dweller who calls Duwende.",
            "Laughing giant who smashes defenders.",
            "The moon-eating serpent. Fills three lanes!"};

    // ---------- Sounds (files in res/raw) ----------
    public static final String[] SOUND_NAMES = {"click", "place", "remove", "collect", "hit", "die", "chomp", "warning", "carabao", "win", "lose", "boom", "d_palay", "d_bawang", "d_lola", "d_asin", "d_sili", "d_kalamansi", "d_parol", "d_albularyo", "d_tirador", "d_sinigang", "d_kampana", "d_buntot", "m_aswang", "m_tiyanak", "m_duwende", "m_sigbin", "m_manananggal", "m_kapre", "m_tikbalang", "m_multo", "m_santelmo", "m_mangkukulam", "m_nuno", "m_bungisngis", "m_bakunawa"};
    public static final int S_CLICK = 0, S_PLACE = 1, S_REMOVE = 2, S_COLLECT = 3, S_HIT = 4, S_DIE = 5, S_CHOMP = 6, S_WARNING = 7, S_CARABAO = 8, S_WIN = 9, S_LOSE = 10, S_BOOM = 11;
    /** First defender sound and first monster sound; add the type number. */
    public static final int S_DEFENDER = 12, S_MONSTER = 24;
    /** Sounds waiting to be played; the screen empties this list every frame. */
    public final List<Integer> sounds = new ArrayList<Integer>();

    // ---------- Books and levels ----------
    public static final int BOOKS = 5, PER_BOOK = 12, LEVELS = BOOKS * PER_BOOK, ENDLESS = 0;
    public static final String[] BOOK_NAME = {"The Barangay", "Rainy Rice Terraces", "The Misty Forest",
            "Stormy Shore", "Blood Moon"};
    public static final String[] BOOK_TWIST = {"Guard the barangay until morning.",
            "Rain brings more palay, but monsters are tougher.",
            "Fog hides the far side. A Parol clears its lane.",
            "Strong winds make monsters faster.",
            "The red moon makes monsters much stronger. Start with extra palay."};
    public static final String[] BOSS_NAME = {"BAKUNAWA", "KING KAPRE", "ASWANG QUEEN", "TIKBALANG CHIEF",
            "BLOOD BAKUNAWA"};
    static final int[] BOSS_TYPE = {BAKUNAWA, KAPRE, ASWANG, TIKBALANG, BAKUNAWA};
    public static final String[] LEVEL_NAME = {"Endless Night",
            "First Night", "Crying in the Dark", "Little People", "Wings at Midnight", "The Balete Tree",
            "Horse Trail", "Haunted House", "Fire in the Fields", "The Witch", "The Anthill", "Laughing Giant",
            "Bakunawa",
            "First Raindrops", "Muddy Paths", "Frog Chorus", "Flooded Steps", "Rice Thieves", "Thunder Hill",
            "Broken Bridge", "Scarecrow Field", "Night Harvest", "The Old Granary", "Monsoon", "King Kapre",
            "Edge of the Woods", "Whispering Vines", "Lost Trail", "Firefly Hollow", "Hollow Log",
            "Spider Silk", "Sunken Grove", "Echo Cave", "Witch's Garden", "Deep Roots", "Heart of Mist",
            "Aswang Queen",
            "Salty Breeze", "Fishing Village", "Coral Lights", "High Tide", "Sea Cliffs", "Shipwreck",
            "Lighthouse", "Crab Moon", "Whirlwind", "Black Sand", "The Typhoon", "Tikbalang Chief",
            "Red Sky", "Silent Church", "Ash Fields", "Volcano Road", "Bone Bridge", "The Long Dark",
            "Spirit March", "Last Candle", "Moonless Hour", "Gate of Kasanaan", "Before Dawn",
            "The Last Eclipse"};
    /** Monster introduced at each level of Book 1. */
    static final int[] NEW_MONSTER = {-1, ASWANG, TIYANAK, DUWENDE, MANANANGGAL, KAPRE, TIKBALANG, MULTO,
            SANTELMO, MANGKUKULAM, NUNO, BUNGISNGIS, BAKUNAWA};
    static final int[] BUDGET = {0, 14, 20, 30, 40, 54, 64, 76, 86, 98, 108, 120, 60};
    /** Which monster stars in each level of Books 2 to 5. */
    static final int[][] STARS = {
            {TIYANAK, SIGBIN, DUWENDE, KAPRE, NUNO, SANTELMO, TIKBALANG, MANANANGGAL, MULTO, MANGKUKULAM, BUNGISNGIS},
            {MULTO, NUNO, TIKBALANG, SANTELMO, SIGBIN, MANGKUKULAM, MANANANGGAL, KAPRE, DUWENDE, BUNGISNGIS, TIYANAK},
            {SIGBIN, TIKBALANG, SANTELMO, MANANANGGAL, KAPRE, MULTO, MANGKUKULAM, DUWENDE, NUNO, BUNGISNGIS, TIYANAK},
            {MANGKUKULAM, MULTO, SANTELMO, KAPRE, TIKBALANG, MANANANGGAL, NUNO, SIGBIN, BUNGISNGIS, DUWENDE, TIYANAK}};

    public static int book(int level) { return level <= 0 ? 0 : (level - 1) / PER_BOOK; }
    /** 1 to 12 inside its book. */
    public static int page(int level) { return (level - 1) % PER_BOOK + 1; }
    public static boolean isBossLevel(int level) { return level > 0 && page(level) == PER_BOOK; }

    /** Number of defenders available at a level. */
    public static int unlockedCount(int level) {
        if (level == ENDLESS) return DEFENDERS;
        return Math.min(DEFENDERS, level + 2);
    }

    public static int newestMonster(int level) {
        if (level <= PER_BOOK) return NEW_MONSTER[level];
        return isBossLevel(level) ? BOSS_TYPE[book(level)] : STARS[book(level) - 1][page(level) - 1];
    }

    private static void addOnce(List<Integer> list, int m) { if (!list.contains(m)) list.add(m); }

    public static List<Integer> monstersFor(int level) {
        List<Integer> list = new ArrayList<Integer>();
        if (level == ENDLESS) {
            for (int m = 0; m < BAKUNAWA; m++) list.add(m);
            return list;
        }
        if (level <= PER_BOOK) {
            for (int l = 1; l <= level; l++) list.add(NEW_MONSTER[l]);
            if (level >= 6) list.add(SIGBIN);
            return list;
        }
        int[] stars = STARS[book(level) - 1];
        int i = page(level) - 1;
        list.add(ASWANG);
        list.add(TIYANAK);
        if (i < 11) addOnce(list, stars[i]);
        for (int back = 1; back <= 2 + i / 2 && back <= i; back++) addOnce(list, stars[i - back]);
        addOnce(list, stars[(i + 5) % 11]);
        return list;
    }

    // ---------- Objects ----------
    public static class Defender {
        public int type, row, col;
        public float hp, timer, anim, age;
        Defender(int type, int row, int col) {
            this.type = type; this.row = row; this.col = col; hp = D_HP[type];
            timer = type == PALAY ? 6 : type == KAMPANA ? 4 : .5f;
        }
    }

    public static class Monster {
        public int type, row;
        public float x, hp, slow, stun, timer, age, hit;
        public boolean jumped, faded, eating, boss;
        public float speed = 1, maxHp;
        Monster(int type, int row, float x) {
            this.type = type; this.row = row; this.x = x; hp = maxHp = M_HP[type];
        }
        public boolean flies() { return type == MANANANGGAL; }
        /** Bosses survive the carabao. */
        public boolean isBoss() { return boss || type == BAKUNAWA; }
        public boolean inRow(int r) { return type == BAKUNAWA ? Math.abs(r - row) <= 1 : r == row; }
    }

    public static class Shot {
        public int kind, row; public float x, startX, targetX, damage;
        Shot(int kind, int row, float x, float damage) {
            this.kind = kind; this.row = row; this.x = x; this.startX = x; this.damage = damage;
        }
    }

    public static class Drop {
        public float x, y, targetY, age;
        Drop(float x, float y, float targetY) { this.x = x; this.y = y; this.targetY = targetY; }
    }

    /** Short visual effect: 0 explosion, 1 bell ring, 2 whip, 3 light beam, 4 heal, 5 splash. */
    public static class Effect {
        public int kind, row; public float x, age;
        Effect(int kind, int row, float x) { this.kind = kind; this.row = row; this.x = x; }
    }

    public final int level;
    public final List<Defender> defenders = new ArrayList<Defender>();
    public final List<Monster> monsters = new ArrayList<Monster>();
    public final List<Shot> shots = new ArrayList<Shot>();
    public final List<Drop> drops = new ArrayList<Drop>();
    public final List<Effect> effects = new ArrayList<Effect>();
    public final Defender[][] grid = new Defender[ROWS][COLS];
    /** Carabao that saves each lane once: -1 ready, -2 used, otherwise its position. */
    public final float[] carabao = {-1, -1, -1, -1, -1};
    public final float[] cooldown = new float[DEFENDERS];
    public int palay = 150;
    public boolean won, lost;
    public float time;
    public int spawnedPoints, wave = 0, kills;
    public String banner = "";
    public float bannerTime;

    private final Random rng;
    private final int budget;
    private float nextSpawn = 20, nextSky = 4;
    private boolean bossSpawned;
    private int lastRow = -1;
    private final List<Integer> pool;

    public Game(int level, long seed) {
        this.level = level;
        rng = new Random(seed);
        int b = book(level);
        if (level == ENDLESS) budget = Integer.MAX_VALUE;
        else if (b == 0) budget = BUDGET[level];
        else budget = isBossLevel(level) ? 55 + b * 6 : 66 + page(level) * 6 + b * 8;
        if (b == 4) palay = 225;
        else if (b > 0) palay = 175;
        pool = monstersFor(level);
        show(b == 0 ? "Place Palay first! Monsters are coming..." : BOOK_TWIST[b]);
    }

    public float progress() {
        return level == ENDLESS ? 0 : Math.min(1f, spawnedPoints / (float) budget);
    }

    private void show(String s) { banner = s; bannerTime = 3.5f; }

    public boolean canPlace(int type, int row, int col) {
        return !won && !lost && row >= 0 && row < ROWS && col >= 0 && col < COLS
                && grid[row][col] == null && palay >= D_COST[type] && cooldown[type] <= 0;
    }

    public boolean place(int type, int row, int col) {
        if (!canPlace(type, row, col)) return false;
        Defender d = new Defender(type, row, col);
        grid[row][col] = d;
        defenders.add(d);
        palay -= D_COST[type];
        cooldown[type] = D_RECHARGE[type];
        sounds.add(S_PLACE);
        return true;
    }

    public void remove(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS || grid[row][col] == null) return;
        sounds.add(S_REMOVE);
        defenders.remove(grid[row][col]);
        grid[row][col] = null;
    }

    public void collect(Drop d) {
        if (drops.remove(d)) {
            palay += 25;
            sounds.add(S_COLLECT);
        }
    }

    public void update(float dt) {
        if (won || lost) return;
        time += dt;
        bannerTime -= dt;
        for (int i = 0; i < DEFENDERS; i++) cooldown[i] = Math.max(0, cooldown[i] - dt);
        updateSpawns(dt);
        updateDrops(dt);
        updateDefenders(dt);
        updateShots(dt);
        updateMonsters(dt);
        updateCarabao(dt);
        for (int i = effects.size() - 1; i >= 0; i--) {
            effects.get(i).age += dt;
            if (effects.get(i).age > .6f) effects.remove(i);
        }
        cleanUp();
        if (!lost && level != ENDLESS && spawnedPoints >= budget && monsters.isEmpty()
                && (!isBossLevel(level) || bossSpawned)) {
            won = true;
            sounds.add(S_WIN);
        }
    }

    private void updateSpawns(float dt) {
        if (spawnedPoints >= budget) {
            if (isBossLevel(level) && !bossSpawned) spawnBoss();
            return;
        }
        nextSpawn -= dt;
        // Do not leave the player waiting with an empty field.
        if (monsters.isEmpty() && time > 30) nextSpawn = Math.min(nextSpawn, 3);
        if (nextSpawn > 0) return;

        boolean big = false;
        if (level == ENDLESS) {
            if (time > (wave + 1) * 75) { wave++; big = true; show("Wave " + (wave + 1) + " is here!"); }
        } else if (wave == 0 && spawnedPoints >= budget / 2) {
            wave = 1; big = true; show("A huge group is coming!");
        } else if (wave == 1 && spawnedPoints >= budget * 82 / 100) {
            wave = 2; big = true; show("Final attack!");
        }
        int group = big ? 3 + Math.min(level == ENDLESS ? wave : page(level) / 3 + book(level) / 2, 6) : 1;
        for (int i = 0; i < group && spawnedPoints < budget; i++) {
            // The newest monster appears first in the big group so the player meets it.
            int type = big && i == 0 && level != ENDLESS && !isBossLevel(level) ? newestMonster(level) : pickType();
            spawn(type, 9.3f + i * .35f);
        }
        float gap;
        if (level == ENDLESS) gap = Math.max(1.8f, 10 - time / 40);
        else if (book(level) == 0) gap = 11f - level * .45f - progress() * 4f;
        else gap = 7.6f - page(level) * .18f - book(level) * .25f - progress() * 2.5f;
        if (big) sounds.add(S_WARNING);
        nextSpawn = Math.max(2.2f, gap) * (.8f + rng.nextFloat() * .4f);
        if (big) nextSpawn += 8;
    }

    private int pickType() {
        for (int tries = 0; tries < 20; tries++) {
            int t = pool.get(rng.nextInt(pool.size()));
            // Strong monsters stay away from the start of a level.
            float early = level == ENDLESS ? time / 30 : progress() * 12 + book(level);
            if (M_WEIGHT[t] <= 1 + early && (M_WEIGHT[t] < 6 || rng.nextFloat() < .5f)) return t;
        }
        return ASWANG;
    }

    private void spawn(int type, float x) {
        int row;
        do { row = rng.nextInt(ROWS); } while (row == lastRow);
        lastRow = row;
        Monster m = new Monster(type, row, x);
        // Endless Night: monsters grow tougher the longer you survive.
        if (level == ENDLESS) m.hp *= 1 + time / 400;
        toughen(m);
        sounds.add(S_MONSTER + type);
        monsters.add(m);
        spawnedPoints += M_WEIGHT[type];
    }

    private static final float[] HP_SCALE = {1, 1.12f, 1.14f, 1.18f, 1.32f};

    private void toughen(Monster m) {
        int b = book(level);
        m.hp *= HP_SCALE[b];
        m.maxHp = m.hp;
        if (b == 3) m.speed = 1.12f;
        if (b == 4) m.speed = 1.06f;
    }

    private void spawnBoss() {
        bossSpawned = true;
        int b = book(level);
        Monster m = new Monster(BOSS_TYPE[b], 2, 9.6f);
        m.boss = true;
        if (m.type != BAKUNAWA) m.hp = b == 1 ? 4500 : b == 2 ? 3800 : 4000;
        else if (b == 4) m.hp = 3800;
        m.maxHp = m.hp;
        monsters.add(m);
        show(BOSS_NAME[b] + " has risen!");
        sounds.add(S_MONSTER + m.type);
    }

    private void updateDrops(float dt) {
        nextSky -= dt;
        if (nextSky <= 0) {
            float x = .5f + rng.nextFloat() * 8;
            drops.add(new Drop(x, -1f, .5f + rng.nextFloat() * 4));
            nextSky = book(level) == 1 ? 6 : 8;
        }
        for (int i = drops.size() - 1; i >= 0; i--) {
            Drop d = drops.get(i);
            d.age += dt;
            d.y = Math.min(d.targetY, d.y + dt * 1.6f);
            if (d.age > 7) collect(d);
        }
    }

    private boolean parolInLane(int row) {
        for (Defender d : defenders) if (d.type == PAROL && d.row == row) return true;
        return false;
    }

    private static boolean targetable(Monster m) { return m.hp > 0 && !m.faded && m.x < 9.2f; }

    /** Nearest monster ahead of x in a lane. */
    private Monster nearest(int row, float x, float range, boolean hitsFlyers) {
        Monster best = null;
        for (Monster m : monsters) {
            if (!targetable(m) || !m.inRow(row) || (m.flies() && !hitsFlyers)) continue;
            if (m.x < x - .6f || m.x > x + range) continue;
            if (best == null || m.x < best.x) best = m;
        }
        return best;
    }

    private void damage(Monster m, float amount) { m.hp -= amount; m.hit = .15f; }

    private void updateDefenders(float dt) {
        for (Defender d : defenders) {
            d.timer -= dt;
            d.age += dt;
            d.anim = Math.max(0, d.anim - dt);
            float x = d.col + .5f;
            if (d.hp <= 0) continue;
            switch (d.type) {
                case PALAY:
                    if (d.timer <= 0) {
                        drops.add(new Drop(x + .2f, d.row + .1f, d.row + .65f));
                        d.timer = 11; d.anim = .4f; sounds.add(S_DEFENDER + PALAY);
                    }
                    break;
                case LOLA: {
                    Monster m = nearest(d.row, x, 1.5f, false);
                    if (m != null && d.timer <= 0) { damage(m, 35); sounds.add(S_DEFENDER + LOLA); d.timer = .9f; d.anim = .25f; }
                    break;
                }
                case ASIN: case KALAMANSI: case TIRADOR: case SINIGANG: {
                    boolean air = d.type == ASIN || d.type == TIRADOR;
                    Monster m = nearest(d.row, x, 10, air);
                    if (m == null || d.timer > 0) break;
                    Shot s;
                    if (d.type == ASIN) { s = new Shot(0, d.row, x, 25); d.timer = 1.3f; }
                    else if (d.type == KALAMANSI) { s = new Shot(1, d.row, x, 22); d.timer = 1.5f; }
                    else if (d.type == TIRADOR) { s = new Shot(2, d.row, x, 90); d.timer = 2.4f; }
                    else { s = new Shot(3, d.row, x, 65); d.timer = 2.6f; s.targetX = Math.max(x, m.x - .2f); }
                    shots.add(s);
                    if (d.type != SINIGANG) sounds.add(S_DEFENDER + d.type);
                    d.anim = .25f;
                    break;
                }
                case PAROL:
                    if (d.timer <= 0 && nearest(d.row, x, 10, true) != null) {
                        for (Monster m : monsters)
                            if (targetable(m) && m.inRow(d.row) && m.x > x - .6f) damage(m, 22);
                        effects.add(new Effect(3, d.row, x)); sounds.add(S_DEFENDER + PAROL);
                        d.timer = 2.2f; d.anim = .3f;
                    }
                    break;
                case SILI: {
                    if (d.age < 1f) break;
                    boolean near = false;
                    for (Monster m : monsters)
                        if (targetable(m) && m.inRow(d.row) && Math.abs(m.x - x) < 1.1f) near = true;
                    if (!near) break;
                    for (Monster m : monsters) {
                        boolean inRows = false;
                        for (int r = d.row - 1; r <= d.row + 1; r++) if (m.inRow(r)) inRows = true;
                        if (inRows && Math.abs(m.x - x) < 1.7f) damage(m, 1400);
                    }
                    effects.add(new Effect(0, d.row, x)); sounds.add(S_DEFENDER + SILI);
                    d.hp = 0;
                    break;
                }
                case ALBULARYO:
                    if (d.timer <= 0) {
                        boolean healed = false;
                        for (Defender o : defenders) {
                            if (o != d && o.hp > 0 && o.hp < D_HP[o.type]
                                    && Math.abs(o.row - d.row) <= 1 && Math.abs(o.col - d.col) <= 1) {
                                o.hp = Math.min(D_HP[o.type], o.hp + 120);
                                healed = true;
                            }
                        }
                        if (healed) { effects.add(new Effect(4, d.row, x)); sounds.add(S_DEFENDER + ALBULARYO); d.anim = .3f; }
                        d.timer = 3;
                    }
                    break;
                case KAMPANA:
                    if (d.timer <= 0) {
                        boolean any = false;
                        for (Monster m : monsters) {
                            if (m.x < 9.2f && Math.abs(m.row - d.row) <= 1) {
                                m.stun = m.isBoss() ? 1.5f : 4; damage(m, 20); any = true;
                            }
                        }
                        if (any) { effects.add(new Effect(1, d.row, x)); sounds.add(S_DEFENDER + KAMPANA); d.timer = 13; d.anim = .5f; }
                    }
                    break;
                case BUNTOT:
                    if (d.timer <= 0 && nearest(d.row, x, 2.6f, true) != null) {
                        for (Monster m : monsters)
                            if (targetable(m) && m.inRow(d.row) && m.x > x - .6f && m.x < x + 2.6f) damage(m, 90);
                        effects.add(new Effect(2, d.row, x)); sounds.add(S_DEFENDER + BUNTOT);
                        d.timer = 1.4f; d.anim = .3f;
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private void updateShots(float dt) {
        for (int i = shots.size() - 1; i >= 0; i--) {
            Shot s = shots.get(i);
            s.x += dt * (s.kind == 3 ? 4.5f : 7f);
            if (s.kind == 3) {
                if (s.x >= s.targetX) {
                    for (Monster m : monsters)
                        if (targetable(m) && !m.flies() && m.inRow(s.row) && Math.abs(m.x - s.targetX) < 1.1f)
                            damage(m, s.damage);
                    effects.add(new Effect(5, s.row, s.targetX)); sounds.add(S_DEFENDER + SINIGANG);
                    shots.remove(i);
                }
                continue;
            }
            boolean air = s.kind != 1;
            boolean gone = s.x > 9.5f;
            for (Monster m : monsters) {
                if (!targetable(m) || !m.inRow(s.row) || (m.flies() && !air)) continue;
                if (Math.abs(m.x - s.x) < .35f) {
                    damage(m, s.damage);
                    sounds.add(S_HIT);
                    if (s.kind == 1 && m.type != SANTELMO && !m.isBoss()) m.slow = 3;
                    gone = true;
                    break;
                }
            }
            if (gone) shots.remove(i);
        }
    }

    private Defender blocking(Monster m, int row) {
        Defender best = null;
        for (Defender d : defenders) {
            if (d.row != row || d.hp <= 0 || d.type == SILI) continue;
            float dx = m.x - (d.col + .5f);
            if (dx > -.3f && dx < (m.type == BAKUNAWA ? 1.2f : .6f) && (best == null || d.col > best.col)) best = d;
        }
        return best;
    }

    private void updateMonsters(float dt) {
        List<Monster> born = new ArrayList<Monster>();
        for (Monster m : monsters) {
            if (m.hp <= 0) continue;
            float before = m.age;
            m.age += dt;
            // Every monster calls out now and then, so you can hear who is coming.
            if ((int) (before / 9) != (int) (m.age / 9)) sounds.add(S_MONSTER + m.type);
            m.hit = Math.max(0, m.hit - dt);
            m.slow = Math.max(0, m.slow - dt);
            m.faded = m.type == MULTO && (m.age % 5f) > 3f && !parolInLane(m.row);
            m.eating = false;
            if (m.stun > 0) { m.stun -= dt; continue; }
            float rate = m.slow > 0 ? .5f : 1f;
            m.timer += dt * rate;

            if (m.type == NUNO && m.timer > 9 && m.x < 9) {
                Monster small = new Monster(DUWENDE, m.row, m.x - .3f);
                toughen(small);
                born.add(small);
                sounds.add(S_MONSTER + DUWENDE);
                m.timer = 0;
            }

            // The Aswang Queen and Blood Bakunawa call helpers.
            if (m.boss && (book(level) == 2 || book(level) == 4) && m.timer > 11 && m.x < 9) {
                Monster helper = new Monster(book(level) == 2 ? TIYANAK : SANTELMO, m.row, m.x - .5f);
                toughen(helper);
                born.add(helper);
                sounds.add(S_MONSTER + helper.type);
                m.timer = 0;
            }

            if (!m.flies()) {
                if (m.type == MANGKUKULAM && m.x < 9) {
                    Defender far = null;
                    for (Defender d : defenders) {
                        float dx = m.x - (d.col + .5f);
                        if (d.row == m.row && d.hp > 0 && d.type != SILI && dx > 0 && dx < 3.2f
                                && (far == null || d.col > far.col)) far = d;
                    }
                    if (far != null) { far.hp -= M_DPS[m.type] * dt * rate; m.eating = true; continue; }
                }
                boolean stopped = false;
                int from = m.type == BAKUNAWA ? m.row - 1 : m.row;
                int to = m.type == BAKUNAWA ? m.row + 1 : m.row;
                for (int r = from; r <= to; r++) {
                    Defender d = blocking(m, r);
                    if (d == null) continue;
                    if (m.type == TIKBALANG && !m.jumped && !m.boss) {
                        m.jumped = true;
                        m.x = d.col - .2f;
                        continue;
                    }
                    stopped = true;
                    m.eating = true;
                    if (m.type == BUNGISNGIS) {
                        if (m.timer > 2.5f) { d.hp -= 700; m.timer = 0; sounds.add(S_BOOM); }
                    } else {
                        d.hp -= M_DPS[m.type] * dt * rate;
                        int bite = d.type == BAWANG ? S_DEFENDER + BAWANG : S_CHOMP;
                        if (!sounds.contains(bite)) sounds.add(bite);
                        if (d.type == BAWANG && m.type == ASWANG) damage(m, 8 * dt);
                    }
                }
                if (stopped) continue;
            }
            m.x -= (m.boss && m.type != BAKUNAWA ? .06f : M_SPEED[m.type] * m.speed) * dt * rate;
        }
        monsters.addAll(born);
    }

    private void updateCarabao(float dt) {
        for (Monster m : monsters) {
            if (m.hp <= 0 || m.x > -.25f) continue;
            if (carabao[m.row] == -1) {
                carabao[m.row] = 0;
                sounds.add(S_CARABAO);
                if (m.isBoss()) { damage(m, 1500); m.x = 5; }
            } else if (carabao[m.row] == -2 && m.x < -.7f) {
                lost = true;
                sounds.add(S_LOSE);
            }
        }
        for (int r = 0; r < ROWS; r++) {
            if (carabao[r] < 0) continue;
            carabao[r] += dt * 7;
            for (Monster m : monsters)
                if (m.inRow(r) && !m.isBoss() && m.x < carabao[r] + .4f) m.hp = 0;
            if (carabao[r] > 10) carabao[r] = -2;
        }
    }

    private void cleanUp() {
        for (int i = monsters.size() - 1; i >= 0; i--) {
            if (monsters.get(i).hp <= 0) {
                effects.add(new Effect(6, monsters.get(i).row, monsters.get(i).x));
                monsters.remove(i); kills++; sounds.add(S_DIE);
            }
        }
        for (int i = defenders.size() - 1; i >= 0; i--) {
            Defender d = defenders.get(i);
            if (d.hp <= 0) { grid[d.row][d.col] = null; defenders.remove(i); }
        }
    }
}
