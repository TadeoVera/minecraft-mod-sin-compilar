#!/usr/bin/env python3
"""Original, procedural organic horror voices for Los Colgantes and the Penitente."""
import math, random, struct, subprocess, sys, wave
from pathlib import Path
RATE = 24000
ROOT = Path(sys.argv[1]) / "assets/colgantes/sounds"

def noise(rng, n, smoothing):
    data=[]; state=0.0
    for _ in range(n):
        state += (rng.uniform(-1,1)-state)*smoothing
        data.append(state)
    return data

def voice(duration, seed, base, sweep, formants, rasp, breath, pulse, falling=False):
    rng=random.Random(seed); n=int(RATE*duration)
    low=noise(rng,n,0.025); rough=noise(rng,n,0.19)
    phase=0.0; wobble_rate=rng.uniform(0.45,1.4); samples=[]
    for i in range(n):
        t=i/RATE
        wobble=.10*math.sin(2*math.pi*wobble_rate*t)+.035*math.sin(2*math.pi*5.1*t)
        f0=max(35,base+sweep*math.sin(2*math.pi*.24*t)+base*wobble)
        if falling: f0-=sweep*.75*t/duration
        phase+=2*math.pi*f0/RATE
        env=min(1,t/.05)*min(1,(duration-t)/.4)
        pulse_env=.67+.33*(.5+.5*math.sin(2*math.pi*pulse*t+math.sin(t*4.7)))
        resonant=0.0
        for h in range(1,11):
            hz=f0*h
            gain=sum(math.exp(-((hz-f)/(f*.43))**2) for f in formants)
            resonant+=math.sin(phase*h+.03*math.sin(t*(7+h)))*gain/(h**.75)
        throat=low[i]*(.5+.5*math.sin(phase*.5))
        friction=(rough[i]-low[i]*.6)*rasp
        breath_noise=rng.uniform(-1,1)*breath*(.25+.75*math.sin(phase*.21)**2)
        raw=(.28*resonant+.45*throat+.62*friction+breath_noise+.13*math.sin(phase*.5))*env*pulse_env
        samples.append(math.tanh(raw*2.5)*.84)
    return samples

def radio(seed):
    rng=random.Random(800+seed)
    samples=voice(3.25,seed+3000,72,20,(260,570,980),.82,.55,1.05)
    static=noise(rng,len(samples),.20)
    for i,v in enumerate(samples):
        t=i/RATE
        gate=.17 if int(t*6+seed)%9 in (2,6) else 1.0
        crackle=rng.uniform(-1,1)*.6 if rng.random()<.0028 else 0.0
        hiss=rng.uniform(-1,1)*.12
        samples[i]=math.tanh((v*.78+static[i]*.32+crackle+hiss)*gate*2.1)*.73
    return samples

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
def make(name, variant):
    seed=sum((i+1)*ord(c) for i,c in enumerate(name))+variant*137
    if name=="corrupted_animal_radio": return radio(variant)
    duration,base,sweep,formants,rasp,breath,pulse,falling=SPECS[name]
    return voice(duration,seed,base+(variant-1)*13,sweep,formants,rasp,breath,pulse,falling)
def save(name,variant,samples):
    target=ROOT/name/f"{variant:02d}.ogg"; target.parent.mkdir(parents=True,exist_ok=True)
    wav=Path("/tmp")/f"colgantes_{name}_{variant:02d}.wav"
    with wave.open(str(wav),"wb") as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(RATE)
        f.writeframes(b"".join(struct.pack("<h",int(max(-1,min(1,x))*32767)) for x in samples))
    subprocess.run(["ffmpeg","-y","-loglevel","error","-i",str(wav),"-c:a","libvorbis","-q:a","5",str(target)],check=True)
    wav.unlink(missing_ok=True)
for name,count in COUNTS.items():
    for variant in range(1,count+1): save(name,variant,make(name,variant))
print("Generated organic creature voices and distant radio interference.")
