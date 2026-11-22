"""Inspect shipped sprites in the exact draw order used by PrintShop."""
from pathlib import Path
import tkinter as tk
from PIL import Image,ImageDraw,ImageTk
from print_atelier import face
root=Path(__file__).resolve().parents[1]
art=root/"app/src/main/res/drawable-nodpi";out=root/"build/qa"
out.mkdir(exist_ok=True,parents=True)
def load(name):return Image.open(art/name).convert("RGBA")
body=load("rider_body.png");wing=load("rider_wing.png");bikes=load("bicycles.webp");wear=load("wardrobe.webp")
sheet=Image.new("RGB",(1280,576),"#f5ead3");d=ImageDraw.Draw(sheet)
d.text((40,12),"邮差试衣间",font=face("cn",34),fill="#234d52")
for col,(coat,acc,name) in enumerate([(0,2,"海岸条纹"),(1,2,"夕照披肩"),(3,4,"果农围裙"),(5,6,"雪脊斗篷")]):
    for low in (0,1):
        cell=Image.new("RGBA",(320,281))
        cell.alpha_composite(bikes.crop((2*256,col*180,3*256,(col+1)*180)),(5,96))
        region=(2*320,low*280,3*320,(low+1)*280)
        cell.alpha_composite(body.crop(region))
        def dress(pattern):
            cell.alpha_composite(wear.crop((pattern*256,low*280,(pattern+1)*256,(low+1)*280)),(8,0))
        dress(coat)
        if acc==4:dress(acc)
        cell.alpha_composite(wing.crop(region))
        if acc!=4:dress(acc)
        cell.thumbnail((253,218),Image.Resampling.LANCZOS)
        x=22+col*316;y=59+low*220
        sheet.paste(cell,(x,y),cell)
    d.text((58+col*316,526),name,font=face("cn",26),fill="#244d54")
sheet.save(out/"costume-proof.jpg",quality=94)
window=tk.Tk();window.title("鹈鹕骑行记 · 0.13.1 美术验收")
views=[sheet]
for p in sorted((out/"player-take").glob("latest-montage.jpg")):
    with Image.open(p) as pic:views.append(pic.copy())
label=tk.Label(window,bg="#f5ead3");label.pack()
def show(i):
    img=views[i].copy();img.thumbnail((1120,600),Image.Resampling.LANCZOS)
    photo=ImageTk.PhotoImage(img);label.configure(image=photo);label.image=photo;window.update_idletasks()
    if i+1<len(views):window.after(1800,lambda:show(i+1))
    else:window.after(1800,window.destroy)
show(0);window.mainloop()
print("PASS: local window displayed standing/crouched garments and player take sheet")
