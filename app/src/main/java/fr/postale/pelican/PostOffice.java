package fr.postale.pelican;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.RippleDrawable;
import android.media.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.time.LocalDate;
import java.util.Locale;
import org.json.*;

public final class PostOffice extends Activity {
    PrintShop art;Logbook book;Soundscape sound;Ride ride;RoadView road;FrameLayout root;LinearLayout sheet;View plate;CruiseView cruise;int cutLeft,cutRight,cutTop,cutBottom,shopShelf;
    String screen="",returnPage="home";int region,weather=-1,roamPerk=-1,mode,albumRegion,journalPage,previewRegion;boolean active,focused,exporting;JSONObject currentCard;long pulseTime;AudioManager audio;AudioFocusRequest focusRequest;
    static final int MATCH=-1, WRAP=-2;
    @Override public void onCreate(Bundle saved){super.onCreate(saved);WindowManager.LayoutParams layout=getWindow().getAttributes();layout.layoutInDisplayCutoutMode=android.os.Build.VERSION.SDK_INT>=30?WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS:WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;getWindow().setAttributes(layout);if(android.os.Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);immersive();setVolumeControlStream(AudioManager.STREAM_MUSIC);art=new PrintShop(this);book=new Logbook(this);art.outfit=book.number("look");sound=new Soundscape(this);audio=(AudioManager)getSystemService(AUDIO_SERVICE);
        focusRequest=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setOnAudioFocusChangeListener(change->{if(change==AudioManager.AUDIOFOCUS_GAIN){focused=true;syncSound();}else {focused=false;sound.quiet();if(screen.equals("ride"))pauseRide();}}).build();
        root=new FrameLayout(this);root.setBackgroundColor(PrintShop.PAPER);root.setOnApplyWindowInsetsListener((view,insets)->{DisplayCutout cut=insets.getDisplayCutout();cutLeft=cut==null?0:cut.getSafeInsetLeft();cutRight=cut==null?0:cut.getSafeInsetRight();cutTop=cut==null?0:cut.getSafeInsetTop();cutBottom=cut==null?0:cut.getSafeInsetBottom();applyMargins();return insets;});setContentView(root);
        ride=book.restore();if(ride!=null){region=ride.region;mode=ride.mode;pauseRide();}else home();}
    void applyMargins(){root.setPadding(0,0,0,0);}
    void immersive(){getWindow().getDecorView().setSystemUiVisibility(5894);}
    @Override public void onWindowFocusChanged(boolean has){super.onWindowFocusChanged(has);if(has){immersive();if(active){focusAudio();syncSound();}}else if(road!=null){road.cancelGestures();}}
    @Override protected void onResume(){super.onResume();active=true;if(cruise!=null)cruise.animateScene(true);focusAudio();syncSound();}
    void focusAudio(){boolean wanted=book.volume(0)+book.volume(1)+book.volume(2)+book.volume(3)>0;if(active&&wanted&&!focused)focused=audio.requestAudioFocus(focusRequest)==AudioManager.AUDIOFOCUS_REQUEST_GRANTED;if(!wanted&&focused){audio.abandonAudioFocusRequest(focusRequest);focused=false;}}
    @Override protected void onPause(){active=false;if(cruise!=null)cruise.animateScene(false);if(screen.equals("ride"))pauseRide();if(ride!=null&&ride.phase!=Ride.DONE)book.checkpoint(ride);sound.quiet();audio.abandonAudioFocusRequest(focusRequest);focused=false;super.onPause();}
    @Override protected void onDestroy(){sound.close();super.onDestroy();}
    void syncSound(){for(int trackIndex=0;trackIndex<4;trackIndex++)sound.gain(trackIndex,book.volume(trackIndex));if(!active||!focused)return;boolean moving=screen.equals("ride")&&ride!=null;int track=R.raw.office;if(moving)track=ride.region==0?(ride.weather==1?R.raw.rain:PrintShop.night(ride.hour())>.25?R.raw.dusk:R.raw.coast):ride.region==1?R.raw.town:R.raw.alps;
        sound.music(book.volume(0)>0&&!screen.equals("pause")?track:0);boolean env=moving&&book.volume(1)>0;sound.bed(env?(ride.weather==1?3:ride.weather==4?2:ride.region):-1,moving&&book.volume(2)>0&&ride.grounded(),moving?Math.max(.65f,Math.min(1.85f,ride.speed/174)):1);}
    void feedback(int event){if(active&&focused&&book.volume(3)>0)sound.cue(event);if(active&&book.flag("haptic")&&(event&(Ride.BUMP|Ride.BELL|Ride.STAMP))!=0)root.performHapticFeedback((event&Ride.BUMP)!=0?HapticFeedbackConstants.LONG_PRESS:HapticFeedbackConstants.CLOCK_TICK);}
    int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    void wipe(String page){if(cruise!=null){cruise.animateScene(false);cruise=null;}if(road!=null){road.alive=false;road=null;}root.removeAllViews();screen=page;applyMargins();syncSound();}
    TextView label(String words,float size,int ink,Typeface font){TextView text=new TextView(this);text.setText(words);text.setTextSize(size);text.setTextColor(ink);text.setTypeface(font);text.setIncludeFontPadding(false);return text;}
    void panel(String page,String title,String subtitle,int place){wipe(page);previewRegion=place;LinearLayout spread=new LinearLayout(this);spread.setOrientation(LinearLayout.HORIZONTAL);root.addView(spread,new FrameLayout.LayoutParams(MATCH,MATCH));
        plate=new View(this){@Override public void onDraw(Canvas canvas){super.onDraw(canvas);art.folio(canvas,getWidth(),getHeight(),page);}};plate.setContentDescription(title+"主题邮票");spread.addView(plate,new LinearLayout.LayoutParams(0,MATCH,.37f));
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);spread.addView(scroll,new LinearLayout.LayoutParams(0,MATCH,.63f));sheet=new LinearLayout(this);sheet.setOrientation(LinearLayout.VERTICAL);sheet.setGravity(Gravity.CENTER_VERTICAL);sheet.setPadding(dp(22),dp(12),dp(22),dp(14));sheet.setBackground(print(Letterpress.FOLIO,PrintShop.PAPER));scroll.addView(sheet);TextView heading=label(title,28,PrintShop.INK,Typeface.create("serif",Typeface.BOLD));heading.setLetterSpacing(.05f);heading.setAccessibilityHeading(true);sheet.addView(heading);note(subtitle);}
    void note(String words){TextView body=label(words,13,PrintShop.INK,PrintShop.SANS);body.setLineSpacing(dp(2),1);body.setPadding(0,dp(4),0,dp(7));sheet.addView(body);}
    Letterpress print(int kind,int ink){return new Letterpress(kind,ink,art,getResources().getDisplayMetrics().density);}
    void surface(Button button,int kind,int ink){button.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x447ea59b),print(kind,ink),null));}
    Button button(String words,boolean primary){Button button=new Button(this);button.setText(words);button.setAllCaps(false);button.setTextSize(15);button.setTextColor(primary?PrintShop.PAPER:PrintShop.INK);button.setTypeface(PrintShop.CAPS);button.setMinHeight(dp(44));button.setMinimumHeight(dp(44));button.setMinWidth(0);button.setMinimumWidth(0);button.setGravity(Gravity.CENTER);button.setPadding(dp(9),dp(5),dp(9),dp(5));button.setStateListAnimator(null);surface(button,primary?Letterpress.TICKET:Letterpress.PAPER_TAB,primary?PrintShop.INK:PrintShop.PAPER);return button;}
    Button action(LinearLayout group,String words,boolean primary,Runnable run){Button button=button(words,primary);boolean horizontal=group.getOrientation()==LinearLayout.HORIZONTAL;LinearLayout.LayoutParams lp=horizontal?new LinearLayout.LayoutParams(0,WRAP,1):new LinearLayout.LayoutParams(MATCH,WRAP);lp.setMargins(0,dp(3),horizontal?dp(4):0,dp(2));group.addView(button,lp);button.setOnClickListener(view->{feedback(Ride.PAGE);run.run();});return button;}
    LinearLayout row(){LinearLayout group=new LinearLayout(this);group.setOrientation(LinearLayout.HORIZONTAL);sheet.addView(group);return group;}
    void secondary(String words,Runnable run){action(sheet,words,false,run);}void mainAction(String words,Runnable run){action(sheet,words,true,run);}void toast(String message){Toast.makeText(this,message,Toast.LENGTH_SHORT).show();}
    void home(){
        wipe("home");art.currentBike=book.bike();region=book.unlocked();MailCover postcard=new MailCover(this,region);
        root.addView(postcard,new FrameLayout.LayoutParams(MATCH,MATCH));cruise=postcard.scene;cruise.animateScene(active);
    }
    void coverAction(int slot){
        feedback(Ride.PAGE);
        switch(slot){
            case 0:mode=Ride.TOUR;region=book.unlocked();startRide();break;
            case 1:openMap(Ride.TOUR);break;
            case 2:journalPage=0;journal();break;
            case 3:garage();break;
            case 4:companion();break;
            case 6:shopShelf=0;shop();break;
            case 5:returnPage="home";settings();break;
        }
    }
    void openMap(int selected){mode=selected;region=mode==Ride.TOUR?book.unlocked():region;map();}
    void board(String page,int type){wipe(page);root.addView(new CounterWindow(this,type),new FrameLayout.LayoutParams(MATCH,MATCH));}
    void map(){board("map",CounterWindow.MAP);}
    void startRide(){int today=(int)LocalDate.now().toEpochDay();long seed=mode==Ride.ENDLESS?today*1009L+region:System.nanoTime();ride=new Ride(mode,region,mode==Ride.ENDLESS?0:book.bike(),mode==Ride.ROAM?weather:-1,today,seed,book.number("hits")>book.number("trips")*2);ride.startClock(java.time.LocalTime.now());if(mode==Ride.ROAM&&roamPerk>=0)ride.levels[roamPerk]=1;book.dispatch(ride);play();}
    void overlay(View view,int gravity,int width,int height,int left,int top,int right,int bottom){FrameLayout.LayoutParams params=new FrameLayout.LayoutParams(width<0?width:dp(width),height<0?height:dp(height),gravity);params.setMargins(dp(left),dp(top),dp(right),dp(bottom));root.addView(view,params);}
    Button pad(String glyph,String description,int ink){
        Button key=button(glyph,true);surface(key,Letterpress.MEDAL,ink);key.setContentDescription(description);key.setTypeface(PrintShop.CAPS);key.setTextSize(13);key.setPadding(0,0,0,0);return key;
    }
    void play(){ride.clearKeys();wipe("ride");road=new RoadView(this,ride);root.addView(road,new FrameLayout.LayoutParams(MATCH,MATCH));
        Button pause=pad("Ⅱ","暂停骑行",PrintShop.INK);overlay(pause,Gravity.TOP|Gravity.RIGHT,48,48,0,4+(int)Math.ceil(cutTop/getResources().getDisplayMetrics().density),7+(int)Math.ceil(cutRight/getResources().getDisplayMetrics().density),0);pause.setOnClickListener(view->pauseRide());
        pulseTime=0;syncSound();
    }
    void pulse(){long now=android.os.SystemClock.uptimeMillis();if(now-pulseTime<200)return;pulseTime=now;syncSound();}
    void arrived(RoadView from){if(road!=from||ride==null)return;if(ride.phase==Ride.DONE)finishRide();}
    void pauseRide(){if(ride==null){home();return;}if(ride.phase==Ride.DONE){finishRide();return;}ride.clearKeys();book.checkpoint(ride);board("pause",CounterWindow.PAUSE);}
    void confirmEnd(){new AlertDialog.Builder(this).setTitle("在这里寄出明信片？").setMessage("会按已骑里程结算，本次骑行不能再继续。").setNegativeButton("再想想",null).setPositiveButton("结算旅程",(dialog,which)->finishRide()).show();}
    void finishRide(){if(ride==null)return;ride.phase=Ride.DONE;currentCard=book.finish(ride);ride=null;feedback(Ride.STAMP);card(false);}
    void garage(){board("garage",CounterWindow.GARAGE);}
    void shop(){board("shop",CounterWindow.SHOP);}
    void parts(){board("parts",CounterWindow.PARTS);}
    void journal(){board("journal",CounterWindow.JOURNAL);}
    void album(){board("album",CounterWindow.ALBUM);}
    void companion(){board("gull",CounterWindow.GULL);}
    void settings(){wipe("settings");root.addView(new RadioDesk(this),new FrameLayout.LayoutParams(MATCH,MATCH));}
    void card(boolean history){wipe(history?"history":"result");LinearLayout page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);page.setBackground(print(Letterpress.FOLIO,PrintShop.PAPER));page.setPadding(dp(8),dp(4),dp(8),dp(4));root.addView(page,new FrameLayout.LayoutParams(MATCH,MATCH));View image=new View(this){@Override public void onDraw(Canvas canvas){float scale=Math.min(getWidth()/800f,getHeight()/440f);canvas.save();canvas.translate((getWidth()-800*scale)/2,(getHeight()-440*scale)/2);Postcard.draw(canvas,art,currentCard,800*scale,440*scale);canvas.restore();}};image.setContentDescription("寄自"+Atlas.REGION[currentCard.optInt("region")]+"的明信片，"+PrintShop.km(currentCard.optInt("meters"))+"，"+currentCard.optString("style")+"，获得邮票 "+currentCard.optInt("reward")+" 枚、沙丁鱼 "+currentCard.optInt("fish")+" 条");page.addView(image,new LinearLayout.LayoutParams(MATCH,0,1));LinearLayout bar=new LinearLayout(this);page.addView(bar);if(!history)action(bar,"再骑一程",true,this::startRide);action(bar,"存入相册",false,()->export(false));action(bar,"保存并分享",false,()->export(true));action(bar,history?"返回手账":"返回邮局",true,()->{if(history)album();else home();});}
    void export(boolean share){if(exporting)return;exporting=true;JSONObject snapshot=currentCard;Bitmap bitmap=Bitmap.createBitmap(1920,1056,Bitmap.Config.ARGB_8888);Postcard.draw(new Canvas(bitmap),art,snapshot,1920,1056);new Thread(()->{try{Uri uri=Postcard.save(getApplicationContext(),bitmap,snapshot.optInt("serial"));runOnUiThread(()->{exporting=false;if(isDestroyed()||isFinishing())return;if(share&&active){Intent send=new Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);send.setClipData(ClipData.newRawUri("明信片",uri));startActivity(Intent.createChooser(send,"寄出旅行明信片"));}else toast("已保存到相册 · Pelican Postale");});}catch(Exception problem){runOnUiThread(()->{exporting=false;if(!isDestroyed())toast("保存失败，请检查可用存储空间后重试");});}finally{bitmap.recycle();}},"postcard-export").start();}
    @Override public void onBackPressed(){switch(screen){case "ride":pauseRide();break;case "pause":play();break;case "history":album();break;case "album":journal();break;case "parts":garage();break;case "settings":if(returnPage.equals("pause"))pauseRide();else home();break;case "home":super.onBackPressed();break;default:home();}}
    @Override public boolean dispatchKeyEvent(KeyEvent key){if(screen.equals("ride")){boolean down=key.getAction()==KeyEvent.ACTION_DOWN;switch(key.getKeyCode()){case KeyEvent.KEYCODE_SPACE:if(down&&key.getRepeatCount()==0)ride.jump();if(!down)ride.jumpHeld=false;return true;case KeyEvent.KEYCODE_DPAD_DOWN:ride.duck=down;return true;case KeyEvent.KEYCODE_B:if(down&&key.getRepeatCount()==0)ride.bell();return true;}}return super.dispatchKeyEvent(key);}
}
