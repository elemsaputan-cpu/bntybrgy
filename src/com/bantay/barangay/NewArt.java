package com.bantay.barangay;

import android.graphics.Canvas;

import static com.bantay.barangay.Art.*;

/** The defenders and monsters of Books 2 to 5. */
final class NewArt {
    private static final int W = 0xffffffff, K = 0xff1b1b1b;

    private static void face(Canvas c, float x, float y, float gap, float r) {
        eyes(c, x, y, gap, r, W, K);
        smile(c, x, y + r * 2.1f, r * 1.3f, K);
    }

    private static void arc(Canvas c, float l, float t, float r, float b, float from, float sweep, float w, int color) {
        line(color, w);
        box.set(l, t, r, b);
        c.drawArc(box, from, sweep, false, p);
    }

    private static void person(Canvas c, float bob, int shirt, int skin, int hair) {
        rect(c, -23, -6 + bob, 23, 42, 15, shirt);
        circle(c, 0, -21 + bob, 20, skin);
        oval(c, -22, -45 + bob, 22, -28 + bob, hair);
    }

    static void defender(Canvas c, int type, float t, float bob, float anim) {
        float act = anim > 0 ? 9 : 0;
        switch (type - 12) {
            case 0: // Bibingka
                oval(c, -40, 14, 40, 44, 0xff558b2f);
                rect(c, -32, -8 + bob, 32, 30, 16, 0xffffc107);
                oval(c, -32, -18 + bob, 32, 4 + bob, 0xffffe082);
                circle(c, -10, -9 + bob, 6, 0xfffffde7);
                circle(c, 12, -7 + bob, 5, 0xff8d6e63);
                face(c, 0, 9 + bob, 10, 5);
                break;
            case 1: // Saging
                for (int i = -1; i <= 1; i++) oval(c, i * 24 - 14, -48 + Math.abs(i) * 14, i * 24 + 14, -4, 0xff43a047);
                rect(c, -24, -18, 24, 44, 12, 0xff9ccc65);
                for (int i = 0; i < 3; i++) stroke(c, -20, i * 16, 20, i * 16 - 5, 3, 0xff689f38);
                face(c, 0, 2, 9, 6);
                break;
            case 2: // Palaka
                oval(c, -36, -8 + bob, 36, 44, 0xff66bb6a);
                circle(c, -18, -12 + bob, 15, 0xff81c784);
                circle(c, 18, -12 + bob, 15, 0xff81c784);
                eyes(c, 0, -13 + bob, 18, 8, W, K);
                smile(c, 0, 14 + bob, 13, K);
                if (anim > 0) stroke(c, 8, 20, 62, -2, 8, 0xffec407a);
                break;
            case 3: // Luya
                circle(c, -14 - act, 16, 25, 0xffd7a86e);
                circle(c, 14 - act, 2, 27, 0xffe0b77d);
                circle(c, -12 - act, -16, 14, 0xffd7a86e);
                stroke(c, 10 - act, -24, 18 - act, -44, 6, 0xff66bb6a);
                eyes(c, 9 - act, -2, 10, 6, W, K);
                circle(c, 16 - act, 17, anim > 0 ? 9 : 5, 0xff5d4037);
                break;
            case 4: // Abaniko
                stroke(c, 0, 18, 0, 46, 9, 0xff8d6e63);
                c.rotate(anim > 0 ? (float) Math.sin(t * 28) * 22 : bob, 0, 24);
                for (int i = -3; i <= 3; i++)
                    tri(c, 0, 26, i * 15 - 9, -34 + Math.abs(i) * 5, i * 15 + 9, -34 + Math.abs(i) * 5,
                            (i & 1) == 0 ? 0xffff7043 : 0xffffca28);
                face(c, 0, -10, 10, 5);
                break;
            case 5: // Kawayan cannon
                circle(c, -20, 34, 13, 0xff6d4c41);
                circle(c, 20, 34, 13, 0xff6d4c41);
                c.rotate(-18);
                rect(c, -36 - act, -12, 40 - act, 20, 10, 0xff8bc34a);
                for (int i = -1; i <= 1; i++) stroke(c, i * 20 - act, -12, i * 20 - act, 20, 4, 0xff558b2f);
                oval(c, 30 - act, -14, 46 - act, 22, 0xff33691e);
                eyes(c, -14 - act, 0, 8, 5, W, K);
                break;
            case 6: // Kabute
                rect(c, -14, 4 + bob, 14, 44, 10, 0xfffff3e0);
                oval(c, -34, -30 + bob - act, 34, 14 + bob - act, 0xffef5350);
                circle(c, -15, -14 + bob - act, 6, W);
                circle(c, 12, -20 + bob - act, 7, W);
                face(c, 0, 18 + bob, 7, 4);
                break;
            case 7: // Sampaguita
                stroke(c, 0, 6, 0, 44, 6, 0xff558b2f);
                oval(c, 2, 20, 32, 34, 0xff66bb6a);
                for (int i = 0; i < 7; i++) {
                    double g = i * 0.898 + (anim > 0 ? t * 4 : 0);
                    circle(c, (float) Math.cos(g) * 24, -12 + (float) Math.sin(g) * 24 + bob, 14, 0xfffffde7);
                }
                circle(c, 0, -12 + bob, 19, 0xffffee58);
                face(c, 0, -16 + bob, 7, 4);
                break;
            case 8: // Gagamba
                for (int i = 0; i < 3; i++) arc(c, -46 + i * 12, -46 + i * 12, 46 - i * 12, 46 - i * 12, 0, 360, 2, 0x90ffffff);
                for (int i = -1; i <= 1; i++) {
                    stroke(c, -16, i * 9, -40, i * 22 + bob, 5, 0xff4527a0);
                    stroke(c, 16, i * 9, 40, i * 22 - bob, 5, 0xff4527a0);
                }
                circle(c, 0, 4, 24, 0xff5e35b1);
                face(c, 0, -2, 10, 7);
                break;
            case 9: // Alitaptap jar
                rect(c, -26, -26, 26, 44, 16, 0xff80cbc4);
                rect(c, -18, -40, 18, -24, 5, 0xff8d6e63);
                for (int i = 0; i < 6; i++) {
                    float fx = (float) Math.sin(t * 3 + i * 2) * 15, fy = 6 + (float) Math.cos(t * 2 + i) * 24;
                    fill(0x70fff176); c.drawCircle(fx, fy, anim > 0 ? 12 : 8, p);
                    fill(0xfffff59d); c.drawCircle(fx, fy, 4, p);
                }
                face(c, 0, 0, 10, 6);
                break;
            case 10: // Itak
                person(c, bob, 0xff2e7d32, 0xffbc8a5f, 0xff212121);
                oval(c, -32, -47 + bob, 32, -31 + bob, 0xffd4b36a);
                face(c, 0, -23 + bob, 8, 4);
                c.rotate(anim > 0 ? 55 : -5, 22, 14);
                stroke(c, 22, 14, 26, 2, 8, 0xff5d4037);
                tri(c, 20, 4, 34, -46, 40, 0, 0xffcfd8dc);
                break;
            case 11: // Ugat
                for (int i = -2; i <= 2; i++)
                    stroke(c, i * 8, 20, i * 21 + (float) Math.sin(t * 2 + i) * 5, 44, 8, 0xff6d4c41);
                rect(c, -18, -20 + bob, 18, 30, 15, 0xff8d6e63);
                stroke(c, -14, -12, -36, -30 - act, 8, 0xff6d4c41);
                stroke(c, 14, -12, 36, -30 - act, 8, 0xff6d4c41);
                circle(c, -38, -34 - act, 8, 0xff66bb6a);
                circle(c, 38, -34 - act, 8, 0xff66bb6a);
                face(c, 0, -4 + bob, 8, 5);
                break;
            case 12: // Perlas
                oval(c, -40, -46, 40, 16, 0xffce93d8);
                for (int i = -2; i <= 2; i++) stroke(c, 0, 10, i * 16, -38 + Math.abs(i) * 6, 3, 0xffab47bc);
                circle(c, 0, 0 + bob, 24, 0xfffafafa);
                face(c, 0, -5 + bob, 8, 5);
                oval(c, -42, 16, 42, 46, 0xffba68c8);
                break;
            case 13: // Alimango
                for (int i = -1; i <= 1; i += 2) {
                    stroke(c, i * 24, 14, i * 40, -14 - act, 9, 0xffd84315);
                    circle(c, i * 40, -22 - act, 15, 0xffff7043);
                    tri(c, i * 40 - 5, -36 - act, i * 40 + 5, -36 - act, i * 40, -20 - act, 0xff3e2723);
                    stroke(c, i * 20, 28, i * 40, 44, 6, 0xffd84315);
                }
                oval(c, -34, -4 + bob, 34, 38, 0xffff5722);
                face(c, 0, 10 + bob, 11, 6);
                break;
            case 14: // Sibat
                person(c, bob, 0xff00695c, 0xffc98e66, 0xff3e2723);
                face(c, 0, -23 + bob, 8, 4);
                stroke(c, -24 + act * 2, 6, 42 + act * 2, -12, 6, 0xff8d6e63);
                tri(c, 38 + act * 2, -20, 56 + act * 2, -16, 40 + act * 2, -4, 0xffcfd8dc);
                break;
            case 15: // Niyog
                c.rotate((float) Math.sin(t * 4) * 9);
                circle(c, 0, 8, 34, 0xff795548);
                circle(c, -8, -10, 4, 0xff3e2723);
                circle(c, 8, -10, 4, 0xff3e2723);
                face(c, 0, 8, 11, 7);
                oval(c, -6, -44, 26, -24, 0xff43a047);
                break;
            case 16: // Lambat
                person(c, bob, 0xff0277bd, 0xffbc8a5f, 0xff212121);
                face(c, 0, -23 + bob, 8, 4);
                oval(c, 4, -12, 48, 36, 0x50ffffff);
                for (int i = 0; i < 5; i++) {
                    stroke(c, 8 + i * 9, -9, 8 + i * 9, 33, 2, 0xffe0e0e0);
                    stroke(c, 6, -6 + i * 9, 46, -6 + i * 9, 2, 0xffe0e0e0);
                }
                break;
            case 17: // Parola
                tri(c, -28, 46, 28, 46, 0, -60, 0xffeceff1);
                rect(c, -18, 8, 18, 22, 3, 0xffe53935);
                rect(c, -20, -30, 20, -6, 5, 0xffffee58);
                tri(c, -26, -30, 26, -30, 0, -52, 0xffc62828);
                if (anim > 0) { fill(0x80fff59d); c.drawCircle(0, -18, 40, p); }
                face(c, 0, -20, 8, 4);
                break;
            case 18: // Sulo torch
                rect(c, -9, -2, 9, 46, 5, 0xff8d6e63);
                rect(c, -18, -10, 18, 4, 4, 0xff5d4037);
                for (int i = -1; i <= 1; i++)
                    tri(c, i * 13 - 14, -16, i * 13 + 14, -16, i * 17 + (float) Math.sin(t * 9 + i) * 8, -54 - act, 0xffff5722);
                circle(c, 0, -20, 22 + act * .5f, 0xffffa000);
                face(c, 0, -24, 8, 5);
                break;
            case 19: // Agimat
                arc(c, -30, -52, 30, 4, 200, 140, 4, 0xffffca28);
                circle(c, 0, 8 + bob, 32, 0xffffb300);
                circle(c, 0, 8 + bob, 23, 0xffffe082);
                tri(c, -10, -18 + bob, 10, -18 + bob, 0, -34 + bob, 0xff29b6f6);
                face(c, 0, 3 + bob, 9, 5);
                break;
            case 20: // Kris
                person(c, bob, 0xff6a1b9a, 0xffb57f58, 0xff212121);
                rect(c, -22, -38 + bob, 22, -30 + bob, 3, 0xffffca28);
                face(c, 0, -22 + bob, 8, 4);
                c.rotate(anim > 0 ? 60 : 0, 22, 16);
                for (int i = 0; i < 5; i++)
                    stroke(c, 28 + (i & 1) * 8, 10 - i * 12, 28 + ((i + 1) & 1) * 8, -2 - i * 12, 7, 0xffcfd8dc);
                break;
            case 21: // Agung
                stroke(c, -40, -40, -40, 44, 7, 0xff6d4c41);
                stroke(c, 40, -40, 40, 44, 7, 0xff6d4c41);
                stroke(c, -44, -40, 44, -40, 8, 0xff6d4c41);
                stroke(c, 0, -40, 0, -26, 3, 0xff3e2723);
                circle(c, 0, 4, 32 + (anim > 0 ? (float) Math.sin(t * 30) * 4 : 0), 0xffb8860b);
                circle(c, 0, 4, 22, 0xffd4a017);
                face(c, 0, -2, 9, 5);
                break;
            case 22: // Babaylan
                person(c, bob, 0xfffafafa, 0xffc98e66, 0xff212121);
                rect(c, -23, 14 + bob, 23, 24 + bob, 3, 0xffd32f2f);
                for (int i = -1; i <= 1; i++) circle(c, i * 12, -46 + bob, 6, i == 0 ? 0xffe91e63 : 0xffffca28);
                face(c, 0, -22 + bob, 8, 4);
                stroke(c, 30, 40, 34, -26, 5, 0xff8d6e63);
                fill(0x80ffab40); c.drawCircle(34, -32, 13 + act, p);
                circle(c, 34, -32, 8, 0xffff9100);
                break;
            case 23: // Lantaka
                c.rotate(-10);
                rect(c, -38 - act, -16, 36 - act, 18, 14, 0xffc49000);
                oval(c, 26 - act, -20, 46 - act, 22, 0xff8d6e00);
                for (int i = -1; i <= 1; i++) stroke(c, i * 18 - act, -16, i * 18 - act, 18, 5, 0xffffca28);
                eyes(c, -14 - act, 0, 8, 5, W, K);
                c.rotate(10);
                circle(c, -12, 30, 16, 0xff5d4037);
                circle(c, -12, 30, 5, 0xffffca28);
                if (anim > 0) { fill(0xc0ffab40); c.drawCircle(52, -18, 16, p); }
                break;
            default:
                WorldArt.defender(c, type - 36, t, bob, anim);
                break;
        }
    }

