"""Cut the extended letter from local player footage and the archived art proofs."""
import argparse
import io
import subprocess
import wave
import zipfile
from dataclasses import dataclass
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageOps
from print_atelier import ROOT, RES, face, lettering, seal, substrate, INK, RED, MUTE

CUT=ROOT/"build/qa"
WORK=CUT/"director-cut"
TAKES=CUT/"player-take"
RAW=ROOT/"app/src/main/res/raw"
W,H,FPS=1280,720,30
STAGE=568
RATE=32000
PAPER="#f3e9d3"


@dataclass
class Shot:
    media: Path
    start: float
    seconds: float
    chapter: str
    lines: tuple
    cue: str=""


def print_assets():
    paper=substrate(W,STAGE)
    def mount(image,box,asset,contain=True):
        x,y,w,h=box
        source=asset.convert("RGBA")
        scaled=(ImageOps.contain if contain else ImageOps.fit)(source,(w,h),Image.Resampling.LANCZOS)
        image.paste(scaled,(x+(w-scaled.width)//2,y+(h-scaled.height)//2),scaled)
    def save(name,image):
        path=WORK/(name+".png")
        image.save(path)
        return path
    def rule(draw):
        draw.line((35,35,1245,35),fill="#b7a887",width=2)
        draw.line((35,533,1245,533),fill="#b7a887",width=2)

    title=paper.copy();draw=ImageDraw.Draw(title)
    rule(draw)
    bird=Image.open(CUT/"rider-shop-ref.png")
    mount(title,(30,75,475,420),bird)
    lettering(draw,(529,144),"LE PETIT TOUR DE PÉLICAN",23,"mono",MUTE)
    lettering(draw,(523,241),"给鹈鹕制作人的回信",65,"cn")
    lettering(draw,(529,331),"由那个改了好几遍暂停键的人执笔",30,"body")
    lettering(draw,(529,422),"海岸邮局   ·   导演剪辑版",23,"body",RED)
    seal(draw,1160,424,49,"07")
    title_path=save("letter",title)

    with zipfile.ZipFile(ROOT/"handoff/对话与开发交接.zip") as package:
        early=Image.open(io.BytesIO(package.read("插画演进/01.jpg"))).convert("RGB")
    old_pause=paper.copy()
    mount(old_pause,(0,0,W,STAGE),early,False)
    early_path=save("early-pause",old_pause)

    wheels=Image.open(RES/"bicycles.webp");bikes=paper.copy();d=ImageDraw.Draw(bikes)
    rule(d);lettering(d,(40,77),"自行车铺",38,"cn")
    for i,name in enumerate(("海岸邮差号","柠檬轻骑号","阿尔卑斯号","午夜特快号")):
        x=18+316*i;cy=288
        d.ellipse((x+35,cy-115,x+264,cy+114),fill=["#e4c8a4","#e5d6a1","#ced7bb","#c9d1d0"][i])
        mount(bikes,(x+4,cy-126,296,233),wheels.crop((0,i*180,256,(i+1)*180)))
        lettering(d,(x+148,461),name,27,"cn",anchor="mm")
    bikes_path=save("bikes",bikes)
    store=Image.open(RES/"counter_stock.webp")
    def cell(i):return store.crop((i%4*256,i//4*192,(i%4+1)*256,(i//4+1)*192))
    shop=paper.copy();d=ImageDraw.Draw(shop);rule(d)
    lettering(d,(38,77),"邮差商店",38,"cn")
    for i,(slot,caption) in enumerate([(6,"冰镇柠檬水"),(0,"海军条纹背心"),(1,"夕照披肩"),(2,"琥珀飞行镜")]):
        x=24+312*i
        mount(shop,(x,162,296,212),cell(slot));lettering(d,(x+148,420),caption,28,"cn",anchor="mm")
    shop_path=save("shop",shop)
    prices=paper.copy();d=ImageDraw.Draw(prices);rule(d)
    lettering(d,(44,81),"海岸邮局 · 今日价签",35,"cn")
    for x,slot,caption,cost in [(75,6,"柠檬水","28"),(686,0,"条纹背心","128")]:
        mount(prices,(x,150,272,254),cell(slot));lettering(d,(x+282,238),caption,28,"cn")
        lettering(d,(x+277,320),cost,66,"eng",RED);lettering(d,(x+283,381),"条沙丁鱼",22,"body",MUTE)
    prices_path=save("price",prices)
    gulls=paper.copy();d=ImageDraw.Draw(gulls);rule(d)
    lettering(d,(40,77),"小鸥的观察簿",36,"cn")
    stamps=Image.open(RES/"gull_stamps.webp");sw,sh=stamps.width//2,stamps.height//2
    for i,label in enumerate(("展翅起跳","精准接鱼","穿越风圈","路上磕碰")):
        x=35+310*i;y=140
        mount(gulls,(x,y,273,263),stamps.crop((i%2*sw,i//2*sh,(i%2+1)*sw,(i//2+1)*sh)))
        lettering(d,(x+136,455),label,26,"cn",anchor="mm")
    gull_path=save("stamps",gulls)
    final=paper.copy();d=ImageDraw.Draw(final)
    view=Image.open(RES/"halte_postale.webp")
    mount(final,(0,0,W,STAGE),view,False)
    lettering(d,(812,158),"下一封信，",48,"cn")
    lettering(d,(812,237),"路上再写。",48,"cn")
    lettering(d,(817,337),"Codex",29,"italic",RED)
    lettering(d,(913,337),"寄",23,"cn",RED)
    seal(d,1137,427,51,"07")
    return title_path,early_path,bikes_path,shop_path,prices_path,gull_path,save("signoff",final)


def sequence():
    title,early,bikes,shop,prices,gulls,signoff=print_assets()
    live=sorted(TAKES.glob("player-live-*.mp4"))[-4:]
    if len(live)!=4:raise RuntimeError("The four player takes are required for this cut.")
    def old(i):return TAKES/f"player-{i}.mp4"
    return [
        Shot(live[2],5.1,4.8,"开场",("你问，二十四秒就说完了？","光是那排黄爱心，我都还能再说两句。"),"bell"),
        Shot(title,0,4.2,"来信",("今晚的收件人，是那位说自己只想休息一下，","结果把整个邮局都巡视了一遍的制作人。"),"page"),
        Shot(old(6),1,6.0,"原型",("一开始，你给我一只骑自行车的鹈鹕。","平时用它考模型；这回，你想下班以后自己骑一圈。")),
        Shot(old(7),1.1,5.7,"路测",("我忙着给海边画螃蟹。你上路一撞，发现连心都不扣。","原来我做的第一辆车，最结实的零件是邮差。"),"bump"),
        Shot(old(9),2.5,5.8,"手势",("你要上滑跳、下滑低头，半路遇到事情也别停车做选择。","有道理。那只螃蟹哪有空等我读完三个选项。"),"lift"),
        Shot(TAKES/"stretch-small.png",0,6.0,"白边",("唯独有一件事，你肯专门停下来看：屏幕左边那条白边。","我把画面撑满，你回来一句：字怎么变胖了？")),
        Shot(TAKES/"stretch-small.png",0,4.8,"邮戳",("我拿圆邮戳一量，还真成了椭圆。","鸟还得练腿，我先去补几何。"),"stamp"),
        Shot(old(4),1.3,6.0,"开店",("然后我给你开了家商店。品名、价格、说明，一样不少。","你问：“谁知道长啥样”。我这才发现自己开的是个菜单。")),
        Shot(shop,0,5.5,"橱窗",("于是柠檬水有了柠檬片，飞行镜有了镜框。","这家店终于能靠橱窗做生意了。"),"page"),
        Shot(CUT/"costume-proof.jpg",0,6.0,"试衣",("我给鹈鹕换了个颜色，差点就当衣服交差。","你那句“怎么可以这样对鹈鹕！”，隔着屏幕都听得见。")),
        Shot(CUT/"costume-proof.jpg",0,5.4,"低头",("现在衣领给脖子让路，翅膀盖在披肩外面。","轮到低头，还得把七件衣饰再试一遍。它比我讲究。"),"wing"),
        Shot(bikes,0,5.9,"车铺",("试衣间隔壁又开了自行车铺。一只鸟，四辆车。","海边有菜篮，山里有驮包，连赶夜班都有专车。"),"bell"),
        Shot(old(1),4.8,5.5,"钱包",("我以为总算可以开门了，你把钱包往柜台上一放。","几把就攒了两千多条鱼。海岸央行连夜开会。")),
        Shot(prices,0,5.9,"物价",("我去翻了你的鱼获。现在一杯柠檬水二十八条鱼，背心一百二十八。","够随手请它喝杯水，买披肩又值得犹豫一会儿。")),
        Shot(TAKES/"edition12-4.png",0,5.5,"歇脚",("有天你说，暂停界面还是很简陋。","我才发现：它替我们蹬了半天，歇脚的地方就三颗按钮。")),
        Shot(early,0,5.9,"初稿",("于是我给邮亭画了砖缝、树影，连羽毛都快数得清。","你看完，先照顾了一下我的心情。")),
        Shot(early,0,5.6,"退稿",("“不是说你不好哦，你画得太好了，没有原来那味了”","这大概是我收过最温柔、也最彻底的一次退稿。"),"page"),
        Shot(RES/"halte_postale.webp",0,6.0,"定稿",("把红围巾、小绿帽和那个愣愣的眼神找回来，我也认出来了。","这才是开头那只鸟。给它一杯咖啡，它就坐得住。")),
        Shot(gulls,0,5.5,"小鸥",("连小鸥都跟着涨了待遇。以前它住在四行统计里。","现在叼到鱼能上邮票，一头栽进草里也能上邮票。"),"postbell"),
        Shot(live[0],.5,5.8,"实录",("后来你说：“我现在在玩了，你来录一点素材”。","我把自动点击停了。接下来，手是你的。")),
        Shot(live[0],6.3,6.0,"雪山",(), "surf"),
        Shot(live[1],2.8,8.2,"邮亭",(), "page"),
        Shot(live[2],11.0,5.4,"小镇",("你收好一张明信片，又点进了另一条邮路。","这一下，比我自己把「再骑一程」按一百遍都有用。")),
        Shot(live[3],5.1,6.7,"海岸",("所以我最想谢谢你的，是你肯把手机一直连着，自己玩给我看。","我终于看见了，你说的「休息时还想拿出来」到底是什么样。"),"catchfish"),
        Shot(signoff,0,6.5,"回邮",("下次你再来一句「对了，还有……」，我大概还是会打开工程。","不过提前问一声：小鸥的工资，按月结，还是按鱼结？"),"stamp"),
    ]


def captions(shot,idx):
    sheet=substrate(W,H);d=ImageDraw.Draw(sheet)
    d.line((32,STAGE+10,W-32,STAGE+10),fill="#b9a98a",width=1)
    if shot.lines:
        lettering(d,(33,STAGE+38),"海 岸 邮 局",16,"body",MUTE)
        lettering(d,(33,STAGE+91),shot.chapter,31,"cn",RED)
        d.line((160,STAGE+32,160,STAGE+124),fill="#b6a586",width=2)
        for row,line in enumerate(shot.lines):
            size=33
            while d.textlength(line,font=face("body",size))>1065:size-=1
            lettering(d,(184,STAGE+56+row*52),line,size,"body",INK)
    else:
        lettering(d,(43,STAGE+75),"玩家真机实录",29,"cn",INK)
        lettering(d,(1234,STAGE+75),"LES ALPES   /   " + ("EN ROUTE" if shot.chapter=="雪山" else "HALTE"),22,"mono",MUTE,"rm")
    sheet.save(WORK/f"paper-{idx:02d}.png")


def run(ff,*args):
    subprocess.run([ff,"-hide_banner","-loglevel","error","-y",*map(str,args)],cwd=WORK,check=True)


def encode(ff,shots):
    for i,s in enumerate(shots):
        captions(s,i)
        video=s.media.suffix.lower()==".mp4"
        source=["-ss",s.start,"-i",s.media] if video else ["-loop",1,"-framerate",30,"-i",s.media]
        # Move from the whole artifact to exactly the detail discussed in the next caption.
        if s.chapter=="邮戳":
            head="crop=iw*0.46:ih*0.60:iw*0.54:0,"
        elif s.chapter=="低头":
            head="crop=iw*0.50:ih*0.47:0:ih*0.52,"
        elif s.chapter=="退稿":
            head="crop=iw*0.62:ih*0.86:0:ih*0.12,"
        else:head=""
        filt=(f"[0:v]{head}scale={W}:{STAGE}:force_original_aspect_ratio=decrease:force_divisible_by=2,"
              f"pad={W}:{STAGE}:(ow-iw)/2:(oh-ih)/2:color=0xf1e5cc,setsar=1,fps={FPS}[stage];"
              "[1:v][stage]overlay=0:0,format=yuv420p[out]")
        run(ff,*source,"-loop",1,"-framerate",FPS,"-i",WORK/f"paper-{i:02d}.png",
            "-filter_complex",filt,"-map","[out]","-an","-frames:v",round(s.seconds*FPS),
            "-c:v","h264_mf","-b:v","1950k",f"part-{i:02d}.mp4")


def ticks(data,pos):
    value=0
    while True:
        n=data[pos];pos+=1;value=value*128+(n&127)
        if n<128:return value,pos


def game_music(name):
    """Read the small format-0 MIDI scores emitted by score.py."""
    data=(RAW/(name+".mid")).read_bytes()
    division=int.from_bytes(data[12:14],"big");p=22;t=0;tempo=500000;starts={};notes=[]
    while p<len(data):
        delta,p=ticks(data,p);t+=delta;status=data[p];p+=1
        if status==255:
            kind=data[p];p+=1;n,p=ticks(data,p)
            if kind==81:tempo=int.from_bytes(data[p:p+n],"big")
            p+=n;continue
        if status>>4==12:p+=1;continue
        pitch,vel=data[p:p+2];p+=2;key=(status&15,pitch)
        if status>>4==9 and vel:starts[key]=(t,vel)
        elif key in starts:
            began,v=starts.pop(key);notes.append((began,t-began,key[0],pitch,v))
    unit=tempo/(1e6*division);period=t*unit
    output=np.zeros(round((period+.6)*RATE))
    for when,length,ch,pitch,vel in notes:
        dur=length*unit;release=.22 if ch==0 else .12
        sec=np.arange(round((dur+release)*RATE))/RATE
        f=440*2**((pitch-69)/12);phase=2*np.pi*f*sec
        if name in ("office","town") and ch==0:
            phase=phase+.115*np.sin(2*np.pi*5.1*sec)
            tone=np.sin(phase)+.26*np.sin(2*phase)+.14*np.sin(3*phase)
            envelope=np.minimum(1,sec/.036)*(.77+.23*np.exp(-sec*7))
        elif name=="alps" and ch==0:
            tone=np.sin(phase+.10*np.sin(2*np.pi*4.3*sec))+.24*np.sin(2*phase)
            envelope=np.minimum(1,sec/.07)*.85
        else:
            tone=np.sin(phase)+.35*np.sin(2*phase)+.14*np.sin(3*phase)
            envelope=np.minimum(1,sec/.007)*np.exp(-sec*(6 if ch==1 else 3.7))
        envelope*=np.exp(-np.maximum(sec-dur,0)*19)
        start=round(when*unit*RATE);n=min(len(tone),len(output)-start)
        output[start:start+n]+=tone[:n]*envelope[:n]*(vel/90)*(.18 if ch==0 else .14)
    return output,round(period*RATE)


def soundtrack(shots, sections=None, wheel_shots=None, target=None):
    times=np.cumsum([0]+[s.seconds for s in shots]);audio=np.zeros(round(times[-1]*RATE))
    def layer(start,arr,level=1):
        pos=round(start*RATE);n=min(len(arr),len(audio)-pos)
        if n>0:audio[pos:pos+n]+=arr[:n]*level
    if sections is None:
        sections=[(0,7,"office"),(7,14,"town"),(14,19,"dusk"),(19,23,"alps"),(23,len(shots),"coast")]
    for first,end,name in sections:
        notes,period=game_music(name);n=round((times[end]-times[first])*RATE)
        section=np.zeros(n)
        for offset in range(0,n,period):
            size=min(len(notes),n-offset);section[offset:offset+size]+=notes[:size]
        fade=min(RATE,n//3);section[:fade]*=np.linspace(.05,1,fade);section[-fade:]*=np.linspace(1,0,fade)
        layer(times[first],section,.68 if name=="alps" else .93)
    def clip(name):
        with wave.open(str(RAW/(name+".wav"))) as f:
            rate=f.getframerate();arr=np.frombuffer(f.readframes(f.getnframes()),"<i2")/32768
        return np.interp(np.arange(round(len(arr)*RATE/rate))*rate/RATE,np.arange(len(arr)),arr)
    for i,shot in enumerate(shots):
        if shot.cue:layer(times[i]+.16,clip(shot.cue),.53)
    for idx in (wheel_shots if wheel_shots is not None else (3,4,19,20,22,23)):
        loop=clip("ratchet");n=round(shots[idx].seconds*RATE);bed=np.resize(loop,n)
        bed[:RATE//4]*=np.linspace(0,1,RATE//4);bed[-RATE//4:]*=np.linspace(1,0,RATE//4)
        layer(times[idx],bed,.21)
    audio=np.tanh(audio*1.42)
    audio*=.91/max(.45,float(np.max(np.abs(audio))))
    audio[-RATE:]*=np.linspace(1,0,RATE)
    with wave.open(str(target or WORK/"letter.wav"),"wb") as f:
        f.setparams((1,2,RATE,0,"NONE","not compressed"));f.writeframes((audio*32767).astype("<i2").tobytes())


def main():
    parser=argparse.ArgumentParser();parser.add_argument("ffmpeg");args=parser.parse_args()
    WORK.mkdir(parents=True,exist_ok=True)
    shots=sequence();encode(args.ffmpeg,shots);soundtrack(shots)
    (WORK/"parts.txt").write_text("".join(f"file 'part-{i:02d}.mp4'\n" for i in range(len(shots))),encoding="ascii")
    out=ROOT/"dist/Pelican-Directors-Letter.mp4"
    run(args.ffmpeg,"-f","concat","-safe",0,"-i","parts.txt","-i","letter.wav","-map","0:v","-map","1:a",
        "-c:v","copy","-c:a","aac","-b:a","128k","-shortest","-movflags","+faststart",out)
    print(f"{sum(s.seconds for s in shots):.1f}s  {out.stat().st_size:,} bytes")


if __name__=="__main__":main()
