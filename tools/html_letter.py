"""Build the offline HTML letter and assemble the MP4 from its browser-rendered plates."""
import argparse
import base64
import io
import json
from pathlib import Path
import subprocess

import numpy as np
from PIL import Image, ImageFilter
import director_cut as cut

OUTPUT=cut.ROOT/"dist"
WORK=cut.CUT/"web-letter"
HTML=OUTPUT/"Pelican-Letter.html"
MOVIE=OUTPUT/"Pelican-Letter-HTML.mp4"
WIDTH,STAGE,FPS=cut.W,cut.STAGE,cut.FPS


def ffmpeg(ff,*args):
    subprocess.run([ff,"-hide_banner","-nostdin","-loglevel","error","-y",*map(str,args)],cwd=WORK,check=True)


def uri(data,mime):
    return f"data:{mime};base64,"+base64.b64encode(data).decode("ascii")


def flat_image(image,limit=(1536,800)):
    """Smooth low-contrast paper grain while keeping ink boundaries and alpha."""
    image=image.convert("RGBA")
    image.thumbnail(limit,Image.Resampling.LANCZOS)
    rgb=image.convert("RGB")
    a=np.asarray(rgb,dtype=np.float32)
    smoothed=rgb.filter(ImageFilter.MedianFilter(3)).filter(ImageFilter.GaussianBlur(1.1))
    b=np.asarray(smoothed,dtype=np.float32)
    weight=np.clip(1-np.max(np.abs(a-b),axis=2)/22,0,1)[:,:,None]
    out=Image.fromarray(np.round(a+(b-a)*weight).astype(np.uint8))
    out.putalpha(image.getchannel("A"))
    buf=io.BytesIO();out.save(buf,"WEBP",lossless=True,method=4)
    return uri(buf.getvalue(),"image/webp")


