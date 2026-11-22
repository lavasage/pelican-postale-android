from functools import lru_cache
from pathlib import Path
import json
import math
import random
import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app/src/main/res/drawable-nodpi"
ASSETS = ROOT / "app/src/main/assets"
ASSETS.mkdir(parents=True, exist_ok=True)
FONTS = Path("C:/Windows/Fonts")
PAPER, INK, RED, GOLD = "#f2e7cf", "#233f42", "#a13e2c", "#eaba66"
HAIR, MUTE = "#b6a889", "#5c655d"
FACES = {"cn":"STZHONGS.TTF","body":"msyh.ttc","italic":"BOOKOSI.TTF","eng":"BOOKOSB.TTF","mono":"courbd.ttf"}

@lru_cache(maxsize=100)
def face(name, size):
    return ImageFont.truetype(str(FONTS / FACES[name]), size)

def lettering(draw, xy, words, size, style="body", ink=INK, anchor="lm"):
    draw.text(xy, words, font=face(style,size), fill=ink, anchor=anchor, stroke_width=0)

def substrate(width,height):
    rng=np.random.default_rng(1987)
    coarse=Image.fromarray(rng.integers(98,154,(max(4,height//38),max(4,width//38)),dtype=np.uint8)).resize((width,height),Image.Resampling.BICUBIC)
    pulp=(np.asarray(coarse).astype(float)-126)*.24+rng.normal(0,2.6,(height,width))
    image=Image.fromarray(np.clip(np.array([243,233,211])+pulp[:,:,None],0,255).astype(np.uint8))
    draw=ImageDraw.Draw(image);randomizer=random.Random(57)
    for index in range(width*height//480):
        left=randomizer.randrange(width);top=randomizer.randrange(height)
        draw.line((left,top,left+randomizer.randrange(1,4),top+randomizer.randrange(2)),fill=randomizer.choice(["#d9cdb3","#dfd1b5","#f8f0df"]))
    return image

def seal(draw,cx,cy,radius,code):
    for inset,weight in [(0,3),(5,1),(10,1)]:
        draw.ellipse((cx-radius+inset,cy-radius+inset,cx+radius-inset,cy+radius-inset),outline=RED,width=weight)
    lettering(draw,(cx,cy-radius*.46),"POSTES",round(radius*.23),"mono",RED,"mm")
    lettering(draw,(cx,cy+1),code,round(radius*.64),"eng",RED,"mm")
    lettering(draw,(cx,cy+radius*.49),"MARITIMES",round(radius*.16),"mono",RED,"mm")

def icon(draw,kind,cx,cy,scale,ink):
    def path(points,width=3):
        draw.line([(cx+xx*scale,cy+yy*scale) for xx,yy in points],fill=ink,width=max(1,round(width*scale)),joint="curve")
    def ring(xx,yy,radius):
        draw.ellipse((cx+(xx-radius)*scale,cy+(yy-radius)*scale,cx+(xx+radius)*scale,cy+(yy+radius)*scale),outline=ink,width=max(1,round(2*scale)))
    if kind=="bird":
        path([(-30,-8),(-16,-4),(-4,4),(2,0),(9,-4),(17,-7),(31,-8),(19,-2),(10,4),(3,10),(-4,11),(-12,5),(-25,1),(-30,-8)])
    elif kind=="sound":
        path([(-24,0),(-16,0),(-7,-8),(-7,9),(-16,3),(-24,3),(-24,0)])
        for move in (0,8,16):path([(move-1,-10-move*.25),(move+4,-6),(move+6,0),(move+4,6),(move-1,10+move*.25)],2)
    elif kind=="bike":
        ring(-19,8,12);ring(20,8,12);path([(-19,8),(-8,-11),(0,8),(-19,8),(-7,-10),(15,-11),(0,8)]);path([(20,8),(13,-18),(22,-19)]);path([(-12,-14),(-3,-14)])
    elif kind=="shop":
        path([(-20,-6),(-16,-18),(16,-18),(21,-6),(-20,-6)])
        for x in (-15,-5,5,15):path([(x,-15),(x+2,-7)],2)
        path([(-17,-5),(-17,16),(18,16),(18,-5)]);path([(-10,16),(-10,4),(0,4),(0,16)])
        path([(5,2),(13,2),(13,8),(5,8),(5,2)],2)
    elif kind=="journal":
        path([(-20,-14),(12,-17),(20,-12),(20,15),(-12,19),(-20,15),(-20,-14),(-12,-10),(20,-12)]);path([(-12,-10),(-12,18)])
        for start in (-5,1,7):path([(-6,start),(12,start-2)],1)
    elif kind=="map":
        path([(-23,-10),(-8,-15),(8,-9),(22,-15),(22,12),(8,17),(-8,11),(-23,17),(-23,-10)]);path([(-8,-15),(-8,11)],1);path([(8,-9),(8,17)],1)
    else:
        path([(-23,-12),(23,-12),(23,14),(-23,14),(-23,-12),(0,4),(23,-12)]);path([(-23,14),(-5,0)],1);path([(23,14),(5,0)],1)

def stamp(kind,label,tint,rotation):
    width,height=145,126
    tile=Image.new("RGBA",(width,height),(0,0,0,0));draw=ImageDraw.Draw(tile)
    draw.rectangle((4,4,width-5,height-5),fill="#f9efd7",outline="#c2ad8d",width=2)
    for left in range(8,width-4,10):
        for top in (3,height-4):draw.ellipse((left-3,top-3,left+3,top+3),fill=(0,0,0,0))
    for top in range(8,height-4,10):
        for left in (3,width-4):draw.ellipse((left-3,top-3,left+3,top+3),fill=(0,0,0,0))
    draw.rectangle((12,12,width-13,height-13),fill=tint)
    for inset in (16,19):draw.rectangle((inset,inset,width-inset-1,height-inset-1),outline="#ddd2ae",width=1)
    lettering(draw,(23,28),"POSTES",12,"mono",PAPER);lettering(draw,(width-22,28),"07",14,"eng",PAPER,"rm")
    for index in range(7):
        top=46+index*4;draw.line((22,top,35-index,top),fill="#c6b690");draw.line((width-35+index,top,width-23,top),fill="#c6b690")
    icon(draw,kind,72,55,1.07,PAPER)
    lettering(draw,(width//2,88),label,21,"cn",PAPER,"mm")
    return tile.rotate(rotation,Image.Resampling.BICUBIC,expand=True)

RECTS={"scene":[42,154,706,541],"depart":[771,481,1153,599],"map":[762,208,1158,305],"journal":[756,312,889,458],"garage":[890,312,1024,458],"shop":[1025,312,1165,458],"gull":[845,34,997,188],"settings":[1007,34,1159,188]}
def cover():
    image=substrate(1200,664);draw=ImageDraw.Draw(image)
    draw.rectangle((9,9,1190,654),outline=HAIR,width=1)
    for xx in range(17,1190,36):
        for yy in (13,643):
            draw.polygon([(xx,yy+6),(xx+9,yy+6),(xx+14,yy),(xx+5,yy)],fill=RED if xx%72==17 else INK)
    draw.line((736,43,736,625),fill=HAIR,width=2);draw.line((740,43,740,625),fill="#e3d7bb")
    lettering(draw,(39,78),"鹈鹕骑行记",63,"cn")
    lettering(draw,(43,126),"Le petit tour de Pélican",29,"italic",RED)
    lettering(draw,(701,112),"CARTE POSTALE",19,"mono",MUTE,"rm")
    lettering(draw,(701,135),"COLL. 1987   /   N° 07",13,"mono",MUTE,"rm")
    draw.rectangle((37,149,711,546),outline=INK,width=2)
    draw.rectangle((40,152,708,543),outline=HAIR)
    draw.line((42,605,706,605),fill=HAIR)
    lettering(draw,(42,622),"SARDINE POSTALE",13,"mono",MUTE)
    lettering(draw,(706,622),"IMPRIMÉ SUR LA CÔTE  •  SÉRIE DES OISEAUX",12,"mono",MUTE,"rm")
    for kind,name,color,rot,xx in [("bird","小鸥","#4a7269",5,846),("sound","调音","#a05b39",-5,1006)]:
        tile=stamp(kind,name,color,rot);image.paste(tile,(xx,45),tile)
    for row in range(3):
        points=[(758+index,102+row*5+round(3*math.sin(index/14))) for index in range(125)]
        draw.line(points,fill="#8f7c63",width=1)
    seal(draw,800,85,32,"07")
    lettering(draw,(771,220),"DESTINATAIRE   /   投递地址",16,"body",MUTE)
    draw.line((771,291,1149,291),fill=INK,width=2)
    lettering(draw,(1147,270),"选邮路  ›",20,"body",RED,"rm")
    for left,kind,title,sub,tint in [(762,"journal","旅行手账","CARNET","#4d7467"),(899,"bike","自行车铺","ATELIER","#926340"),(1036,"shop","邮差商店","MARCHÉ","#996050")]:
        draw.line((left,325,left+117,325),fill=HAIR);draw.line((left,445,left+117,445),fill=HAIR)
        draw.ellipse((left+36,334,left+82,380),fill=tint)
        icon(draw,kind,left+59,357,.63,PAPER)
        lettering(draw,(left+59,402),title,24,"cn",INK,"mm");lettering(draw,(left+59,428),sub,13,"mono",MUTE,"mm")
    block=Image.new("RGBA",(370,98));mark=ImageDraw.Draw(block)
    mark.rounded_rectangle((2,2,366,93),radius=3,fill=RED);mark.rectangle((9,9,359,85),outline="#e7c7a4",width=2)
    icon(mark,"mail",47,47,.92,PAPER);mark.line((86,18,86,76),fill="#d59778")
    lettering(mark,(106,40),"盖戳启程",34,"cn",PAPER);lettering(mark,(109,69),"PAR EXPRESS",15,"mono",PAPER)
    lettering(mark,(334,49),"›",44,"eng",PAPER,"rm")
    block=block.rotate(2,Image.Resampling.BICUBIC,expand=True);image.paste(block,(776,482),block)
    lettering(draw,(960,617),"BUREAU MARITIME    ·    FACTEUR 07",15,"mono",MUTE,"mm")
    image.save(RES/"cover_plate.webp",quality=92,method=5)
    (ASSETS/"cover_layout.json").write_text(json.dumps(RECTS),encoding="utf-8")

def gull_leaf():
    image=substrate(600,590);draw=ImageDraw.Draw(image)
    draw.rectangle((24,24,576,566),outline=HAIR,width=2)
    lettering(draw,(48,58),"海岸鸟类观察志",28,"cn")
    lettering(draw,(548,58),"PL. 07",21,"mono",RED,"rm")
    draw.line((47,89,553,89),fill=HAIR)
    draw.ellipse((85,131,435,443),fill="#e8d9b7")
    for index in range(10):
        top=362+index*5
        draw.line([(80+step,top+math.sin(step/29+index)*3) for step in range(360)],fill="#c4b99b")
    draw.polygon([(119,326),(160,274),(239,231),(291,236),(338,263),(336,307),(296,335),(211,352)],fill="#697a73",outline=INK,width=3)
    draw.polygon([(202,306),(157,310),(92,291),(135,330),(85,324),(144,351),(200,345)],fill="#5a6864",outline=INK,width=2)
    draw.ellipse((157,247,373,356),fill="#f6efd9",outline=INK,width=3)
    draw.polygon([(310,293),(328,243),(346,207),(370,193),(403,200),(413,222),(402,244),(375,264),(362,304)],fill="#f6efd9")
    draw.ellipse((341,189,416,251),fill="#f6efd9",outline=INK,width=3)
    draw.polygon([(399,219),(458,231),(400,239)],fill="#dda34e",outline=INK,width=2)
    draw.ellipse((385,208,393,216),fill=INK)
    draw.polygon([(321,276),(286,262),(249,263),(196,286),(134,320),(187,313),(169,327),(220,314),(203,326),(272,310)],fill="#9ba9a1",outline=INK,width=2)
    for offset in range(5):draw.line((285-offset*8,278+offset*3,200-offset*8,308+offset*3),fill="#718479",width=2)
    draw.polygon([(326,254),(365,261),(361,274),(321,267)],fill=RED)
    draw.polygon([(328,266),(304,285),(301,275),(286,278),(317,260)],fill=RED)
    for left in (238,273):
        draw.line((left,350,left+3,379,left-11,387),fill="#9c613d",width=4);draw.line((left+3,379,left+16,384),fill="#9c613d",width=4)
    draw.line((414,203,448,169,527,169),fill=MUTE);lettering(draw,(526,153),"领航员",18,"cn",MUTE,"rm")
    lettering(draw,(300,455),"Le compagnon",44,"italic",INK,"mm")
    draw.line((95,495,505,495),fill=HAIR);lettering(draw,(300,530),"LARIDAE   ·   SARDINE POSTALE",17,"mono",MUTE,"mm")
    image.save(RES/"folio_gull.webp",quality=91,method=5)

def pages():
    for name,kind,title,tint in [("map","map","Atlas des routes","#496f69"),("garage","bike","L’atelier","#8d5039"),("journal","journal","Carnet de route","#4f6556"),("gull","bird","L’observateur","#62777c"),("settings","sound","Les fréquences","#65697d"),("pause","mail","En escale","#826446")]:
        image=substrate(600,590);draw=ImageDraw.Draw(image)
        draw.rectangle((24,24,576,566),outline=HAIR,width=2)
        lettering(draw,(48,57),"BUREAU MARITIME",19,"mono",MUTE);lettering(draw,(551,57),"N° 07",19,"mono",MUTE,"rm")
        draw.line((47,81,552,81),fill=HAIR)
        tile=stamp(kind,{"map":"邮路","garage":"车房","journal":"手账","gull":"搭档","settings":"声场","pause":"歇脚"}[name],tint,5).resize((277,245),Image.Resampling.LANCZOS);image.paste(tile,(147,115),tile)
        for row in range(4):
            draw.line([(349+index,300+row*9+6*math.sin(index/22)) for index in range(160)],fill=MUTE,width=2)
        seal(draw,414,314,45,"07")
        lettering(draw,(300,433),title,46,"italic",INK,"mm");draw.line((112,486,488,486),fill=HAIR)
        lettering(draw,(300,515),"SARDINE POSTALE  /  ARCHIVES",17,"mono",MUTE,"mm")
        image.save(RES/("folio_"+name+".webp"),quality=89,method=5)

if __name__=="__main__":
    cover()
    pages()
    gull_leaf()
