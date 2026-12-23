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
    public static final String[] SOUND_NAMES = {"click", "place", "remove", "collect", "shoot", "hit", "sweep", "splash", "boom", "bell", "light", "heal", "chomp", "die", "groan", "warning", "roar", "carabao", "win", "lose"};
    public static final int S_CLICK = 0, S_PLACE = 1, S_REMOVE = 2, S_COLLECT = 3, S_SHOOT = 4, S_HIT = 5, S_SWEEP = 6, S_SPLASH = 7, S_BOOM = 8, S_BELL = 9, S_LIGHT = 10, S_HEAL = 11, S_CHOMP = 12, S_DIE = 13, S_GROAN = 14, S_WARNING = 15, S_ROAR = 16, S_CARABAO = 17, S_WIN = 18, S_LOSE = 19;
    /** Sounds waiting to be played; the screen empties this list every frame. */
    public final List<Integer> sounds = new ArrayList<Integer>();

    // ---------- Levels ----------
    public static final int LEVELS = 12, ENDLESS = 0;
    public static final String[] LEVEL_NAME = {"Endless Night", "First Night", "Crying in the Dark", "Little People",
            "Wings at Midnight", "The Balete Tree", "Horse Trail", "Haunted House", "Fire in the Fields",
            "The Witch", "The Anthill", "Laughing Giant", "Bakunawa"};
    /** Newest monster for each level. */
    static final int[] NEW_MONSTER = {-1, ASWANG, TIYANAK, DUWENDE, MANANANGGAL, KAPRE, TIKBALANG, MULTO,
            SANTELMO, MANGKUKULAM, NUNO, BUNGISNGIS, BAKUNAWA};
    static final int[] BUDGET = {0, 14, 20, 30, 40, 54, 64, 76, 86, 98, 108, 120, 70};

    /** Highest defender index available at a level. */
    public static int unlockedCount(int level) {
        if (level == ENDLESS) return DEFENDERS;
        return Math.min(DEFENDERS, level + 2);
    }

    public static List<Integer> monstersFor(int level) {
        List<Integer> list = new ArrayList<Integer>();
        if (level == ENDLESS) {
            for (int m = 0; m < BAKUNAWA; m++) list.add(m);
            return list;
        }
        for (int l = 1; l <= level; l++) list.add(NEW_MONSTER[l]);
        if (level >= 6) list.add(SIGBIN);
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
        public boolean jumped, faded, eating;
        Monster(int type, int row, float x) {
            this.type = type; this.row = row; this.x = x; hp = M_HP[type];
        }
        public boolean flies() { return type == MANANANGGAL; }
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
        budget = level == ENDLESS ? Integer.MAX_VALUE : BUDGET[level];
        pool = monstersFor(level);
        show("Place Palay first! Monsters are coming...");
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
                && (level != LEVELS || bossSpawned)) {
            won = true;
            sounds.add(S_WIN);
        }
    }

    private void updateSpawns(float dt) {
        if (spawnedPoints >= budget) {
            if (level == LEVELS && !bossSpawned) spawnBoss();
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
        int group = big ? 3 + Math.min(level == ENDLESS ? wave : level / 3, 6) : 1;
        for (int i = 0; i < group && spawnedPoints < budget; i++) {
            // The newest monster appears first in the big group so the player meets it.
            int type = big && i == 0 && level != ENDLESS && level != LEVELS ? NEW_MONSTER[level] : pickType();
            spawn(type, 9.3f + i * .35f);
        }
        float gap;
        if (level == ENDLESS) gap = Math.max(1.8f, 10 - time / 40);
        else gap = 11f - level * .45f - progress() * 4f;
        sounds.add(big ? S_WARNING : S_GROAN);
        nextSpawn = Math.max(2.2f, gap) * (.8f + rng.nextFloat() * .4f);
        if (big) nextSpawn += 8;
    }

    private int pickType() {
        for (int tries = 0; tries < 20; tries++) {
            int t = pool.get(rng.nextInt(pool.size()));
            // Strong monsters stay away from the start of a level.
            float early = level == ENDLESS ? time / 30 : progress() * 12;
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
        monsters.add(m);
        spawnedPoints += M_WEIGHT[type];
    }

    private void spawnBoss() {
        bossSpawned = true;
        monsters.add(new Monster(BAKUNAWA, 2, 9.6f));
        show("BAKUNAWA has risen!");
        sounds.add(S_ROAR);
    }

    private void updateDrops(float dt) {
        nextSky -= dt;
        if (nextSky <= 0) {
            float x = .5f + rng.nextFloat() * 8;
            drops.add(new Drop(x, -1f, .5f + rng.nextFloat() * 4));
            nextSky = 8;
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
                        d.timer = 11; d.anim = .4f;
                    }
                    break;
                case LOLA: {
                    Monster m = nearest(d.row, x, 1.5f, false);
                    if (m != null && d.timer <= 0) { damage(m, 35); sounds.add(S_SWEEP); d.timer = .9f; d.anim = .25f; }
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
                    sounds.add(S_SHOOT);
                    d.anim = .25f;
                    break;
                }
                case PAROL:
                    if (d.timer <= 0 && nearest(d.row, x, 10, true) != null) {
                        for (Monster m : monsters)
                            if (targetable(m) && m.inRow(d.row) && m.x > x - .6f) damage(m, 22);
                        effects.add(new Effect(3, d.row, x)); sounds.add(S_LIGHT);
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
                    effects.add(new Effect(0, d.row, x)); sounds.add(S_BOOM);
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
                        if (healed) { effects.add(new Effect(4, d.row, x)); sounds.add(S_HEAL); d.anim = .3f; }
                        d.timer = 3;
                    }
                    break;
                case KAMPANA:
                    if (d.timer <= 0) {
                        boolean any = false;
                        for (Monster m : monsters) {
                            if (m.x < 9.2f && Math.abs(m.row - d.row) <= 1) {
                                m.stun = m.type == BAKUNAWA ? 1.5f : 4; damage(m, 20); any = true;
                            }
                        }
                        if (any) { effects.add(new Effect(1, d.row, x)); sounds.add(S_BELL); d.timer = 13; d.anim = .5f; }
                    }
                    break;
                case BUNTOT:
                    if (d.timer <= 0 && nearest(d.row, x, 2.6f, true) != null) {
                        for (Monster m : monsters)
                            if (targetable(m) && m.inRow(d.row) && m.x > x - .6f && m.x < x + 2.6f) damage(m, 90);
                        effects.add(new Effect(2, d.row, x)); sounds.add(S_SWEEP);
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
                    effects.add(new Effect(5, s.row, s.targetX)); sounds.add(S_SPLASH);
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
                    if (s.kind == 1 && m.type != SANTELMO && m.type != BAKUNAWA) m.slow = 3;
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
            m.age += dt;
            m.hit = Math.max(0, m.hit - dt);
            m.slow = Math.max(0, m.slow - dt);
            m.faded = m.type == MULTO && (m.age % 5f) > 3f && !parolInLane(m.row);
            m.eating = false;
            if (m.stun > 0) { m.stun -= dt; continue; }
            float rate = m.slow > 0 ? .5f : 1f;
            m.timer += dt * rate;

            if (m.type == NUNO && m.timer > 9 && m.x < 9) {
                born.add(new Monster(DUWENDE, m.row, m.x - .3f));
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
                    if (m.type == TIKBALANG && !m.jumped) {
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
                        if (!sounds.contains(S_CHOMP)) sounds.add(S_CHOMP);
                        if (d.type == BAWANG && m.type == ASWANG) damage(m, 8 * dt);
                    }
                }
                if (stopped) continue;
            }
            m.x -= M_SPEED[m.type] * dt * rate;
        }
        monsters.addAll(born);
    }

    private void updateCarabao(float dt) {
        for (Monster m : monsters) {
            if (m.hp <= 0 || m.x > -.25f) continue;
            if (carabao[m.row] == -1) {
                carabao[m.row] = 0;
                sounds.add(S_CARABAO);
                if (m.type == BAKUNAWA) { damage(m, 1500); m.x = 5; }
            } else if (carabao[m.row] == -2 && m.x < -.7f) {
                lost = true;
                sounds.add(S_LOSE);
            }
        }
        for (int r = 0; r < ROWS; r++) {
            if (carabao[r] < 0) continue;
            carabao[r] += dt * 7;
            for (Monster m : monsters)
                if (m.inRow(r) && m.type != BAKUNAWA && m.x < carabao[r] + .4f) m.hp = 0;
            if (carabao[r] > 10) carabao[r] = -2;
        }
    }

    private void cleanUp() {
        for (int i = monsters.size() - 1; i >= 0; i--) {
            if (monsters.get(i).hp <= 0) { monsters.remove(i); kills++; sounds.add(S_DIE); }
        }
        for (int i = defenders.size() - 1; i >= 0; i--) {
            Defender d = defenders.get(i);
            if (d.hp <= 0) { grid[d.row][d.col] = null; defenders.remove(i); }
        }
    }
}
