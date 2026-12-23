package com.bantay.barangay;

import android.graphics.Canvas;

import static com.bantay.barangay.Art.*;

/** Defenders and monsters of Books 6 to 10, and Mang Kulas the guide. */
final class WorldArt {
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

    private static void legs(Canvas c, float step, int color, float w) {
        stroke(c, -10, 18, -12 - step, 44, w, color);
        stroke(c, 10, 18, 12 + step, 44, w, color);
    }

    private static void wings(Canvas c, float t, int color) {
        float flap = (float) Math.sin(t * 7) * 14;
        tri(c, -10, -12, -54, -40 + flap, -34, 10 + flap * .5f, color);
        tri(c, 10, -12, 54, -40 + flap, 34, 10 + flap * .5f, color);
    }

    private static void horns(Canvas c, float y, float spread, int color) {
        tri(c, -spread - 6, y, -spread + 7, y - 2, -spread - 10, y - 24, color);
        tri(c, spread + 6, y, spread - 7, y - 2, spread + 10, y - 24, color);
    }

    private static void body(Canvas c, float step, int legs, int chest, int head) {
        legs(c, step, legs, 11);
        rect(c, -24, -14, 24, 28, 15, chest);
        circle(c, 0, -30, 20, head);
    }

    static void defender(Canvas c, int type, float t, float bob, float anim) {
        float act = anim > 0 ? 9 : 0;
        switch (type) {
            case 0: // Daruma
                circle(c, 0, 8 + bob, 36, 0xffd32f2f);
                oval(c, -23, -20 + bob, 23, 16 + bob, 0xfffff3e0);
                stroke(c, -18, -14 + bob, -4, -8 + bob, 5, K);
                stroke(c, 18, -14 + bob, 4, -8 + bob, 5, K);
                face(c, 0, -3 + bob, 9, 5);
                arc(c, -18, 14 + bob, 18, 38 + bob, 20, 140, 4, 0xffffca28);
                break;
            case 1: // Shuriken
                rect(c, -22, -2, 22, 42, 14, 0xff263238);
                circle(c, -4, -20, 22, 0xff263238);
                rect(c, -20, -27, 16, -13, 6, 0xffffcc80);
                eyes(c, -2, -20, 8, 4.5f, W, K);
                c.save();
                c.translate(30 + act, 4);
                c.rotate(t * 300);
                for (int i = 0; i < 4; i++) { c.rotate(90); tri(c, -6, 0, 6, 0, 0, -20, 0xffcfd8dc); }
                circle(c, 0, 0, 5, 0xff546e7a);
                c.restore();
                break;
            case 2: // Olive Tree
                rect(c, -10, 6, 10, 46, 6, 0xff8d6e63);
                circle(c, -20, -4 + bob, 22, 0xff7cb342);
                circle(c, 20, -4 + bob, 22, 0xff7cb342);
                circle(c, 0, -22 + bob, 27, 0xff8bc34a);
                circle(c, -24, -14 + bob, 6, 0xffffca28);
                circle(c, 22, -20 + bob, 6, 0xffffca28);
                circle(c, 6, -40 + bob, 6, 0xffffca28);
                face(c, 0, -16 + bob, 9, 5);
                break;
            case 3: // Aegis
                circle(c, act, 4 + bob, 42, 0xffffb300);
                circle(c, act, 4 + bob, 32, 0xff1976d2);
                for (int i = 0; i < 8; i++)
                    circle(c, act + (float) Math.cos(i * .785f) * 37, 4 + bob + (float) Math.sin(i * .785f) * 37, 3.5f, 0xfffff8e1);
                face(c, act, -3 + bob, 10, 7);
                break;
            case 4: // Ankh
                if (anim > 0) { fill(0x60fff59d); c.drawCircle(0, -10, 46, p); }
                arc(c, -20, -52, 20, -2, 0, 360, 15, 0xffffc107);
                rect(c, -36, -4 + bob, 36, 12 + bob, 6, 0xffffc107);
                rect(c, -11, 4, 11, 46, 6, 0xffffc107);
                eyes(c, 0, 4 + bob, 17, 5, W, 0xff01579b);
                break;
            case 5: // Cobra
                oval(c, -34, 22, 34, 46, 0xff2e7d32);
                oval(c, -28, -40 + bob, 28, 18 + bob, 0xff388e3c);
                rect(c, -13, -10, 13, 34, 11, 0xff43a047);
                circle(c, 0, -22 + bob, 17, 0xff66bb6a);
                eyes(c, 0, -26 + bob, 7, 5, 0xffffee58, K);
                stroke(c, 0, -13 + bob, act, 2 + bob, 3, 0xffe53935);
                break;
            case 6: // Rune Stone
                tri(c, -34, -20, 34, -20, 0, -52, 0xff90a4ae);
                rect(c, -34, -24, 34, 44, 14, 0xff78909c);
                stroke(c, -12, 8, 0, 34, 4, anim > 0 ? W : 0xff40c4ff);
                stroke(c, 0, 34, 12, 8, 4, anim > 0 ? W : 0xff40c4ff);
                stroke(c, 0, 12, 0, 36, 4, anim > 0 ? W : 0xff40c4ff);
                face(c, 0, -12, 11, 6);
                break;
            case 7: // Hammer
                c.rotate(anim > 0 ? 40 : (float) Math.sin(t * 2) * 6, 0, 40);
                rect(c, -7, -4, 7, 46, 4, 0xff8d6e63);
                rect(c, -36, -44, 36, 2, 9, 0xffb0bec5);
                rect(c, -36, -44, -24, 2, 5, 0xff78909c);
                rect(c, 24, -44, 36, 2, 5, 0xff78909c);
                face(c, 0, -28, 10, 5);
                break;
            case 8: // Paputok
                rect(c, -24, -26 + bob, 24, 44, 9, 0xffe53935);
                rect(c, -24, -10 + bob, 24, 0 + bob, 2, 0xffffca28);
                rect(c, -24, 30 + bob, 24, 38 + bob, 2, 0xffffca28);
                stroke(c, 0, -28 + bob, 12, -46 + bob, 4, 0xff5d4037);
                tri(c, 6, -48 + bob, 18, -48 + bob, 12 + bob * 2, -64, 0xffffee58);
                face(c, 0, 10 + bob, 9, 6);
                break;
            default: // Jade Lion
                for (int i = 0; i < 9; i++)
                    circle(c, (float) Math.cos(i * .698f) * 30, -8 + (float) Math.sin(i * .698f) * 30, 13, 0xff00897b);
                oval(c, -30, 14, 30, 46, 0xff26a69a);
                circle(c, 0, -8 + bob, 29, 0xff4db6ac);
                eyes(c, 0, -16 + bob, 12, 8, 0xffffee58, K);
                oval(c, -9, -5 + bob, 9, 5 + bob, 0xff00695c);
                oval(c, -15, 6 + bob, 15, 10 + bob + act * 1.4f, 0xffb71c1c);
                break;
        }
    }

