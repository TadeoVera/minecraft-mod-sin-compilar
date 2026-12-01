#!/usr/bin/env python3
"""Build UV-matched organic mutation overlays from Minecraft 1.20.1 animal skins."""
from io import BytesIO
from pathlib import Path
from urllib.request import Request, urlopen
import math, random, sys
from concurrent.futures import ThreadPoolExecutor
from PIL import Image, ImageDraw, ImageChops
BASE="https://raw.githubusercontent.com/InventivetalentDev/minecraft-assets/1.20.1/assets/minecraft/textures/entity/"
OUT=Path(sys.argv[1])/"assets/colgantes/textures/entity/mutated_animals"
SOURCES={
 "cow":"cow/cow.png","mooshroom":"cow/red_mooshroom.png","pig":"pig/pig.png",
 "chicken":"chicken.png","sheep":"sheep/sheep.png","wolf":"wolf/wolf.png",
 "cat":"cat/tabby.png","ocelot":"cat/ocelot.png","rabbit":"rabbit/brown.png",
 "fox":"fox/fox.png","goat":"goat/goat.png","polar_bear":"bear/polarbear.png",
 "panda":"panda/panda.png","donkey":"horse/donkey.png","mule":"horse/mule.png",
 "llama":"llama/creamy.png","horse":"horse/horse_brown.png",
 "parrot":"parrot/parrot_red_blue.png","turtle":"turtle/big_sea_turtle.png",
 "bee":"bee/bee.png","axolotl":"axolotl/axolotl_wild.png",
 "frog":"frog/temperate_frog.png","camel":"camel/camel.png"
}
def download(path):
    request=Request(BASE+path,headers={"User-Agent":"LosColgantes-TextureBuilder/1.6.2"})
    with urlopen(request,timeout=45) as response:
        return Image.open(BytesIO(response.read())).convert("RGBA")
def mutate(source,seed):
    rng=random.Random(seed); w,h=source.size; scale=max(1.0,w/64.0)
    mask=source.getchannel("A"); mask_px=mask.load()
    out=Image.new("RGBA",source.size,(0,0,0,0)); pixels=out.load()
    # Subtle smoke-darkening over the original coat without replacing its colors.
    for y in range(h):
        for x in range(w):
            if not mask_px[x,y]: continue
            roll=rng.random()
            if roll<.26: pixels[x,y]=(18,6,12,rng.randint(26,58))
            elif roll<.35: pixels[x,y]=(78,18,28,rng.randint(22,50))
    draw=ImageDraw.Draw(out,"RGBA")
    # Necrotic bruises and blistered tissue patches.
    for _ in range(int(w*h/85)):
        x=rng.randrange(w); y=rng.randrange(h)
        if not mask_px[x,y]: continue
        rx=rng.uniform(1.0,4.5)*scale; ry=rx*rng.uniform(.42,1.15)
        color=rng.choice([(12,4,9,155),(43,7,16,142),(96,19,29,130),(130,69,66,115),(163,111,103,88)])
        draw.ellipse((x-rx,y-ry,x+rx,y+ry),fill=color)
        if rng.random()<.62:
            draw.ellipse((x-rx*.32,y-ry*.32,x+rx*.32,y+ry*.32),fill=(5,2,6,rng.randint(120,210)))
    # Jagged capillaries and branching black-red fissures.
    for _ in range(max(8,w//3)):
        x=rng.randrange(w); y=rng.randrange(h)
        if not mask_px[x,y]: continue
        angle=rng.random()*math.tau; px,py=x,y; points=[(px,py)]
        for i in range(rng.randint(4,12)):
            angle+=rng.uniform(-.9,.9); d=rng.uniform(.65,1.8)*scale
            px+=math.cos(angle)*d; py+=math.sin(angle)*d
            ix,iy=round(px),round(py)
            if ix<0 or iy<0 or ix>=w or iy>=h or not mask_px[ix,iy]: break
            points.append((px,py))
        if len(points)>2:
            draw.line(points,fill=(21,3,10,rng.randint(150,225)),width=max(1,int(scale)))
            if rng.random()<.6:
                cx,cy=points[len(points)//2]
                draw.line([(cx,cy),(cx+rng.uniform(-3,3)*scale,cy+rng.uniform(-4,4)*scale)],
                          fill=(145,29,43,155),width=1)
    # Small pits, like scarred or diseased hide.
    for _ in range(int(w*h/24)):
        x=rng.randrange(w); y=rng.randrange(h)
        if mask_px[x,y] and rng.random()<.28:
            draw.point((x,y),fill=(3,2,5,rng.randint(140,240)))
    out.putalpha(ImageChops.multiply(out.getchannel("A"),mask))
    return out
OUT.mkdir(parents=True,exist_ok=True)
def load_one(item):
    species,path=item
    return species,download(path)
# Download image files concurrently to avoid serial network delays.
with ThreadPoolExecutor(max_workers=8) as pool:
    loaded=list(pool.map(load_one,SOURCES.items()))
for species,image in loaded:
    texture=mutate(image,sum((i+1)*ord(c) for i,c in enumerate(species)))
    texture.save(OUT/(species+'.png'),optimize=True)
    print(f'{species}: {image.width}x{image.height}')
print('Generated',len(SOURCES),'UV-matched species mutation overlays.')
