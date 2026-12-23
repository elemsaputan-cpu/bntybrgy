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
    public static final int DEFENDERS = 46;
    /** How a defender behaves. */
    public static final int K_PRODUCE = 0, K_WALL = 1, K_SHOOT = 2, K_LOB = 3, K_MELEE = 4, K_BEAM = 5, K_BOMB = 6, K_HEAL = 7, K_STUN = 8, K_PUSH = 9, K_WEB = 10, K_TRAP = 11, K_ROLL = 12, K_NET = 13;
    /** Extra defender powers. */
    static final int F_AIR = 1, F_SLOW = 2, F_PIERCE = 4, F_TRIPLE = 8, F_TWIN = 16, F_ALL = 32, F_KNOCK = 64, F_BURN = 128, F_REGEN = 256, F_EARN = 512, F_WIDE = 1024, F_HEALS = 2048;
    public static final String[] D_NAME = {"Palay", "Bawang", "Lola Walis", "Asin", "Sili Bomb", "Kalamansi", "Parol", "Albularyo", "Tirador", "Sinigang", "Kampana", "Buntot Pagi", "Bibingka", "Saging", "Palaka", "Luya", "Abaniko", "Kawayan", "Kabute", "Sampaguita", "Gagamba", "Alitaptap", "Itak", "Ugat", "Perlas", "Alimango", "Sibat", "Niyog", "Lambat", "Parola", "Sulo", "Agimat", "Kris", "Agung", "Babaylan", "Lantaka", "Daruma", "Shuriken", "Olive Tree", "Aegis", "Ankh", "Cobra", "Rune Stone", "Hammer", "Paputok", "Jade Lion"};
    public static final int[] D_COST = {50, 50, 75, 100, 125, 150, 125, 125, 175, 200, 150, 225, 125, 100, 100, 150, 125, 250, 25, 100, 125, 250, 175, 75, 200, 175, 200, 125, 100, 275, 150, 150, 200, 225, 250, 350, 100, 200, 100, 200, 175, 225, 200, 300, 175, 300};
    public static final float[] D_HP = {200f, 1600f, 450f, 250f, 9999f, 250f, 300f, 250f, 250f, 300f, 400f, 600f, 250f, 2400f, 350f, 250f, 300f, 300f, 150f, 250f, 350f, 250f, 700f, 300f, 300f, 1500f, 300f, 9999f, 9999f, 350f, 350f, 300f, 900f, 500f, 350f, 400f, 3000f, 300f, 350f, 2000f, 350f, 300f, 500f, 400f, 9999f, 900f};
    /** Seconds before the same card can be used again. */
    public static final float[] D_RECHARGE = {5f, 18f, 6f, 6f, 30f, 7f, 10f, 15f, 12f, 10f, 25f, 14f, 12f, 20f, 8f, 8f, 14f, 16f, 5f, 10f, 12f, 14f, 10f, 12f, 15f, 14f, 10f, 20f, 22f, 18f, 9f, 14f, 12f, 28f, 16f, 22f, 20f, 9f, 10f, 18f, 16f, 12f, 22f, 18f, 24f, 18f};
    static final int[] D_KIND = {K_PRODUCE, K_WALL, K_MELEE, K_SHOOT, K_BOMB, K_SHOOT, K_BEAM, K_HEAL, K_SHOOT, K_LOB, K_STUN, K_MELEE, K_PRODUCE, K_WALL, K_MELEE, K_SHOOT, K_PUSH, K_LOB, K_SHOOT, K_HEAL, K_WEB, K_SHOOT, K_MELEE, K_TRAP, K_PRODUCE, K_MELEE, K_SHOOT, K_ROLL, K_NET, K_BEAM, K_MELEE, K_PRODUCE, K_MELEE, K_STUN, K_SHOOT, K_LOB, K_WALL, K_SHOOT, K_PRODUCE, K_MELEE, K_HEAL, K_SHOOT, K_STUN, K_LOB, K_BOMB, K_MELEE};
    static final float[] D_POWER = {25f, 0f, 35f, 25f, 1400f, 22f, 22f, 120f, 90f, 65f, 20f, 90f, 50f, 0f, 55f, 20f, 15f, 140f, 16f, 80f, 6f, 20f, 75f, 300f, 75f, 45f, 45f, 600f, 100f, 60f, 30f, 50f, 70f, 60f, 55f, 260f, 0f, 30f, 40f, 60f, 160f, 40f, 80f, 230f, 2000f, 95f};
    static final float[] D_RATE = {11f, 0f, .9f, 1.3f, 1f, 1.5f, 2.2f, 3f, 2.4f, 2.6f, 13f, 1.4f, 12f, 0f, 1.1f, 1.4f, 6f, 3.4f, 1.4f, 3f, 1f, 1.5f, .8f, 9f, 13f, 1f, 1.8f, 0f, 7f, 2.6f, .6f, 9f, 1.2f, 15f, 1.6f, 4f, 0f, 1.1f, 10f, 1.3f, 2.5f, 1.5f, 11f, 3f, 1f, .9f};
    static final float[] D_RANGE = {0f, 0f, 1.5f, 10f, 1.7f, 10f, 10f, 1f, 10f, 1.1f, 4f, 2.6f, 0f, 0f, 2.4f, 10f, 3.5f, 1.3f, 3.2f, 2f, 3f, 10f, 1.4f, 1.2f, 0f, 1.4f, 10f, 0f, 2.5f, 10f, 2.2f, 0f, 1.5f, 4f, 10f, 1.6f, 0f, 10f, 0f, 1.3f, 2f, 10f, 4f, 1.4f, 2.4f, 2.6f};
    static final int[] D_FLAGS = {0, 0, 0, F_AIR, F_AIR, F_SLOW, F_AIR, 0, F_AIR, 0, F_AIR, F_AIR | F_ALL, 0, F_REGEN, F_AIR, F_AIR | F_TWIN, F_AIR, 0, 0, F_EARN, F_AIR, F_AIR | F_TRIPLE, 0, 0, 0, 0, F_AIR | F_PIERCE, 0, F_AIR, F_AIR, F_AIR | F_ALL | F_BURN, 0, F_KNOCK, F_AIR | F_WIDE, F_AIR | F_HEALS, F_AIR | F_WIDE, F_REGEN, F_AIR | F_TWIN, 0, F_KNOCK, F_EARN, F_SLOW | F_PIERCE, F_AIR, F_AIR, F_AIR, F_AIR | F_ALL | F_BURN};
    static final int[] D_SHOT = {0, 0, 0, 0, 0, 1, 0, 0, 2, 3, 0, 0, 0, 0, 0, 4, 0, 7, 8, 0, 0, 5, 0, 0, 0, 0, 6, 0, 0, 0, 0, 0, 0, 0, 9, 7, 0, 11, 0, 0, 0, 12, 0, 7, 0, 0};
    public static final String[] D_DESC = {
            "Grows palay, the rice you spend to place defenders.",
            "Tough garlic garland that holds monsters back.",
            "Sweeps nearby monsters with her walis. Ground only.",
            "Throws salt down the lane. Also hits flyers.",
            "Explodes on the 8 tiles around it. One use.",
            "Sour shots that slow monsters down.",
            "Star light that hits flyers and reveals hidden monsters.",
            "Healer. Restores nearby defenders.",
            "Slingshot: slow but very strong. Also hits flyers.",
            "Lobs hot soup that splashes a group. Ground only.",
            "Church bell that stuns monsters in 3 lanes.",
            "Stingray tail whip. Heavy hits on everything close.",
            "A warm rice cake that earns double palay.",
            "Banana trunk wall that slowly grows back.",
            "Frog with a long tongue. Snaps flyers too.",
            "Spicy ginger that spits two shots.",
            "Giant fan that blows monsters backward.",
            "Bamboo cannon with a big boom.",
            "Very cheap mushroom with a short range.",
            "Heals a wide area and drops a little palay.",
            "Spider web that keeps nearby monsters slow.",
            "Firefly jar that shoots into 3 lanes.",
            "Farmer's blade. Very fast, strong chops.",
            "Balete root that grabs and holds one monster.",
            "A pearl clam that earns lots of palay.",
            "Armored crab that blocks and pinches.",
            "Spear that goes through every monster in the lane.",
            "Coconut that rolls down the lane. One use.",
            "Fishing net that traps a whole group. One use.",
            "Lighthouse with a powerful beam.",
            "Torch whose flames also break through armor.",
            "Lucky charm that earns palay quickly.",
            "Wavy sword that knocks monsters back.",
            "Great gong that stuns every lane.",
            "Priestess who fights and heals her neighbors.",
            "Brass cannon that blasts 3 lanes.", "Stubborn doll wall that keeps getting back up.", "Throws fast pairs of spinning stars.", "Its golden fruit counts as palay.", "Hero's shield that bashes monsters backward.", "Ancient charm that heals a wide area.", "Venom goes through a lane and slows.", "Glowing runes freeze nearby lanes.", "Thunder hammer that lands on flyers too.", "Giant firecracker. One huge blast.", "Guardian lion whose roar burns armor."};

    // ---------- Monsters ----------
    public static final int ASWANG = 0, TIYANAK = 1, DUWENDE = 2, SIGBIN = 3, MANANANGGAL = 4, KAPRE = 5,
            TIKBALANG = 6, MULTO = 7, SANTELMO = 8, MANGKUKULAM = 9, NUNO = 10, BUNGISNGIS = 11, BAKUNAWA = 12;
    public static final int MONSTERS = 63;
    static final int A_FLY = 1, A_FADE = 2, A_NOSLOW = 4, A_JUMP = 8, A_RANGED = 16, A_SUMMON = 32, A_SMASH = 64, A_ARMOR = 128, A_REGEN = 256, A_CHARGE = 512, A_HEALER = 1024, A_BURROW = 2048, A_FEAST = 4096, A_SILENCE = 8192, A_SPLIT = 16384, A_REVIVE = 32768, A_STEAL = 65536;
    public static final String[] M_NAME = {"Aswang", "Tiyanak", "Duwende", "Sigbin", "Manananggal", "Kapre", "Tikbalang", "Multo", "Santelmo", "Mangkukulam", "Nuno sa Punso", "Bungisngis", "Bakunawa", "Syokoy", "Ekek", "Berberoka", "Amomongo", "Dalaketnon", "Pugot", "Wakwak", "Lamang Lupa", "Anggitay", "Balbal", "Buwaya", "Kataw", "Magindara", "Sirena", "Pugita", "Kalansay", "Sarangay", "Mandurugo", "Busaw", "Tambaluslos", "Kappa", "Kitsune", "Rokurokubi", "Tengu", "Oni", "Orochi", "Satyr", "Harpy", "Medusa", "Minotaur", "Cyclops", "Hydra", "Mummy", "Scarab", "Anubis", "Sphinx", "Ammit", "Pharaoh", "Draugr", "Dark Elf", "Troll", "Valkyrie", "Fenrir", "Jotunn", "Jiangshi", "Vampire", "Werewolf", "Banshee", "Nian", "Great Dragon"};
    public static final float[] M_HP = {200f, 130f, 90f, 260f, 220f, 1300f, 420f, 260f, 300f, 320f, 500f, 2200f, 3500f, 420f, 240f, 800f, 450f, 450f, 900f, 320f, 400f, 380f, 500f, 1200f, 420f, 300f, 500f, 650f, 300f, 900f, 380f, 600f, 2800f, 320f, 300f, 420f, 340f, 1400f, 5200f, 300f, 280f, 550f, 1200f, 2400f, 5200f, 500f, 170f, 800f, 1600f, 750f, 5600f, 450f, 380f, 1700f, 480f, 800f, 6000f, 420f, 550f, 850f, 420f, 1400f, 6800f};
    public static final float[] M_SPEED = {.17f, .30f, .34f, .28f, .20f, .11f, .27f, .18f, .20f, .15f, .12f, .11f, .040f, .15f, .30f, .12f, .15f, .14f, .13f, .24f, .20f, .29f, .18f, .12f, .16f, .20f, .13f, .14f, .19f, .14f, .24f, .18f, .10f, .18f, .27f, .15f, .24f, .12f, .05f, .24f, .27f, .14f, .13f, .10f, .05f, .13f, .36f, .16f, .10f, .18f, .05f, .16f, .23f, .11f, .22f, .19f, .045f, .20f, .20f, .23f, .16f, .13f, .045f};
    public static final float[] M_DPS = {45f, 30f, 20f, 50f, 0f, 80f, 55f, 40f, 90f, 35f, 40f, 0f, 90f, 50f, 0f, 60f, 60f, 35f, 55f, 0f, 55f, 45f, 65f, 90f, 45f, 55f, 30f, 50f, 45f, 80f, 0f, 55f, 0f, 45f, 40f, 45f, 0f, 90f, 100f, 40f, 0f, 35f, 85f, 0f, 100f, 45f, 35f, 70f, 65f, 85f, 95f, 50f, 45f, 80f, 0f, 80f, 110f, 45f, 55f, 75f, 35f, 90f, 110f};
    static final int[] M_WEIGHT = {1, 1, 1, 2, 3, 6, 3, 3, 3, 3, 5, 9, 0, 3, 3, 5, 4, 5, 5, 4, 4, 3, 5, 6, 4, 3, 5, 5, 4, 6, 5, 5, 9, 1, 3, 4, 4, 7, 0, 1, 4, 5, 6, 9, 0, 1, 2, 5, 7, 5, 0, 1, 3, 7, 5, 6, 0, 1, 4, 5, 4, 7, 0};
    static final int[] M_ABILITY = {0, 0, 0, 0, A_FLY, 0, A_JUMP, A_FADE, A_NOSLOW, A_RANGED, A_SUMMON, A_SMASH, 0, A_ARMOR, A_FLY, A_REGEN, A_CHARGE, A_HEALER, A_ARMOR, A_FLY, A_BURROW, A_JUMP, A_FEAST, A_ARMOR, A_RANGED, A_CHARGE, A_SILENCE, A_SPLIT, A_REVIVE, A_CHARGE, A_FLY | A_REGEN, A_STEAL, A_SMASH, 0, A_JUMP, A_RANGED, A_FLY, A_ARMOR | A_CHARGE, A_SUMMON, 0, A_FLY, A_SILENCE, A_CHARGE, A_SMASH, A_REGEN | A_SUMMON, A_ARMOR, 0, A_FEAST, A_ARMOR, A_CHARGE, A_SUMMON | A_ARMOR, A_REVIVE, A_RANGED, A_REGEN, A_FLY | A_HEALER, A_CHARGE, A_SUMMON | A_REGEN, A_JUMP, A_FEAST, A_REGEN, A_SILENCE | A_FADE, A_CHARGE | A_ARMOR, A_SUMMON | A_RANGED};
    public static final String[] M_DESC = {
            "The usual night prowler.",
            "Small, crying, and quick.",
            "Tiny and speedy, but weak.",
            "A fast creature that walks backward.",
            "Flies over your defenders. Use an anti-air defender.",
            "Cigar-smoking tree giant. Very tough.",
            "Leaps over the first defender it meets.",
            "Fades away unless a Parol or Parola is in its lane.",
            "Fireball spirit. Burns fast and cannot be slowed.",
            "Curses your defenders from a distance.",
            "Old mound dweller who calls Duwende.",
            "Laughing giant who smashes defenders.",
            "The moon-eating serpent. Fills three lanes!",
            "Fish man whose scales soften every hit.",
            "A screeching bird-man. Flies very fast.",
            "Swamp ogre that heals itself. Attack hard!",
            "Wild ape that charges until it hits something.",
            "Pale noble who heals the monsters nearby.",
            "Headless brute with a very thick hide.",
            "A huge night bird. Flies over everything.",
            "Digs underground and pops up in mid-field.",
            "Horse maiden who leaps over a defender.",
            "Grows healthier while it chews your defenders.",
            "Armored crocodile with a huge bite.",
            "Sea king who throws water from far away.",
            "Fierce mermaid who rushes forward.",
            "Her song stops defenders right in front of her.",
            "Big octopus that bursts into two Duwende.",
            "Skeleton that gets back up once.",
            "Bull man who charges with a ruby horn.",
            "Flying blood drinker that heals itself.",
            "Steals your palay while it walks.",
            "Enormous jester who crushes anything.", "River imp with a water dish on its head.", "Fox spirit that leaps over a defender.", "Her long neck strikes from far away.", "Winged mountain goblin.", "Horned ogre with an iron club.", "Eight-headed serpent of the valley.", "Goat-legged piper who dances closer.", "Bird woman who swoops over walls.", "Her stare stops defenders ahead of her.", "Bull of the maze. Charges hard.", "One-eyed giant who flattens defenders.", "Many heads that keep growing back.", "Wrapped tight against harm.", "A quick golden beetle.", "Jackal guard who grows stronger as he bites.", "Stone riddler. Very hard to crack.", "Devourer with a crocodile jaw.", "The sleeping king, now awake.", "Frozen warrior who rises again.", "Throws shadow daggers from afar.", "Mountain troll that heals quickly.", "Flying maiden who heals her allies.", "The great wolf.", "King of the frost giants.", "Hopping corpse with a paper seal.", "Count of the night who feeds to heal.", "Howling beast that heals as it runs.", "Wailing ghost that fades in and out.", "New Year beast. It hates firecrackers.", "The last legend of all."};

    // ---------- Sounds (files in res/raw) ----------
    public static final String[] SOUND_NAMES = {"click", "place", "remove", "collect", "hit", "die", "chomp", "warning", "carabao", "win", "lose", "boom", "talk", "achieve", "thunder", "wind", "ice", "d_palay", "d_bawang", "d_lola", "d_asin", "d_sili", "d_kalamansi", "d_parol", "d_albularyo", "d_tirador", "d_sinigang", "d_kampana", "d_buntot", "d_bibingka", "d_saging", "d_palaka", "d_luya", "d_abaniko", "d_kawayan", "d_kabute", "d_sampaguita", "d_gagamba", "d_alitaptap", "d_itak", "d_ugat", "d_perlas", "d_alimango", "d_sibat", "d_niyog", "d_lambat", "d_parola", "d_sulo", "d_agimat", "d_kris", "d_agung", "d_babaylan", "d_lantaka", "d_daruma", "d_shuriken", "d_olive_tree", "d_aegis", "d_ankh", "d_cobra", "d_rune_stone", "d_hammer", "d_paputok", "d_jade_lion", "m_aswang", "m_tiyanak", "m_duwende", "m_sigbin", "m_manananggal", "m_kapre", "m_tikbalang", "m_multo", "m_santelmo", "m_mangkukulam", "m_nuno", "m_bungisngis", "m_bakunawa", "m_syokoy", "m_ekek", "m_berberoka", "m_amomongo", "m_dalaketnon", "m_pugot", "m_wakwak", "m_lamang_lupa", "m_anggitay", "m_balbal", "m_buwaya", "m_kataw", "m_magindara", "m_sirena", "m_pugita", "m_kalansay", "m_sarangay", "m_mandurugo", "m_busaw", "m_tambaluslos", "m_kappa", "m_kitsune", "m_rokurokubi", "m_tengu", "m_oni", "m_orochi", "m_satyr", "m_harpy", "m_medusa", "m_minotaur", "m_cyclops", "m_hydra", "m_mummy", "m_scarab", "m_anubis", "m_sphinx", "m_ammit", "m_pharaoh", "m_draugr", "m_dark_elf", "m_troll", "m_valkyrie", "m_fenrir", "m_jotunn", "m_jiangshi", "m_vampire", "m_werewolf", "m_banshee", "m_nian", "m_great_dragon"};
    public static final int S_CLICK = 0, S_PLACE = 1, S_REMOVE = 2, S_COLLECT = 3, S_HIT = 4, S_DIE = 5, S_CHOMP = 6, S_WARNING = 7, S_CARABAO = 8, S_WIN = 9, S_LOSE = 10, S_BOOM = 11, S_TALK = 12, S_ACHIEVE = 13, S_THUNDER = 14, S_WIND = 15, S_ICE = 16;
    /** First defender sound and first monster sound; add the type number. */
    public static final int S_DEFENDER = 17, S_MONSTER = 63;
    /** Sounds waiting to be played; the screen empties this list every frame. */
    public final List<Integer> sounds = new ArrayList<Integer>();

    // ---------- Books and levels ----------
    public static final int BOOKS = 10, PER_BOOK = 12, LEVELS = BOOKS * PER_BOOK, ENDLESS = 0;
    public static final String[] BOOK_NAME = {"The Barangay", "Rainy Rice Terraces", "The Misty Forest",
            "Stormy Shore", "Blood Moon", "Sakura Nights", "Marble Ruins", "Desert Sands", "Frozen North", "Festival of Legends"};
    public static final String[] BOOK_TWIST = {"Guard the barangay until morning.",
            "Lightning strikes! Stay away from marked tiles.",
            "Fog hides the far side. Parol or Parola clears it.",
            "Gusts blow monsters into other lanes.",
            "Blood moon frenzy makes monsters rush.",
            "No palay here. Cards ride the festival conveyor.",
            "Ruins block tiles. Remove one for 50 palay.",
            "Quicksand swallows defenders. Move off it!",
            "Frost freezes defenders. Tap them to thaw.",
            "Tap red envelopes for a lucky surprise."};
    public static final String[] BOSS_NAME = {"BAKUNAWA", "KING KAPRE", "ASWANG QUEEN", "TIKBALANG CHIEF",
            "BLOOD BAKUNAWA", "OROCHI", "HYDRA", "THE PHARAOH", "JOTUNN KING", "THE GREAT DRAGON"};
    static final int[] BOSS_TYPE = {BAKUNAWA, KAPRE, ASWANG, TIKBALANG, BAKUNAWA, 38, 44, 50, 56, 62};
    public static final String[] LEVEL_NAME = {"Endless Night", "First Night", "Crying in the Dark", "Little People", "Wings at Midnight", "The Balete Tree", "Horse Trail", "Haunted House", "Fire in the Fields", "The Witch", "The Anthill", "Laughing Giant", "Bakunawa", "First Raindrops", "Muddy Paths", "Frog Chorus", "Harvest Belt", "Rice Thieves", "Thunder Hill", "Broken Bridge", "Treasure Night", "Night Harvest", "The Old Granary", "Monsoon Rush", "King Kapre", "Edge of the Woods", "Whispering Vines", "Lost Trail", "Firefly Belt", "Hollow Log", "Spider Silk", "Sunken Grove", "Treasure Night", "Witch's Garden", "Deep Roots", "Midnight Rush", "Aswang Queen", "Salty Breeze", "Fishing Village", "Coral Lights", "Ferry Belt", "Sea Cliffs", "Shipwreck", "Lighthouse", "Treasure Night", "Whirlwind", "Black Sand", "Typhoon Rush", "Tikbalang Chief", "Red Sky", "Silent Church", "Ash Fields", "Ghost Belt", "Bone Bridge", "The Long Dark", "Spirit March", "Treasure Night", "Moonless Hour", "Gate of Kasanaan", "Final Rush", "The Last Eclipse", "Cherry Gate", "Lantern Path", "River Imps", "Festival Belt", "Fox Shrine", "Bamboo Grove", "Long Neck Inn", "Treasure Night", "Goblin Peak", "Iron Club", "Sakura Rush", "Orochi", "Broken Columns", "The Olive Road", "Piper's Dance", "Offering Belt", "Temple Steps", "Stone Garden", "The Labyrinth", "Treasure Night", "One Eye Cave", "Oracle Hill", "Olympus Rush", "Hydra", "First Dune", "Buried Steps", "Beetle Swarm", "Caravan Belt", "Jackal Gate", "Oasis", "Riddle Road", "Treasure Night", "Crocodile Bank", "Inner Tomb", "Sandstorm Rush", "The Pharaoh", "Snow Landing", "Pine Watch", "Shadow Fjord", "Longship Belt", "Troll Bridge", "Ice Lake", "Sky Riders", "Treasure Night", "Wolf Tracks", "Rune Hall", "Blizzard Rush", "Jotunn King", "Red Lanterns", "Hopping Night", "Castle Road", "Parade Belt", "Full Moon", "Wailing Moor", "Drum Street", "Treasure Night", "New Year's Eve", "Legends Gather", "Grand Rush", "The Great Dragon"};
    /** Monster introduced at each level of Book 1. */
    static final int[] NEW_MONSTER = {-1, ASWANG, TIYANAK, DUWENDE, MANANANGGAL, KAPRE, TIKBALANG, MULTO,
            SANTELMO, MANGKUKULAM, NUNO, BUNGISNGIS, BAKUNAWA};
    static final int[] BUDGET = {0, 14, 20, 30, 40, 54, 64, 76, 86, 98, 108, 120, 60};
    public static int book(int level) { return level <= 0 ? 0 : (level - 1) / PER_BOOK; }
    /** 1 to 12 inside its book. */
    public static int page(int level) { return (level - 1) % PER_BOOK + 1; }
    /** Cards arrive free on a belt: no picking, no palay. */
    public static boolean isConveyor(int level) {
        return level > PER_BOOK && (book(level) == 5 ? !isBossLevel(level) : page(level) == 4);
    }
    /** Start rich, but nothing grows. */
    public static boolean isTreasure(int level) { return level > PER_BOOK && page(level) == 8; }
    public static boolean isProducer(int type) { return D_KIND[type] == K_PRODUCE; }

    public static boolean isBossLevel(int level) { return level > 0 && page(level) == PER_BOOK; }

    /** Books 2 to 5 bring 6 defenders and 5 monsters each, arriving on these pages. */
    private static final int[] DEFENDER_PAGES = {1, 2, 4, 6, 8, 10};
    private static final int[] MONSTER_PAGES = {1, 3, 5, 7, 9};
    /** Familiar faces from Book 1 that come back in later books. */
    private static final int[] RETURNING = {DUWENDE, SIGBIN, KAPRE, MANANANGGAL, NUNO, SANTELMO, TIKBALANG,
            MULTO, MANGKUKULAM, BUNGISNGIS};

    /** Books 2-5 have 5 monsters each; books 6-10 have 5 and then their own boss. */
    static int firstMonster(int b) { return b < 5 ? 13 + 5 * (b - 1) : 33 + 6 * (b - 5); }

    private static boolean isBossType(int m) { return m == BAKUNAWA || (m >= 33 && (m - 33) % 6 == 5); }

    /** Number of defenders available at a level. */
    public static int unlockedCount(int level) {
        if (level == ENDLESS) return DEFENDERS;
        int b = book(level);
        if (b == 0) return Math.min(12, level + 2);
        if (b >= 5) return 36 + 2 * (b - 5) + (page(level) >= 6 ? 2 : 1);
        int n = 12 + 6 * (b - 1);
        for (int page : DEFENDER_PAGES) if (page <= page(level)) n++;
        return n;
    }

    /** The defender that first appears at this level, or -1. */
    public static int newDefender(int level) {
        if (level == ENDLESS) return -1;
        if (level == 1) return LOLA;
        int now = unlockedCount(level);
        return now > unlockedCount(level - 1) ? now - 1 : -1;
    }

    /** The monster that first appears at this level, or -1. */
    public static int newMonster(int level) {
        if (level == ENDLESS) return -1;
        if (level <= PER_BOOK) return NEW_MONSTER[level];
        for (int i = 0; i < MONSTER_PAGES.length; i++)
            if (MONSTER_PAGES[i] == page(level)) return firstMonster(book(level)) + i;
        return -1;
    }

    /** The monster this level shows off. */
    public static int newestMonster(int level) {
        if (level <= PER_BOOK) return NEW_MONSTER[level];
        if (isBossLevel(level)) return BOSS_TYPE[book(level)];
        int newest = firstMonster(book(level));
        for (int i = 0; i < MONSTER_PAGES.length; i++)
            if (MONSTER_PAGES[i] <= page(level)) newest = firstMonster(book(level)) + i;
        return newest;
    }

    private static void addOnce(List<Integer> list, int m) { if (!list.contains(m)) list.add(m); }

    public static List<Integer> monstersFor(int level) {
        List<Integer> list = new ArrayList<Integer>();
        if (level == ENDLESS) {
            for (int m = 0; m < MONSTERS; m++) if (!isBossType(m)) list.add(m);
            return list;
        }
        if (level <= PER_BOOK) {
            for (int l = 1; l <= level; l++) list.add(NEW_MONSTER[l]);
            if (level >= 6) list.add(SIGBIN);
            return list;
        }
        int b = book(level), p = page(level);
        if (b < 5) {
            list.add(ASWANG);
            list.add(TIYANAK);
        }
        for (int i = 0; i < MONSTER_PAGES.length; i++)
            if (MONSTER_PAGES[i] <= p) list.add(firstMonster(b) + i);
        addOnce(list, RETURNING[(b * 3 + p) % RETURNING.length]);
        if (p > 4) addOnce(list, RETURNING[(b * 7 + p + 4) % RETURNING.length]);
        return list;
    }

    // ---------- Objects ----------
    public static class Defender {
        public int type, row, col;
        public float hp, timer, anim, age;
        Defender(int type, int row, int col) {
            this.type = type; this.row = row; this.col = col; hp = D_HP[type];
            timer = D_KIND[type] == K_PRODUCE ? 6 : D_KIND[type] == K_STUN ? 4 : .5f;
        }
    }

    public static class Monster {
        public int type, row;
        public float x, hp, slow, stun, timer, age, hit;
        public boolean jumped, faded, eating, boss, hidden, charged, revived;
        /** 0 normal, 1 armored, 2 swift, 3 giant, 4 enraged. */
        public int variant;
        public float speed = 1, maxHp;
        Monster(int type, int row, float x) {
            this.type = type; this.row = row; this.x = x; hp = maxHp = M_HP[type];
        }
        public boolean is(int ability) { return (M_ABILITY[type] & ability) != 0; }
        public boolean flies() { return is(A_FLY); }
        /** Bosses survive the carabao. */
        public boolean isBoss() { return boss || type == BAKUNAWA; }
        public boolean inRow(int r) { return type == BAKUNAWA ? Math.abs(r - row) <= 1 : r == row; }
    }

    public static class Shot {
        public int kind, row; public float x, startX, targetX, damage;
        public int flags;
        List<Monster> struck;
        Shot(int kind, int row, float x, float damage) {
            this.kind = kind; this.row = row; this.x = x; this.startX = x; this.damage = damage;
        }
    }

    public static class Drop {
        public float x, y, targetY, age;
        public int value = 25;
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
    public final boolean conveyor;
    /** Defender types waiting on the conveyor belt. */
    public final List<Integer> belt = new ArrayList<Integer>();
    public final boolean[][] ruins = new boolean[ROWS][COLS];
    /** Seconds left on each quicksand tile and frozen defender. */
    public final float[][] sand = new float[ROWS][COLS];
    public final float[][] frost = new float[ROWS][COLS];
    public int strikeRow = -1, strikeCol;
    public float strikeIn, frenzy;
    /** A lucky envelope waiting to be tapped, or null. */
    public Drop envelope;
    public int collected, carabaoUsed, lost_defenders, bossKills;
    private float twistTimer = 22, beltTimer = .5f;
    public boolean won, lost;
    public float time;
    public int spawnedPoints, wave = 0, kills;
    public String banner = "";
    public float bannerTime;

    private final Random rng;
    private final int budget;
    private float nextSpawn = 20, nextSky = 4;
    private boolean bossSpawned;
    private int spawnCount;
    private int lastRow = -1;
    private final List<Integer> pool;

    public Game(int level, long seed) {
        this.level = level;
        rng = new Random(seed);
        int b = book(level);
        if (level == ENDLESS) budget = Integer.MAX_VALUE;
        else if (b == 0) budget = BUDGET[level];
        else if (isBossLevel(level)) budget = 30 + b;
        else budget = 40 + page(level) * 4 + Math.min(b, 5) * 2 + (page(level) == 11 ? 10 : 0);
        conveyor = isConveyor(level);
        if (isTreasure(level)) palay = 1700 + b * 50;
        else if (b >= 3) palay = 275;
        else if (b > 0) palay = 200;
        if (level != ENDLESS && b == 6) {
            for (int i = 0; i < 6; i++) ruins[rng.nextInt(ROWS)][3 + rng.nextInt(5)] = true;
        }
        pool = monstersFor(level);
        show(conveyor ? "Conveyor! Use the cards as they arrive." : isTreasure(level) ? "Treasure Night! Spend wisely, nothing grows."
                : level == ENDLESS || b == 0 ? "Place Palay first! Monsters are coming..." : BOOK_TWIST[b]);
    }

    public float progress() {
        return level == ENDLESS ? 0 : Math.min(1f, spawnedPoints / (float) budget);
    }

    private void show(String s) { banner = s; bannerTime = 3.5f; }

    public boolean canPlace(int type, int row, int col) {
        return !won && !lost && row >= 0 && row < ROWS && col >= 0 && col < COLS
                && grid[row][col] == null && !ruins[row][col] && sand[row][col] <= 0
                && (conveyor || (palay >= D_COST[type] && cooldown[type] <= 0));
    }

    public boolean place(int type, int row, int col) {
        if (!canPlace(type, row, col)) return false;
        Defender d = new Defender(type, row, col);
        grid[row][col] = d;
        defenders.add(d);
        if (conveyor) {
            belt.remove(Integer.valueOf(type));
        } else {
            palay -= D_COST[type];
            cooldown[type] = D_RECHARGE[type];
        }
        sounds.add(S_PLACE);
        return true;
    }

    public void remove(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return;
        if (ruins[row][col] && palay >= 50) {
            palay -= 50;
            ruins[row][col] = false;
            sounds.add(S_REMOVE);
        }
        if (grid[row][col] == null) return;
        sounds.add(S_REMOVE);
        defenders.remove(grid[row][col]);
        grid[row][col] = null;
    }

    public void collect(Drop d) {
        if (drops.remove(d)) {
            palay += d.value;
            collected += d.value;
            sounds.add(S_COLLECT);
        }
    }

    public void update(float dt) {
        if (won || lost) return;
        time += dt;
        bannerTime -= dt;
        for (int i = 0; i < DEFENDERS; i++) cooldown[i] = Math.max(0, cooldown[i] - dt);
        updateSpawns(dt);
        updateTwist(dt);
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
        int group = big ? 3 + Math.min(level == ENDLESS ? wave : page(level) / (book(level) == 0 ? 3 : 5), 6) : 1;
        for (int i = 0; i < group && spawnedPoints < budget; i++) {
            // The newest monster appears first in the big group so the player meets it.
            boolean star = level != ENDLESS && !isBossLevel(level)
                    && ((big && i == 0) || (newMonster(level) >= 0 && (++spawnCount == 3 || spawnCount == 7)));
            int type = star ? newestMonster(level) : pickType();
            spawn(type, 9.3f + i * .35f);
        }
        float gap;
        if (level == ENDLESS) gap = Math.max(1.8f, 10 - time / 40);
        else if (book(level) == 0) gap = 11f - level * .45f - progress() * 4f;
        else gap = 9.6f - page(level) * .2f - Math.min(book(level), 4) * .12f - progress() * 2.5f;
        if (big) sounds.add(S_WARNING);
        nextSpawn = Math.max(2.2f, gap) * (.8f + rng.nextFloat() * .4f);
        if (big) nextSpawn += 8;
    }

    private int pickType() {
        for (int tries = 0; tries < 20; tries++) {
            int t = pool.get(rng.nextInt(pool.size()));
            // Strong monsters stay away from the start of a level.
            float early = level == ENDLESS ? time / 30 : progress() * 12 + Math.min(book(level), 4);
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
        vary(m);
        sounds.add(S_MONSTER + type);
        monsters.add(m);
        spawnedPoints += M_WEIGHT[type];
    }

    private static final float[] HP_SCALE = {1, 1.05f, 1.04f, 1.04f, 1.08f, 1, 1, 1, 1, 1.03f};
    public static final String[] VARIANT_NAME = {"", "Armored", "Swift", "Giant", "Enraged"};
    private final boolean[] seenVariant = new boolean[5];

    /** Later books send stronger versions of the same monsters. */
    private void vary(Monster m) {
        int b = book(level);
        if (b == 0 && level != ENDLESS) return;
        float early = level == ENDLESS ? Math.min(1, time / 300) : progress();
        if (rng.nextFloat() > .04f + b * .006f + early * .12f) return;
        m.variant = 1 + rng.nextInt(Math.min(4, 2 + page(Math.max(1, level)) / 3));
        if (m.variant == 1) m.hp *= 1.5f;
        if (m.variant == 2) { m.speed *= 1.35f; m.hp *= .85f; }
        if (m.variant == 3) { m.hp *= 1.8f; m.speed *= .85f; }
        m.maxHp = m.hp;
        if (!seenVariant[m.variant]) {
            seenVariant[m.variant] = true;
            show(VARIANT_NAME[m.variant] + " " + M_NAME[m.type] + " spotted!");
        }
    }

    private void toughen(Monster m) {
        int b = book(level);
        m.hp *= HP_SCALE[b];
        m.maxHp = m.hp;
        if (b == 4) m.speed = 1.02f;
    }

    private void spawnBoss() {
        bossSpawned = true;
        int b = book(level);
        Monster m = new Monster(BOSS_TYPE[b], 2, 9.6f);
        m.boss = true;
        if (b == 0) m.hp = M_HP[BAKUNAWA];
        else if (b < 4) m.hp = b == 1 ? 3600 : b == 2 ? 3000 : 3000;
        else if (b == 4) m.hp = 3000;
        else m.hp *= b >= 8 ? .45f : .6f;
        m.maxHp = m.hp;
        monsters.add(m);
        show(BOSS_NAME[b] + " has risen!");
        sounds.add(S_MONSTER + m.type);
    }

    private void updateTwist(float dt) {
        frenzy = Math.max(0, frenzy - dt);
        if (conveyor) {
            beltTimer -= dt;
            if (beltTimer <= 0 && belt.size() < 8) {
                belt.add(beltCard());
                beltTimer = 3.6f;
            }
        }
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (frost[r][c] > 0) frost[r][c] = grid[r][c] == null ? 0 : frost[r][c] - dt;
                if (sand[r][c] <= 0) continue;
                float before = sand[r][c];
                sand[r][c] -= dt;
                // Three seconds of warning, then it swallows whatever stands there.
                if (before > 9 && sand[r][c] <= 9 && grid[r][c] != null) grid[r][c].hp = 0;
            }
        }
        if (envelope != null) {
            envelope.age += dt;
            envelope.y = Math.min(envelope.targetY, envelope.y + dt * 2);
            if (envelope.age > 7) envelope = null;
        }
        if (strikeRow >= 0) {
            strikeIn -= dt;
            if (strikeIn <= 0) strike();
        }
        if (level == ENDLESS) return;
        twistTimer -= dt;
        if (twistTimer > 0) return;
        int b = book(level);
        twistTimer = 17;
        if (b == 1) {
            strikeRow = rng.nextInt(ROWS);
            strikeCol = rng.nextInt(COLS);
            if (!defenders.isEmpty() && rng.nextBoolean()) {
                Defender d = defenders.get(rng.nextInt(defenders.size()));
                strikeRow = d.row;
                strikeCol = d.col;
            }
            strikeIn = 2.5f;
        } else if (b == 3) {
            for (Monster m : monsters) {
                if (m.boss || rng.nextFloat() < .82f) continue;
                m.row = Math.max(0, Math.min(ROWS - 1, m.row + (rng.nextBoolean() ? 1 : -1)));
            }
            sounds.add(S_WIND);
            effects.add(new Effect(8, 2, 1));
            show("A gust of wind!");
        } else if (b == 4) {
            frenzy = 5;
            twistTimer = 28;
            sounds.add(S_WARNING);
            show("Blood moon frenzy!");
        } else if (b == 7) {
            sand[rng.nextInt(ROWS)][rng.nextInt(7)] = 12;
            show("Quicksand!");
        } else if (b == 8) {
            for (int i = 0; i < 2 && !defenders.isEmpty(); i++) {
                Defender d = defenders.get(rng.nextInt(defenders.size()));
                frost[d.row][d.col] = 9;
            }
            if (!defenders.isEmpty()) {
                sounds.add(S_ICE);
                show("Frost! Tap frozen defenders.");
            }
        } else if (b == 9) {
            float x = 1 + rng.nextFloat() * 7;
            envelope = new Drop(x, -1, .5f + rng.nextFloat() * 4);
        }
    }

    private void strike() {
        Defender d = grid[strikeRow][strikeCol];
        if (d != null) d.hp -= 250;
        for (Monster m : monsters)
            if (m.row == strikeRow && !m.boss && Math.abs(m.x - strikeCol - .5f) < .8f) m.hp -= 400;
        effects.add(new Effect(9, strikeRow, strikeCol + .5f));
        sounds.add(S_THUNDER);
        strikeRow = -1;
    }

    private int beltCard() {
        int n = unlockedCount(level);
        for (int tries = 0; tries < 30; tries++) {
            // Half the time offer one of the newest defenders.
            int t = rng.nextBoolean() ? n - 1 - rng.nextInt(8) : rng.nextInt(n);
            if (t >= 0 && !isProducer(t)) return t;
        }
        return ASIN;
    }

    public void openEnvelope() {
        if (envelope == null) return;
        envelope = null;
        int prize = rng.nextInt(3);
        if (prize == 0) {
            palay += 100;
            show("Lucky! 100 palay.");
        } else if (prize == 1) {
            for (Monster m : monsters) if (!m.boss) m.stun = 4;
            show("Lucky! Monsters are stunned.");
        } else {
            for (int i = 0; i < DEFENDERS; i++) cooldown[i] = 0;
            show("Lucky! All cards are ready.");
        }
        sounds.add(S_ACHIEVE);
    }

    public void thaw(int row, int col) { frost[row][col] = 0; sounds.add(S_HIT); }

    private void updateDrops(float dt) {
        nextSky -= dt;
        if (nextSky <= 0) {
            float x = .5f + rng.nextFloat() * 8;
            drops.add(new Drop(x, -1f, .5f + rng.nextFloat() * 4));
            if (conveyor || isTreasure(level)) drops.remove(drops.size() - 1);
            nextSky = book(level) == 2 ? 10 : 8;
        }
        for (int i = drops.size() - 1; i >= 0; i--) {
            Drop d = drops.get(i);
            d.age += dt;
            d.y = Math.min(d.targetY, d.y + dt * 1.6f);
            if (d.age > 7) collect(d);
        }
    }

    private boolean lightInLane(int row) {
        for (Defender d : defenders) if ((d.type == PAROL || D_NAME[d.type].equals("Parola")) && d.row == row) return true;
        return false;
    }

    private static boolean targetable(Monster m) { return m.hp > 0 && !m.faded && !m.hidden && m.x < 9.2f; }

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

    private void damage(Monster m, float amount) {
        if (m.is(A_ARMOR)) amount *= .65f;
        m.hp -= amount;
        m.hit = .15f;
    }

    private void pushBack(Monster m, float cells) {
        if (!m.isBoss()) m.x = Math.min(9.1f, m.x + cells);
    }

    private void heal(Defender healer, int reach, float amount) {
        boolean healed = false;
        for (Defender o : defenders) {
            if (o != healer && o.hp > 0 && o.hp < D_HP[o.type]
                    && Math.abs(o.row - healer.row) <= reach && Math.abs(o.col - healer.col) <= reach) {
                o.hp = Math.min(D_HP[o.type], o.hp + amount);
                healed = true;
            }
        }
        if (healed) effects.add(new Effect(4, healer.row, healer.col + .5f));
    }

    private void palayDrop(Defender d, int value) {
        Drop drop = new Drop(d.col + .7f, d.row + .1f, d.row + .65f);
        drop.value = value;
        drops.add(drop);
    }

    private void voice(Defender d) {
        int sound = S_DEFENDER + d.type;
        if (!sounds.contains(sound)) sounds.add(sound);
        d.anim = .3f;
    }

    /** A Sirena's song stops the defenders just ahead of her. */
    private boolean silenced(Defender d) {
        for (Monster m : monsters) {
            float dx = m.x - (d.col + .5f);
            if (m.hp > 0 && m.row == d.row && m.is(A_SILENCE) && m.x < 9 && dx > -.3f && dx < 2.5f) return true;
        }
        return false;
    }

    private void updateDefenders(float dt) {
        for (Defender d : defenders) {
            d.age += dt;
            d.anim = Math.max(0, d.anim - dt);
            if (d.hp <= 0) continue;
            int kind = D_KIND[d.type], flags = D_FLAGS[d.type];
            if ((flags & F_REGEN) != 0) d.hp = Math.min(D_HP[d.type], d.hp + 25 * dt);
            if (silenced(d) || frost[d.row][d.col] > 0) continue;
            d.timer -= dt;
            float x = d.col + .5f, power = D_POWER[d.type], rate = D_RATE[d.type], range = D_RANGE[d.type];
            boolean air = (flags & F_AIR) != 0;
            switch (kind) {
                case K_PRODUCE:
                    if (d.timer <= 0) {
                        palayDrop(d, (int) power);
                        d.timer = rate;
                        voice(d);
                    }
                    break;
                case K_MELEE: {
                    Monster m = nearest(d.row, x, range, air);
                    if (m == null || d.timer > 0) break;
                    for (Monster o : monsters) {
                        boolean reached = (flags & F_ALL) != 0
                                ? targetable(o) && o.inRow(d.row) && o.x > x - .6f && o.x < x + range
                                        && (air || !o.flies())
                                : o == m;
                        if (!reached) continue;
                        // Fire ignores armor.
                        damage(o, (flags & F_BURN) != 0 && o.is(A_ARMOR) ? power / .65f : power);
                        if ((flags & F_KNOCK) != 0) pushBack(o, .45f);
                    }
                    if ((flags & F_ALL) != 0) effects.add(new Effect((flags & F_BURN) != 0 ? 7 : 2, d.row, x));
                    d.timer = rate;
                    voice(d);
                    break;
                }
                case K_SHOOT: case K_LOB: {
                    if (d.timer > 0) break;
                    int reach = (flags & (F_TRIPLE | F_WIDE)) != 0 ? 1 : 0;
                    Monster m = null;
                    for (int row = d.row - reach; row <= d.row + reach && m == null; row++)
                        if (row >= 0 && row < ROWS) m = nearest(row, x, range, air);
                    if (m == null) break;
                    if (kind == K_LOB) {
                        Shot s = new Shot(D_SHOT[d.type], d.row, x, power);
                        s.flags = flags;
                        s.targetX = Math.max(x, m.x - .2f);
                        shots.add(s);
                    } else {
                        for (int row = d.row - reach; row <= d.row + reach; row++) {
                            if (row < 0 || row >= ROWS) continue;
                            int count = (flags & F_TWIN) != 0 ? 2 : 1;
                            for (int i = 0; i < count; i++) {
                                Shot s = new Shot(D_SHOT[d.type], row, x - i * .3f, power);
                                s.flags = flags;
                                s.startX = x;
                                if (range < 9) s.targetX = x + range;
                                shots.add(s);
                            }
                        }
                    }
                    if ((flags & F_HEALS) != 0) heal(d, 1, 25);
                    d.timer = rate;
                    voice(d);
                    break;
                }
                case K_BEAM:
                    if (d.timer <= 0 && nearest(d.row, x, 10, true) != null) {
                        for (Monster m : monsters)
                            if (targetable(m) && m.inRow(d.row) && m.x > x - .6f) damage(m, power);
                        effects.add(new Effect(3, d.row, x));
                        d.timer = rate;
                        voice(d);
                    }
                    break;
                case K_BOMB: {
                    if (d.age < 1f) break;
                    boolean near = false;
                    for (Monster m : monsters)
                        if (targetable(m) && m.inRow(d.row) && Math.abs(m.x - x) < 1.1f) near = true;
                    if (!near) break;
                    for (Monster m : monsters) {
                        boolean inRows = false;
                        for (int r = d.row - 1; r <= d.row + 1; r++) if (m.inRow(r)) inRows = true;
                        if (inRows && Math.abs(m.x - x) < range) damage(m, power);
                    }
                    effects.add(new Effect(0, d.row, x));
                    voice(d);
                    d.hp = 0;
                    break;
                }
                case K_ROLL: {
                    if (d.age < .5f || nearest(d.row, x, 10, false) == null) break;
                    Shot s = new Shot(10, d.row, x, power);
                    s.struck = new ArrayList<Monster>();
                    s.flags = F_PIERCE;
                    shots.add(s);
                    voice(d);
                    d.hp = 0;
                    break;
                }
                case K_NET: {
                    if (d.age < .5f) break;
                    Monster m = nearest(d.row, x, range, true);
                    if (m == null) break;
                    for (Monster o : monsters) {
                        if (targetable(o) && Math.abs(o.row - d.row) <= 1 && Math.abs(o.x - m.x) < 1.6f) {
                            o.stun = o.isBoss() ? 2 : rate;
                            damage(o, power);
                        }
                    }
                    effects.add(new Effect(1, d.row, m.x));
                    voice(d);
                    d.hp = 0;
                    break;
                }
                case K_TRAP: {
                    Monster m = nearest(d.row, x, range, false);
                    if (m == null || d.timer > 0) break;
                    m.stun = m.isBoss() ? 1 : 3.5f;
                    damage(m, power);
                    effects.add(new Effect(5, d.row, m.x));
                    d.timer = rate;
                    voice(d);
                    break;
                }
                case K_WEB: {
                    boolean caught = false;
                    for (Monster m : monsters) {
                        if (targetable(m) && m.inRow(d.row) && m.x > x - .6f && m.x < x + range && !m.is(A_NOSLOW)
                                && !m.isBoss()) {
                            m.slow = Math.max(m.slow, .5f);
                            caught = true;
                            if (d.timer <= 0) damage(m, power);
                        }
                    }
                    if (d.timer <= 0 && caught) {
                        d.timer = rate;
                        d.anim = .3f;
                        sounds.add(S_DEFENDER + d.type);
                    }
                    break;
                }
                case K_PUSH:
                    if (d.timer <= 0 && nearest(d.row, x, range, air) != null) {
                        for (Monster m : monsters) {
                            if (targetable(m) && m.inRow(d.row) && m.x > x - .6f && m.x < x + range) {
                                pushBack(m, 1.6f);
                                damage(m, power);
                            }
                        }
                        effects.add(new Effect(8, d.row, x));
                        d.timer = rate;
                        voice(d);
                    }
                    break;
                case K_HEAL:
                    if (d.timer <= 0) {
                        heal(d, (int) range, power);
                        if ((flags & F_EARN) != 0 && (int) (d.age / rate) % 4 == 0) palayDrop(d, 25);
                        d.timer = rate;
                        voice(d);
                    }
                    break;
                case K_STUN:
                    if (d.timer <= 0) {
                        boolean any = false;
                        int reach = (flags & F_WIDE) != 0 ? ROWS : 1;
                        for (Monster m : monsters) {
                            if (m.x < 9.2f && !m.hidden && Math.abs(m.row - d.row) <= reach) {
                                m.stun = m.isBoss() ? 1.5f : range;
                                damage(m, power);
                                any = true;
                            }
                        }
                        if (any) {
                            effects.add(new Effect(1, d.row, x));
                            d.timer = rate;
                            voice(d);
                        }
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
            boolean lob = s.kind == 3 || s.kind == 7, air = (s.flags & F_AIR) != 0;
            s.x += dt * (lob ? 4.5f : s.kind == 10 ? 3.5f : 7f);
            if (lob) {
                if (s.x >= s.targetX) {
                    int reach = (s.flags & F_WIDE) != 0 ? 1 : 0;
                    float radius = s.kind == 7 ? 1.4f : 1.1f;
                    for (Monster m : monsters) {
                        boolean inRows = false;
                        for (int r = s.row - reach; r <= s.row + reach; r++) if (m.inRow(r)) inRows = true;
                        if (targetable(m) && inRows && (air || !m.flies()) && Math.abs(m.x - s.targetX) < radius)
                            damage(m, s.damage);
                    }
                    for (int r = s.row - reach; r <= s.row + reach; r++)
                        if (r >= 0 && r < ROWS) effects.add(new Effect(s.kind == 7 ? 0 : 5, r, s.targetX));
                    if (s.kind == 7) sounds.add(S_BOOM);
                    shots.remove(i);
                }
                continue;
            }
            boolean gone = s.x > 9.5f || (s.targetX > 0 && s.x > s.targetX);
            for (Monster m : monsters) {
                if (!targetable(m) || !m.inRow(s.row) || (m.flies() && !air)) continue;
                if (s.struck != null && s.struck.contains(m)) continue;
                if (Math.abs(m.x - s.x) < .35f) {
                    damage(m, s.damage);
                    sounds.add(S_HIT);
                    if ((s.flags & F_SLOW) != 0 && !m.is(A_NOSLOW) && !m.isBoss()) m.slow = 3;
                    if ((s.flags & F_PIERCE) != 0) {
                        if (s.struck == null) s.struck = new ArrayList<Monster>();
                        s.struck.add(m);
                        continue;
                    }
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
            m.faded = m.is(A_FADE) && (m.age % 5f) > 3f && !lightInLane(m.row);
            m.hidden = m.is(A_BURROW) && m.x > 5;
            m.eating = false;
            if (m.stun > 0) { m.stun -= dt; continue; }
            float rate = m.slow > 0 ? .5f : 1f;
            if (frenzy > 0 && !m.boss) rate *= 1.3f;
            if (m.variant == 4 && m.hp < m.maxHp * .5f) rate *= 1.6f;
            m.timer += dt * rate;
            if (m.is(A_REGEN)) m.hp = Math.min(m.maxHp, m.hp + 18 * dt);
            if (m.is(A_HEALER) && m.timer > 3) {
                for (Monster o : monsters)
                    if (o != m && o.hp > 0 && o.hp < o.maxHp && Math.abs(o.row - m.row) <= 1 && Math.abs(o.x - m.x) < 2)
                        o.hp = Math.min(o.maxHp, o.hp + 60);
                effects.add(new Effect(4, m.row, m.x));
                m.timer = 0;
            }
            if (m.is(A_STEAL) && m.x < 8.8f && m.timer > 2) {
                palay = Math.max(0, palay - 5);
                m.timer = 0;
            }

            if (m.is(A_SUMMON) && !m.boss && m.timer > 9 && m.x < 9) {
                Monster small = new Monster(DUWENDE, m.row, m.x - .3f);
                toughen(small);
                born.add(small);
                sounds.add(S_MONSTER + DUWENDE);
                m.timer = 0;
            }

            // The Aswang Queen and Blood Bakunawa call helpers.
            if (m.boss && (book(level) == 2 || book(level) >= 4) && m.timer > 11 && m.x < 9) {
                int kind = book(level) == 2 ? TIYANAK : book(level) == 4 ? SANTELMO : firstMonster(book(level));
                Monster helper = new Monster(kind, m.row, m.x - .5f);
                toughen(helper);
                born.add(helper);
                sounds.add(S_MONSTER + helper.type);
                m.timer = 0;
            }

            if (!m.flies()) {
                if (m.is(A_RANGED) && m.x < 9) {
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
                    if (m.hidden) continue;
                    if (m.is(A_JUMP) && !m.jumped && !m.boss) {
                        m.jumped = true;
                        m.x = d.col - .2f;
                        continue;
                    }
                    stopped = true;
                    m.eating = true;
                    if (m.is(A_CHARGE) && !m.charged) {
                        d.hp -= 250;
                        sounds.add(S_BOOM);
                    }
                    m.charged = true;
                    if (m.is(A_FEAST)) m.hp = Math.min(m.maxHp, m.hp + 45 * dt);
                    if (m.is(A_SMASH)) {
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
            float rush = m.is(A_CHARGE) && !m.charged ? 2.3f : 1f;
            m.x -= (m.boss && m.type != BAKUNAWA ? .06f : M_SPEED[m.type] * m.speed * rush) * dt * rate;
        }
        monsters.addAll(born);
    }

    private void updateCarabao(float dt) {
        for (Monster m : monsters) {
            if (m.hp <= 0 || m.x > -.25f) continue;
            if (carabao[m.row] == -1) {
                carabao[m.row] = 0;
                carabaoUsed++;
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
            Monster fallen = monsters.get(i);
            // A carabao sets hp to exactly 0; that ends a skeleton or octopus for good.
            if (fallen.hp < 0 && fallen.is(A_REVIVE) && !fallen.revived) {
                fallen.revived = true;
                fallen.hp = fallen.maxHp * .6f;
                fallen.stun = 1.5f;
                sounds.add(S_MONSTER + fallen.type);
            }
            if (fallen.hp < 0 && fallen.is(A_SPLIT)) {
                for (int k = 0; k < 2; k++) {
                    Monster small = new Monster(DUWENDE, fallen.row, fallen.x + k * .5f);
                    toughen(small);
                    monsters.add(small);
                }
            }
            if (monsters.get(i).hp <= 0) {
                if (fallen.boss) bossKills++;
                effects.add(new Effect(6, monsters.get(i).row, monsters.get(i).x));
                monsters.remove(i); kills++; sounds.add(S_DIE);
            }
        }
        for (int i = defenders.size() - 1; i >= 0; i--) {
            Defender d = defenders.get(i);
            if (d.hp <= 0) {
                if (D_KIND[d.type] != K_BOMB && D_KIND[d.type] != K_ROLL && D_KIND[d.type] != K_NET) lost_defenders++;
                grid[d.row][d.col] = null;
                defenders.remove(i);
            }
        }
    }
}