    private static void legs(Canvas c, float step, int color, float w) {
        stroke(c, -10, 18, -12 - step, 44, w, color);
        stroke(c, 10, 18, 12 + step, 44, w, color);
    }

    private static void wings(Canvas c, float t, int color) {
        float flap = (float) Math.sin(t * 9) * 16;
        tri(c, -10, -12, -54, -38 + flap, -34, 10 + flap * .5f, color);
        tri(c, 10, -12, 54, -38 + flap, 34, 10 + flap * .5f, color);
    }

    static void monster(Canvas c, int type, float t, float step, float bob) {
        switch (type - 13) {
            case 0: // Syokoy
                legs(c, step, 0xff00695c, 10);
                rect(c, -22, -12, 22, 28, 14, 0xff26a69a);
                for (int i = 0; i < 3; i++) arc(c, -16, -4 + i * 9, 16, 8 + i * 9, 20, 140, 3, 0xff00695c);
                tri(c, -8, -46, 8, -46, 4, -66, 0xffffb74d);
                circle(c, 0, -30, 22, 0xff4db6ac);
                eyes(c, -4, -34, 9, 7, 0xffffee58, K);
                oval(c, -14, -24, 4, -14, 0xff004d40);
                break;
            case 1: // Ekek
                wings(c, t * 1.3f, 0xff8d6e63);
                oval(c, -16, -14, 16, 26, 0xffa1887f);
                stroke(c, -6, 22, -10, 40, 5, 0xffffb300);
                stroke(c, 6, 22, 10, 40, 5, 0xffffb300);
                circle(c, 0, -26, 18, 0xffbcaaa4);
                tri(c, -12, -22, -12, -10, -36, -14, 0xffffb300);
                eyes(c, -3, -30, 7, 5, 0xffff5252, K);
                break;
            case 2: // Berberoka
                oval(c, -46, 26, 46, 48, 0xff0277bd);
                oval(c, -34, -30 + bob, 34, 38, 0xff558b2f);
                for (int i = -2; i <= 2; i++) stroke(c, i * 11, -28 + bob, i * 15, -48 + bob, 5, 0xff33691e);
                eyes(c, -2, -10 + bob, 12, 7, 0xffffff8d, K);
                oval(c, -18, 6 + bob, 16, 22 + bob, 0xff1b5e20);
                break;
            case 3: // Amomongo
                legs(c, step, 0xff424242, 13);
                oval(c, -32, -18, 32, 30, 0xff616161);
                stroke(c, -26, -6, -42 - step, 34, 11, 0xff616161);
                stroke(c, 26, -6, 42 + step, 34, 11, 0xff616161);
                circle(c, -6, -28, 21, 0xff757575);
                oval(c, -20, -28, 8, -10, 0xffbcaaa4);
                eyes(c, -6, -32, 8, 5, 0xffff8a65, K);
                break;
            case 4: // Dalaketnon
                tri(c, 0, -20, -34, 46, 34, 46, 0xff4a148c);
                tri(c, -10, -14, -34, -2, -22, -34, 0xff880e4f);
                tri(c, 10, -14, 34, -2, 22, -34, 0xff880e4f);
                circle(c, 0, -28, 18, 0xffeceff1);
                oval(c, -21, -52, 21, -36, 0xffcfd8dc);
                eyes(c, -3, -28, 7, 4, 0xffb388ff, K);
                fill(0x8069f0ae); c.drawCircle(-30, 8 + bob, 13, p);
                circle(c, -30, 8 + bob, 7, 0xff69f0ae);
                break;
            case 5: // Pugot (headless)
                legs(c, step * .6f, 0xff3e2723, 15);
                rect(c, -34, -30, 34, 30, 18, 0xffa1887f);
                oval(c, -14, -40, 14, -24, 0xff5d4037);
                eyes(c, -2, -8, 14, 8, 0xffffee58, 0xffb71c1c);
                oval(c, -20, 6, 16, 22, 0xff4e1f10);
                for (int i = -1; i <= 1; i++) tri(c, i * 11 - 6, 8, i * 11 + 3, 8, i * 11 - 2, 16, W);
                break;
            case 6: // Wakwak
                wings(c, t, 0xff263238);
                oval(c, -18, -16, 18, 28, 0xff37474f);
                circle(c, 0, -26, 19, 0xff455a64);
                tri(c, -16, -36, -8, -44, -20, -58, 0xff263238);
                tri(c, 16, -36, 8, -44, 20, -58, 0xff263238);
                eyes(c, -2, -28, 8, 6, 0xffffee58, 0xffd50000);
                tri(c, -10, -18, 4, -18, -12, -6, 0xffff8f00);
                break;
            case 7: // Lamang Lupa
                circle(c, 0, -8 + bob, 27, 0xff8d6e63);
                circle(c, -26, -16 + bob, 10, 0xffa1887f);
                circle(c, 26, -16 + bob, 10, 0xffa1887f);
                eyes(c, -3, -14 + bob, 10, 7, 0xffff8a65, K);
                oval(c, -12, -2 + bob, 6, 8 + bob, 0xff4e342e);
                oval(c, -40, 18, 40, 50, 0xff6d4c41);
                circle(c, -26, 26, 8, 0xff8d6e63);
                circle(c, 22, 34, 10, 0xff5d4037);
                break;
            case 8: // Anggitay
                stroke(c, -4, 14, -14 - step, 44, 8, 0xffd7ccc8);
                stroke(c, 28, 14, 36 + step, 44, 8, 0xffd7ccc8);
                stroke(c, 34, 6, 50, 24 + bob, 7, 0xff8d6e63);
                oval(c, -14, -2, 38, 26, 0xffefebe9);
                rect(c, -24, -26, 2, 10, 10, 0xffec407a);
                circle(c, -12, -36, 16, 0xffffccaa);
                oval(c, -24, -56, 10, -40, 0xff8d6e63);
                tri(c, -16, -50, -8, -50, -14, -68, 0xffffca28);
                eyes(c, -15, -36, 6, 4, W, K);
                break;
            case 9: // Balbal
                legs(c, step, 0xff33691e, 9);
                oval(c, -24, -14, 26, 30, 0xff7cb342);
                stroke(c, -18, -2, -44, 10 + bob, 8, 0xff8bc34a);
                stroke(c, -12, 10, -40, 24 + bob, 8, 0xff8bc34a);
                circle(c, -6, -28, 20, 0xff9ccc65);
                eyes(c, -10, -34, 8, 6, 0xffffee58, K);
                oval(c, -22, -24, 6, -12, 0xff33691e);
                stroke(c, -8, -14, -14, 8, 6, 0xffe91e63);
                break;
            case 10: // Buwaya
                stroke(c, -16, 24, -20 - step, 44, 10, 0xff2e7d32);
                stroke(c, 22, 24, 26 + step, 44, 10, 0xff2e7d32);
                tri(c, 22, 0, 22, 30, 56, 34 + bob, 0xff388e3c);
                oval(c, -24, -6, 34, 34, 0xff43a047);
                for (int i = 0; i < 4; i++) tri(c, -10 + i * 12, -2, 2 + i * 12, -2, -4 + i * 12, -18, 0xff1b5e20);
                rect(c, -54, -10, -8, 6, 8, 0xff66bb6a);
                rect(c, -50, 8, -10, 18, 5, 0xff4caf50);
                for (int i = 0; i < 4; i++) tri(c, -48 + i * 9, 6, -40 + i * 9, 6, -44 + i * 9, 13, W);
                circle(c, -12, -14, 11, 0xff66bb6a);
                eye(c, -13, -15, 7, 0xffffee58, K);
                break;
            case 11: // Kataw
                oval(c, -38, 24, 38, 48, 0xff0288d1);
                rect(c, -22, -12, 22, 34, 14, 0xff4fc3f7);
                circle(c, 0, -28, 20, 0xffb3e5fc);
                tri(c, -18, -42, 18, -42, 0, -54, 0xffffca28);
                oval(c, -12, -24, 12, 4, 0xffe1f5fe);
                eyes(c, -3, -30, 8, 4, W, 0xff01579b);
                stroke(c, -34, 30, -34, -34, 5, 0xffffca28);
                arc(c, -46, -50, -22, -28, 0, 180, 5, 0xffffca28);
                break;
            case 12: // Magindara
                tri(c, 14, 30, 52, 10 + bob, 46, 46, 0xffad1457);
                oval(c, -16, 4, 32, 40, 0xffd81b60);
                rect(c, -24, -18, 6, 20, 12, 0xff80deea);
                oval(c, -30, -52, 18, -4, 0xff00838f);
                circle(c, -12, -28, 17, 0xffb2dfdb);
                eyes(c, -16, -30, 7, 5, 0xffffee58, K);
                tri(c, -20, -20, -14, -20, -17, -13, W);
                stroke(c, -18, -2, -44, 8 + bob, 7, 0xffb2dfdb);
                break;
            case 13: // Sirena
                tri(c, 10, 32, 46, 14, 40, 48, 0xff00897b);
                oval(c, -22, 4, 26, 42, 0xff26a69a);
                oval(c, -30, -52, 30, 4, 0xffff7043);
                rect(c, -15, -16, 15, 16, 10, 0xffffccbc);
                circle(c, 0, -28, 18, 0xffffccbc);
                eye(c, -8, -30, 5, W, K);
                eye(c, 7, -30, 5, W, K);
                oval(c, -6, -22, 4, -13, 0xff880e4f);
                for (int i = 0; i < 2; i++) {
                    float ny = -30 - ((t * 25 + i * 30) % 50);
                    circle(c, -34 - i * 8, ny + 30, 5, 0xfff48fb1);
                    stroke(c, -30 - i * 8, ny + 30, -30 - i * 8, ny + 14, 3, 0xfff48fb1);
                }
                break;
            case 14: // Pugita
                for (int i = 0; i < 5; i++)
                    stroke(c, -20 + i * 10, 8, -36 + i * 18 + (float) Math.sin(t * 6 + i) * 8, 44, 10, 0xffab47bc);
                oval(c, -30, -46 + bob, 30, 20 + bob, 0xffba68c8);
                eyes(c, -3, -14 + bob, 12, 8, W, K);
                oval(c, -10, 0 + bob, 4, 12 + bob, 0xff6a1b9a);
                circle(c, 12, -32 + bob, 5, 0xffe1bee7);
                break;
            case 15: // Kalansay
                legs(c, step, 0xffeceff1, 6);
                stroke(c, 0, -12, 0, 22, 7, 0xffeceff1);
                for (int i = 0; i < 3; i++) stroke(c, -16, -6 + i * 9, 16, -6 + i * 9, 5, 0xffeceff1);
                stroke(c, -14, -6, -36, 6 + bob, 5, 0xffeceff1);
                circle(c, 0, -30, 20, 0xfffafafa);
                circle(c, -10, -32, 6, K);
                circle(c, 6, -32, 6, K);
                circle(c, -10, -32, 2, 0xffff1744);
                circle(c, 6, -32, 2, 0xffff1744);
                for (int i = -2; i <= 1; i++) stroke(c, i * 6, -18, i * 6, -13, 3, K);
                break;
            case 16: // Sarangay
                legs(c, step, 0xff4e342e, 13);
                rect(c, -30, -20, 30, 28, 18, 0xff8d6e63);
                circle(c, -4, -32, 22, 0xff6d4c41);
                arc(c, -40, -62, 4, -30, 90, 140, 7, 0xfffff8e1);
                arc(c, -12, -62, 32, -30, -50, 140, 7, 0xfffff8e1);
                circle(c, -4, -46, 6, 0xffff1744);
                eyes(c, -8, -34, 8, 4, 0xffffee58, K);
                oval(c, -22, -28, 6, -14, 0xffbcaaa4);
                arc(c, -16, -20, 0, -6, 0, 180, 3, 0xffffca28);
                break;
            case 17: // Mandurugo
                wings(c, t, 0xffb71c1c);
                tri(c, 0, -18, -20, 30, 20, 30, 0xff880e4f);
                oval(c, -24, -52, 24, -12, 0xff212121);
                circle(c, 0, -28, 17, 0xffffcdd2);
                eyes(c, -2, -30, 7, 5, W, 0xffd50000);
                oval(c, -8, -22, 4, -16, 0xffc62828);
                tri(c, -7, -18, -3, -18, -5, -11, W);
                tri(c, 0, -18, 4, -18, 2, -11, W);
                break;
            case 18: // Busaw
                legs(c, step, 0xff4527a0, 10);
                circle(c, 0, 4, 28, 0xff7e57c2);
                circle(c, -4, -28, 18, 0xff9575cd);
                eyes(c, -6, -32, 7, 5, 0xffffee58, K);
                oval(c, -18, -2, 12, 20, 0xff311b92);
                for (int i = 0; i < 3; i++) tri(c, -14 + i * 9, 1, -7 + i * 9, 1, -10 + i * 9, 8, W);
                circle(c, 30, 18 + bob, 14, 0xffc8a165);
                stroke(c, 24, 8 + bob, 36, 8 + bob, 5, 0xff6d4c41);
                break;
            case 19: // Tambaluslos
                legs(c, step * .6f, 0xffd7a27a, 14);
                circle(c, 0, 8, 34, 0xffe53935);
                circle(c, 0, 8, 8, 0xffffee58);
                circle(c, 0, -34, 26, 0xffd7a27a);
                oval(c, -26, -34, 16, -6, 0xffc62828);
                oval(c, -20, -28, 10, -12, 0xff4e1f10);
                eyes(c, -4, -44, 10, 6, W, K);
                tri(c, -20, -56, 20, -56, 0, -78, 0xff1e88e5);
                circle(c, 0, -78, 6, 0xffffee58);
                stroke(c, 30, 0, 48, -30 + bob, 12, 0xffd7a27a);
                break;
            default:
                WorldArt.monster(c, type - 33, t, step, bob);
                break;
        }
    }
}
