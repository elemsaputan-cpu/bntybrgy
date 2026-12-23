"""Creates every sound and music track of the game as WAV files.

The list of sounds is read from Game.java, so the names always match.
Usage: python3 sounds.py path/to/Game.java output_folder
"""
import re
import sys
import wave
import zlib

import numpy as np

R = 22050
source, out = sys.argv[1], sys.argv[2]
rng = np.random.default_rng(7)


def t(d):
    return np.arange(int(R * d)) / R


def cat(*parts):
    return np.concatenate(parts)


def gap(d):
    return np.zeros(int(R * d))


def mix(*parts):
    total = np.zeros(max(len(x) for x in parts))
    for x in parts:
        total[:len(x)] += x
    return total


def env(x, attack=.005, power=3):
    n = len(x)
    e = (1 - np.arange(n) / n) ** power
    k = max(1, int(attack * R))
    e[:k] *= np.linspace(0, 1, k)
    return x * e


def shape(x, attack=.04, release=.12):
    e = np.ones(len(x))
    i, j = min(len(x), int(attack * R)), min(len(x), int(release * R))
    e[:i] = np.linspace(0, 1, i)
    e[-j:] *= np.linspace(1, 0, j)
    return x * e


def glide(f0, f1, d):
    return np.linspace(f0, f1, int(R * d))


def sine(f):
    return np.sin(2 * np.pi * np.cumsum(f) / R)


def voice(f, harmonics=(1, .55, .3, .15)):
    phase = 2 * np.pi * np.cumsum(f) / R
    return sum(a * np.sin((i + 1) * phase) for i, a in enumerate(harmonics))


def noise(d, smooth=1):
    x = rng.uniform(-1, 1, int(R * d))
    return np.convolve(x, np.ones(smooth) / smooth, 'same')


def bell(f, d, power=4):
    x = t(d)
    return env(sum(a * np.sin(2 * np.pi * f * m * x) for m, a in ((1, 1), (2.76, .3), (5.4, .08))), power=power)


def pluck(f, d):
    x = t(d)
    return env(np.sin(2 * np.pi * f * x) + .4 * np.sin(4 * np.pi * f * x) + .15 * np.sin(6 * np.pi * f * x), power=3)


def lowpass(x, cutoff):
    """Takes the sharpness off: everything well above the cutoff fades away."""
    spectrum = np.fft.rfft(x)
    f = np.fft.rfftfreq(len(x), 1 / R)
    return np.fft.irfft(spectrum / (1 + (f / cutoff) ** 4), len(x))


def room(x, seconds=.35, wet=.22):
    """A soft echo, so sounds feel as if they happen somewhere."""
    tail = rng.uniform(-1, 1, int(R * seconds)) * (1 - t(seconds) / seconds) ** 3
    tail = lowpass(tail, 1800)
    n = len(x) + len(tail)
    echo = np.fft.irfft(np.fft.rfft(x, n) * np.fft.rfft(tail, n), n)
    echo /= max(1e-9, np.abs(echo).max())
    dry = np.zeros(n)
    dry[:len(x)] = x / max(1e-9, np.abs(x).max())
    return dry + wet * echo


def write(name, x):
    w = wave.open(f'{out}/{name}.wav', 'wb')
    w.setnchannels(1)
    w.setsampwidth(2)
    w.setframerate(R)
    w.writeframes((np.clip(x, -1, 1) * 32767).astype('<i2').tobytes())
    w.close()


def save(name, x, loud=.2, cutoff=2600, echo=True):
    x = lowpass(x, cutoff)
    if echo:
        x = room(x)
    x = x / max(1e-9, np.abs(x).max())
    rms = np.sqrt((x ** 2).mean())
    write(name, np.tanh(x * loud / max(rms, 1e-3) * 1.1) * .95)


