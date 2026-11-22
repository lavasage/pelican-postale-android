package fr.postale.pelican;

import android.graphics.*;
import android.content.*;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.*;
import java.util.Locale;
import org.json.JSONObject;

final class Postcard {
    static void draw(Canvas canvas,PrintShop art,JSONObject card,float width,float height){
        canvas.save();canvas.scale(width/800,height/440);art.box(canvas,0,0,800,440,PrintShop.PAPER);
        for(int index=0;index<40;index++){int ink=index%2==0?PrintShop.RED:PrintShop.INK;art.line(canvas,index*24-8,0,index*24-2,8,5,ink);art.line(canvas,index*24-8,432,index*24-2,440,5,ink);}
        int region=card.optInt("region");canvas.save();canvas.translate(18,26);canvas.clipRect(0,0,385,360);float hour=card.optInt("hour",8);art.vista(canvas,400,region,0,0,hour,card.optInt("weather"));art.road(canvas,400,null,0,0,region);art.courier(canvas,157,260,.54f,0,2,-2,255,card.optInt("look"),card.optInt("bike"));art.weather(canvas,400,1,card.optInt("weather"));art.gull(canvas,251,113,1);art.box(canvas,0,297,400,360,PrintShop.INK);art.text(canvas,Atlas.PLACE[region],18,339,32,PrintShop.PAPER,PrintShop.SERIF);art.grain(canvas,400,360);canvas.restore();
        art.text(canvas,card.optInt("newRegion",-1)>0?Atlas.REGION[card.optInt("newRegion")]+" 已开放   ·   商店上架 5 件新品":"SARDINE POSTALE   /   LE PETIT TOUR DE PÉLICAN",20,413,12,PrintShop.INK,PrintShop.CAPS);
        art.line(canvas,419,30,419,402,1,PrintShop.PALE);art.text(canvas,"Carte postale",441,66,31,PrintShop.INK,PrintShop.SERIF);art.stamp(canvas,742,62,29,String.format(Locale.ROOT,"%02d",region+1));
        boolean shortRide=card.has("shortTitle");art.text(canvas,shortRide?card.optString("shortTitle"):"寄自"+Atlas.REGION[region],441,117,26,PrintShop.INK,PrintShop.CAPS);art.text(canvas,card.optString("date")+"    /    "+Atlas.WEATHER[card.optInt("weather")]+(card.optBoolean("seal")?"    /    特别邮戳":""),443,147,14,PrintShop.INK,PrintShop.SANS);
        String words=card.optString("quote");for(int start=0;start<words.length();start+=18){art.text(canvas,words.substring(start,Math.min(start+18,words.length())),443,196+start/18*27,17,PrintShop.INK,PrintShop.SANS);}
        art.text(canvas,shortRide&&card.optBoolean("delivered")?"—— 收件人":"—— 小鸥",659,264,17,PrintShop.INK,PrintShop.SERIF);art.line(canvas,442,281,765,281,1,PrintShop.PALE);
        art.text(canvas,PrintShop.km(card.optInt("meters")),441,322,30,PrintShop.INK,PrintShop.SERIF);art.text(canvas,card.optString("style")+"   /   "+(shortRide?"昔日短邮":Atlas.MODE[card.optInt("mode")]),443,355,16,PrintShop.RED,PrintShop.CAPS);
        art.box(canvas,440,367,766,400,PrintShop.INK);art.prop(canvas,Ride.FISH,469,385);art.text(canvas,"+"+card.optInt("fish"),491,393,22,PrintShop.PAPER,PrintShop.SERIF);art.box(canvas,610,373,638,394,PrintShop.PAPER);art.box(canvas,614,376,634,391,PrintShop.RED);art.gull(canvas,624,382,0);for(int notch=614;notch<=635;notch+=6){art.dot(canvas,notch,373,1.3f,PrintShop.INK);art.dot(canvas,notch,394,1.3f,PrintShop.INK);}art.text(canvas,"+"+card.optInt("reward"),649,393,22,PrintShop.PAPER,PrintShop.SERIF);
        art.text(canvas,card.has("milesStamp")?(card.optInt("mode")==Ride.ROAM?"漫游 · 仅鱼获入账":"里程 +"+card.optInt("milesStamp")+"     鱼获 +"+card.optInt("fishStamp")+"     送达 +"+card.optInt("dropStamp")):String.format(Locale.ROOT,"COURRIER N° %04d",card.optInt("serial")),443,420,14,PrintShop.INK,PrintShop.CAPS);canvas.restore();}
    static Uri save(Context context,Bitmap bitmap,int serial) throws IOException {
        ContentResolver resolver=context.getContentResolver();ContentValues values=new ContentValues();values.put(MediaStore.Images.Media.DISPLAY_NAME,"Pelican-"+serial+".png");values.put(MediaStore.Images.Media.MIME_TYPE,"image/png");values.put(MediaStore.Images.Media.RELATIVE_PATH,Environment.DIRECTORY_PICTURES+"/Pelican Postale");values.put(MediaStore.Images.Media.IS_PENDING,1);
        Uri uri=resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values);if(uri==null)throw new IOException("无法创建相册图片");try{try(OutputStream output=resolver.openOutputStream(uri)){if(output==null||!bitmap.compress(Bitmap.CompressFormat.PNG,100,output))throw new IOException("图片写入失败");}values.clear();values.put(MediaStore.Images.Media.IS_PENDING,0);if(resolver.update(uri,values,null,null)!=1)throw new IOException("相册写入未完成");return uri;}catch(IOException|RuntimeException error){resolver.delete(uri,null,null);throw error;}}
    private Postcard(){}
}