    static void monster(Canvas c, int type, float t, float step, float bob) {
        switch (type) {
            case 0: // Kappa
                legs(c, step, 0xff558b2f, 9);
                oval(c, -4, -12, 30, 30, 0xff6d4c41);
                oval(c, -22, -8, 18, 30, 0xff8bc34a);
                circle(c, -4, -28, 21, 0xff9ccc65);
                for (int i = -2; i <= 2; i++) tri(c, -4 + i * 8 - 4, -44, -4 + i * 8 + 4, -44, -4 + i * 10, -34, 0xff33691e);
                oval(c, -18, -54, 10, -42, 0xff81d4fa);
                eyes(c, -8, -30, 8, 5, W, K);
                tri(c, -14, -20, 2, -20, -10, -9, 0xffffca28);
                break;
            case 1: // Kitsune
                for (int i = 0; i < 3; i++) {
                    oval(c, 14 + i * 9, -34 + i * 16 + bob, 46 + i * 5, -12 + i * 16 + bob, 0xffff8f00);
                    circle(c, 42 + i * 5, -23 + i * 16 + bob, 7, W);
                }
                legs(c, step, 0xffe65100, 9);
                oval(c, -22, -6, 26, 30, 0xffff9800);
                circle(c, -10, -24, 20, 0xffffa726);
                tri(c, -28, -34, -16, -42, -32, -60, 0xffff9800);
                tri(c, 8, -34, -4, -42, 12, -60, 0xffff9800);
                tri(c, -28, -20, 6, -20, -12, -2, 0xfffff8e1);
                eyes(c, -12, -28, 8, 4.5f, 0xffffee58, 0xffb71c1c);
                circle(c, -12, -10, 3.5f, K);
                break;
            case 2: // Rokurokubi
                rect(c, -10, 2, 34, 44, 12, 0xff7b1fa2);
                rect(c, -10, 18, 34, 28, 2, 0xfff48fb1);
                line(INK, 15);
                path.reset();
                path.moveTo(12, 4);
                path.cubicTo(44, -30, -50, -4 + bob * 3, -20, -34 + bob);
                c.drawPath(path, p);
                line(0xffffe0b2, 10);
                c.drawPath(path, p);
                circle(c, -20, -36 + bob, 18, 0xffffe0b2);
                oval(c, -40, -60 + bob, 0, -44 + bob, K);
                eyes(c, -23, -37 + bob, 7, 4, W, 0xff6a1b9a);
                smile(c, -23, -28 + bob, 6, 0xffc62828);
                break;
            case 3: // Tengu
                wings(c, t, 0xff37474f);
                rect(c, -18, -14, 18, 28, 12, 0xfffafafa);
                circle(c, 0, -28, 19, 0xffe53935);
                stroke(c, -4, -24, -34, -20, 8, 0xffd32f2f);
                eyes(c, 0, -34, 8, 5, W, K);
                rect(c, -10, -52, 6, -42, 3, K);
                stroke(c, -8, 28, -10, 44, 6, 0xff5d4037);
                stroke(c, 8, 28, 10, 44, 6, 0xff5d4037);
                break;
            case 4: // Oni
                body(c, step * .6f, 0xffc62828, 0xffef5350, 0xffef5350);
                rect(c, -26, 14, 26, 30, 4, 0xffffca28);
                for (int i = -1; i <= 1; i++) stroke(c, i * 13, 16, i * 13 + 4, 28, 3, K);
                horns(c, -44, 9, 0xfffff8e1);
                eyes(c, -3, -32, 8, 5, 0xffffee58, K);
                oval(c, -14, -24, 10, -14, 0xff4e0000);
                tri(c, -12, -22, -6, -22, -10, -14, W);
                stroke(c, 26, 4, 46, -36 + bob, 13, 0xff546e7a);
                break;
            case 5: // Orochi
                oval(c, -34, 6, 44, 46, 0xff2e7d32);
                for (int i = 0; i < 8; i++) {
                    float hx = -48 + i * 13, hy = -50 + Math.abs(i - 3) * 8 + (float) Math.sin(t * 3 + i) * 6;
                    stroke(c, i * 5 - 14, 14, hx, hy, 9, i % 2 == 0 ? 0xff43a047 : 0xff66bb6a);
                    circle(c, hx, hy, 10, 0xff66bb6a);
                    eyes(c, hx - 1, hy - 3, 4, 2.6f, 0xffffee58, 0xffb71c1c);
                }
                break;
            case 6: // Satyr
                legs(c, step, 0xff6d4c41, 10);
                oval(c, -18, -14, 18, 28, 0xffffcc99);
                oval(c, -20, 10, 20, 32, 0xff8d6e63);
                circle(c, 0, -28, 18, 0xffffcc99);
                arc(c, -30, -50, -6, -28, 120, 240, 6, 0xfffff3e0);
                arc(c, 6, -50, 30, -28, 180, 240, 6, 0xfffff3e0);
                face(c, -3, -31, 7, 4);
                tri(c, -10, -16, 6, -16, -2, 0, 0xff5d4037);
                stroke(c, -26, -4, -4, -12, 5, 0xffffca28);
                break;
            case 7: // Harpy
                wings(c, t, 0xff8d6e63);
                oval(c, -17, -12, 17, 30, 0xffbcaaa4);
                stroke(c, -7, 28, -12, 44, 5, 0xffffb300);
                stroke(c, 7, 28, 12, 44, 5, 0xffffb300);
                circle(c, 0, -28, 18, 0xffffccaa);
                oval(c, -23, -50, 23, -36, 0xff6d4c41);
                eyes(c, -2, -28, 7, 4, W, K);
                oval(c, -7, -20, 3, -13, 0xff880e4f);
                break;
            case 8: // Medusa
                for (int i = 0; i < 7; i++) {
                    float a = 3.4f + i * .45f, wob = (float) Math.sin(t * 6 + i) * 5;
                    float hx = (float) Math.cos(a) * 36 + wob, hy = -28 + (float) Math.sin(a) * 30;
                    stroke(c, 0, -34, hx, hy, 7, 0xff43a047);
                    circle(c, hx, hy, 6, 0xff66bb6a);
                }
                tri(c, 0, -20, -30, 46, 30, 46, 0xff00695c);
                circle(c, 0, -24, 19, 0xffc5e1a5);
                eyes(c, -2, -27, 8, 5.5f, 0xffffee58, 0xffb71c1c);
                oval(c, -8, -17, 5, -10, 0xff33691e);
                break;
            case 9: // Minotaur
                body(c, step, 0xff3e2723, 0xff8d6e63, 0xff6d4c41);
                arc(c, -46, -62, -4, -28, 60, 170, 8, 0xfffff8e1);
                arc(c, 4, -62, 46, -28, -50, 170, 8, 0xfffff8e1);
                eyes(c, -2, -36, 9, 4.5f, 0xffff5252, K);
                oval(c, -14, -28, 12, -12, 0xffbcaaa4);
                arc(c, -8, -20, 6, -4, 0, 180, 3, 0xffffca28);
                stroke(c, 22, 6, 42, -40, 6, 0xff5d4037);
                tri(c, 30, -50, 58, -38, 36, -24, 0xffb0bec5);
                break;
            case 10: // Cyclops
                body(c, step * .6f, 0xffa1887f, 0xffbcaaa4, 0xffd7ccc8);
                rect(c, -28, 14, 28, 32, 5, 0xff5d4037);
                circle(c, -3, -34, 12, W);
                circle(c, -4, -34, 6, 0xff6d4c41);
                oval(c, -14, -20, 10, -12, 0xff4e342e);
                tri(c, -6, -48, 6, -48, 0, -62, 0xfffff3e0);
                stroke(c, 26, -2, 46, -40 + bob, 15, 0xff795548);
                break;
            case 11: // Hydra
                oval(c, -30, 2, 46, 46, 0xff5e35b1);
                for (int i = 0; i < 5; i++) {
                    float hx = -46 + i * 23, hy = -48 + Math.abs(i - 2) * 12 + (float) Math.sin(t * 3 + i * 2) * 6;
                    stroke(c, i * 8 - 14, 14, hx, hy, 12, 0xff7e57c2);
                    circle(c, hx, hy, 14, 0xff9575cd);
                    eyes(c, hx - 1, hy - 3, 5, 3.6f, 0xffffee58, K);
                    tri(c, hx - 8, hy + 5, hx + 2, hy + 5, hx - 4, hy + 13, W);
                }
                break;
            case 12: // Mummy
                legs(c, step * .5f, 0xffe0d3b0, 12);
                rect(c, -21, -16, 21, 30, 12, 0xfff0e5c4);
                circle(c, 0, -30, 20, 0xfff0e5c4);
                for (int i = 0; i < 6; i++) stroke(c, -18, -42 + i * 12, 18, -36 + i * 12, 3, 0xffbfae86);
                rect(c, -18, -36, 12, -26, 4, K);
                circle(c, -10, -31, 3, 0xff76ff03);
                circle(c, 4, -31, 3, 0xff76ff03);
                stroke(c, -18, -2, -44, 0 + bob, 8, 0xfff0e5c4);
                break;
            case 13: // Scarab
                for (int i = -1; i <= 1; i++) {
                    stroke(c, -18, 16 + i * 10, -38, 22 + i * 14 + step * .5f, 5, 0xff263238);
                    stroke(c, 18, 16 + i * 10, 38, 22 + i * 14 - step * .5f, 5, 0xff263238);
                }
                oval(c, -28, -10, 28, 40, 0xff00acc1);
                stroke(c, 0, -6, 0, 38, 3, 0xff006064);
                circle(c, 0, -14, 17, 0xffffb300);
                eyes(c, 0, -17, 7, 5, W, K);
                stroke(c, -8, -28, -16, -42, 4, 0xff263238);
                stroke(c, 8, -28, 16, -42, 4, 0xff263238);
                break;
            case 14: // Anubis
                body(c, step, 0xff212121, 0xff37474f, 0xff263238);
                rect(c, -24, 10, 24, 30, 4, 0xffffb300);
                arc(c, -20, -20, 20, 6, 10, 160, 7, 0xffffca28);
                tri(c, -18, -40, -5, -46, -16, -72, 0xff263238);
                tri(c, 18, -40, 5, -46, 16, -72, 0xff263238);
                oval(c, -36, -34, -6, -20, 0xff263238);
                eyes(c, -2, -35, 8, 4, 0xffffca28, K);
                stroke(c, 28, 40, 32, -34, 5, 0xffffca28);
                break;
            case 15: // Sphinx
                oval(c, -20, 2, 42, 40, 0xffd4a056);
                stroke(c, -16, 30, -30 - step * .4f, 44, 11, 0xffd4a056);
                stroke(c, 24, 30, 34 + step * .4f, 44, 11, 0xffd4a056);
                tri(c, -14, -52, -46, 6, 18, 6, 0xff1e88e5);
                for (int i = 0; i < 3; i++) stroke(c, -38 + i * 4, -6 - i * 12, 10 - i * 4, -6 - i * 12, 3, 0xffffca28);
                circle(c, -14, -24, 18, 0xffe6bc7a);
                face(c, -16, -28, 7, 4);
                break;
            case 16: // Ammit
                legs(c, step, 0xff6d4c41, 12);
                oval(c, -16, -6, 36, 34, 0xff8d6e63);
                circle(c, -8, -20, 24, 0xffffb74d);
                rect(c, -52, -24, -8, -8, 7, 0xff66bb6a);
                rect(c, -48, -6, -10, 6, 5, 0xff4caf50);
                for (int i = 0; i < 4; i++) tri(c, -46 + i * 9, -8, -38 + i * 9, -8, -42 + i * 9, 0, W);
                eyes(c, -10, -34, 8, 5, 0xffffee58, K);
                break;
            case 17: // Pharaoh
                legs(c, step * .4f, 0xffc9a227, 14);
                rect(c, -28, -14, 28, 34, 14, 0xfff0e5c4);
                tri(c, -30, -48, -44, 8, -14, -6, 0xff1565c0);
                tri(c, 30, -48, 44, 8, 14, -6, 0xff1565c0);
                rect(c, -28, -60, 28, -36, 10, 0xffffc107);
                circle(c, 0, -30, 19, 0xffa1887f);
                eyes(c, -2, -33, 8, 5, 0xff76ff03, K);
                rect(c, -5, -16, 5, 4, 3, 0xffffc107);
                stroke(c, -34, 36, -34, -20, 6, 0xffffc107);
                circle(c, -34, -26, 9, 0xff29b6f6);
                break;
            case 18: // Draugr
                body(c, step, 0xff37474f, 0xff546e7a, 0xff80cbc4);
                rect(c, -21, -52, 21, -38, 8, 0xff90a4ae);
                horns(c, -44, 17, 0xffeceff1);
                eyes(c, -3, -30, 8, 4.5f, 0xff18ffff, 0xff006064);
                tri(c, -16, -18, 12, -18, -2, 6, 0xffb0bec5);
                stroke(c, -24, 4, -46, -26 + bob, 6, 0xffcfd8dc);
                break;
            case 19: // Dark Elf
                legs(c, step, 0xff1a237e, 9);
                tri(c, 0, -20, -28, 34, 28, 34, 0xff283593);
                circle(c, 0, -28, 18, 0xff9fa8da);
                tri(c, -14, -30, -14, -18, -38, -40, 0xff9fa8da);
                tri(c, 14, -30, 14, -18, 38, -40, 0xff9fa8da);
                oval(c, -22, -50, 22, -36, 0xffeceff1);
                eyes(c, -3, -28, 7, 4, 0xffea80fc, K);
                tri(c, -44, -6 + bob, -22, -2 + bob, -26, 6 + bob, 0xffb388ff);
                break;
            case 20: // Troll
                legs(c, step * .6f, 0xff33691e, 17);
                oval(c, -40, -26, 40, 34, 0xff7cb342);
                circle(c, -2, -34, 23, 0xff9ccc65);
                for (int i = -2; i <= 2; i++) tri(c, i * 8 - 5, -52, i * 8 + 5, -52, i * 11, -68, 0xffff7043);
                eyes(c, -6, -38, 8, 4, 0xffffee58, K);
                oval(c, -14, -38, -2, -22, 0xff689f38);
                tri(c, -18, -22, -8, -22, -14, -32, W);
                stroke(c, -32, -4, -46, 28 + bob, 13, 0xff7cb342);
                break;
            case 21: // Valkyrie
                wings(c, t, 0xffeceff1);
                rect(c, -17, -12, 17, 30, 11, 0xff78909c);
                tri(c, -17, 16, 17, 16, 0, 40, 0xffd32f2f);
                circle(c, 0, -28, 17, 0xffffccaa);
                rect(c, -18, -48, 18, -36, 8, 0xffffca28);
                oval(c, -30, -36, -14, 0, 0xffffd54f);
                oval(c, 14, -36, 30, 0, 0xffffd54f);
                eyes(c, -2, -28, 7, 4, W, 0xff01579b);
                stroke(c, -30, 30, -34, -40, 5, 0xff8d6e63);
                tri(c, -42, -38, -26, -38, -35, -58, 0xffcfd8dc);
                break;
            case 22: // Fenrir
                stroke(c, -22, 14, -28 + step, 44, 11, 0xff455a64);
                stroke(c, 22, 14, 28 - step, 44, 11, 0xff455a64);
                oval(c, -30, -10, 36, 30, 0xff607d8b);
                tri(c, 28, 0, 56, -30 + bob, 40, 18, 0xff546e7a);
                circle(c, -24, -18, 22, 0xff78909c);
                tri(c, -40, -30, -28, -40, -44, -62, 0xff546e7a);
                tri(c, -8, -30, -20, -40, -4, -62, 0xff546e7a);
                oval(c, -56, -18, -26, 0, 0xff90a4ae);
                circle(c, -54, -12, 5, K);
                eyes(c, -30, -26, 8, 4, 0xffffee58, 0xffb71c1c);
                for (int i = 0; i < 3; i++) tri(c, -50 + i * 8, -2, -44 + i * 8, -2, -47 + i * 8, 8, W);
                break;
            case 23: // Jotunn
                body(c, step * .4f, 0xff0277bd, 0xff4fc3f7, 0xff81d4fa);
                for (int i = -2; i <= 2; i++) tri(c, i * 10 - 6, -46, i * 10 + 6, -46, i * 14, -68 + Math.abs(i) * 4, 0xffe1f5fe);
                eyes(c, -2, -33, 8, 5, W, 0xff01579b);
                tri(c, -18, -22, 18, -22, 0, 16, 0xffe1f5fe);
                stroke(c, 30, 8, 48, -44, 10, 0xff6d4c41);
                tri(c, 34, -52, 66, -46, 42, -24, 0xffb3e5fc);
                break;
            case 24: // Jiangshi
                stroke(c, -8, 20, -10, 44 - Math.abs(step), 11, 0xff1a237e);
                stroke(c, 8, 20, 10, 44 - Math.abs(step), 11, 0xff1a237e);
                rect(c, -22, -14, 22, 26, 11, 0xff283593);
                circle(c, 0, -28, 18, 0xffb2dfdb);
                rect(c, -24, -52, 24, -38, 8, K);
                circle(c, 0, -54, 6, 0xffd32f2f);
                eyes(c, -10, -28, 6, 4, W, K);
                rect(c, 2, -40, 14, -8, 1, 0xffffee58);
                stroke(c, 5, -34, 11, -18, 2, 0xffc62828);
                stroke(c, -14, -6, -46, -8, 8, 0xff283593);
                break;
            case 25: // Vampire
                tri(c, 0, -26, -44, 44, 44, 44, 0xff212121);
                tri(c, 0, -10, -24, 40, 24, 40, 0xffb71c1c);
                tri(c, -10, -14, -30, -42, -2, -26, 0xff212121);
                tri(c, 10, -14, 30, -42, 2, -26, 0xff212121);
                circle(c, 0, -30, 18, 0xfff3e5f5);
                tri(c, -18, -40, 18, -40, 0, -54, K);
                eyes(c, -2, -31, 7, 4, W, 0xffd50000);
                oval(c, -8, -23, 6, -17, 0xff880e4f);
                tri(c, -7, -20, -3, -20, -5, -13, W);
                tri(c, 1, -20, 5, -20, 3, -13, W);
                break;
            case 26: // Werewolf
                body(c, step, 0xff4e342e, 0xff795548, 0xff8d6e63);
                tri(c, -20, -38, -6, -46, -22, -66, 0xff6d4c41);
                tri(c, 20, -38, 6, -46, 22, -66, 0xff6d4c41);
                oval(c, -30, -28, -2, -14, 0xffbcaaa4);
                circle(c, -28, -24, 4, K);
                eyes(c, -3, -35, 8, 4.5f, 0xffffee58, K);
                stroke(c, -20, -4, -40, 14 + bob, 10, 0xff8d6e63);
                for (int i = 0; i < 3; i++) stroke(c, -40 - i * 3, 16 + i * 4 + bob, -50, 20 + i * 5 + bob, 3, W);
                break;
            case 27: // Banshee
                oval(c, -30, -52, 34, 0, 0xffb2ebf2);
                tri(c, 0, -30, -30, 36, 30, 36, 0xffe0f7fa);
                for (int i = -1; i <= 1; i++) tri(c, i * 18 - 12, 26, i * 18 + 12, 26, i * 20 + bob * 2, 48, 0xffe0f7fa);
                circle(c, 0, -26, 18, 0xfff1f8e9);
                eyes(c, -3, -30, 7, 5, K, 0xff18ffff);
                oval(c, -10, -22, 5, -8 + bob, K);
                break;
            case 28: // Nian
                legs(c, step, 0xffb71c1c, 14);
                oval(c, -28, -8, 44, 34, 0xffe53935);
                for (int i = 0; i < 8; i++)
                    circle(c, -16 + (float) Math.cos(i * .785f) * 30, -18 + (float) Math.sin(i * .785f) * 30, 11, 0xffffb300);
                circle(c, -16, -18, 27, 0xffef5350);
                horns(c, -40, 6, 0xfffff8e1);
                eyes(c, -18, -26, 10, 7, W, K);
                oval(c, -34, -12, 0, 6, 0xff4e0000);
                for (int i = 0; i < 4; i++) tri(c, -31 + i * 8, -10, -23 + i * 8, -10, -27 + i * 8, -2, W);
                break;
            default: // Great Dragon
                for (int i = 7; i >= 0; i--) {
                    float bx = i * 13 - 30, by = 6 + (float) Math.sin(t * 2 + i) * 18;
                    circle(c, bx, by, 24 - i * 2, i % 2 == 0 ? 0xffc62828 : 0xffe53935);
                    tri(c, bx - 7, by - 18 + i * 2, bx + 7, by - 18 + i * 2, bx + 4, by - 36 + i * 2, 0xffffca28);
                }
                circle(c, -30, -20 + bob, 30, 0xffd32f2f);
                arc(c, -34, -68 + bob, -6, -36 + bob, 150, 180, 6, 0xffffca28);
                arc(c, -18, -68 + bob, 12, -36 + bob, 180, 180, 6, 0xffffca28);
                eyes(c, -38, -30 + bob, 10, 7, 0xffffee58, K);
                oval(c, -62, -14 + bob, -18, 4 + bob, 0xffffb300);
                stroke(c, -56, -8 + bob, -68, 20 + bob, 3, 0xffffca28);
                stroke(c, -28, -4 + bob, -20, 22 + bob, 3, 0xffffca28);
                break;
        }
    }