# ---------- general effects ----------
def general():
    save('click', env(sine(glide(520, 380, .05))), .1, echo=False)
    save('place', env(mix(sine(glide(170, 80, .18)), .5 * noise(.18, 20))), .2)
    save('remove', env(noise(.2, 9), power=2), .12)
    save('collect', cat(pluck(523, .09), pluck(784, .16)), .13)
    save('hit', env(mix(noise(.08, 14), .7 * sine(glide(140, 60, .08)))), .13, echo=False)
    save('die', env(sine(glide(260, 60, .5)) * (1 + .5 * np.sin(2 * np.pi * 22 * t(.5)))), .13)
    save('chomp', cat(env(noise(.07, 16)), gap(.05), env(noise(.09, 24))), .13, echo=False)
    save('warning', cat(*[pluck(f, .24) for f in (147, 131, 147, 131)]), .2)
    save('carabao', shape(voice(glide(95, 72, .9)) + .3 * noise(.9, 14), .08, .3), .25)
    save('boom', env(mix(noise(.9, 26) * 2, sine(glide(90, 26, .9))), power=2), .28)
    save('win', cat(*[pluck(f, .16) for f in (262, 330, 392)], bell(523, 1.3, 2)), .2)
    save('lose', cat(*[pluck(f, .34) for f in (196, 165, 131, 98)]), .2)
    save('achieve', cat(*[pluck(f, .1) for f in (330, 392, 494)], bell(659, 1.0, 2)), .18)
    save('thunder', env(mix(noise(.08, 2) * 1.5, noise(1.6, 45) * 4, sine(glide(70, 30, 1.6))), power=2), .28)
    save('wind', shape(noise(1.6, 12) * (1 + .6 * np.sin(2 * np.pi * 1.7 * t(1.6))), .5, .7), .16)
    save('ice', mix(bell(740, .7), np.pad(bell(554, .6), (int(R * .09), 0))), .14)
    # Mang Kulas mumbling.
    words = [cat(shape(voice(glide(f, f * .85, .09), (1, .7, .5, .3)), .01, .03), gap(.025))
             for f in (150, 185, 140, 200, 160, 130)]
    save('talk', cat(*words), .16, echo=False)


