from pathlib import Path
import math
from PIL import Image, ImageDraw, ImageFilter, ImageFont
import numpy as np

OUT=Path(__file__).resolve().parents[1]/"app/src/main/res/drawable-nodpi"
INK="#253f42";CREAM="#fff3d5";BLUE="#33747b";GOLD="#e5ad49";RED="#b5543a";GREEN="#69936a"
sheet=Image.new("RGBA",(256*4,192*6))
for index in range(22):
    tile=Image.new("RGBA",(256,192));draw=ImageDraw.Draw(tile)
    def poly(points,color):
        draw.polygon(points,fill=color);draw.line(points+[points[0]],fill=INK,width=4,joint="curve")
    def oval(bounds,color):draw.ellipse(bounds,fill=color,outline=INK,width=4)
    if index==0:
        body=[(83,28),(106,23),(116,37),(138,37),(149,23),(172,29),(168,58),(180,80),(171,158),(81,158),(73,80),(86,58)]
        poly(body,CREAM);mask=Image.new("1",tile.size);ImageDraw.Draw(mask).polygon(body,fill=1)
        stripes=Image.new("RGBA",tile.size);brush=ImageDraw.Draw(stripes)
        for top in (69,89,109,129,149):brush.rectangle((70,top,185,top+8),fill=BLUE)
        tile.alpha_composite(Image.composite(stripes,Image.new("RGBA",tile.size),mask));draw.line(body+[body[0]],fill=INK,width=4)
        draw.line([(106,23),(113,46),(139,46),(149,23)],fill=RED,width=5)
    elif index==1:
        poly([(64,66),(115,32),(153,37),(193,78),(168,102),(192,149),(162,144),(146,160),(130,111),(90,126)],RED)
        for off in (0,14,28):draw.line([(88+off,78),(124+off,100),(159+off,77)],fill=GOLD,width=3)
        oval((133,78,150,94),GOLD)
    elif index==2:
        draw.arc((26,56,225,146),170,354,fill=INK,width=13)
        draw.line((108,94,148,91),fill=INK,width=12)
        for left in (43,137):
            oval((left,58,left+72,126),GOLD);oval((left+8,66,left+63,117),"#ae733e")
            draw.line((left+16,94,left+38,74),fill=CREAM,width=5)
    elif index==3:
        draw.line((90,162,70,32),fill=INK,width=7);oval((64,24,76,36),GOLD)
        poly([(72,35),(179,50),(145,69),(188,93),(77,79)],BLUE)
        draw.line([(80,51),(125,58),(115,68),(85,66)],fill=CREAM,width=4)
    elif index==4:
        for ang in range(0,360,60):
            cx=128+32*math.cos(math.radians(ang));cy=82+29*math.sin(math.radians(ang))
            oval((cx-22,cy-21,cx+22,cy+21),GOLD)
        oval((108,63,148,103),RED);draw.line((128,120,125,160),fill=GREEN,width=6)
        poly([(127,146),(143,119),(170,117),(154,142)],GREEN)
    elif index==5:
        for yy,color in [(124,CREAM),(115,GOLD),(105,GREEN),(96,RED),(86,"#dfaa73")]:
            poly([(40,yy),(145,yy-50),(214,yy+2),(97,yy+32)],color)
        for xx,yy in [(102,83),(134,70),(143,91),(165,80),(88,92)]:draw.ellipse((xx,yy,xx+7,yy+3),fill="#a57143")
        draw.line((131,69,144,27),fill=INK,width=3)
        for x,y in [(58,124),(70,127),(112,133),(165,114),(152,118)]:draw.line((x,y,x+8,y-3),fill="#cb9361",width=2)
        for x,y in [(109,77),(122,70),(127,89),(100,92),(117,83)]:draw.arc((x,y,x+9,y+4),0,180,fill=CREAM,width=2)
        poly([(140,42),(145,22),(164,30),(143,35)],BLUE)
    elif index==6:
        poly([(85,56),(172,56),(156,159),(100,159)],"#d7e4c3")
        poly([(91,82),(167,80),(154,153),(101,153)],"#e9c868")
        draw.line((130,130,147,26,168,19),fill=RED,width=5)
        oval((60,39,104,81),GOLD);draw.arc((65,44,98,75),38,292,fill=CREAM,width=3)
        for xx,yy in [(118,87),(145,101),(124,121)]:draw.rectangle((xx,yy,xx+11,yy+10),outline=CREAM,width=3)
        draw.line((101,87,112,145),fill=CREAM,width=3)
        for angle in range(0,360,45):
            rad=math.radians(angle);draw.line((82,60,82+16*math.cos(rad),60+15*math.sin(rad)),fill=CREAM,width=2)
        poly([(149,70),(158,48),(179,43),(169,62)],GREEN)
    elif index==7:
        oval((57,27,196,166),INK);oval((66,36,187,157),None)
        draw.ellipse((68,38,185,155),fill="#d6c7a5",outline=GOLD,width=4)
        for ang in range(0,360,24):
            rad=math.radians(ang);draw.line((127,97,127+57*math.cos(rad),97+57*math.sin(rad)),fill=CREAM,width=3)
        oval((116,86,138,108),RED)
    elif index==8:
        poly([(82,155),(91,75),(105,66),(108,30),(121,31),(119,65),(145,65),(148,31),(160,32),(160,70),(172,78),(182,155),(139,165)],GOLD)
        for x in range(96,166,7):draw.line((x,82,x+3,147),fill="#ca9437")
        poly([(116,97),(153,97),(151,127),(135,135),(116,127)],GREEN)
        draw.arc((120,103,143,125),10,150,fill=CREAM,width=2)
    elif index==9:
        draw.line((84,130,168,58),fill=INK,width=7)
        oval((84,64,161,140),"#cc8b46");oval((90,68,157,132),GOLD)
        poly([(126,67),(136,46),(169,40),(155,61)],GREEN)
        draw.arc((100,78,147,121),165,263,fill=CREAM,width=4)
        for x,y in [(122,112),(129,119),(141,105)]:draw.ellipse((x,y,x+2,y+2),fill=RED)
    elif index==10:
        oval((38,110,215,160),"#b3c5b4");oval((47,112,204,150),CREAM)
        poly([(54,100),(143,61),(195,107),(191,134),(105,147),(60,129)],"#ba7547")
        poly([(55,99),(142,53),(197,104),(105,128)],"#f2c55e")
        for x in range(67,100,7):draw.line((x,117+(x-67)*.42,x,130+(x-67)*.32),fill=CREAM,width=2)
        oval((108,64,147,91),CREAM);draw.arc((117,49,157,86),110,355,fill=GOLD,width=6)
        poly([(136,68),(155,45),(175,46),(159,64)],GREEN)
    elif index==11:
        poly([(102,31),(138,31),(138,63),(155,85),(153,154),(145,162),(96,162),(88,153),(88,85),(103,62)],"#a8c9b0")
        draw.rectangle((100,25,141,35),fill=INK);draw.line((97,92,97,147),fill=CREAM,width=4)
        poly([(89,95),(155,89),(154,131),(90,137)],CREAM)
        poly([(109,120),(118,101),(140,98),(131,116)],GREEN)
        for x,y in [(110,71),(123,79),(129,53),(145,144)]:draw.ellipse((x,y,x+4,y+4),outline=CREAM)
    elif index==12:
        poly([(45,138),(71,107),(100,50),(128,35),(154,47),(169,85),(201,134),(182,139),(152,158),(124,145),(85,154)],"#4b7767")
        poly([(94,58),(126,35),(156,47),(141,66),(118,59),(106,76)],CREAM)
        oval((128,60,141,73),GOLD)
        for x in range(66,185,11):draw.line((x,132,x+4,137,x+9,129),fill=CREAM,width=2)
        draw.line((120,79,111,129),fill="#70937e",width=3)
    elif index==13:
        draw.arc((58,27,192,159),176,363,fill=INK,width=19);draw.arc((60,29,190,155),177,362,fill=CREAM,width=10)
        for x in (55,159):
            oval((x,88,x+39,145),RED);draw.arc((x+6,94,x+31,135),94,282,fill="#dd9168",width=4)
    elif index==14:
        poly([(42,123),(142,89),(208,118),(161,151),(74,156)],"#9f794d")
        poly([(59,101),(151,56),(187,93),(185,128),(94,143),(60,128)],GOLD)
        poly([(60,100),(149,54),(187,92),(95,113)],"#fbe4a3")
        for x,y,r in [(106,121,5),(149,108,4),(172,107,3),(119,85,4),(144,74,3)]:draw.ellipse((x-r,y-r,x+r,y+r*.6),fill="#c88e43")
        for x in (56,65,74):draw.line((x,153,x+21,150),fill=CREAM,width=2)
    elif index==15:
        oval((51,131,201,159),"#b9c9ba");oval((153,73,204,123),CREAM);oval((162,82,194,111),None)
        poly([(65,73),(168,73),(163,129),(151,143),(92,143),(71,128)],"#ae4e3d");oval((64,61,169,87),CREAM);oval((71,66,161,81),"#734832")
        for x in (86,108,130):draw.line((x,103,x+7,110,x+14,101),fill=CREAM,width=3)
        for x in (99,125):draw.arc((x,28,x+14,60),76,266,fill="#9a8064",width=2)
    elif index==16:
        poly([(67,50),(163,45),(184,64),(180,147),(158,160),(71,151),(60,130)],"#91ad94")
        poly([(67,49),(163,43),(183,62),(77,70)],CREAM);draw.line((79,76,174,69),fill=INK,width=4)
        draw.arc((96,23,144,69),182,352,fill=INK,width=5)
        poly([(89,91),(148,85),(151,123),(93,128)],CREAM);oval((107,96,130,117),GOLD)
    elif index==17:
        poly([(85,62),(110,45),(150,43),(165,70),(167,139),(151,156),(99,156),(80,135)],RED)
        draw.rounded_rectangle((103,32,146,55),radius=4,fill=GOLD,outline=INK,width=3)
        draw.rounded_rectangle((85,86,163,132),radius=8,fill="#e6c7a1",outline=INK,width=3)
        for x in (91,107,123,139):draw.line((x,108,x+7,117,x+14,103),fill=RED,width=3)
    elif index==18:
        poly([(42,65),(175,36),(206,134),(70,160)],"#a9bca7");poly([(54,68),(174,46),(198,127),(74,151)],CREAM)
        draw.line([(54,68),(131,105),(174,46)],fill=INK,width=4);oval((117,94,143,121),RED)
        draw.arc((74,75,107,98),120,390,fill=BLUE,width=2)
    elif index==19:
        poly([(46,59),(184,36),(205,128),(64,151)],CREAM)
        draw.line([(47,61),(132,101),(184,40)],fill=RED,width=5);oval((119,87,145,112),RED)
    elif index==20:
        curve=[(128+83*math.sin(t/50*2*math.pi),96+36*math.sin(t/50*4*math.pi)) for t in range(51)]
        draw.line(curve,fill=INK,width=18,joint="curve");draw.line(curve,fill=GOLD,width=8,joint="curve")
    else:
        poly([(59,142),(75,98),(116,63),(186,33),(171,79),(147,111),(92,126)],"#97bbaa")
        draw.line([(53,153),(101,110),(167,54)],fill=INK,width=4)
        for xx,yy in [(99,111),(122,91),(143,72)]:draw.line((xx,yy,xx+2,yy-18),fill=INK,width=2)
    # Offset ink shadow and irregular printed pigment unify the separate plates.
    mask=tile.getchannel("A")
    pixels=np.array(tile); rng=np.random.default_rng(5200+index)
    grit=rng.normal(0,3.3,(192,256,1))
    pixels[:,:,:3]=np.clip(pixels[:,:,:3].astype(float)+grit,0,255).astype(np.uint8)
    grain=Image.fromarray(pixels)
    shadow=Image.new("RGBA",tile.size,(86,60,39,0));shadow.putalpha(mask.filter(ImageFilter.GaussianBlur(2)).point(lambda a:a//4))
    tile=Image.new("RGBA",tile.size);tile.alpha_composite(shadow,(3,5));tile.alpha_composite(grain)
    sheet.paste(tile,(index%4*256,index//4*192))
painted=Image.open(Path(__file__).resolve().parent/"art/pantry.webp").convert("RGBA")
# Bounds leave an unprinted gutter between neighboring products.
columns=(0,390,722,1065,painted.width);rows=(0,378,712,painted.height)
for i,slot in enumerate((5,6,7,10,11,14,15,16,17,18,3,4)):
    col,row=i%4,i//4
    product=painted.crop((columns[col],rows[row],columns[col+1],rows[row+1]))
    bounds=product.getchannel("A").point(lambda a:255 if a>50 else 0).getbbox()
    product=product.crop(bounds);product.thumbnail((218,158),Image.Resampling.LANCZOS)
    frame=Image.new("RGBA",(256,192));frame.alpha_composite(product,((256-product.width)//2,(192-product.height)//2))
    sheet.paste(frame,(slot%4*256,slot//4*192))
couture=Image.open(Path(__file__).resolve().parent/"art/couture.webp").convert("RGBA")
# Coordinates follow the prototype: saddle origin, 46-unit body drop and a
# separate (-9, 124) head offset when crouched. The near wing covers garments.
wear=Image.new("RGBA",(256*7,280*2))
for pattern,(slot,l,t,w,h) in enumerate([
    (0,-83,-166,111,86),(1,-109,-168,141,94),(2,17,-240,52,25),
    (8,-78,-169,109,89),(9,0,-145,24,24),(12,-114,-171,151,93),(13,5,-255,43,40)]):
    col,row=pattern%4,pattern//4;cw,ch=couture.width//4,couture.height//2
    piece=couture.crop((col*cw,row*ch,(col+1)*cw,(row+1)*ch))
    piece=piece.crop(piece.getchannel("A").point(lambda a:255 if a>50 else 0).getbbox())
    thumb=piece.copy();thumb.thumbnail((218,158),Image.Resampling.LANCZOS)
    card=Image.new("RGBA",(256,192));card.alpha_composite(thumb,((256-thumb.width)//2,(192-thumb.height)//2))
    sheet.paste(card,(slot%4*256,slot//4*192))
    for low in (0,1):
        head=slot in (2,13)
        x=l-9*low if head else l
        y=t+(124 if head else 46)*low
        compact=low and slot in (0,1,8,12)
        layer=piece.resize((w,round(h*(.91 if compact else 1))),Image.Resampling.LANCZOS)
        if compact:
            layer=layer.rotate(-3 if slot in (1,12) else 2,Image.Resampling.BICUBIC,expand=True)
        wear.alpha_composite(layer,(pattern*256+125+x,low*280+270+y))
wear.save(OUT/"wardrobe.webp",quality=97)
sheet.save(OUT/"counter_stock.webp",lossless=True)
