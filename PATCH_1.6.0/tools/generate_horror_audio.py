#!/usr/bin/env python3
"""Generate original procedural horror sounds and encode them as OGG."""
import math, random, struct, subprocess, sys, wave
from pathlib import Path
RATE = 44100
ROOT = Path(sys.argv[1]) / "assets" / "colgantes" / "sounds"

def write_wav(path, samples):
    path.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(path), "wb") as out:
        out.setnchannels(1)
        out.setsampwidth(2)
        out.setframerate(RATE)
        out.writeframes(b"".join(struct.pack("<h", max(-32767, min(32767, int(v * 32767)))) for v in samples))

def encode(samples, relpath):
    wav_path = Path("/tmp") / (relpath.replace("/", "_") + ".wav")
    ogg_path = ROOT / (relpath + ".ogg")
    write_wav(wav_path, samples)
    ogg_path.parent.mkdir(parents=True, exist_ok=True)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str(wav_path),
                    "-c:a", "libvorbis", "-q:a", "4", str(ogg_path)], check=True)
    wav_path.unlink(missing_ok=True)

def screech(seed):
    rng = random.Random(seed)
    duration = 2.05
    count = int(RATE * duration)
    out = []
    p1 = p2 = p3 = 0.0
    for i in range(count):
        t = i / RATE
        freq = 1750 + 1850 * (0.5 + 0.5 * math.sin(2 * math.pi * (0.58 + seed * .013) * t))
        freq += 650 * math.sin(2 * math.pi * (2.2 + seed * .07) * t)
        pulse = 0.38 + 0.62 * (0.5 + 0.5 * math.sin(2 * math.pi * (5.0 + seed * .2) * t))
        env = min(1.0, t * 18) * max(0.0, min(1.0, (duration - t) * 5))
        env *= 0.7 + 0.3 * math.sin(math.pi * t / duration)
        p1 += 2 * math.pi * freq / RATE
        p2 += 2 * math.pi * (freq * 1.73 + 240 * math.sin(2 * math.pi * 3.1 * t)) / RATE
        p3 += 2 * math.pi * (620 + 180 * math.sin(2 * math.pi * 1.7 * t)) / RATE
        metallic = math.sin(p1 + 3.2 * math.sin(p3))
        razor = math.sin(p2) * 0.48
        grit = rng.uniform(-1, 1) * 0.20
        out.append(math.tanh((metallic * .62 + razor + grit) * pulse * env * 2.7) * .82)
    return out

def radio(seed):
    rng = random.Random(1000 + seed)
    duration = 3.25
    count = int(RATE * duration)
    out = []
    pa = pb = pc = 0.0
    for i in range(count):
        t = i / RATE
        gate = 1.0 if (int(t * (8.0 + seed)) % 7 not in (2, 5)) else .10
        static_gate = 1.0 if rng.random() > (0.07 if int(t * 13) % 3 else 0.18) else 0.0
        wobble = 1.0 + .13 * math.sin(2 * math.pi * 3.8 * t)
        pa += 2 * math.pi * (420 * wobble + 95 * math.sin(2 * math.pi * 1.1 * t)) / RATE
        pb += 2 * math.pi * (1180 + 230 * math.sin(2 * math.pi * 2.7 * t)) / RATE
        pc += 2 * math.pi * (1740 + 110 * math.sin(2 * math.pi * 4.2 * t)) / RATE
        voice = math.sin(pa) * .36 + math.sin(pb) * .20 + math.sin(pc) * .12
        hiss = rng.uniform(-1, 1) * .42 * static_gate
        crackle = rng.uniform(-1, 1) * .8 if rng.random() < .003 else 0.0
        squelch = .24 * math.sin(2 * math.pi * (85 + 12 * math.sin(2 * math.pi * .4 * t)) * t)
        fade = min(1.0, t * 25) * max(0.0, min(1.0, (duration - t) * 12))
        out.append(math.tanh((voice + hiss + crackle + squelch) * gate * fade * 1.9) * .72)
    return out

for n in (1, 2):
    encode(screech(n), "corrupted_animal_screech/0%d" % n)
    encode(radio(n), "corrupted_animal_radio/0%d" % n)
print("Generated 4 original OGG horror sounds.")
