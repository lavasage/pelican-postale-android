package fr.postale.pelican;

import android.graphics.*;
import android.content.res.ColorStateList;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.Button;
import java.util.ArrayList;
import static fr.postale.pelican.PrintShop.*;

final class CounterWindow extends ViewGroup {
    static final int SHOP=0,MAP=1,GARAGE=2,PARTS=3,JOURNAL=4,ALBUM=5,PAUSE=6,GULL=7;
    final ArrayList<org.json.JSONObject> postcards=new ArrayList<>();final int[] counts=new int[3];
    private static final int[][][] STOCK={{{0,1,2},{5,6},{18}},{{8,9},{10,11},{16}},{{12,13},{14,15},{17}}};
    int collection; int[] items(){return page==PARTS?new int[]{3,4,7}:STOCK[collection][category];}
    private static final String[] TABS={"衣帽间","餐饮柜","随身道具"},MODES={"旅行投递","无尽骑行","自由漫游"};
    final PostOffice host; final PrintShop art; final int page;
    final ArrayList<RectF> zones=new ArrayList<>();
    final Rect source=new Rect();final RectF target=new RectF();
    int chosen,category,bike,poseIndex;
    static final int[] POSES={0,1,3}; static final String[] POSE_NAMES={"直立","低头","滑翔"};boolean original;
    float scale,scaleY,padX,padY;

