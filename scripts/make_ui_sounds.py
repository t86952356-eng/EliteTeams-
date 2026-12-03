#!/usr/bin/env python3
"""Generates the nine experimental UI click sounds of EliteTeams.

Each sound is synthesized from scratch (sines, damped resonances and
filtered noise), normalized to a gentle UI volume, written as a WAV and
converted to mono 44.1 kHz Ogg Vorbis next to the mod's existing
ui_menu.ogg. The collection exists only so the best menu sound can be
picked by ear; every entry here can be deleted again together with the
preview list once the final sound is chosen.
"""

import math
import os
import subprocess
import wave

import numpy as np

RATE = 44100
OUT_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                       "..", "src", "main", "resources", "assets",
                       "eliteteams", "sounds")
PEAK = 0.31  # the same gentle loudness family as ui_menu.ogg


def seconds(duration):
    return int(round(duration * RATE))


def env_exp(n, decay):
    """Exponential decay envelope over n samples."""
    t = np.arange(n) / RATE
    return np.exp(-t / decay)


def env_attack(n, attack):
    """Short linear attack to avoid clicks at the start."""
    e = np.ones(n)
    a = seconds(attack)
    if a > 0 and a < n:
        e[:a] = np.linspace(0.0, 1.0, a)
    return e


def sine(freq, n, phase=0.0):
    t = np.arange(n) / RATE
    return np.sin(2.0 * math.pi * freq * t + phase)


def lowpass(x, cutoff):
    """One-pole low-pass filter."""
    a = math.exp(-2.0 * math.pi * cutoff / RATE)
    y = np.empty_like(x)
    acc = 0.0
    for i, v in enumerate(x):
        acc = (1.0 - a) * v + a * acc
        y[i] = acc
    return y


def bandpass_noise(n, lo, hi):
    """White noise band-passed between lo and hi (simple FFT mask)."""
    noise = np.random.default_rng(42).standard_normal(n)
    spectrum = np.fft.rfft(noise)
    freqs = np.fft.rfftfreq(n, 1.0 / RATE)
    mask = ((freqs >= lo) & (freqs <= hi)).astype(float)
    return np.fft.irfft(spectrum * mask, n)


def render(name, samples):
    """Normalizes, saves the WAV and converts it to Ogg Vorbis."""
    peak = np.max(np.abs(samples))
    if peak > 0:
        samples = samples / peak * PEAK
    pcm = (np.clip(samples, -1.0, 1.0) * 32767.0).astype(np.int16)
    wav_path = os.path.join(OUT_DIR, name + ".wav")
    with wave.open(wav_path, "wb") as handle:
        handle.setnchannels(1)
        handle.setsampwidth(2)
        handle.setframerate(RATE)
        handle.writeframes(pcm.tobytes())
    ogg_path = os.path.join(OUT_DIR, name + ".ogg")
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wav_path,
                    "-c:a", "libvorbis", "-qscale:a", "4", "-ar", "44100",
                    "-ac", "1", ogg_path], check=True)
    os.remove(wav_path)
    print(f"{name}.ogg  {len(samples) / RATE:.2f}s")


def place(buffer, start, samples, gain=1.0):
    i0 = seconds(start)
    i1 = min(i0 + len(samples), len(buffer))
    if i1 > i0:
        buffer[i0:i1] += samples[: i1 - i0] * gain


# ---------------------------------------------------------------- sounds

def sound_pop():
    """A soft bubble pop: a quick sine drop with a tiny transient."""
    n = seconds(0.14)
    t = np.arange(seconds(0.09)) / RATE
    freq = 880.0 * np.exp(-t * 16.0) + 300.0
    phase = 2.0 * math.pi * np.cumsum(freq) / RATE
    body = np.sin(phase) * env_exp(len(t), 0.035)
    click = bandpass_noise(seconds(0.006), 2500.0, 6000.0) * 0.35
    out = np.zeros(n)
    place(out, 0.0, click)
    place(out, 0.0, body)
    return out


def sound_wood():
    """Two warm wooden taps of damped resonances."""
    n = seconds(0.28)

    def knock():
        m = seconds(0.075)
        tone = (sine(912.0, m) * 0.9
                + sine(1810.0, m) * 0.6
                + sine(2560.0, m) * 0.25) * env_exp(m, 0.016)
        noise = bandpass_noise(m, 1500.0, 4200.0) * env_exp(m, 0.004) * 0.4
        return (tone + noise) * env_attack(m, 0.001)

    out = np.zeros(n)
    place(out, 0.0, knock())
    place(out, 0.09, knock(), 0.8)
    return out