    /** Mang Kulas, the barangay watchman who guides the player. Wears a water dipper as a helmet. */
    static void kulas(Canvas c, float t, boolean talking) {
        float bob = (float) Math.sin(t * 3) * 1.5f;
        oval(c, -36, 38, 36, 50, 0x50000000);
        stroke(c, -10, 24, -14, 44, 12, 0xff37474f);
        stroke(c, 10, 24, 14, 44, 12, 0xff37474f);
        rect(c, -28, -4 + bob, 28, 32, 14, 0xfffafafa);
        rect(c, -20, 2 + bob, 20, 32, 8, 0xffef6c00);
        rect(c, -20, 14 + bob, 20, 19 + bob, 2, 0xfffff176);
        stroke(c, -24, 4, -40, 14 + (talking ? (float) Math.sin(t * 9) * 8 : 0), 9, 0xfffafafa);
        stroke(c, 24, 4, 38, -12, 9, 0xfffafafa);
        rect(c, 32, -26, 46, -8, 4, 0xff546e7a);
        oval(c, 30, -34, 48, -24, 0xfffff59d);
        circle(c, 0, -22 + bob, 24, 0xffc98e66);
        // The dipper hat and its handle.
        oval(c, -25, -54 + bob, 25, -34 + bob, 0xff29b6f6);
        stroke(c, 20, -46 + bob, 40, -60 + bob, 7, 0xff0288d1);
        eyes(c, -1, -27 + bob, 10, 6.5f, W, K);
        stroke(c, -18, -37 + bob, -5, -34 + bob, 4, 0xffeeeeee);
        stroke(c, 16, -39 + bob, 4, -34 + bob, 4, 0xffeeeeee);
        circle(c, 0, -19 + bob, 5, 0xffb5785a);
        // A big grey moustache that bounces while he talks.
        float open = talking && (int) (t * 9) % 2 == 0 ? 5 : 0;
        oval(c, -20, -17 + bob, 1, -8 + bob, 0xffe0e0e0);
        oval(c, -1, -17 + bob, 20, -8 + bob, 0xffe0e0e0);
        oval(c, -7, -8 + bob, 7, -4 + bob + open, 0xff5d1f1f);
    }
}
