package fr.postale.pelican;

import android.app.*;
import android.content.*;
import android.content.pm.ActivityInfo;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.io.*;
import org.json.*;

/** Render real Android layouts on the test device without taking its physical display. */
public final class GalleryProof extends Instrumentation {
    private PostOffice host;
    private int width=2800,height=1260;
    public void onCreate(Bundle args){super.onCreate(args);start();}
    public void onStart(){
        Bundle report=new Bundle();
        runOnMainSync(()->{try{exercise();report.putString("gallery","PASS");}catch(Throwable e){report.putString("gallery",android.util.Log.getStackTraceString(e));}});
        finish("PASS".equals(report.getString("gallery"))?Activity.RESULT_OK:Activity.RESULT_CANCELED,report);
    }
    private void exercise() throws Exception{
        Context context=getTargetContext();if(!context.getPackageName().endsWith(".proofkit"))throw new AssertionError("Fixture sandbox");
        Intent intent=new Intent(context,PostOffice.class);
        ActivityInfo info=context.getPackageManager().getActivityInfo(intent.getComponent(),0);
        host=(PostOffice)newActivity(PostOffice.class,context,null,(Application)context.getApplicationContext(),intent,info,"Proof",null,null,null);
        host.setTheme(android.R.style.Theme_Material_Light_NoActionBar);
        host.sound=new Soundscape(host);host.art=new PrintShop(host);host.book=new Logbook(host);host.root=new FrameLayout(host);
        JSONArray cards=new JSONArray();
        for(int i=0;i<3;i++)cards.put(new JSONObject().put("region",i).put("serial",i+1).put("bike",i).put("date","2026-11-23").put("meters",310).put("hour",10).put("mode",0).put("quote","一张来自路上的明信片。"));
        host.book.prefs.edit().clear().putLong("bank",2866).putInt("chapter",2).putInt("garage",15).putInt("trips",3).putInt("stamps",38).putInt("jumps",27).putInt("perfect",18).putInt("rings",7).putInt("hits",4).putString("cards",cards.toString()).commit();
        host.home();shot("cover");width=1920;height=1200;shot("cover-tablet");width=2800;height=1260;
        click("自行车铺");shot("bikes");click("午夜特快号");click("选择午夜特快号");click("车饰与轮组改装");shot("parts");host.home();
        click("邮差商店");shot("fitting");click("切换试穿姿势");shot("crouch");click("切换试穿姿势");shot("glide");
        click("预览雪线耳罩");shot("muffs");click("餐饮柜");shot("picnic");click("随身道具");shot("supply");
        click("衣帽间");click("切换地区货架");click("预览海军条纹背心");click("切换试穿姿势");shot("vest-standing");
        click("切换试穿姿势");shot("vest-crouch");click("购买并装配   ·   128 条鱼");
        if(host.book.bank()!=2738||Outfitters.worn(host.book.number("look"),0)!=0)throw new AssertionError("Purchase");
        host.home();click("旅行手账");shot("journal");click("柠檬小镇 · 1 张");shot("album");click("明信片 2");shot("postcard");
        host.onBackPressed();if(!host.screen.equals("album"))throw new AssertionError("Archive back");
        host.home();click("小鸥观察簿");shot("gull");host.home();click("声音与操作");shot("mixer");
        host.home();click("选择邮路");shot("map");click("柠檬小镇");click("开始骑行");
        host.ride.startClock(java.time.LocalTime.NOON);for(int i=0;i<72;i++)host.ride.tick(1f/60);shot("ride");
        host.ride.dip();shot("ride-crouch");host.ride.fresh=100;host.ride.tick(1f/60);shot("fever");
        host.pauseRide();shot("pause");click("声音与操作");shot("pause-mixer");host.onBackPressed();click("继续骑行");
        host.finishRide();shot("result");
    }
    private View find(View view,String label){
        if(label.contentEquals(view.getContentDescription()==null?"":view.getContentDescription()))return view;
        if(view instanceof Button&&label.contentEquals(((Button)view).getText()))return view;
        if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++){View target=find(group.getChildAt(i),label);if(target!=null)return target;}}
        return null;
    }
    private void click(String label){
        View target=find(host.root,label);if(target==null||!target.performClick())throw new AssertionError("Missing action "+label+" at "+host.screen);
    }
    private void shot(String name)throws Exception{
        host.root.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));host.root.layout(0,0,width,height);
        Bitmap frame=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);host.root.draw(new Canvas(frame));
        try(OutputStream out=new FileOutputStream(new File(host.getExternalFilesDir(null),name+".png"))){frame.compress(Bitmap.CompressFormat.PNG,100,out);}finally{frame.recycle();}
    }
}
