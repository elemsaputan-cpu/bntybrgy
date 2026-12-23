package com.bantay.barangay;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import java.util.HashMap;

/** Original characters drawn with simple shapes. Each fits a box of about 100 x 100 around (0,0). */
final class Art {
    static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    static final Path path = new Path();
    static final RectF box = new RectF();

    static final int INK = 0xff2b1b2e;
    private static final HashMap<String, LinearGradient> shades = new HashMap<String, LinearGradient>();
    private static boolean blink;
    /** Set while pictures are prepared, so walk frames never blink by accident. */
    static boolean baking;

    static void fill(int color) { p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(color); }
    static void line(int color, float w) {
        p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setColor(color); p.setStrokeWidth(w);
        p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
    }

    static int mix(int a, int b, float k) {
        int out = a & 0xff000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int x = (a >> shift) & 255, y = (b >> shift) & 255;
            out |= (int) (x + (y - x) * k) << shift;
        }
        return out;
    }

    private static boolean solid(int color) { return (color >>> 24) == 255; }

    /** Fill that is light on top and darker below, so shapes look round. */
    private static void shade(int color, float top, float bottom) {
        fill(color);
        if (!solid(color) || bottom - top < 9) return;
        String key = color + ":" + (int) top + ":" + (int) bottom;
        LinearGradient g = shades.get(key);
        if (g == null) {
            g = new LinearGradient(0, top, 0, bottom,
                    new int[]{mix(color, 0xffffffff, .38f), color, mix(color, 0xff1a0a33, .3f)},
                    new float[]{0, .48f, 1}, Shader.TileMode.CLAMP);
            shades.put(key, g);
        }
        p.setShader(g);
    }

    static void circle(Canvas c, float x, float y, float r, int color) {
        if (solid(color) && r >= 7) { line(INK, 4.5f); c.drawCircle(x, y, r, p); }
        shade(color, y - r, y + r); c.drawCircle(x, y, r, p);
    }
    static void oval(Canvas c, float l, float t, float r, float b, int color) {
        box.set(l, t, r, b);
        if (solid(color) && b - t >= 9) { line(INK, 4.5f); c.drawOval(box, p); }
        shade(color, t, b); c.drawOval(box, p);
    }
    static void rect(Canvas c, float l, float t, float r, float b, float round, int color) {
        box.set(l, t, r, b);
        if (solid(color) && b - t >= 7) { line(INK, 4.5f); c.drawRoundRect(box, round, round, p); }
        shade(color, t, b); c.drawRoundRect(box, round, round, p);
    }
    static void stroke(Canvas c, float x1, float y1, float x2, float y2, float w, int color) {
        if (solid(color) && w >= 4) { line(INK, w + 4); c.drawLine(x1, y1, x2, y2, p); }
        line(color, w); c.drawLine(x1, y1, x2, y2, p);
    }
    static void tri(Canvas c, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        path.reset(); path.moveTo(x1, y1); path.lineTo(x2, y2); path.lineTo(x3, y3); path.close();
        float top = Math.min(y1, Math.min(y2, y3)), bottom = Math.max(y1, Math.max(y2, y3));
        if (solid(color) && bottom - top >= 8) { line(INK, 4.5f); c.drawPath(path, p); }
        shade(color, top, bottom); c.drawPath(path, p);
    }
    static void eye(Canvas c, float x, float y, float r, int white, int pupil) {
        if (blink) { line(INK, 3); c.drawLine(x - r, y, x + r, y, p); return; }
        line(INK, 2.5f); c.drawCircle(x, y, r, p);
        fill(white); c.drawCircle(x, y, r, p);
        fill(pupil); c.drawCircle(x, y + r * .08f, r * .62f, p);
        fill(0xffffffff); c.drawCircle(x - r * .22f, y - r * .25f, r * .24f, p);
        c.drawCircle(x + r * .25f, y + r * .28f, r * .1f, p);
    }
    static void eyes(Canvas c, float x, float y, float gap, float r, int white, int pupil) {
        eye(c, x - gap, y, r * 1.12f, white, pupil); eye(c, x + gap, y, r * 1.12f, white, pupil);
    }
    static void smile(Canvas c, float x, float y, float w, int color) {
        fill(0x70ff5c8a);
        c.drawCircle(x - w * 1.9f, y - 2, w * .55f, p); c.drawCircle(x + w * 1.9f, y - 2, w * .55f, p);
        line(color, 3); box.set(x - w, y - w, x + w, y + w * .6f); c.drawArc(box, 20, 140, false, p);
    }

    static void defender(Canvas c, int type, float x, float y, float s, float t, float anim) {
        c.save();
        c.translate(x, y);
        c.scale(s / 100f, s / 100f);
        float bob = (float) Math.sin(t * 3) * 2;
        float kick = anim > 0 ? 8 : 0;
        oval(c, -34, 36, 34, 50, 0x50000000);
        // Breathe from the feet, and lean in when acting.
        float breath = (float) Math.sin(t * 2.6f) * .028f, act = Math.min(1, anim * 4);
        c.translate(act * 6, 44);
        c.scale(1 - breath + act * .08f, 1 + breath - act * .06f);
        c.translate(0, -44);
        blink = t % 3.7f < .13f;
        switch (type) {
            case Game.PALAY:
                for (int i = -2; i <= 2; i++) {
                    float tx = i * 15 + bob;
                    stroke(c, i * 6, 42, tx, -18 + Math.abs(i) * 7, 5, 0xff7cb342);
                    for (int k = 0; k < 3; k++)
                        oval(c, tx - 6, -30 + Math.abs(i) * 7 + k * 9, tx + 6, -16 + Math.abs(i) * 7 + k * 9, 0xffffd54f);
                }
                eyes(c, 0, 22, 10, 6, 0xffffffff, 0xff33691e);
                smile(c, 0, 30, 8, 0xff33691e);
                break;
            case Game.BAWANG:
                for (int i = 0; i < 3; i++) {
                    float cx = (i - 1) * 24, cy = i == 1 ? -8 : 10;
                    tri(c, cx - 8, cy - 18, cx + 8, cy - 18, cx, cy - 38, 0xffd7ccc8);
                    oval(c, cx - 22, cy - 24, cx + 22, cy + 30, 0xfffff8e1);
                    stroke(c, cx, cy - 18, cx, cy - 4, 2, 0xffbcaaa4);
                    eyes(c, cx, cy + 4, 7, 5, 0xffffffff, 0xff4e342e);
                }
                stroke(c, -38, 26, 38, 26, 5, 0xff8d6e63);
                break;
            case Game.LOLA:
                rect(c, -22, -6 + bob, 22, 42, 16, 0xff8e24aa);
                circle(c, 0, -22 + bob, 20, 0xffd7a27a);
                circle(c, 0, -40 + bob, 11, 0xffe0e0e0);
                oval(c, -21, -44 + bob, 21, -28 + bob, 0xffe0e0e0);
                line(0xff424242, 2); c.drawCircle(-8, -22 + bob, 6, p); c.drawCircle(8, -22 + bob, 6, p);
                smile(c, 0, -13 + bob, 7, 0xff5d4037);
                stroke(c, 14, 14, 42 + kick, -20 + kick * 4, 5, 0xff8d6e63);
                for (int i = 0; i < 5; i++)
                    stroke(c, 42 + kick, -20 + kick * 4, 36 + i * 6 + kick, -44 + kick * 5, 3, 0xffffca28);
                break;
            case Game.ASIN:
                rect(c, -24, -14, 24, 42, 14, 0xffb3e5fc);
                rect(c, -20, 6, 20, 38, 10, 0xffffffff);
                rect(c, -18, -30, 18, -14, 5, 0xff0277bd);
                for (int i = -1; i <= 1; i++) circle(c, i * 9, -23, 2.5f, 0xffffffff);
                eyes(c, 0, 10, 9, 6, 0xffe3f2fd, 0xff01579b);
                smile(c, 0, 20, 8, 0xff01579b);
                if (anim > 0) for (int i = 0; i < 4; i++) circle(c, 26 + i * 6, -30 + i * 5, 4, 0xffffffff);
                break;
            case Game.SILI:
                c.rotate((float) Math.sin(t * 10) * 6);
                tri(c, -24, -20, 24, -20, 14, 44, 0xffe53935);
                circle(c, 0, -18, 25, 0xffe53935);
                stroke(c, 0, -40, 10, -52, 8, 0xff43a047);
                stroke(c, -16, -20, -4, -14, 4, 0xff3e2723);
                stroke(c, 16, -20, 4, -14, 4, 0xff3e2723);
                eyes(c, 0, -8, 9, 5, 0xffffffff, 0xff000000);
                rect(c, -10, 6, 10, 14, 3, 0xffffffff);
                break;
            case Game.KALAMANSI:
                oval(c, -4, -48, 28, -28, 0xff2e7d32);
                circle(c, -kick, 4 + bob, 34, 0xff9ccc65);
                circle(c, -12 - kick, -8 + bob, 8, 0x80ffffff);
                eyes(c, -kick, bob, 11, 7, 0xffffffff, 0xff1b5e20);
                circle(c, 4 - kick, 20 + bob, anim > 0 ? 10 : 6, 0xff33691e);
                break;
            case Game.PAROL: {
                stroke(c, -10, 18, -22, 48, 4, 0xffef5350);
                stroke(c, 10, 18, 22, 48, 4, 0xff42a5f5);
                if (anim > 0) circle(c, 0, -6, 48, 0x80fff59d);
                fill(0xffffb300); path.reset();
                for (int i = 0; i < 10; i++) {
                    double a = -Math.PI / 2 + i * Math.PI / 5;
                    float r = i % 2 == 0 ? 46 : 21;
                    float px = (float) Math.cos(a) * r, py = -6 + (float) Math.sin(a) * r;
                    if (i == 0) path.moveTo(px, py); else path.lineTo(px, py);
                }
                path.close(); c.drawPath(path, p);
                circle(c, 0, -6, 18, 0xffffee58);
                eyes(c, 0, -9, 7, 4, 0xffffffff, 0xff5d4037);
                smile(c, 0, -2, 6, 0xff5d4037);
                break;
            }
            case Game.ALBULARYO:
                rect(c, -24, -4 + bob, 24, 42, 14, 0xff00897b);
                circle(c, 0, -20 + bob, 20, 0xffbf8a63);
                rect(c, -21, -40 + bob, 21, -30 + bob, 4, 0xffc62828);
                eyes(c, 0, -22 + bob, 8, 4, 0xffffffff, 0xff000000);
                oval(c, -11, -14 + bob, 11, 8 + bob, 0xffeeeeee);
                for (int i = 0; i < 3; i++) oval(c, 20 + i * 5, -4 - i * 9, 40 + i * 5, 6 - i * 9, 0xff66bb6a);
                stroke(c, 18, 16, 36, -14, 4, 0xff33691e);
                break;
            case Game.TIRADOR:
                rect(c, -28, -2, 8, 42, 12, 0xff1565c0);
                circle(c, -10, -18, 20, 0xffc98e66);
                oval(c, -32, -42, 14, -24, 0xff6d4c41);
                eyes(c, -4, -20, 7, 4, 0xffffffff, 0xff000000);
                stroke(c, 26, 30, 26, 4, 7, 0xff795548);
                stroke(c, 26, 4, 14, -16, 6, 0xff795548);
                stroke(c, 26, 4, 40, -16, 6, 0xff795548);
                stroke(c, 14, -16, anim > 0 ? 40 : 0, anim > 0 ? -16 : 2, 3, 0xff212121);
                stroke(c, 40, -16, anim > 0 ? 40 : 0, anim > 0 ? -16 : 2, 3, 0xff212121);
                break;
            case Game.SINIGANG:
                for (int i = -1; i <= 1; i++)
                    circle(c, i * 18 + bob * 2, -34 - Math.abs(i) * 4 - bob, 8, 0x90ffffff);
                rect(c, -34, -12, 34, 40, 18, 0xff616161);
                rect(c, -40, -18, 40, -6, 6, 0xff9e9e9e);
                oval(c, -30, -22, 30, -8, 0xffffa726);
                circle(c, -10, -16, 6, 0xffef5350); circle(c, 12, -15, 6, 0xff66bb6a);
                eyes(c, 0, 10, 11, 7, 0xffffffff, 0xff000000);
                smile(c, 0, 22, 9, 0xffffffff);
                break;
            case Game.KAMPANA:
                stroke(c, -36, -40, 36, -40, 8, 0xff6d4c41);
                c.rotate(anim > 0 ? (float) Math.sin(t * 30) * 14 : 0, 0, -40);
                circle(c, 0, -14, 24, 0xffd4a017);
                tri(c, -24, -14, 24, -14, 38, 30, 0xffd4a017);
                tri(c, -24, -14, -38, 30, 38, 30, 0xffd4a017);
                rect(c, -40, 24, 40, 34, 5, 0xffb8860b);
                circle(c, 0, 40, 8, 0xff5d4037);
                eyes(c, 0, -6, 10, 6, 0xffffffff, 0xff3e2723);
                break;
            case Game.BUNTOT:
                rect(c, -28, -6, 14, 42, 14, 0xff37474f);
                circle(c, -8, -22, 20, 0xffb57f58);
                rect(c, -30, -36, 14, -28, 3, 0xffd32f2f);
                eyes(c, -2, -20, 7, 4, 0xffffffff, 0xff000000);
                line(0xff8d6e63, 8); path.reset(); path.moveTo(10, 10);
                path.cubicTo(30, -60 + kick * 8, 50, 40 - kick * 6, 46 + kick, -20);
                c.drawPath(path, p);
                for (int i = 0; i < 3; i++) circle(c, 24 + i * 8, -10, 2.5f, 0xffeeeeee);
                break;
            default:
                NewArt.defender(c, type, t, bob, anim);
                break;
        }
        blink = false;
        c.restore();
    }

    static void monster(Canvas c, int type, float x, float y, float s, float t, boolean faded) {
        c.save();
        c.translate(x, y);
        c.scale(s / 100f, s / 100f);
        float step = (float) Math.sin(t * 7) * 8;
        float bob = (float) Math.sin(t * 4) * 3;
        if (type != Game.BAKUNAWA) oval(c, -30, 38, 30, 50, 0x50000000);
        if (type != Game.BAKUNAWA && type != Game.MULTO) c.rotate((float) Math.sin(t * 7) * 3.5f, 0, 44);
        blink = !baking && (t + type) % 4.3f < .12f;
        switch (type) {
            case Game.ASWANG:
                stroke(c, -8, 20, -8 - step, 44, 9, 0xff263238);
                stroke(c, 8, 20, 8 + step, 44, 9, 0xff263238);
                rect(c, -20, -12, 20, 28, 12, 0xff455a64);
                stroke(c, -14, -4, -42, 4 + bob, 8, 0xff78909c);
                circle(c, -4, -28, 20, 0xff90a4ae);
                tri(c, -24, -38, -14, -46, -28, -58, 0xff37474f);
                tri(c, 16, -38, 6, -46, 20, -58, 0xff37474f);
                eyes(c, -8, -32, 8, 5, 0xffff1744, 0xff000000);
                stroke(c, -16, -18, 2, -18, 3, 0xff000000);
                stroke(c, -8, -16, -12, 4, 5, 0xffd32f2f);
                break;
            case Game.TIYANAK:
                stroke(c, -8, 30, -8 - step, 44, 8, 0xffbcaaa4);
                stroke(c, 8, 30, 8 + step, 44, 8, 0xffbcaaa4);
                oval(c, -18, 6, 18, 36, 0xffffffff);
                circle(c, 0, -10 + bob, 24, 0xffd7ccc8);
                stroke(c, 0, -34 + bob, 6, -46 + bob, 4, 0xff3e2723);
                eyes(c, -2, -14 + bob, 9, 6, 0xffffee58, 0xffb71c1c);
                oval(c, -10, -4 + bob, 8, 10 + bob, 0xff4e342e);
                tri(c, -8, -3 + bob, -2, -3 + bob, -5, 4 + bob, 0xffffffff);
                break;
            case Game.DUWENDE:
                stroke(c, -6, 30, -6 - step, 44, 7, 0xff5d4037);
                stroke(c, 6, 30, 6 + step, 44, 7, 0xff5d4037);
                rect(c, -15, 8, 15, 34, 9, 0xff2e7d32);
                circle(c, 0, 2, 16, 0xffffcc80);
                tri(c, -20, -6, 20, -6, 6 + bob, -40, 0xffd84315);
                eyes(c, -2, 2, 7, 4, 0xffffffff, 0xff000000);
                tri(c, -12, 10, 12, 10, 0, 28, 0xffeeeeee);
                break;
            case Game.SIGBIN:
                stroke(c, -20, 16, -26 + step, 44, 8, 0xff3e2723);
                stroke(c, 18, 16, 24 - step, 44, 8, 0xff3e2723);
                oval(c, -30, -4, 34, 28, 0xff6d4c41);
                stroke(c, 30, 8, 46, -26 + bob, 7, 0xff4e342e);
                circle(c, -28, -2, 17, 0xff5d4037);
                oval(c, -34, -48, -22, -10, 0xff8d6e63);
                oval(c, -18, -46, -6, -10, 0xff8d6e63);
                eyes(c, -30, -4, 7, 4, 0xffffff00, 0xff000000);
                break;
            case Game.MANANANGGAL: {
                float flap = (float) Math.sin(t * 9) * 16;
                tri(c, -10, -12, -52, -40 + flap, -36, 8 + flap * .5f, 0xff4a148c);
                tri(c, 10, -12, 52, -40 + flap, 36, 8 + flap * .5f, 0xff4a148c);
                rect(c, -16, -18, 16, 14, 8, 0xff6a1b9a);
                oval(c, -12, 8, 12, 18, 0xffb71c1c);
                for (int i = -1; i <= 1; i++) stroke(c, i * 7, 14, i * 9 + bob, 28, 3, 0xffd32f2f);
                circle(c, 0, -30, 17, 0xffb0bec5);
                oval(c, -20, -50, 20, -34, 0xff212121);
                stroke(c, 14, -38, 22, -10, 8, 0xff212121);
                eyes(c, -2, -30, 7, 4.5f, 0xffffee58, 0xffd50000);
                tri(c, -7, -22, -1, -22, -4, -15, 0xffffffff);
                tri(c, 3, -22, 9, -22, 6, -15, 0xffffffff);
                break;
            }
            case Game.KAPRE:
                stroke(c, -14, 24, -14 - step * .6f, 46, 16, 0xff3e2723);
                stroke(c, 14, 24, 14 + step * .6f, 46, 16, 0xff3e2723);
                rect(c, -34, -26, 34, 30, 20, 0xff6d4c41);
                circle(c, 0, -36, 24, 0xff8d6e63);
                oval(c, -26, -68, 26, -46, 0xff212121);
                oval(c, -18, -34, 18, -6, 0xff212121);
                eyes(c, -2, -40, 9, 5, 0xffff8a65, 0xff000000);
                stroke(c, -10, -24, -34, -20, 7, 0xffa1887f);
                circle(c, -36, -20, 5, 0xffff5722);
                circle(c, -40 - bob, -32 - bob, 6, 0x80eeeeee);
                circle(c, -42 + bob, -48, 8, 0x60eeeeee);
                break;
            case Game.TIKBALANG:
                stroke(c, -8, 8, -18 - step, 46, 8, 0xff5d4037);
                stroke(c, 8, 8, 18 + step, 46, 8, 0xff5d4037);
                rect(c, -18, -18, 18, 18, 10, 0xff8d6e63);
                oval(c, -40, -50, 6, -20, 0xff795548);
                tri(c, -8, -46, 0, -66, 6, -44, 0xff795548);
                for (int i = 0; i < 5; i++) stroke(c, 0, -48 + i * 8, 18 + bob, -52 + i * 9, 5, 0xff212121);
                circle(c, -14, -40, 4, 0xffff1744);
                circle(c, -34, -32, 3, 0xff212121);
                break;
            case Game.MULTO: {
                int body = faded ? 0x45ffffff : 0xfff5f5f5;
                circle(c, 0, -20 + bob, 26, body);
                rect(c, -26, -20 + bob, 26, 28 + bob, 4, body);
                for (int i = 0; i < 3; i++) circle(c, -17 + i * 17, 28 + bob, 9, body);
                circle(c, -12, -22 + bob, 6, faded ? 0x45000000 : 0xff000000);
                circle(c, 8, -22 + bob, 6, faded ? 0x45000000 : 0xff000000);
                oval(c, -8, -10 + bob, 4, 8 + bob, faded ? 0x45000000 : 0xff000000);
                break;
            }
            case Game.SANTELMO:
                for (int i = 0; i < 5; i++) {
                    float fx = -24 + i * 12;
                    tri(c, fx - 12, -4, fx + 12, -4, fx + step, -48 - (i % 2) * 12, 0xffff5722);
                }
                circle(c, 0, 6 + bob, 30, 0xffff7043);
                circle(c, 0, 10 + bob, 19, 0xffffca28);
                eyes(c, -3, 4 + bob, 9, 5, 0xffffffff, 0xff000000);
                smile(c, -3, 16 + bob, 8, 0xff000000);
                break;
            case Game.MANGKUKULAM:
                tri(c, 0, -18, -32, 44, 32, 44, 0xff311b92);
                circle(c, 0, -22, 18, 0xff9ccc65);
                oval(c, -30, -40, 30, -28, 0xff1a1a1a);
                tri(c, -18, -34, 18, -34, 10 + bob, -68, 0xff1a1a1a);
                eyes(c, -4, -22, 7, 4, 0xffffffff, 0xffd50000);
                rect(c, -46, -10 + bob, -28, 18 + bob, 7, 0xffd7a86e);
                circle(c, -37, -14 + bob, 9, 0xffd7a86e);
                stroke(c, -44, -8 + bob, -30, 8 + bob, 2, 0xff212121);
                break;
            case Game.NUNO:
                tri(c, -44, 46, 44, 46, 0, 0, 0xff8d6e63);
                circle(c, 0, -10 + bob, 19, 0xffd7a27a);
                tri(c, -18, -4 + bob, 18, -4 + bob, 0, 38, 0xfffafafa);
                eyes(c, -2, -14 + bob, 8, 4, 0xffffffff, 0xff000000);
                oval(c, -30, -34 + bob, 30, -22 + bob, 0xffc9a227);
                circle(c, 0, -34 + bob, 11, 0xffc9a227);
                stroke(c, 30, -16, 34, 40, 6, 0xff5d4037);
                break;
            case Game.BUNGISNGIS:
                stroke(c, -16, 24, -16 - step * .6f, 46, 18, 0xffe0a070);
                stroke(c, 16, 24, 16 + step * .6f, 46, 18, 0xffe0a070);
                rect(c, -38, -24, 38, 30, 24, 0xfff0b080);
                rect(c, -30, 12, 30, 32, 6, 0xff5d4037);
                circle(c, 0, -34, 28, 0xfff0b080);
                circle(c, -4, -44, 10, 0xffffffff); circle(c, -5, -44, 5, 0xff000000);
                oval(c, -24, -34, 18, -12, 0xff4e1f10);
                rect(c, -18, -34, 12, -27, 2, 0xffffffff);
                tri(c, -20, -28, -10, -20, -26, -8, 0xfffff3e0);
                stroke(c, 30, -6, 46, -44 + bob, 14, 0xff6d4c41);
                break;
            case Game.BAKUNAWA:
                for (int i = 7; i >= 0; i--) {
                    float bx = i * 16 - 10, by = (float) Math.sin(t * 2 + i) * 22;
                    circle(c, bx, by, 30 - i * 2, i % 2 == 0 ? 0xff00695c : 0xff00897b);
                    tri(c, bx - 8, by - 24 + i * 2, bx + 8, by - 24 + i * 2, bx + 4, by - 44 + i * 2, 0xffffb300);
                }
                circle(c, -28, bob * 3, 40, 0xff00796b);
                tri(c, -34, -34 + bob * 3, -12, -36 + bob * 3, -4, -70, 0xffffb300);
                eyes(c, -38, -14 + bob * 3, 13, 9, 0xffffee58, 0xffb71c1c);
                oval(c, -68, 6 + bob * 3, -18, 32 + bob * 3, 0xff4a0000);
                for (int i = 0; i < 4; i++)
                    tri(c, -62 + i * 11, 9 + bob * 3, -54 + i * 11, 9 + bob * 3, -58 + i * 11, 20 + bob * 3, 0xffffffff);
                break;
            default:
                NewArt.monster(c, type, t, step, bob);
                break;
        }
        blink = false;
        c.restore();
    }

    /** Gold crown that marks a boss. */
    static void crown(Canvas c, float x, float y, float s) {
        c.save();
        c.translate(x, y);
        c.scale(s / 100f, s / 100f);
        for (int i = -1; i <= 1; i++) tri(c, i * 22 - 14, 8, i * 22 + 14, 8, i * 26, -28 - (i == 0 ? 8 : 0), 0xffffca28);
        rect(c, -36, 4, 36, 22, 5, 0xffffb300);
        for (int i = -1; i <= 1; i++) circle(c, i * 20, 13, 7, i == 0 ? 0xffe53935 : 0xff29b6f6);
        c.restore();
    }

    private static void horns(Canvas c, int color, float width) {
        line(color, width);
        path.reset();
        path.moveTo(24, -20);
        path.cubicTo(6, -18, -6, -28, 0, -48);
        path.moveTo(44, -20);
        path.cubicTo(62, -18, 74, -28, 68, -48);
        c.drawPath(path, p);
    }

    /** The carabao that saves each lane once. It trots when charging. */
    static void carabao(Canvas c, float x, float y, float t, boolean running) {
        c.save();
        c.translate(x, y);
        float step = running ? (float) Math.sin(t * 25) * 7 : 0;
        oval(c, -38, 28, 40, 42, 0x50000000);
        stroke(c, -20, 18, -20 - step, 34, 10, 0xff455a64);
        stroke(c, 8, 18, 8 + step, 34, 10, 0xff455a64);
        stroke(c, -32, 2, -42, 20 + step, 5, 0xff455a64);
        oval(c, -36, -14, 24, 28, 0xff78909c);
        horns(c, INK, 11);
        horns(c, 0xfff5e9d0, 6);
        circle(c, 34, -8, 19, 0xff90a4ae);
        oval(c, 26, -2, 52, 16, 0xffb0bec5);
        fill(INK); c.drawCircle(38, 7, 2.4f, p); c.drawCircle(47, 7, 2.4f, p);
        blink = !running && t % 4f < .14f;
        eyes(c, 34, -13, 8, 4, 0xffffffff, 0xff1b1b1b);
        blink = false;
        c.restore();
    }
}
