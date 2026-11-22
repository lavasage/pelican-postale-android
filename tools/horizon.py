"""Remove the three printed skies so the game's device-time sky shows through."""
import sys
from pathlib import Path
import numpy as np
from PIL import Image,ImageFilter
from print_atelier import RES

sheet=Image.open(sys.argv[1]).convert("RGB")
atlas=Image.new("RGBA",(sheet.width,294*3))
for region,(top,end) in enumerate([(1,294),(296,588),(591,886)]):
    land=sheet.crop((0,top,sheet.width,end)).resize((sheet.width,294))
    rgb=np.asarray(land,dtype=float)
    sky=np.median(rgb[1:15,450:600],axis=(0,1))
    delta=np.max(np.abs(rgb-sky),axis=2)
    solid=delta>34
    if region==0:
        # These printed clouds and sun are replaced by the live celestial clock.
        for l,t,r,b in [(540,48,801,88),(1178,0,1415,151),(1650,53,1760,92)]:solid[t:b,l:r]=False
    solid[:-3]&=solid[1:-2]&solid[2:-1]&solid[3:]
    first=np.argmax(solid,axis=0)
    mask=(np.arange(294)[:,None]>=first[None,:]).astype("uint8")*255
    land.putalpha(Image.fromarray(mask).filter(ImageFilter.GaussianBlur(.65)))
    atlas.paste(land,(0,294*region))
atlas.save(RES/"horizons.webp",quality=94,method=5)
