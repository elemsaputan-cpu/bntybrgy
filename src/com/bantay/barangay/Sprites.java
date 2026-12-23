package com.bantay.barangay;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.BitmapFactory;
import android.content.Context;
import android.content.res.AssetManager;
import java.io.InputStream;
import java.io.IOException;
import android.graphics.Paint;
import android.graphics.RectF;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns the flat drawings into sculpted, 3D-looking pictures. Each picture is drawn once,
 * lit from the upper left as if every part were rounded clay, then reused.
 */
final class Sprites {
    private static final float SCALE = 1.5f;
    private final AssetManager assets;

    Sprites(Context context) { assets = context.getAssets(); }

    private Bitmap loadCharacterAsset(int kind, int type, int frame) {
        if (kind == 2) return null;
        String[] names = kind == 0 ? Game.D_NAME : Game.M_NAME;
        if (type < 0 || type >= names.length) return null;
        String slug = names[type].toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
        String category = kind == 0 ? "defenders" : "monsters";
        String base = "characters/" + category + "/" + slug + "/";
        String[] candidates = new String[] { base + String.format(java.util.Locale.ROOT, "frame_%02d.png", frame), base + "sprite.png" };
        for (String path : candidates) {
            InputStream in = null;
            try {
                in = assets.open(path);
                Bitmap bitmap = BitmapFactory.decodeStream(in);
                if (bitmap != null) return bitmap;
            } catch (IOException ignored) {
                // Missing art is allowed during production; legacy artwork remains the fallback.
            } finally {
                if (in != null) try { in.close(); } catch (IOException ignored) { }
            }
        }
        return null;
    }
    private static final int MOST = 260;
    /** Keeps only the pictures used most recently, to stay light on memory. */
    private final LinkedHashMap<Integer, Bitmap> cache = new LinkedHashMap<Integer, Bitmap>(64, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, Bitmap> eldest) {
            return size() > MOST;
        }
    };
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF dst = new RectF();

    private static final float LEFT = -80, TOP = -90, BOTTOM = 62;

    private static float right(int kind, int type) { return kind == 1 && type == Game.BAKUNAWA ? 140 : 80; }

    private Bitmap get(int kind, int type, int frame) {
        int key = kind << 16 | type << 8 | frame;
        Bitmap b = cache.get(key);
        if (b != null) return b;
        Bitmap supplied = loadCharacterAsset(kind, type, frame);
        if (supplied != null) { cache.put(key, supplied); return supplied; }
        int w = (int) ((right(kind, type) - LEFT) * SCALE), h = (int) ((BOTTOM - TOP) * SCALE);
        b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(SCALE, SCALE);
        c.translate(-LEFT, -TOP);
        Art.baking = true;
        if (kind == 0) {
            // Frames 0-5 idle, 6-7 acting, 8 blinking.
            float t = frame == 8 ? .05f : .4f + Math.min(frame, 5) * .2f;
            Art.defender(c, type, 0, 0, 100, t, frame == 6 ? .25f : frame == 7 ? .1f : 0);
        } else if (kind == 1) {
            Art.monster(c, type, 0, 0, 100, .8976f + (frame - 3.5f) * .064f, false);
        } else {
            WorldArt.kulas(c, .4f + (frame % 4) * .111f, frame >= 4);
        }
        Art.baking = false;
        int[] pixels = new int[w * h];
        b.getPixels(pixels, 0, w, 0, 0, w, h);
        sculpt(pixels, w, h);
        b.setPixels(pixels, 0, w, 0, 0, w, h);
        cache.put(key, b);
        return b;
    }

    /** Lights the picture as if each outlined part bulged towards the viewer. */
    static void sculpt(int[] px, int w, int h) {
        int n = w * h;
        boolean[] solid = new boolean[n];
        int[] dist = new int[n];
        for (int i = 0; i < n; i++) {
            int c = px[i];
            int dr = ((c >> 16) & 255) - 0x2b, dg = ((c >> 8) & 255) - 0x1b, db = (c & 255) - 0x2e;
            solid[i] = (c >>> 24) > 245 && dr * dr + dg * dg + db * db > 500;
            dist[i] = solid[i] ? 10000 : 0;
        }
        // Distance of every pixel from the nearest outline (steps of 3, diagonals of 4).
        for (int y = 1; y < h - 1; y++)
            for (int x = 1; x < w - 1; x++) {
                int i = y * w + x;
                if (dist[i] != 0)
                    dist[i] = Math.min(dist[i], Math.min(Math.min(dist[i - 1] + 3, dist[i - w] + 3),
                            Math.min(dist[i - w - 1] + 4, dist[i - w + 1] + 4)));
            }
        for (int y = h - 2; y > 0; y--)
            for (int x = w - 2; x > 0; x--) {
                int i = y * w + x;
                if (dist[i] != 0)
                    dist[i] = Math.min(dist[i], Math.min(Math.min(dist[i + 1] + 3, dist[i + w] + 3),
                            Math.min(dist[i + w + 1] + 4, dist[i + w - 1] + 4)));
            }
        float radius = 15 * SCALE;
        float[] height = new float[n];
        for (int i = 0; i < n; i++) {
            float k = Math.min(1, dist[i] / 3f / radius);
            height[i] = (float) Math.sqrt(k * (2 - k)) * radius;
        }
        for (int y = 3; y < h - 3; y++) {
            for (int x = 3; x < w - 3; x++) {
                int i = y * w + x;
                if (!solid[i]) continue;
                float nx = (height[i - 3] - height[i + 3] + height[i - w - 3] - height[i - w + 3]
                        + height[i + w - 3] - height[i + w + 3]) / 18f;
                float ny = (height[i - 3 * w] - height[i + 3 * w] + height[i - 3 * w - 1] - height[i + 3 * w - 1]
                        + height[i - 3 * w + 1] - height[i + 3 * w + 1]) / 18f;
                float len = (float) Math.sqrt(nx * nx + ny * ny + 1);
                float nz = 1 / len;
                nx /= len;
                ny /= len;
                float diffuse = Math.max(0, -.45f * nx - .62f * ny + .64f * nz);
                float shine = Math.max(0, -.25f * nx - .35f * ny + .9f * nz);
                shine *= shine;
                shine *= shine;
                shine *= shine;
                shine *= shine;
                float light = (.52f + .72f * diffuse) * (1.06f - .2f * y / h);
                // Cool moonlight catches the far edge.
                float rim = nx + ny > .25f ? (1 - nz) * 105 : 0;
                float gloss = shine * (nx * nx + ny * ny > .02f ? 110 : 30);
                int c = px[i];
                int r = (int) (((c >> 16) & 255) * light + gloss + rim * .45f);
                int g = (int) (((c >> 8) & 255) * light + gloss + rim * .7f);
                int b = (int) ((c & 255) * light + gloss + rim);
                px[i] = (c & 0xff000000) | Math.min(255, r) << 16 | Math.min(255, g) << 8 | Math.min(255, b);
            }
        }
    }

    private void blit(Canvas c, Bitmap b, int kind, int type, float x, float y, float s, int alpha) {
        float u = s / 100f;
        dst.set(x + LEFT * u, y + TOP * u, x + right(kind, type) * u, y + BOTTOM * u);
        paint.setColor(0xffffffff);
        paint.setAlpha(alpha);
        c.drawBitmap(b, null, dst, paint);
    }

    private static int pingPong(float t, int frames) {
        int step = (int) Math.abs(t) % (frames * 2 - 2);
        return step < frames ? step : frames * 2 - 2 - step;
    }

    void defender(Canvas c, int type, float x, float y, float s, float t, float anim) {
        int frame = anim > .15f ? 6 : anim > 0 ? 7 : t % 3.7f < .13f && t > .13f ? 8 : pingPong(t * 6, 6);
        blit(c, get(0, type, frame), 0, type, x, y, s, 255);
    }

    void monster(Canvas c, int type, float x, float y, float s, float t, boolean faded) {
        blit(c, get(1, type, pingPong(t * 12, 8)), 1, type, x, y, s, faded ? 80 : 255);
    }

    void kulas(Canvas c, float x, float y, float s, float t, boolean talking) {
        blit(c, get(2, 0, pingPong(t * 7, 4) + (talking ? 4 : 0)), 2, 0, x, y, s, 255);
    }
}
