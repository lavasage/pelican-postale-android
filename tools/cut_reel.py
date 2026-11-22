import math
import subprocess
import sys
import wave
from pathlib import Path
import numpy as np
from PIL import Image,ImageDraw,ImageFont

ROOT=Path(__file__).resolve().parents[1]
CUT=ROOT/"build/qa"
RAW=ROOT/"app/src/main/res/raw"
FF=sys.argv[1]
FONTS=Path("C:/Windows/Fonts")
recent=sorted((CUT/"player-take").glob("player-live-*.mp4"))[-4:]
if len(recent)!=4:raise SystemExit("Record four fresh player takes before cutting.")
def old(n):return CUT/"player-take"/f"player-{n}.mp4"
making=len(sys.argv)>2 and sys.argv[2]=="making"
scenes=[
    (old(6),.6,3.5,"出 题","又拿鹈鹕骑车考模型？","熟悉的鸟，熟悉的题。"),
    (recent[0],5,4.4,"开 考","等等，谁把考题做成游戏了？","阿尔卑斯考场。考生请准备起跳。"),
    (recent[2],6,4.2,"实 操","它负责蹬车，我负责躲水果摊。","这次被测出反应速度的是我。"),
    (old(11),1.25,4.0,"加 分","鲜度一满，鱼自己追上来了。","这道送分题，它是真送。"),
    (recent[1],3.8,4.0,"交 卷","鸟都进邮亭歇脚了。再来一局？","《鹈鹕骑行记》 · 玩家安卓真机实录")]
if making:
    scenes=[
        (old(6),1,3.5,"立 项","制作人说：做个休息时玩的小游戏。","我信了。那时鸟还没有衣柜。"),
        (old(4),0,4,"看 店","第一家店开张。老板：商品图呢？","鹈鹕对着三行文字，沉默地试穿了一下。"),
        (CUT/"costume-proof.jpg",0,4.6,"试 衣","“怎么可以这样对鹈鹕！”","于是同一件衣服，上班要试，低头还要再试。"),
        (recent[2],3.5,4.0,"物 价","衣服才挂好，老板又来查物价。","几把就攒两千多条鱼。海岸央行连夜开会。"),
        (recent[1],3.4,4,"歇 脚","我说歇会儿。老板：暂停页也要画。","于是鸟真的下了车，还端上了咖啡。"),
        (recent[3],9,4.4,"收 工","明天继续优化。今晚先放过这只鸟。","《鹈鹕骑行记》 0.13.1 · 开发手记")]
def panel(index,tag,title,line):
    image=Image.new("RGB",(1280,720),"#f4e9d1");draw=ImageDraw.Draw(image)
    draw.rectangle((0,0,1280,33),fill="#25474a")
    def text(pos,words,font,size,color):
        draw.text(pos,words,font=ImageFont.truetype(str(FONTS/font),size),fill=color,anchor="lm")
    text((26,16),("PÉLICAN   /   CARNET DE FABRICATION" if making else "PÉLICAN   /   FIELD TEST"),"courbd.ttf",19,"#f8ecd3")
    text((1034,16),"SARDINE POSTALE","courbd.ttf",19,"#f8ecd3")
    draw.line((30,623,1248,623),fill="#baaa89",width=1)
    draw.rectangle((30,638,158,702),fill="#a64432");text((44,670),tag,"msyhbd.ttc",23,"#fff3d8")
    text((181,655),title,"msyhbd.ttc",34,"#203e42")
    text((184,695),line,"msyh.ttc",20,"#665e4d")
    text((1166,681),f"{index+1:02d}/{len(scenes):02d}","courbd.ttf",22,"#8c5845")
    image.save(CUT/f"title-{index}.png")

def soundbed(duration):
    rate=22050
    music=np.zeros(round((duration+.15)*rate))
    def note(start,length,freq,level):
        first=int(start*rate);count=min(int(length*rate),len(music)-first)
        if count<=0:return
        time=np.arange(count)/rate
        env=np.minimum(1,time/.008)*np.exp(-time*6/length)
        music[first:first+count]+=level*env*(np.sin(2*np.pi*time*freq)+.25*np.sin(4*np.pi*time*freq))
    beat=.25
    for step in range(int(duration/beat)):
        root=[62,67,64,69][(step//8)%4]
        if step%8 in (0,3,4,6): note(step*beat,.42,440*2**((root+[4,7,9,7][(step//2)%4]-69)/12),.16)
        if step%4==0:note(step*beat,.45,440*2**((root-24-69)/12),.22)
        if step%4==2:
            for offset in (0,4,7):note(step*beat,.24,440*2**((root-12+offset-69)/12),.06)
    for start,name in [(0,"page"),(3.95,"bell"),(7.83,"lift"),(11.95,"windring"),(13.75,"catchfish"),(16.05,"stamp")]:
        with wave.open(str(RAW/(name+".wav"))) as reader:samples=np.frombuffer(reader.readframes(reader.getnframes()),dtype="<i2")/32768
        offset=int(start*rate);music[offset:offset+len(samples)]+=samples*.64
    music[-rate:]*=np.linspace(1,0,rate)
    with wave.open(str(CUT/"reel.wav"),"wb") as writer:
        writer.setparams((1,2,rate,0,"NONE","not compressed"));writer.writeframes((np.clip(music,-.96,.96)*32767).astype("<i2").tobytes())

def run(args):
    subprocess.run([FF,"-y","-v","error",*map(str,args)],cwd=CUT,check=True)

for index,(clip,start,seconds,tag,title,sub) in enumerate(scenes):
    panel(index,tag,title,sub)
    footage=["-loop",1,"-framerate",30,"-i",clip] if clip.suffix==".jpg" else ["-ss",start,"-i",clip]
    run([*footage,"-loop",1,"-framerate",30,"-i",f"title-{index}.png","-filter_complex","[0:v]scale=1232:554:force_original_aspect_ratio=decrease:force_divisible_by=2,setsar=1,fps=30[v];[1:v][v]overlay=(W-w)/2:51,format=yuv420p[out]","-map","[out]","-an","-t",seconds,"-c:v","h264_mf","-b:v","4200k",f"take-{index}.mp4"])
(CUT/"reel-list.txt").write_text("".join(f"file 'take-{index}.mp4'\n" for index in range(len(scenes))),encoding="ascii")
soundbed(sum(scene[2] for scene in scenes))
run(["-f","concat","-safe",0,"-i","reel-list.txt","-i","reel.wav","-map","0:v","-map","1:a","-c:v","copy","-c:a","aac","-b:a","128k","-shortest","-movflags","+faststart",ROOT/"dist"/("Pelican-Making-Of.mp4" if making else "Pelican-Player-Cut.mp4")])
