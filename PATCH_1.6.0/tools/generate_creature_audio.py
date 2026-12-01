#!/usr/bin/env python3
"""Fast vectorized procedural organic horror voices for Los Colgantes."""
import math, subprocess, sys, wave
from pathlib import Path
import numpy as np

RATE = 22050
ROOT = Path(sys.argv[1]) / "assets/colgantes/sounds"

def voice(duration, seed, base, sweep, formants, rasp, breath, pulse, falling=False):
    rng = np.random.default_rng(seed)
    n = int(RATE * duration)
    t = np.arange(n, dtype=np.float32) / RATE
    wobble = 0.10*np.sin(2*np.pi*0.73*t) + 0.035*np.sin(2*np.pi*5.1*t)
    f0 = np.maximum(34.0, base + sweep*np.sin(2*np.pi*0.24*t) + base*wobble)
    if falling:
        f0 -= sweep*0.75*t/duration
    phase = 2*np.pi*np.cumsum(f0)/RATE
    resonant = np.zeros(n, dtype=np.float32)
    for h in range(1, 11):
        hz = f0*h
        gain = np.zeros(n, dtype=np.float32)
        for center in formants:
            gain += np.exp(-((hz-center)/(center*0.43))**2)
        resonant += np.sin(phase*h + 0.03*np.sin(t*(7+h))) * gain/(h**0.75)
    raw_noise = rng.uniform(-1.0, 1.0, n).astype(np.float32)
    smooth = np.convolve(raw_noise, np.ones(19, dtype=np.float32)/19.0, mode="same")
    rough = raw_noise - smooth*0.6
    throat = smooth*(0.5 + 0.5*np.sin(phase*0.5))
    breath_noise = rng.uniform(-1.0,1.0,n).astype(np.float32)*breath*(0.25+0.75*np.sin(phase*0.21)**2)
    pulse_env = 0.67 + 0.33*(0.5+0.5*np.sin(2*np.pi*pulse*t+np.sin(t*4.7)))
    env = np.minimum(1.0,t/0.05)*np.minimum(1.0,np.maximum(0.0,(duration-t)/0.4))
    sound = (0.28*resonant + 0.45*throat + 0.62*rough*rasp + breath_noise)*env*pulse_env
    return np.tanh(sound*2.5)*0.84

def radio(seed):
    rng=np.random.default_rng(800+seed)
    signal=voice(3.25,seed+3000,72,20,(260,570,980),0.82,0.55,1.05)
    n=len(signal); t=np.arange(n,dtype=np.float32)/RATE
    static=rng.uniform(-1,1,n).astype(np.float32)
    smooth=np.convolve(static,np.ones(31,dtype=np.float32)/31.0,mode="same")
    gate=np.where((np.floor(t*6+seed).astype(np.int32)%9)==2,0.17,1.0)
    gate=np.where((np.floor(t*6+seed).astype(np.int32)%9)==6,0.17,gate)
    crackle=np.zeros(n,dtype=np.float32)
    indices=rng.choice(n,size=max(1,int(n*0.0028)),replace=False)
    crackle[indices]=rng.uniform(-0.6,0.6,len(indices))
    hiss=rng.uniform(-1,1,n).astype(np.float32)*0.12
    return np.tanh((signal*0.78+smooth*0.32+crackle+hiss)*gate*2.1)*0.73

SPECS={
 "colgante_ambient":(2.15,190,105,(520,1100,2050,2850),.95,.62,2.8,False),
 "colgante_chase":(1.9,245,140,(540,1180,2250,3100),1.0,.62,3.5,False),
 "colgante_spawn":(2.8,145,95,(470,940,1800),.88,.55,2.0,True),
 "colgante_hurt":(.9,285,170,(650,1400,2600),1.0,.65,4.0,True),
 "colgante_latch":(.85,210,110,(500,1150,2150),1.0,.72,3.0,False),
 "colgante_on_player":(1.7,175,130,(470,1050,2050,2900),1.0,.75,3.1,False),
 "colgante_release":(1.35,165,100,(440,920,1750),.95,.6,2.4,True),
 "colgante_death":(2.5,125,75,(380,800,1450),.9,.7,1.4,True),
 "penitente_ambient":(3.2,58,24,(165,310,680,1180),.86,.48,1.05,False),
 "penitente_roar":(3.8,49,32,(150,290,630,1050),.92,.55,.9,False),
 "penitente_spawn":(4.4,44,27,(140,280,560,980),.95,.65,.72,True),
 "penitente_attack":(.85,83,35,(190,380,760),.95,.5,1.6,True),
 "penitente_hurt":(1.35,67,27,(170,340,690),.9,.6,1.0,True),
 "penitente_death":(4.2,43,25,(135,270,520,920),.9,.7,.7,True),
 "corrupted_animal_screech":(2.1,315,240,(680,1320,2450,3300),1.0,.75,4.0,False)
}
COUNTS={
 "colgante_spawn":2,"colgante_chase":2,"colgante_hurt":2,"colgante_latch":2,
 "colgante_on_player":2,"colgante_release":2,"colgante_death":2,"colgante_ambient":3,
 "penitente_spawn":1,"penitente_roar":2,"penitente_attack":2,"penitente_hurt":2,
 "penitente_death":2,"penitente_ambient":3,"corrupted_animal_screech":2,"corrupted_animal_radio":2
}
def make(name,variant):
    seed=sum((i+1)*ord(c) for i,c in enumerate(name))+variant*137
    if name=="corrupted_animal_radio": return radio(variant)
    duration,base,sweep,formants,rasp,breath,pulse,falling=SPECS[name]
    return voice(duration,seed,base+(variant-1)*13,sweep,formants,rasp,breath,pulse,falling)
def save(name,variant,samples):
    target=ROOT/name/f"{variant:02d}.ogg"; target.parent.mkdir(parents=True,exist_ok=True)
    wav=Path("/tmp")/f"colgantes_{name}_{variant:02d}.wav"
    pcm=(np.clip(samples,-1.0,1.0)*32767).astype("<i2")
    with wave.open(str(wav),"wb") as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(RATE); f.writeframes(pcm.tobytes())
    subprocess.run(["ffmpeg","-y","-loglevel","error","-i",str(wav),"-c:a","libvorbis","-q:a","5",str(target)],check=True)
    wav.unlink(missing_ok=True)
for name,count in COUNTS.items():
    for variant in range(1,count+1): save(name,variant,make(name,variant))
print("Generated fast vectorized original creature horror voices.")
