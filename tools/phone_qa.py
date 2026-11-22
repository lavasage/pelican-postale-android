import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path
from PIL import Image,ImageDraw

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/"build/qa"
OUT.mkdir(parents=True,exist_ok=True)
PACKAGE="fr.postale.pelican"
ADB=["adb","-s",sys.argv[1]]

def command(*args):
    return subprocess.check_output(ADB+list(args)).decode("utf-8","replace")

def foreground():
    focus=command("shell","dumpsys","window","windows")
    if not any(PACKAGE in line for line in focus.splitlines() if "mCurrentFocus" in line):
        focus=command("shell","dumpsys","window")
        if not any(PACKAGE in line for line in focus.splitlines() if "mCurrentFocus" in line):
            raise RuntimeError("Game is not foreground; stop capture")

def nodes():
    command("shell","uiautomator","dump","/data/local/tmp/pelican-ui.xml")
    root=ET.fromstring(command("shell","cat","/data/local/tmp/pelican-ui.xml").strip())
    return [n.attrib for n in root.iter("node") if n.get("package")==PACKAGE]

def match(items,label):
    return next((item for item in items if label==item.get("content-desc") or label in (item.get("text") or "")),None)

def click(label,items=None):
    items=nodes() if items is None else items
    target=match(items,label)
    if not target:raise ValueError((label,[(n.get("text"),n.get("content-desc")) for n in items if n.get("clickable")=="true"]))
    x1,y1,x2,y2=map(int,re.findall(r"\d+",target["bounds"]))
    command("shell","input","tap",str((x1+x2)//2),str((y1+y2)//2));time.sleep(.28)

def shot(name):
    foreground()
    data=subprocess.check_output(ADB+["exec-out","screencap","-p"])
    dest=OUT/(name+".png");dest.write_bytes(data)
    return dest

def ensure_home():
    items=nodes()
    if match(items,"盖戳启程"):return
    if match(items,"骑行路面"):
        click("暂停骑行",items);items=nodes()
    if match(items,"结束本次骑行"):
        click("结束本次骑行",items);click("结算旅程");items=nodes()
    if match(items,"返回邮局"):click("返回邮局",items)
    elif match(items,"返回",):click("返回",items)
    else: raise RuntimeError("Unknown screen")
    if not match(nodes(),"盖戳启程"):raise RuntimeError("Not home")

def movie(name,seconds):
    foreground()
    remote="/data/local/tmp/pelican-"+name+".mp4"
    proc=subprocess.Popen(ADB+["shell","screenrecord","--size","1600x720","--bit-rate","5500000","--time-limit",str(seconds),remote])
    return proc,remote

def pull(name,task):
    proc,remote=task
    if proc.wait(timeout=45):raise RuntimeError("screenrecord failed")
    command("pull",remote,str(OUT/(name+".mp4")))

def contact(names):
    board=Image.new("RGB",(960,((len(names)+1)//2)*244),"#ece2ce");draw=ImageDraw.Draw(board)
    for index,name in enumerate(names):
        with Image.open(OUT/(name+".png")) as image:
            image.thumbnail((477,217));x=(index%2)*480;y=(index//2)*244;board.paste(image,(x,y));draw.text((x+7,y+219),name,fill="black")
    board.save(OUT/"contact.jpg")

if __name__=="__main__":
    ensure_home()
    shot("cover");task=movie("cover",7);pull("cover",task)
    for label,key in [("选择邮路","map"),("自行车房","garage"),("旅行手账","journal"),("小鸥观察簿","gull"),("声音与操作","sound")]:
        click(label);shot(key)
        command("shell","input","keyevent","4");time.sleep(.3)
    click("盖戳启程");task=movie("ride",25)
    command("shell","input","swipe","1350","780","1340","450","430")
    command("shell","input","swipe","900","400","900","720","310")
    command("shell","input","swipe","1040","760","1470","760","220")
    shot("ride");pull("ride",task);shot("after")
    contact(["cover","map","garage","journal","gull","sound","ride","after"])
