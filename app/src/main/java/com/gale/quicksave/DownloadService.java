package com.gale.quicksave;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import com.yausername.youtubedl_android.YoutubeDL;
import com.yausername.youtubedl_android.YoutubeDLRequest;
import com.yausername.ffmpeg.FFmpeg;
import java.io.*;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Unit;
public class DownloadService extends Service {
 private final ExecutorService executor=Executors.newSingleThreadExecutor();
 private final AtomicInteger jobs=new AtomicInteger();
 private int lastStart;
 private NotificationManager nm;
 private static final String CHANNEL="downloads";private static final int ACTIVE=101;
 @Override public void onCreate(){super.onCreate();nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Video downloads",NotificationManager.IMPORTANCE_LOW));}
 @Override public IBinder onBind(Intent intent){return null;}
 private Notification notification(String title,String text,int progress,boolean ongoing,Uri uri){
 Intent open=uri==null?new Intent(this,MainActivity.class):new Intent(Intent.ACTION_VIEW).setDataAndType(uri,"video/mp4").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
 PendingIntent pi=PendingIntent.getActivity(this,uri==null?0:uri.hashCode(),open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 Notification.Builder n=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.stat_sys_download).setContentTitle(title).setContentText(text).setStyle(new Notification.BigTextStyle().bigText(text)).setContentIntent(pi).setOngoing(ongoing).setAutoCancel(!ongoing).setOnlyAlertOnce(true);
 if(ongoing)n.setProgress(100,Math.max(0,progress),progress<0);return n.build();}
 private void progress(String text,int percent){nm.notify(ACTIVE,notification("TJ Downloader",text,percent,true,null));}
 @Override public int onStartCommand(Intent intent,int flags,int startId){
 if(intent==null){stopSelf();return START_NOT_STICKY;}
 lastStart=startId;startForeground(ACTIVE,notification("TJ Downloader","Preparing download engine…",-1,true,null));
 final String url=intent.getStringExtra("url");final int height=intent.getIntExtra("height",1080);final boolean update=intent.getBooleanExtra("update",false);jobs.incrementAndGet();executor.execute(()->runJob(url,height,update));return START_NOT_STICKY;}
 private void runJob(String url,int height,boolean update){
 File dir=null;PowerManager.WakeLock lock=null;int resultId=(int)(System.nanoTime()&0x7fffffff);
 try{
 lock=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"TJ:download");lock.acquire(60*60*1000L);
 progress("Preparing engine…",-1);YoutubeDL.getInstance().init(this);FFmpeg.getInstance().init(this);
 if(update){progress("Updating yt-dlp…",-1);YoutubeDL.getInstance().updateYoutubeDL(this,YoutubeDL.UpdateChannel._STABLE);nm.notify(resultId,notification("Engine ready","Update check completed.",0,false,null));return;}
 if(MainActivity.extract(url)==null)throw new IOException("Invalid video link");
 dir=new File(getCacheDir(),"job-"+UUID.randomUUID());if(!dir.mkdirs())throw new IOException("Could not create download folder");
 String filter=height==0?"":"[height<="+height+"]";
 String format="bv[ext=mp4][vcodec^=avc1]"+filter+"+ba[ext=m4a]/b[ext=mp4]"+filter+"/bv[ext=mp4]"+filter+"+ba[ext=m4a]";
 YoutubeDLRequest request=new YoutubeDLRequest(url).addOption("--no-playlist").addOption("--no-mtime").addOption("--newline").addOption("--socket-timeout","30").addOption("--retries","3").addOption("--fragment-retries","3").addOption("--merge-output-format","mp4").addOption("--format",format).addOption("--output",new File(dir,"%(title).100B [%(id)s].%(ext)s").getAbsolutePath());
 final long[] previous={0};
 YoutubeDL.getInstance().execute(request,UUID.randomUUID().toString(),false,(p,eta,line)->{long now=SystemClock.elapsedRealtime();if(now-previous[0]>900){previous[0]=now;progress(p>=0?"Downloading • "+Math.min(100,Math.round(p))+"%":"Downloading / processing…",p<0?-1:Math.min(100,Math.round(p)));}return Unit.INSTANCE;});
 File[] files=dir.listFiles((d,n)->n.toLowerCase(java.util.Locale.ROOT).endsWith(".mp4"));if(files==null||files.length!=1||files[0].length()==0)throw new IOException("No complete MP4 video produced");
 progress("Saving to Gallery…",-1);Uri saved=publish(files[0]);nm.notify(resultId,notification("Saved to Gallery",files[0].getName(),0,false,saved));
 }catch(Exception e){String message=e.getMessage();if(message==null)message=e.getClass().getSimpleName();if(message.length()>500)message=message.substring(0,500);nm.notify(resultId,notification("Download / update failed",message,0,false,null));}
 finally{if(dir!=null){File[] fs=dir.listFiles();if(fs!=null)for(File f:fs)f.delete();dir.delete();}if(lock!=null&&lock.isHeld())lock.release();new Handler(Looper.getMainLooper()).post(()->{if(jobs.decrementAndGet()==0){stopForeground(STOP_FOREGROUND_REMOVE);stopSelfResult(lastStart);}});}
 }
 private Uri publish(File file)throws IOException{
 ContentValues values=new ContentValues();values.put(MediaStore.Video.Media.DISPLAY_NAME,file.getName());values.put(MediaStore.Video.Media.MIME_TYPE,"video/mp4");values.put(MediaStore.Video.Media.RELATIVE_PATH,Environment.DIRECTORY_MOVIES+"/TJ Downloader");values.put(MediaStore.Video.Media.IS_PENDING,1);
 ContentResolver cr=getContentResolver();Uri uri=cr.insert(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),values);if(uri==null)throw new IOException("Gallery storage unavailable");
 try{try(InputStream in=new FileInputStream(file);OutputStream out=cr.openOutputStream(uri)){if(out==null)throw new IOException("Cannot write video");byte[] buf=new byte[128*1024];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);}values.clear();values.put(MediaStore.Video.Media.IS_PENDING,0);if(cr.update(uri,values,null,null)==0)throw new IOException("Failed to publish video");return uri;}catch(Exception e){cr.delete(uri,null,null);throw new IOException("Gallery save failed",e);}
 }
 @Override public void onDestroy(){executor.shutdown();super.onDestroy();}
}
