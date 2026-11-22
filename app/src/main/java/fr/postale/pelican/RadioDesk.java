package fr.postale.pelican;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import static fr.postale.pelican.PrintShop.*;

final class RadioDesk extends LinearLayout {
    final PostOffice host;
    final String[] names={"配乐","环境声","车轮","动作音效"};
    RadioDesk(PostOffice host){
        super(host);this.host=host;setOrientation(VERTICAL);setBackground(host.print(Letterpress.FOLIO,PAPER));
        setPadding(Math.max(host.dp(12),host.cutLeft),host.dp(4),Math.max(host.dp(12),host.cutRight),host.dp(4));
        LinearLayout head=new LinearLayout(host);head.setGravity(Gravity.CENTER_VERTICAL);addView(head,new LayoutParams(-1,host.dp(47)));
        Button back=host.button("‹ 返回",false);head.addView(back);back.setOnClickListener(v->host.onBackPressed());
        TextView title=host.label("   海岸调音台",22,INK,SERIF);head.addView(title,new LayoutParams(0,-2,1));
        Button haptic=host.button("触感 "+(host.book.flag("haptic")?"开":"关"),false);head.addView(haptic);haptic.setOnClickListener(v->{host.book.flag("haptic",!host.book.flag("haptic"));haptic.setText("触感 "+(host.book.flag("haptic")?"开":"关"));host.feedback(Ride.STAMP);});
        LinearLayout body=new LinearLayout(host);addView(body,new LayoutParams(-1,0,1));LinearLayout strips=new LinearLayout(host);strips.setOrientation(VERTICAL);body.addView(strips,new LayoutParams(0,-1,1));
        for(int index=0;index<4;index++)strip(strips,index);
        body.addView(new FieldGuide(host),new LayoutParams(0,-1,1.17f));
    }
    private void strip(LinearLayout stack,int index){
        LinearLayout group=new LinearLayout(host);group.setOrientation(VERTICAL);group.setGravity(Gravity.CENTER_VERTICAL);group.setPadding(host.dp(9),0,host.dp(12),0);stack.addView(group,new LayoutParams(-1,0,1));
        LinearLayout header=new LinearLayout(host);group.addView(header);
        TextView name=host.label(names[index],15,INK,CAPS),value=host.label(host.book.volume(index)+"%",14,RED,CAPS);
        header.addView(name,new LayoutParams(0,-2,1));header.addView(value);
        SeekBar bar=new SeekBar(host);bar.setMax(100);bar.setProgress(host.book.volume(index));bar.setContentDescription(names[index]+"音量");bar.setProgressTintList(ColorStateList.valueOf(SEA));bar.setThumbTintList(ColorStateList.valueOf(RED));group.addView(bar,new LayoutParams(-1,host.dp(32)));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar seek,int level,boolean user){if(!user)return;host.book.volume(index,level);value.setText(level+"%");host.focusAudio();host.syncSound();}
            public void onStartTrackingTouch(SeekBar seek){}
            public void onStopTrackingTouch(SeekBar seek){if(host.active&&host.focused)host.sound.audition(index);}
        });
    }
    static final class FieldGuide extends View {
        final PrintShop art;
        static final String[] LABELS={"上滑 · 跳跃","下滑 · 低头 / 速降","右划 · 响铃","左长按 · 持续低头","右长按 · 起飞滑翔","满鲜 · 自动吸鱼"};
        FieldGuide(PostOffice host){super(host);art=host.art;setContentDescription(android.text.TextUtils.join("；",LABELS));}
        @Override protected void onDraw(Canvas canvas){
            float unit=Math.min(getWidth()/376f,getHeight()/272f);canvas.save();canvas.translate((getWidth()-376*unit)/2,(getHeight()-272*unit)/2);canvas.scale(unit,unit);
            for(int index=0;index<6;index++){
                int left=(index%2)*188,top=(index/2)*90;canvas.save();canvas.translate(left,top);
                art.box(canvas,2,2,183,86,0xffe8ddc3);art.line(canvas,8,63,176,63,.8f,0xffbcad93);
                art.courier(canvas,57,60,.195f,index==1||index==3?1:index==4?3:index==0?2:0,index,0,255);
                float pos=index==3?108:144;
                if(index<3){
                    float dx=index==2?26:0,dy=index==0?-24:index==1?24:0;
                    float x=index==2?122:143,y=index==1?20:43;
                    art.dot(canvas,x,y,4,RED);art.line(canvas,x,y,x+dx,y+dy,2.6f,RED);
                    float endX=x+dx,endY=y+dy;art.line(canvas,endX,endY,endX-dx*.28f+dy*.22f,endY-dy*.28f-dx*.22f,2,RED);
                    art.line(canvas,endX,endY,endX-dx*.28f-dy*.22f,endY-dy*.28f+dx*.22f,2,RED);
                }else if(index<5){art.box(canvas,97,24,165,51,INK);art.box(canvas,100,27,162,48,PAPER);art.box(canvas,index==3?101:132,28,index==3?130:161,47,0xffa8c2af);art.dot(canvas,pos+3,38,6,RED);}
                else{art.prop(canvas,Ride.FISH,125,30);art.prop(canvas,Ride.GOLD,148,40);art.line(canvas,100,41,119,35,2,GOLD);}
                art.text(canvas,LABELS[index],10,80,12,INK,CAPS);canvas.restore();
            }
            canvas.restore();
        }
    }
}