def sound_bubble():
    """Two playful ascending blips with a light vibrato."""
    n = seconds(0.30)

    def blip(f0, f1):
        m = seconds(0.095)
        t = np.arange(m) / RATE
        freq = f0 + (f1 - f0) * (t / t[-1])
        freq = freq * (1.0 + 0.012 * np.sin(2.0 * math.pi * 38.0 * t))
        phase = 2.0 * math.pi * np.cumsum(freq) / RATE
        return np.sin(phase) * env_exp(m, 0.035) * env_attack(m, 0.004)

    out = np.zeros(n)
    place(out, 0.0, lowpass(blip(590.0, 660.0), 2600.0))
    place(out, 0.115, lowpass(blip(830.0, 940.0), 3000.0), 0.92)
    return out


def sound_bell():
    """A small bright bell of inharmonic partials with a long tail."""
    n = seconds(0.75)
    out = np.zeros(n)
    base = 1318.5  # E6
    for ratio, decay, gain in ((1.0, 0.28, 1.0), (2.76, 0.16, 0.35),
                               (5.40, 0.08, 0.12), (0.5, 0.4, 0.25)):
        m = seconds(min(0.75, decay * 6.0))
        partial = sine(base * ratio, m) * env_exp(m, decay) * gain
        place(out, 0.0, partial * env_attack(m, 0.004))
    return out


def sound_down():
    """The mirror of the current chime: two descending soft notes."""
    n = seconds(0.60)
    out = np.zeros(n)

    def note(freq, dur):
        m = seconds(dur)
        tone = sine(freq, m) + sine(freq * 2.0, m) * 0.18
        return tone * env_exp(m, dur * 0.42) * env_attack(m, 0.008)

    place(out, 0.0, note(880.0, 0.26))    # A5
    place(out, 0.24, note(659.26, 0.34))  # E5
    return out


def sound_arp():
    """A quick three-note ascending arpeggio (C5 E5 G5)."""
    n = seconds(0.50)
    out = np.zeros(n)

    def note(freq, dur):
        m = seconds(dur)
        tone = (sine(freq, m)
                + sine(freq * 3.0, m) * 0.16
                + sine(freq * 5.0, m) * 0.05)
        return tone * env_exp(m, dur * 0.35) * env_attack(m, 0.006)

    place(out, 0.0, note(523.25, 0.20))
    place(out, 0.09, note(659.26, 0.20))
    place(out, 0.18, note(783.99, 0.30))
    return out


def sound_tick():
    """A minimal precise tick: a filtered transient and a fast ping."""
    n = seconds(0.07)
    ping = sine(2350.0, seconds(0.05)) * env_exp(seconds(0.05), 0.012)
    noise = bandpass_noise(seconds(0.007), 1800.0, 5200.0) * 0.8
    out = np.zeros(n)
    place(out, 0.0, noise)
    place(out, 0.0, ping)
    return out


def sound_glass():
    """A glass ping: two detuned highs plus a third partial."""
    n = seconds(0.34)
    m = seconds(0.30)
    tone = (sine(2093.0, m) + sine(2110.0, m) * 0.85
            + sine(6280.0, m) * 0.15) * env_exp(m, 0.085)
    out = np.zeros(n)
    place(out, 0.0, tone * env_attack(m, 0.003))
    return out


def sound_swipe():
    """A soft airy swipe: a band-passed noise sweep rising upward."""
    n = seconds(0.28)
    t = np.arange(n) / RATE
    steps = 24
    out = np.zeros(n)
    for i in range(steps):
        i0 = int(i * n / steps)
        i1 = int((i + 1) * n / steps)
        frac = (i + 0.5) / steps
        lo = 350.0 * (1.0 + 5.5 * frac)
        hi = lo * 2.4
        chunk = bandpass_noise(i1 - i0, lo, min(hi, 14000.0))
        out[i0:i1] += chunk * (0.4 + 0.6 * frac)
    envelope = np.sin(np.pi * t / t[-1]) ** 1.6
    return out * envelope


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    render("ui_s01_pop", sound_pop())
    render("ui_s02_wood", sound_wood())
    render("ui_s03_bubble", sound_bubble())
    render("ui_s04_bell", sound_bell())
    render("ui_s05_down", sound_down())
    render("ui_s06_arp", sound_arp())
    render("ui_s07_tick", sound_tick())
    render("ui_s08_glass", sound_glass())
    render("ui_s09_swipe", sound_swipe())


if __name__ == "__main__":
    main()