# ---------- defenders ----------
def defender(name, index):
    if name == 'palay':
        return cat(pluck(440, .09), pluck(587, .09), bell(698, .5))
    if name == 'bawang':
        return env(mix(sine(glide(120, 55, .26)), .4 * noise(.26, 40)), power=2)
    if name == 'lola':
        return cat(env(noise(.22, 8), attack=.08), shape(voice(cat(glide(200, 270, .07), glide(270, 170, .16))), .01, .05))
    if name == 'asin':
        return cat(env(noise(.07, 3), power=2), gap(.03), env(noise(.07, 3), power=2), gap(.03), env(noise(.12, 3), power=2))
    if name == 'sili':
        return cat(shape(noise(.25, 3) * .4 + .4 * sine(glide(300, 700, .25)), .02, .01),
                   env(mix(noise(1.0, 28) * 2, sine(glide(80, 24, 1.0))), power=2))
    if name == 'kalamansi':
        return cat(env(sine(glide(180, 620, .08)), power=1), env(noise(.16, 6) + sine(glide(620, 240, .16)), power=2))
    if name == 'kampana':
        return mix(bell(196, 1.9, 2), .6 * bell(294, 1.9, 2))
    if name == 'buntot':
        return cat(env(noise(.18, 16), attack=.16, power=.3) * .4, env(noise(.03, 2), attack=.001, power=1) * 2.5,
                   env(noise(.16, 5), power=5))
    # Everyone else gets a tune of their own: an instrument and a pattern picked from the name.
    seed = zlib.crc32(name.encode())
    base = [110, 123, 147, 165, 185, 196, 220, 247, 277, 294][(seed + index) % 10]
    steps = [(1, 1.5), (1.5, 1), (1, 1.25, 1.5), (2, 1.5, 1), (1, 1, 2), (1.33, 1, 1.68), (1, 2), (1.5, 2, 1.5, 1)]
    pattern = steps[(seed // 10) % len(steps)]
    kind = (seed // 80) % 6
    if kind == 0:
        return cat(*[pluck(base * 2 * k, .11) for k in pattern])
    if kind == 1:
        return cat(*[bell(base * 2 * k, .2, 2) for k in pattern])
    if kind == 2:
        return cat(*[env(mix(sine(glide(base * k, base * k * .5, .12)), .5 * noise(.12, 18))) for k in pattern])
    if kind == 3:
        return cat(*[cat(env(sine(glide(base * k, base * k * 2.2, .08)), power=1), gap(.02)) for k in pattern])
    if kind == 4:
        return env(mix(noise(.3, 6 + seed % 14), .8 * sine(glide(base * 2 * pattern[0], base * pattern[-1], .3))), .03, 2)
    return cat(*[shape(voice(glide(base * k, base * k * 1.06, .13), (1, .4, .2)), .01, .05) for k in pattern])


# ---------- monsters ----------
def cry(f, d, wobble, rough, rasp=0.0, bend=(1.0, 1.15, .75)):
    """One call: pitch bends, wobbles, and may be rough or breathy."""
    n = int(R * d)
    curve = np.interp(np.linspace(0, 1, n), [0, .3, 1], [f * k for k in bend])
    x = t(d)[:n]
    curve = curve * (1 + .04 * np.sin(2 * np.pi * wobble * x))
    y = voice(curve) * (1 + rough * np.sin(2 * np.pi * (26 + wobble) * x))
    return shape(y + rasp * noise(d, 8)[:n] * 3, .05, min(.2, d / 3))


def monster(name, index):
    calls = {
        'aswang': lambda: cry(80, .85, 3, .8, .4),
        'tiyanak': lambda: cat(cry(330, .34, 11, 0, bend=(.8, 1.1, .75)), gap(.07), cry(370, .5, 11, 0, bend=(.8, 1.1, .7))),
        'duwende': lambda: cat(*[cat(cry(f, .09, 5, 0, bend=(1, 1.3, 1.35)), gap(.03)) for f in (390, 470, 410, 540, 450)]),
        'manananggal': lambda: mix(cry(480, .85, 8, .5, bend=(1, 1.8, .7)), noise(.85, 45) * 3),
        'kapre': lambda: cat(cry(98, .35, 3, 0), gap(.09), cry(76, .65, 3, 0)),
        'tikbalang': lambda: cry(380, .9, 13, .2, .2, (1, 1.7, .5)),
        'multo': lambda: cry(200, 1.3, 5, 0, bend=(1, 1.7, .95)),
        'mangkukulam': lambda: cat(*[cat(cry(f, .11, 6, 0), gap(.035)) for f in (440, 500, 440, 370, 330, 290)]),
        'bungisngis': lambda: cat(*[cat(cry(f, .17, 4, 0, .5), gap(.07)) for f in (170, 185, 165, 150)]),
        'bakunawa': lambda: mix(cry(48, 2.2, 6, .3, .8, (1, 2.0, .8)), shape(sine(glide(55, 40, 2.2)), .3, .6) * 2),
    }
    if name in calls:
        return calls[name]()
    seed = zlib.crc32(name.encode())
    f = [62, 74, 88, 105, 125, 148, 176, 210, 250, 300, 350][(seed + index * 3) % 11]
    wobble = 3 + (seed >> 5) % 10
    rough = ((seed >> 9) % 4) * .25
    rasp = ((seed >> 11) % 3) * .25
    bends = [(1, 1.3, .7), (.7, 1, 1.4), (1.4, 1, .6), (1, .8, 1.2), (1, 1.6, 1.0), (1.1, 1.1, .55)]
    bend = bends[(seed >> 13) % len(bends)]
    count = 1 + (seed >> 17) % 4
    length = [.95, .42, .28, .2][count - 1]
    parts = []
    for i in range(count):
        parts.append(cry(f * (1 + .09 * ((i + (seed >> 19)) % 3 - 1)), length, wobble, rough, rasp, bend))
        parts.append(gap(.04 + .02 * ((seed >> 21) % 3)))
    return cat(*parts)


# ---------- music ----------
def music(name, beat, scale, melody, roots, drum):
    n = int(R * beat * 4 * len(melody))
    track = np.zeros(n)

    def add(x, at, volume):
        i = int(at * R)
        np.add.at(track, (np.arange(len(x)) + i) % n, x * volume)   # tails wrap, so the loop is seamless

    for bar, notes in enumerate(melody):
        for i, k in enumerate(notes):
            if k is not None:
                add(bell(scale[k], 1.2, 3), bar * 4 * beat + i * beat / 2, .24)
                add(pluck(scale[k] / 2, .5), bar * 4 * beat + i * beat / 2, .1)
        root = roots[bar]
        for m, level in ((1, .2), (1.5, .09), (2, .05)):
            add(shape(np.sin(2 * np.pi * root * m * t(beat * 4)), .5, .8), bar * 4 * beat, level)
        for i in range(8):
            at = bar * 4 * beat + i * beat / 2
            if drum[i] == 'B':
                add(env(sine(glide(100, 45, .22))), at, .4)
            elif drum[i] == 't':
                add(env(sine(glide(170, 120, .12))), at, .2)
            elif drum[i] == 's':
                add(env(noise(.06, 5)), at, .12)
    track = lowpass(track, 2400)
    reverb = room(track, .6, .25)
    looped = reverb[:n].copy()
    looped[:len(reverb) - n] += reverb[n:]
    write(name, looped / np.abs(looped).max() * .7)


def all_music():
    a = 196
    scale = [a, a * 9 / 8, a * 6 / 5, a * 3 / 2, a * 8 / 5, a * 2, a * 9 / 4, a * 12 / 5, a * 3]
    _ = None
    tune = [[5, _, 3, 5, 6, _, 5, _], [3, _, 2, _, 1, 2, 3, _], [5, _, 3, 5, 7, _, 6, 5], [6, _, _, _, 3, _, _, _],
            [8, _, 7, 6, 5, _, 6, _], [7, 6, 5, _, 3, _, 2, _], [1, 2, 3, 5, 6, 5, 3, 2], [0, _, _, _, 3, _, _, _]]
    second = [[3, 5, _, 6, _, 7, 6, _], [5, _, _, 3, 2, _, _, _], [6, 7, _, 8, _, 6, 5, _], [3, _, 5, _, 6, _, _, _]]
    roots = [a / 2, a / 2, a / 2, a * 3 / 4, a * 2 / 5, a / 2, a * 3 / 4, a / 2]
    music('music', .52, scale, tune + second + tune, roots + roots[:4] + roots, "B.s.t.s.")
    bright = [a * k for k in (1, 9 / 8, 5 / 4, 3 / 2, 5 / 3, 2, 9 / 4, 5 / 2, 3)]
    march = [[0, 2, 3, _, 5, _, 3, 2], [3, _, 5, 6, 5, _, _, _], [6, 5, 3, _, 2, 3, 5, _], [2, _, 1, _, 0, _, _, _],
             [5, _, 6, 7, 8, _, 7, 6], [5, 3, _, 5, 6, _, _, _], [7, 6, 5, 3, 5, _, 2, _], [3, _, 2, _, 0, _, _, _]]
    music('music_world', .44, bright, march + second + march, (roots * 3)[:20], "BstsBtts")
    dark = [a * k for k in (1, 16 / 15, 6 / 5, 4 / 3, 3 / 2, 8 / 5, 2, 32 / 15, 12 / 5)]
    fight = [[0, 0, _, 2, 1, _, 0, _], [4, _, 3, _, 2, 1, 0, _], [6, 6, _, 5, 4, _, 3, _], [7, _, 6, _, 4, _, 1, _]]
    music('music_boss', .34, dark, fight * 4, [a / 4, a / 4, a * 3 / 8, a * 4 / 15] * 4, "BtBsBtBB")


names = re.findall(r'"(\w+)"', open(source).read().split('SOUND_NAMES = {')[1].split('}')[0])
general()
defenders = [n for n in names if n.startswith('d_')]
monsters = [n for n in names if n.startswith('m_')]
for i, n in enumerate(defenders):
    save(n, defender(n[2:], i), .2)
for i, n in enumerate(monsters):
    save(n, monster(n[2:], i), .24, 2200)
all_music()
import os
missing = [n for n in names if not os.path.exists(f'{out}/{n}.wav')]
if missing:
    sys.exit(f'missing sounds: {missing}')
print(f'{len(names)} sounds and 3 music tracks ready')