def art_assets():
    images={}
    def load(key,path,box=None,limit=(1536,800)):
        with Image.open(path) as im:
            images[key]=flat_image(im.crop(box) if box else im,limit)
    load("courier",cut.CUT/"rider-shop-ref.png")
    stretch=cut.TAKES/"stretch.png"
    load("stretch",stretch)
    with Image.open(stretch) as im:
        w,h=im.size;images["oval"]=flat_image(im.crop((round(w*.54),0,w,round(h*.60))))
    load("wardrobe",cut.CUT/"costume-proof.jpg")
    with Image.open(cut.CUT/"costume-proof.jpg") as im:
        w,h=im.size;images["duck"]=flat_image(im.crop((0,round(h*.52),w//2,round(h*.99))))
    load("menu",cut.TAKES/"edition12-4.png")
    load("first",cut.WORK/"early-pause.png")
    with Image.open(cut.WORK/"early-pause.png") as im:
        w,h=im.size;images["portrait"]=flat_image(im.crop((0,round(h*.12),round(w*.62),round(h*.98))))
    load("pause",cut.RES/"halte_postale.webp")
    for i in range(4):
        load("bike"+str(i),cut.RES/"bicycles.webp",(0,i*180,256,(i+1)*180))
        with Image.open(cut.RES/"gull_stamps.webp") as im:
            w,h=im.width//2,im.height//2;x=i%2*w;y=i//2*h
            images["gull"+str(i)]=flat_image(im.crop((x,y,x+w,y+h)),(360,360))
    for slot in (6,0,1,2):
        x,y=slot%4*256,slot//4*192
        load("item"+str(slot),cut.RES/"counter_stock.webp",(x,y,x+256,y+192))
    return images


def layout(shots):
    entries=[];frames=0
    photos={"白边":"stretch","邮戳":"oval","试衣":"wardrobe","低头":"duck","歇脚":"menu","初稿":"first","退稿":"portrait","定稿":"pause"}
    for shot in shots:
        n=round(shot.seconds*FPS)
        entry=dict(begin=frames/FPS,end=(frames+n)/FPS,name=shot.chapter,lines=shot.lines)
        frames+=n
        if shot.media.suffix==".mp4":entry["kind"]="film"
        elif shot.chapter in photos:entry.update(kind="photo",image=photos[shot.chapter])
        elif shot.chapter=="来信":entry["kind"]="title"
        elif shot.chapter=="回邮":entry["kind"]="end"
        elif shot.chapter=="橱窗":
            entry.update(kind="gallery",heading="邮差商店",items=list(zip(("item6","item0","item1","item2"),("冰镇柠檬水","海军条纹背心","夕照披肩","琥珀飞行镜"))))
        elif shot.chapter=="车铺":
            entry.update(kind="gallery",heading="自行车铺",items=[(f"bike{i}",name) for i,name in enumerate(("海岸邮差号","柠檬轻骑号","阿尔卑斯号","午夜特快号"))])
        elif shot.chapter=="物价":
            entry.update(kind="prices",heading="海岸邮局 · 今日价签",items=[("item6","柠檬水","28"),("item0","条纹背心","128")])
        elif shot.chapter=="小鸥":
            entry.update(kind="gallery",heading="小鸥的观察簿",items=[(f"gull{i}",name) for i,name in enumerate(("展翅起跳","精准接鱼","穿越风圈","路上磕碰"))])
        else:raise ValueError(shot.chapter)
        entries.append(entry)
    return entries


def h264(frames,quality):
    return ["-frames:v",frames,"-an","-c:v","libx264","-preset","fast","-crf",quality,
            "-pix_fmt","yuv420p","-profile:v","high","-bf",0,"-g",300,"-sc_threshold",0,
            "-colorspace","bt709","-color_primaries","bt709","-color_trc","bt709","-video_track_timescale",30000]


def mux(ff,lengths,prefix,file,audio,copy_audio=False):
    listing=WORK/(prefix+"-list.txt")
    listing.write_text("".join(f"file '{prefix}-{i:02d}.mp4'\nduration {seconds:.3f}\n" for i,seconds in enumerate(lengths)),encoding="ascii")
    ffmpeg(ff,"-f","concat","-safe",0,"-i",listing,"-i",audio,"-map","0:v","-map","1:a",
           "-c:v","copy",*(["-c:a","copy"] if copy_audio else ["-c:a","aac","-b:a","128k"]),"-t",f"{sum(lengths):.3f}",
           "-movflags","+faststart",file)


def prepare(ff,shots):
    for i,s in enumerate(shots):
        frames=round(s.seconds*FPS)
        if s.media.suffix==".mp4":
            source=["-ss",s.start,"-i",s.media]
            # Regularize frame timing before scaling; preserve the original aspect ratio.
            filt=(f"fps={FPS},hqdn3d=1.4:1.0:2.0:1.5,scale={WIDTH}:{STAGE}:"
                  "force_original_aspect_ratio=decrease:force_divisible_by=2:flags=area:out_color_matrix=bt709,"
                  f"pad={WIDTH}:{STAGE}:(ow-iw)/2:(oh-ih)/2:color=0xf4ead6,setsar=1")
        else:
            source=["-f","lavfi","-i",f"color=c=0xf4ead6:s={WIDTH}x{STAGE}:r={FPS}"]
            filt="setsar=1"
        ffmpeg(ff,*source,"-vf",filt,*h264(frames,17),f"source-{i:02d}.mp4")
    music=cut.WORK/"letter.wav"
    if not music.exists():cut.soundtrack(shots)
    track=WORK/"footage.mp4";mux(ff,[s.seconds for s in shots],"source",track,music)
    data=dict(shots=layout(shots),images=art_assets(),media=uri(track.read_bytes(),"video/mp4"),total=round(sum(s.seconds for s in shots),3))
    payload=json.dumps(data,ensure_ascii=False,separators=(",",":")).replace("<","\\u003c")
    write_page(payload)
    print(f"Offline HTML: {HTML.stat().st_size:,} bytes",flush=True)


def write_page(payload):
    template=Path(__file__).with_name("letter_player.html").read_text(encoding="utf-8")
    HTML.write_text(template.replace("__EDITION__",payload),encoding="utf-8")


def embedded():
    doc=HTML.read_text(encoding="utf-8")
    return doc.split('<script type="application/json" id="edition">',1)[1].split('</script>',1)[0]


def finish(ff):
    data=json.loads(embedded());shots=data["shots"]
    track=WORK/"embedded.mp4";track.write_bytes(base64.b64decode(data["media"].split(",",1)[1],validate=True))
    lengths=[round(s["end"]-s["begin"],3) for s in shots]
    for i,s in enumerate(shots):
        # The browser prints the actual HTML at its native size. Only the moving
        # rectangle is composited here; all type, rules and seals are browser pixels.
        source=["-loop",1,"-framerate",FPS,"-i",f"plate-{i:02d}.png"]
        if s["kind"]=="film":
            source+=["-ss",s["begin"],"-i",track,"-filter_complex",
                     "[0:v]scale=out_color_matrix=bt709,format=yuv420p[page];[page][1:v]overlay=0:0[out]","-map","[out]"]
        else:source+=["-vf","scale=out_color_matrix=bt709,format=yuv420p"]
        ffmpeg(ff,*source,*h264(round(lengths[i]*FPS),16),f"film-{i:02d}.mp4")
    mux(ff,lengths,"film",MOVIE,track,copy_audio=True)
    print(f"MP4: {MOVIE.stat().st_size:,} bytes",flush=True)


def main():
    p=argparse.ArgumentParser()
    p.add_argument("action",choices=["prepare","refresh","finish"]);p.add_argument("ffmpeg",nargs="?",default="ffmpeg");args=p.parse_args()
    WORK.mkdir(parents=True,exist_ok=True);cut.WORK.mkdir(parents=True,exist_ok=True)
    if args.action=="prepare":prepare(args.ffmpeg,cut.sequence())
    elif args.action=="refresh":write_page(embedded())
    else:finish(args.ffmpeg)


if __name__=="__main__":main()
