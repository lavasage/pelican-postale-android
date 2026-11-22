package fr.postale.pelican;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.io.*;
import java.time.LocalDate;
import org.json.*;

final class Logbook {
    final SharedPreferences prefs;
    Logbook(Context context){
        prefs=context.getSharedPreferences("coastal-mail.v1",0);
        if(!prefs.contains("bank")){JSONArray history=cards();long balance=0;
            for(int index=0;index<history.length();index++){JSONObject card=history.optJSONObject(index);if(card!=null)balance+=Math.max(0,card.optInt("fish"));}
            prefs.edit().putLong("bank",balance).apply();
        }
    }
    long bank(){return prefs.getLong("bank",0);}
    int kit(){return number("wheel."+bike());}
    boolean hasItem(int id){return (number("closet")&(1<<id))!=0;}
    int packed(){return prefs.getInt("meal",-1);}
    String trade(int id){
        if(Outfitters.chapter(id)>unlocked())return "尚未解锁该地区";
        Outfitters item=Outfitters.STOCK[id];int price=item.cost(kit());
        SharedPreferences.Editor edit=prefs.edit();
        if(item.group<=Outfitters.TRIM&&hasItem(id)){
            int look=number("look");boolean takeOff=Outfitters.worn(look,item.group)==id;
            edit.putInt("look",Outfitters.equip(look,item.group,takeOff?-1:id)).apply();return takeOff?"已收回衣箱":"已换装";
        }
        if(item.group==Outfitters.MEAL&&packed()>=0)return "邮袋已备好点心，下一次旅行或漫游会使用";
        if(item.group==Outfitters.KIT&&kit()>=3)return "当前车型已装好三级轮组";
        if(bank()<price)return "还差 "+(price-bank())+" 条沙丁鱼";
        edit.putLong("bank",bank()-price);
        if(item.group<=Outfitters.TRIM)edit.putInt("closet",number("closet")|(1<<id)).putInt("look",Outfitters.equip(number("look"),item.group,id));
        else if(item.group==Outfitters.MEAL)edit.putInt("meal",id);
        else edit.putInt("wheel."+bike(),kit()+1);
        edit.apply();return item.group==Outfitters.MEAL?"已打包，下次出发使用":"已装配";
    }
    void dispatch(Ride ride){
        Outfitters.provision(ride,number("look"),packed(),kit());
        SharedPreferences.Editor edit=prefs.edit();if(ride.mode!=Ride.ENDLESS)edit.remove("meal");
        saveRun(ride,edit);
    }
    int number(String key){return prefs.getInt(key,0);}
    boolean flag(String key){return prefs.getBoolean(key,true);}
    private static final int[] DEFAULT_VOLUME={24,34,24,56};
    private static final String[] LEGACY_SWITCH={"music","ambience","effects","effects"};
    int volume(int track){return prefs.getInt("volume."+track,flag(LEGACY_SWITCH[track])?DEFAULT_VOLUME[track]:0);}
    void volume(int track,int value){prefs.edit().putInt("volume."+track,Math.max(0,Math.min(100,value))).apply();}
    void flag(String key,boolean value){prefs.edit().putBoolean(key,value).apply();}
    int bike(){return number("bike");}
    int unlocked(){return Math.min(2,number("chapter"));}
    boolean owned(int bike){return ((prefs.getInt("garage",1)>>bike)&1)!=0;}
    boolean equip(int bike){int purse=number("stamps");if(!owned(bike)&&purse<Atlas.PRICE[bike])return false;
        SharedPreferences.Editor edit=prefs.edit();if(!owned(bike))edit.putInt("stamps",purse-Atlas.PRICE[bike]).putInt("garage",prefs.getInt("garage",1)|(1<<bike));edit.putInt("bike",bike).apply();return true;}
    JSONArray cards(){try{return new JSONArray(prefs.getString("cards","[]"));}catch(JSONException invalid){return new JSONArray();}}
    void checkpoint(Ride ride){saveRun(ride,prefs.edit());}
    private void saveRun(Ride ride,SharedPreferences.Editor edit){try{ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(ObjectOutputStream stream=new ObjectOutputStream(bytes)){stream.writeObject(ride);}edit.putString("run",Base64.encodeToString(bytes.toByteArray(),Base64.NO_WRAP)).apply();}catch(IOException invalid){throw new IllegalStateException("Cannot save ride",invalid);}}
    Ride restore(){String raw=prefs.getString("run",null);if(raw==null)return null;try(ObjectInputStream stream=new ObjectInputStream(new ByteArrayInputStream(Base64.decode(raw,Base64.DEFAULT)))){Ride ride=(Ride)stream.readObject();if(ride.resumeCompatible())return ride;}catch(Exception ignored){}prefs.edit().remove("run").apply();return null;}
    static String recordKey(int mode,int region){return "record."+mode+"."+region;}
    JSONObject finish(Ride ride){
        int distance=(int)ride.meters(),serial=number("trips")+1;
        int reward=ride.stamps();
        int best=number(recordKey(ride.mode,ride.region));String style=ride.style();
        String quote=ride.delivered?"信送到了。这次的明信片，我要盖两枚邮戳。":ride.perfect>=5?"鱼鳞闪过的那一刻，你总是接得刚好。":ride.rings>=4?"记得那阵风吗？它托着我们飞了好远。":ride.flags>=2?"下回遇到彩旗，我们一起低低头吧。":distance>best&&best>0?"又骑得比上一次远了一点。":ride.hits==0?"一路稳稳当当，海风也安安静静。":"今天就把风景寄到这里，下封信再见。";
        JSONObject card=new JSONObject();try{card.put("newRegion",ride.delivered&&ride.mode==Ride.TOUR&&ride.region==unlocked()&&ride.region<2?ride.region+1:-1).put("milesStamp",ride.mileageStamps()).put("fishStamp",ride.fishStamps()).put("dropStamp",ride.deliveryStamps()).put("look",ride.look).put("serial",serial).put("region",ride.region).put("mode",ride.mode).put("bike",ride.bike).put("meters",distance).put("fish",ride.earned).put("weather",ride.weather).put("hour",(int)ride.hour()).put("style",style).put("quote",quote).put("date",LocalDate.now().toString()).put("reward",reward).put("delivered",ride.delivered);}catch(JSONException impossible){throw new IllegalStateException(impossible);}
        JSONArray list=cards();list.put(card);SharedPreferences.Editor edit=prefs.edit().remove("run").putString("cards",list.toString()).putInt("trips",serial).putLong("distance",prefs.getLong("distance",0)+distance).putInt("stamps",number("stamps")+reward).putInt(recordKey(ride.mode,ride.region),Math.max(best,distance)).putInt("perfect",number("perfect")+ride.perfect).putInt("jumps",number("jumps")+ride.jumps).putInt("hits",number("hits")+ride.hits).putInt("rings",number("rings")+ride.rings).putInt("visited",number("visited")|1<<ride.region).putInt("style."+style,number("style."+style)+1);
        if(ride.delivered&&ride.mode==Ride.TOUR)edit.putInt("seals",number("seals")|1<<ride.region).putInt("chapter",Math.max(unlocked(),Math.min(2,ride.region+1)));
        edit.putLong("bank",bank()+ride.earned).apply();return card;
    }
}
