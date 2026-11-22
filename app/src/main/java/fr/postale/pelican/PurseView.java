package fr.postale.pelican;

import android.graphics.Canvas;
import android.view.View;
import static fr.postale.pelican.PrintShop.*;

final class PurseView extends View {
    final PrintShop art;final String stamps,fish;
    PurseView(PostOffice host){
        super(host);art=host.art;stamps=Integer.toString(host.book.number("stamps"));fish=Long.toString(host.book.bank());
        setContentDescription("钱包：邮票 "+stamps+" 枚，沙丁鱼 "+fish+" 条");
    }
    @Override protected void onDraw(Canvas canvas){
        float factor=Math.min(getWidth()/282f,getHeight()/58f);canvas.save();canvas.scale(factor,factor);
        art.box(canvas,0,2,282,55,INK);art.line(canvas,143,9,143,47,1,0xff62837f);
        art.box(canvas,10,13,36,43,PAPER);art.box(canvas,13,16,33,40,RED);
        for(int edge=14;edge<36;edge+=6){art.dot(canvas,edge,13,1.3f,INK);art.dot(canvas,edge,43,1.3f,INK);}
        art.gull(canvas,22.5f,29,0);art.text(canvas,"邮票",46,20,10,PAPER,CAPS);art.text(canvas,stamps,45,44,23,GOLD,SERIF);
        art.prop(canvas,Ride.FISH,165,30);art.text(canvas,"沙丁鱼",189,20,10,PAPER,CAPS);art.text(canvas,fish,188,44,22,PAPER,SERIF);canvas.restore();
    }
}