    CounterWindow(PostOffice host,int page){
        super(host);this.host=host;this.art=host.art;this.page=page;
        category=host.shopShelf;collection=host.book.unlocked();chosen=items()[0];bike=host.book.bike();
        if(page==JOURNAL||page==ALBUM){
            org.json.JSONArray history=host.book.cards();
            for(int i=history.length()-1;i>=0;i--){org.json.JSONObject card=history.optJSONObject(i);if(card==null)continue;
                int place=card.optInt("region");if(place>=0&&place<counts.length){counts[place]++;if(place==host.albumRegion)postcards.add(card);}}
        }
        setWillNotDraw(false);bind();
    }
    void key(float left,float top,float right,float bottom,String name,Runnable action){
        zones.add(new RectF(left,top,right,bottom));Button target=new Button(host);
        target.setContentDescription(name);target.setPadding(0,0,0,0);target.setStateListAnimator(null);
        target.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33848464),new ColorDrawable(Color.TRANSPARENT),new ColorDrawable(-1)));
        target.setOnClickListener(view->{host.feedback(Ride.PAGE);action.run();});addView(target);
    }
    void bind(){
        removeAllViews();zones.clear();if(page!=PAUSE)key(12,8,124,65,page==PARTS?"返回自行车铺":page==ALBUM?"返回地区目录":"返回邮局",()->{if(page==PARTS)host.garage();else if(page==ALBUM)host.journal();else host.home();});
        if(page==SHOP||page==PARTS){
            if(page==SHOP)for(int index=0;index<3;index++){int next=index;key(498+index*160,83,653+index*160,136,TABS[index],()->{category=next;host.shopShelf=next;chosen=items()[0];original=false;bind();});}
            int[] ids=items();float span=480f/ids.length;
            for(int index=0;index<ids.length;index++){int id=ids[index];key(498+index*span,147,491+(index+1)*span,327,"预览"+Outfitters.STOCK[id].name,()->{chosen=id;original=false;bind();});}
            if(page==SHOP&&host.book.unlocked()>0)key(32,82,452,136,"切换地区货架",()->{collection=(collection+1)%(host.book.unlocked()+1);chosen=items()[0];original=false;bind();});
            if(cosmetic())key(239,430,446,486,"切换试穿姿势",()->{poseIndex=(poseIndex+1)%POSES.length;bind();});
            if(cosmetic())key(42,430,231,486,original?"看试穿效果":"看当前装扮",()->{original=!original;bind();});
            if(available())key(498,426,971,486,buyLabel(),()->{host.toast(host.book.trade(chosen));art.outfit=host.book.number("look");original=false;bind();});
        }else if(page==MAP){
            for(int index=0;index<3;index++){int next=index;key(24+index*320,83,333+index*320,159,MODES[index],()->{host.mode=next;if(next==Ride.TOUR)host.region=Math.min(host.region,host.book.unlocked());bind();});
                key(24+index*320,173,333+index*320,379,Atlas.REGION[index],()->{if(host.mode==Ride.TOUR&&next>host.book.unlocked())host.toast("先投递"+Atlas.REGION[next-1]);else{host.region=next;bind();}});}
            if(host.mode==Ride.ROAM){
                key(24,402,226,480,"切换天气",()->{host.weather=host.weather==4?-1:host.weather+1;bind();});
                key(240,402,450,480,"切换能力",()->{int[] cycle={-1,2,8,12,18};int index=0;while(cycle[index]!=host.roamPerk)index++;host.roamPerk=cycle[(index+1)%cycle.length];bind();});
            }
            key(663,412,968,483,"开始骑行",host::startRide);
        }else if(page==PAUSE){
            key(630,144,983,283,"继续骑行",host::play);
            key(630,274,791,442,"声音与操作",()->{host.returnPage="pause";host.settings();});
            key(795,293,977,442,"结束本次骑行，寄出明信片",host::confirmEnd);
        }else if(page==GULL){
            setContentDescription("小鸥观察簿，起跳 "+host.book.number("jumps")+" 次，精准接鱼 "+host.book.number("perfect")+" 次，穿越风圈 "+host.book.number("rings")+" 次，碰撞 "+host.book.number("hits")+" 次");
        }else if(page==JOURNAL){
            for(int i=0;i<3;i++){int place=i;key(25+i*320,110,332+i*320,415,Atlas.REGION[i]+" · "+counts[i]+" 张",()->{host.albumRegion=place;host.journalPage=0;host.album();});}
        }else if(page==ALBUM){
            for(int i=0;i<3&&host.journalPage*3+i<postcards.size();i++){
                org.json.JSONObject card=postcards.get(host.journalPage*3+i);
                key(25+i*320,132,330+i*320,370,"明信片 "+card.optInt("serial"),()->{host.currentCard=card;host.card(true);});
            }
            if(host.journalPage>0)key(25,403,230,482,"较新一页",()->{host.journalPage--;host.album();});
            if((host.journalPage+1)*3<postcards.size())key(760,403,974,482,"较早一页",()->{host.journalPage++;host.album();});
        }else{
            for(int index=0;index<4;index++){int next=index;key(24+index*240,103,253+index*240,344,Atlas.BIKE[index],()->{bike=next;bind();});}
            key(25,407,390,483,"车饰与轮组改装",host::parts);
            key(622,407,970,483,"选择"+Atlas.BIKE[bike],()->{if(!host.book.equip(bike))host.toast("邮票不足");bind();});
        }
        requestLayout();invalidate();
    }
    @Override protected void onMeasure(int ws,int hs){
        int width=MeasureSpec.getSize(ws),height=MeasureSpec.getSize(hs);setMeasuredDimension(width,height);scale=Math.min(width/1000f,height/500f);scaleY=scale;padX=(width-1000*scale)/2;padY=(height-500*scale)/2;
        for(int index=0;index<zones.size();index++){RectF area=zones.get(index);getChildAt(index).measure(MeasureSpec.makeMeasureSpec(Math.round(area.width()*scale),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.round(area.height()*scaleY),MeasureSpec.EXACTLY));}
    }
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
        for(int index=0;index<zones.size();index++){RectF area=zones.get(index);View child=getChildAt(index);int left=Math.round(padX+area.left*scale),top=Math.round(padY+area.top*scaleY);child.layout(left,top,left+child.getMeasuredWidth(),top+child.getMeasuredHeight());}
    }
    boolean cosmetic(){return Outfitters.STOCK[chosen].group<=Outfitters.TRIM;}
    boolean wearing(){return cosmetic()&&Outfitters.worn(host.book.number("look"),Outfitters.STOCK[chosen].group)==chosen;}
    int price(){return Outfitters.STOCK[chosen].cost(host.book.kit());}
    boolean available(){return cosmetic()&&host.book.hasItem(chosen)||host.book.bank()>=price()&&!(chosen==7&&host.book.kit()>=3)&&!(Outfitters.STOCK[chosen].group==Outfitters.MEAL&&host.book.packed()>=0);}
    String buyLabel(){
        if(cosmetic()&&host.book.hasItem(chosen))return wearing()?"收回衣箱":"免费装配";
        if(chosen==7&&host.book.kit()>=3)return "轮组已满级";
        if(Outfitters.STOCK[chosen].group==Outfitters.MEAL&&host.book.packed()>=0)return "已备餐 · "+Outfitters.STOCK[host.book.packed()].name;
        if(host.book.bank()<price())return "还差 "+(price()-host.book.bank())+" 条鱼";
        return (cosmetic()?"购买并装配":chosen==7?"升级轮组":"打包带走")+"   ·   "+price()+" 条鱼";
    }
    void tile(Canvas canvas,float left,float top,float right,float bottom,boolean active){
        art.box(canvas,left,top,right,bottom,active?SEA:PALE);art.box(canvas,left+2,top+2,right-2,bottom-2,active?0xffe0ece0:0xfff8f0dd);
        if(active){art.box(canvas,right-23,top,right,top+18,SEA);art.text(canvas,"✓",right-18,top+14,13,PAPER,CAPS);}
    }
    void sprite(Canvas canvas,int id,float left,float top,float width,float height){
        if(id<0||id>21)return;source.set(id%4*256,id/4*192,id%4*256+256,id/4*192+192);
        float factor=Math.min(width/256,height/192);float x=left+(width-256*factor)/2,y=top+(height-192*factor)/2;
        target.set(x,y,x+256*factor,y+192*factor);art.color(-1);canvas.drawBitmap(art.stock,source,target,art.pen);
    }
    void button(Canvas canvas,float left,float top,float right,float bottom,String title,int ink){
        art.box(canvas,left,top,right,bottom,ink);art.line(canvas,left+6,top+5,right-6,top+5,.8f,PALE);
        center(canvas,title,(left+right)/2,(top+bottom)/2+7,20,PAPER);
    }
    void center(Canvas canvas,String words,float mid,float base,float size,int ink){
        art.pen.setTypeface(CAPS);art.pen.setTextSize(size);art.text(canvas,words,mid-art.pen.measureText(words)/2,base,size,ink,CAPS);
    }
    @Override protected void onDraw(Canvas canvas){
        canvas.drawColor(PAPER);art.grain(canvas,getWidth(),getHeight());canvas.save();canvas.translate(padX,padY);canvas.scale(scale,scaleY);

        if(page==PAUSE){drawPause(canvas);canvas.restore();return;}
        if(page==GULL){drawGull(canvas);canvas.restore();return;}
        art.text(canvas,"‹  返回",25,43,20,INK,CAPS);
        art.text(canvas,page==SHOP?"邮差商店":page==MAP?"选一条邮路":page==PARTS?"车饰与改装":page==JOURNAL?"旅行手账":page==ALBUM?Atlas.REGION[host.albumRegion]+"手账":"自行车铺",149,47,32,INK,SERIF);
        if(page==SHOP||page==GARAGE||page==PARTS){art.stamp(canvas,705,37,19,"07");art.text(canvas,"邮票  "+host.book.number("stamps"),733,44,17,INK,CAPS);art.prop(canvas,Ride.FISH,854,39);art.text(canvas,"鱼  "+host.book.bank(),877,44,17,INK,CAPS);}
        art.line(canvas,23,70,974,70,1,INK);
        if(page==SHOP||page==PARTS)drawShop(canvas);else if(page==MAP)drawMap(canvas);else if(page==JOURNAL||page==ALBUM)drawJournal(canvas);else drawGarage(canvas);
        canvas.restore();
    }
    void drawShop(Canvas canvas){
        Outfitters item=Outfitters.STOCK[chosen];int current=host.book.number("look");
        art.box(canvas,25,85,460,486,0xffe1d4b6);art.box(canvas,30,90,455,481,0xffebe1c9);
        art.dot(canvas,244,252,121,0xffe2cfa1);art.grain(canvas,460,425);
        art.text(canvas,page==PARTS?Atlas.BIKE[bike]:Atlas.REGION[collection]+(host.book.unlocked()>0?"  ›":""),49,119,23,INK,SERIF);art.text(canvas,page==PARTS?"装配台":cosmetic()?"试衣镜":category==1?"野餐桌":"行囊",49,144,14,SEA,CAPS);
        art.text(canvas,String.format(java.util.Locale.ROOT,"N° %02d",chosen+1),375,128,16,RED,SERIF);
        if(cosmetic()){
            int look=original?current:Outfitters.equip(current,item.group,chosen);
            art.courier(canvas,222,385,.98f,POSES[poseIndex],2,0,255,look,bike);
            center(canvas,original?"当前装扮":"试穿效果",240,418,17,RED);
            button(canvas,42,430,231,480,original?"切回试穿":"对比原装",INK);
            button(canvas,239,430,446,480,POSE_NAMES[poseIndex]+"  ↻",SEA);
        }else{
            sprite(canvas,chosen,59,143,366,232);
            center(canvas,chosen==7?Atlas.BIKE[host.book.bike()]+" · "+host.book.kit()+"/3 级":"下次旅行或漫游使用",242,418,19,INK);
        }
        if(page==PARTS){art.text(canvas,"车饰与轮组",500,119,23,INK,SERIF);}else for(int index=0;index<3;index++){float left=498+index*160;button(canvas,left,86,left+152,135,TABS[index],category==index?INK:0xff66746a);}
        int[] ids=items();float span=480f/ids.length;
        for(int index=0;index<ids.length;index++){int id=ids[index];float left=498+index*span,right=left+span-8;
            tile(canvas,left,148,right,323,id==chosen);sprite(canvas,id,left+5,158,right-left-10,105);
            center(canvas,Outfitters.STOCK[id].name,(left+right)/2,284,16,INK);
            center(canvas,host.book.hasItem(id)?"已拥有":Outfitters.STOCK[id].cost(host.book.kit())+" 条鱼",(left+right)/2,308,14,RED);
        }
        art.text(canvas,item.name,500,362,23,INK,SERIF);art.text(canvas,item.detail,500,397,16,INK,CAPS);
        button(canvas,498,426,971,483,buyLabel(),available()?RED:0xff69766d);
    }
    void drawMap(Canvas canvas){
        for(int index=0;index<3;index++){float left=24+320*index;tile(canvas,left,84,left+308,157,host.mode==index);
            sprite(canvas,19+index,left+17,84,90,72);art.text(canvas,MODES[index],left+113,130,24,INK,CAPS);
            tile(canvas,left,173,left+308,378,host.region==index);
            canvas.save();canvas.translate(left+6,180);canvas.clipRect(0,0,296,135);canvas.scale(.72f,.72f);canvas.translate(0,-53);
            art.vista(canvas,412,index,35,0,10,0);canvas.restore();
            boolean locked=host.mode==Ride.TOUR&&index>host.book.unlocked();
            art.text(canvas,Atlas.REGION[index],left+13,345,22,INK,SERIF);
            art.text(canvas,locked?"先投递"+Atlas.REGION[index-1]:Atlas.PLACE[index],left+14,368,15,locked?RED:SEA,CAPS);
            if(locked){art.box(canvas,left+253,185,left+292,216,INK);art.color(PAPER);art.pen.setStyle(Paint.Style.STROKE);art.pen.setStrokeWidth(2);canvas.drawRoundRect(left+267,190,left+278,205,6,6,art.pen);art.box(canvas,left+263,200,left+282,212,PAPER);}
        }
        if(host.mode==Ride.ROAM){
            button(canvas,24,408,225,480,"天气 · "+(host.weather<0?"自动":Atlas.WEATHER[host.weather]),SEA);
            button(canvas,239,408,450,480,"能力 · "+(host.roamPerk<0?"无":Atlas.PERK[host.roamPerk]),SEA);
        }else{
            art.text(canvas,"230 米 / 24 条鱼 各得 1 邮票"+(host.mode==Ride.TOUR?" · 送达 +8":""),31,433,16,INK,CAPS);
            art.text(canvas,PrintShop.km(host.mode==Ride.TOUR?Atlas.GOAL[host.region]:host.book.number(Logbook.recordKey(host.mode,host.region))),32,473,30,INK,SERIF);
        }
        button(canvas,663,412,968,482,"盖戳出发   →",RED);
    }
    private void backdrop(Canvas c,int id){
        android.graphics.Bitmap image=art.printPlate(id);
        float fullWidth=getWidth()/scale,fullHeight=getHeight()/scale;
        float fit=Math.max(fullWidth/image.getWidth(),fullHeight/image.getHeight());
        float w=image.getWidth()*fit,h=image.getHeight()*fit;
        target.set((1000-w)/2,(500-h)/2,(1000+w)/2,(500+h)/2);
        art.color(-1);c.drawBitmap(image,null,target,art.pen);
    }
    void drawPause(Canvas c){
        backdrop(c,R.drawable.halte_postale);
        target.set(0,0,1000,500);art.color(-1);c.drawBitmap(art.printPlate(R.drawable.pause_objects),null,target,art.pen);
        art.box(c,21,446,283,483,0xf7f7ebd1);art.box(c,21,446,25,483,RED);
        art.text(c,Atlas.REGION[host.ride.region],33,471,18,INK,CAPS);
        art.text(c,PrintShop.km(host.ride.meters()),173,471,20,RED,SERIF);
    }
    void drawGull(Canvas c){
        backdrop(c,R.drawable.gull_plate);
        art.box(c,16,12,117,57,0xf6f6ead1);art.text(c,"‹  返回",25,43,20,INK,CAPS);
        art.text(c,"小鸥观察簿",510,57,36,INK,SERIF);art.text(c,"Carnet du goéland",511,85,17,SEA,SERIF);
        android.graphics.Bitmap stamps=art.printPlate(R.drawable.gull_stamps);
        String[] keys={"jumps","perfect","rings","hits"},labels={"展翅起跳","精准接鱼","穿越风圈","路上磕碰"};
        int w=stamps.getWidth()/2,h=stamps.getHeight()/2;
        for(int i=0;i<4;i++){
            float x=503+(i%2)*235,y=99+(i/2)*187;int sx=(i%2)*w,sy=(i/2)*h;
            source.set(sx,sy,sx+w,sy+h);target.set(x,y,x+135,y+135);
            art.color(-1);c.drawBitmap(stamps,source,target,art.pen);
            art.text(c,Integer.toString(host.book.number(keys[i])),x+138,y+77,26,RED,SERIF);
            art.text(c,"次",x+138,y+98,13,INK,CAPS);art.text(c,labels[i],x+9,y+159,18,INK,CAPS);
        }
    }
    void drawJournal(Canvas canvas){
        if(page==JOURNAL){
            for(int i=0;i<3;i++){float x=25+i*320;
                tile(canvas,x,111,x+306,411,false);
                canvas.save();canvas.translate(x+8,120);canvas.clipRect(0,0,290,187);canvas.scale(.78f,.78f);canvas.translate(0,-30);
                art.vista(canvas,375,i,25,0,10,0);art.road(canvas,375,null,25,0,i);canvas.restore();
                art.stamp(canvas,x+264,303,24,"0"+(i+1));art.text(canvas,Atlas.PLACE[i],x+13,336,16,SEA,SERIF);
                art.text(canvas,Atlas.REGION[i],x+13,378,25,INK,CAPS);art.text(canvas,counts[i]+" 张  ›",x+211,379,17,RED,CAPS);
            }
        }else{
            if(postcards.isEmpty()){art.stamp(canvas,500,220,46,"00");center(canvas,"这里还没有明信片",500,315,25,INK);center(canvas,"在这里骑一程，就能寄回第一张。",500,355,16,SEA);return;}
            for(int i=0;i<3&&host.journalPage*3+i<postcards.size();i++){org.json.JSONObject card=postcards.get(host.journalPage*3+i);float x=25+i*320;
                tile(canvas,x,132,x+305,370,false);canvas.save();canvas.translate(x+5,140);Postcard.draw(canvas,art,card,295,162.25f);canvas.restore();
                art.text(canvas,"N° "+card.optInt("serial"),x+10,342,20,INK,SERIF);art.text(canvas,card.optString("date"),x+172,342,16,SEA,CAPS);}
            if(host.journalPage>0)button(canvas,25,403,230,479,"‹  较新",SEA);
            if((host.journalPage+1)*3<postcards.size())button(canvas,760,403,974,479,"较早  ›",SEA);
            center(canvas,(host.journalPage+1)+"  /  "+((postcards.size()+2)/3),500,451,19,INK);
        }
    }
    void drawGarage(Canvas canvas){
        int[] colors={SEA,GOLD,0xff607763,0xff71617c};
        for(int index=0;index<4;index++){float left=24+240*index;tile(canvas,left,105,left+227,343,bike==index);
            art.dot(canvas,left+112,194,70,mix(colors[index],PAPER,.75f));art.bicycle(canvas,left+105,254,.83f,index);
            center(canvas,Atlas.BIKE[index],left+114,284,20,INK);center(canvas,host.book.bike()==index?"正在骑":host.book.owned(index)?"已入库":Atlas.PRICE[index]+" 枚邮票",left+114,317,16,RED);
        }
        art.text(canvas,Atlas.HANDLING[bike],28,381,21,INK,CAPS);
        button(canvas,25,408,390,482,"车饰与轮组改装   ›",SEA);
        button(canvas,622,408,970,482,host.book.bike()==bike?"正在使用":host.book.owned(bike)?"换乘这辆车":"解锁 · "+Atlas.PRICE[bike]+" 枚邮票",RED);
    }
}
