package fr.postale.pelican;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.util.Scanner;

final class MailCover extends ViewGroup {
    static final int WIDTH=1200,HEIGHT=664;
    static final String[] ACTIONS={"depart","map","journal","garage","gull","settings","shop"};
    static final String[] LABELS={"盖戳启程","选择邮路","旅行手账","自行车铺","小鸥观察簿","声音与操作","邮差商店"};
    final RectF[] keys=new RectF[ACTIONS.length];
    final CruiseView scene;

    MailCover(PostOffice host,int region){
        super(host);
        JSONObject layout;
        try(InputStream input=getResources().getAssets().open("cover_layout.json");
            Scanner reader=new Scanner(input,"UTF-8")){
            layout=new JSONObject(reader.useDelimiter("\\A").next());
            scene=new CruiseView(host,host.art,region,rect(layout,"scene"));
            addView(scene);
            for(int index=0;index<ACTIONS.length;index++){
                final int slot=index;keys[index]=rect(layout,ACTIONS[index]);
                Button hotspot=new Button(host);hotspot.setText("");hotspot.setContentDescription(LABELS[index]);hotspot.setStateListAnimator(null);
                hotspot.setBackground(new RippleDrawable(ColorStateList.valueOf(0x448b694b),new ColorDrawable(Color.TRANSPARENT),new ColorDrawable(Color.WHITE)));
                hotspot.setOnClickListener(view->host.coverAction(slot));addView(hotspot);
            }
        }catch(Exception invalid){throw new IllegalStateException("Invalid postcard layout",invalid);}
    }
    private static RectF rect(JSONObject layout,String name)throws org.json.JSONException{
        JSONArray coords=layout.getJSONArray(name);
        return new RectF(coords.getInt(0),coords.getInt(1),coords.getInt(2),coords.getInt(3));
    }
    static float scale(int width,int height){return Math.min(width/(float)WIDTH,height/(float)HEIGHT);}
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        int width=MeasureSpec.getSize(widthSpec),height=MeasureSpec.getSize(heightSpec);setMeasuredDimension(width,height);
        scene.measure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(height,MeasureSpec.EXACTLY));
        float factor=scale(width,height);
        for(int index=0;index<keys.length;index++)getChildAt(index+1).measure(
            MeasureSpec.makeMeasureSpec(Math.round(keys[index].width()*factor),MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(Math.round(keys[index].height()*factor),MeasureSpec.EXACTLY));
    }
    @Override protected void onLayout(boolean changed,int left,int top,int right,int bottom){
        int width=right-left,height=bottom-top;scene.layout(0,0,width,height);float factor=scale(width,height);
        float margin=width-WIDTH*factor,head=(height-HEIGHT*factor)/2;
        for(int index=0;index<keys.length;index++){
            int x=Math.round(margin+keys[index].left*factor),y=Math.round(head+keys[index].top*factor);
            View target=getChildAt(index+1);target.layout(x,y,x+target.getMeasuredWidth(),y+target.getMeasuredHeight());
        }
    }
}
