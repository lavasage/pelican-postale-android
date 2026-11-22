"""Typeset the die-cut ticket, tabletop radio and folded airmail envelope."""
from PIL import Image, ImageDraw, ImageFilter
from print_atelier import RES, substrate, lettering, INK, RED, PAPER, seal

ui=Image.new("RGBA",(2000,1000))
def mount(tile,x,y,angle):
    tile=tile.rotate(angle,Image.Resampling.BICUBIC,expand=True)
    shade=Image.new("RGBA",tile.size,(57,43,32,0))
    shade.putalpha(tile.getchannel("A").filter(ImageFilter.GaussianBlur(4)).point(lambda v:v*2//5))
    ui.alpha_composite(shade,(x+6,y+10));ui.alpha_composite(tile,(x,y))

t=Image.new("RGBA",(668,226));d=ImageDraw.Draw(t)
d.rounded_rectangle((2,2,665,223),10,fill="#a13e2e",outline="#7a382a",width=3)
d.rectangle((15,14,650,210),outline="#f1cb91",width=2)
for x in (0,667):d.ellipse((x-13,97,x+13,124),fill=(0,0,0,0))
for y in range(12,213,13):d.line((509,y,509,y+6),fill="#eed2ad",width=2)
lettering(d,(37,49),"BILLET DE REPRISE",22,"mono",PAPER)
lettering(d,(34,122),"继续骑行",63,"cn",PAPER)
lettering(d,(39,180),"LE PETIT TOUR DE PÉLICAN",18,"mono","#efd5a5")
d.ellipse((543,60,626,144),outline=PAPER,width=3)
d.polygon([(570,79),(570,127),(604,103)],fill=PAPER)
lettering(d,(585,177),"N° 07",22,"mono",PAPER,"mm")
mount(t,1275,302,2)

r=Image.new("RGBA",(298,223));d=ImageDraw.Draw(r)
d.line((40,81,217,4),fill=INK,width=5);d.ellipse((213,0,221,8),fill=INK)
d.rounded_rectangle((73,45,223,100),17,outline=INK,width=9)
d.rounded_rectangle((7,78,291,214),20,fill="#325f5b",outline=INK,width=5)
d.rounded_rectangle((17,88,280,199),14,outline="#9fb297",width=2)
d.rounded_rectangle((29,103,171,180),8,fill="#d8bb8b",outline=INK,width=3)
for y in range(110,177,7):
    for x in range(36+(y%2)*3,166,7):d.ellipse((x,y,x+2,y+2),fill="#6a6754")
d.rectangle((187,106,263,132),fill="#ebdbb9",outline=INK,width=2)
for x in range(193,260,9):d.line((x,110,x,119+(x%3)),fill=INK)
d.line((229,108,229,131),fill=RED,width=3)
for x in (206,244):
    d.ellipse((x-12,148,x+12,172),fill="#d5aa65",outline=INK,width=3);d.line((x,151,x+5,157),fill=INK,width=2)
mount(r,1269,542,-3)

e=Image.new("RGBA",(294,180));d=ImageDraw.Draw(e)
d.rectangle((1,1,292,178),fill="#f7eace",outline="#a88963",width=3)
for x in range(4,285,26):
    for y in (5,163):d.polygon([(x,y+9),(x+8,y+9),(x+16,y),(x+8,y)],fill=RED if x%52==4 else INK)
d.line([(4,7),(148,103),(289,8)],fill="#b69b73",width=3);d.line([(4,165),(100,88)],fill="#b69b73",width=2)
d.line([(290,163),(194,88)],fill="#b69b73",width=2);d.ellipse((127,81,165,117),fill=RED,outline="#883e30",width=2)
d.ellipse((133,87,159,111),outline="#e99f75",width=2)
mount(e,1610,598,6)

d=ImageDraw.Draw(ui)
lettering(d,(1290,141),"路边邮亭",78,"cn",INK)
lettering(d,(1293,225),"Halte du facteur",39,"italic",RED)
d.line((1294,265,1910,265),fill="#ab8763",width=2)
for cx,label in [(1428,"声音与操作"),(1752,"寄出明信片")]:
    d.rounded_rectangle((cx-119,799,cx+119,870),10,fill="#fff0d5",outline="#ad8561",width=2)
    lettering(d,(cx,834),label,35,"cn",INK,"mm")
ui.save(RES/"pause_objects.webp",lossless=True)
