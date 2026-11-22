import subprocess
import sys
from pathlib import Path
from PIL import Image, ImageDraw

root=Path(__file__).resolve().parents[2]
dest=root/"build/qa/edition13"
dest.mkdir(exist_ok=True,parents=True)
adb=["adb","-s",sys.argv[1],"pull"]
names="cover bikes parts fitting crouch glide muffs picnic supply vest-standing vest-crouch journal album postcard gull mixer map ride ride-crouch fever pause pause-mixer result cover-tablet".split()
for i,name in enumerate(names):
    path=dest/(name+".png")
    subprocess.run(adb+["/sdcard/Android/data/fr.postale.pelican.proofkit/files/"+path.name,str(path)],check=True,stdout=subprocess.DEVNULL)
    with Image.open(path) as img:
        assert img.size==((1920,1200) if name=="cover-tablet" else (2800,1260))
        if i%6==0:board=Image.new("RGB",(1200,3*300),"#efe4cd")
        img.thumbnail((596,267),Image.Resampling.LANCZOS)
        x=(i%2)*600;y=(i%6//2)*300
        board.paste(img,(x,y));ImageDraw.Draw(board).text((x+8,y+270),name,fill="#244d54")
        if i%6==5:board.save(dest/f"proof-{i//6}.jpg",quality=90)
print("PASS: 24 Android screen renders and four local inspection sheets")
