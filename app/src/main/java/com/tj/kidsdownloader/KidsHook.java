package com.tj.kidsdownloader;

import android.app.Activity;
import android.content.Intent;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.widget.Toast;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.Collections;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class KidsHook implements IXposedHookLoadPackage {
 private static final String KIDS="com.google.android.apps.youtube.kids";
 private static final LinkedHashMap<String,Long> ids=new LinkedHashMap<>();
 private static long lastOpen=0;
 private static boolean consumed=false;
 private static final java.util.concurrent.atomic.AtomicInteger calls=new java.util.concurrent.atomic.AtomicInteger();
 private static synchronized void remember(Object result) {
  if (!(result instanceof String)) return;
  String id=(String)result;
  if (!id.matches("[A-Za-z0-9_-]{11}")) return;
  ids.remove(id); ids.put(id,SystemClock.elapsedRealtime());
  while(ids.size()>8) ids.remove(ids.keySet().iterator().next());
 }
 private static synchronized String[] recent() {
  long now=SystemClock.elapsedRealtime();
  ArrayList<String> a=new ArrayList<>();
  for(String id:ids.keySet()) if(now-ids.get(id)<180000) a.add(id);
  Collections.reverse(a); return a.toArray(new String[0]);
 }
 @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
  if(!KIDS.equals(p.packageName)||!KIDS.equals(p.processName)) return;
  for(String name:new String[]{"com.google.android.libraries.youtube.media.interfaces.OnesieVideoData$CppProxy","abmu"}) {
   try {
    Class<?> c=XposedHelpers.findClass(name,p.classLoader);
    int n=XposedBridge.hookAllMethods(c,"getVideoId",new XC_MethodHook(){
     @Override protected void afterHookedMethod(MethodHookParam q){ int count=calls.incrementAndGet(); Object result=q.hasThrowable()?null:q.getResult(); if(count<=12) XposedBridge.log("TJ Kids V2: callback "+name+" result="+(result instanceof String?(((String)result).matches("[A-Za-z0-9_-]{11}")?"valid ID shape":"other string"):result==null?"null/exception":"other type")); if(!q.hasThrowable()) remember(result); }
    }).size();
    XposedBridge.log("TJ Kids: installed "+n+" ID hooks for "+name);
   } catch(Throwable e){ XposedBridge.log("TJ Kids: candidate hook not available: "+name); }
  }
  try {
   XposedHelpers.findAndHookMethod(Activity.class,"dispatchKeyEvent",KeyEvent.class,new XC_MethodHook(){
    @Override protected void beforeHookedMethod(MethodHookParam q){
     Activity a=(Activity)q.thisObject; KeyEvent k=(KeyEvent)q.args[0];
     if(!KIDS.equals(a.getPackageName())||k.getKeyCode()!=KeyEvent.KEYCODE_VOLUME_UP) return;
     if(k.getAction()==KeyEvent.ACTION_UP){ if(consumed){consumed=false;q.setResult(true);} return; }
     if(k.getAction()!=KeyEvent.ACTION_DOWN) return;
     if(k.getRepeatCount()==0){consumed=false;return;}
     if(consumed){q.setResult(true);return;}
     if(SystemClock.uptimeMillis()-k.getDownTime()<900) return;
     q.setResult(true); consumed=true;
     long now=SystemClock.elapsedRealtime(); if(now-lastOpen<2500) return; lastOpen=now;
     String[] choices=recent();
     XposedBridge.log("TJ Kids V2: shortcut, callbacks="+calls.get()+", recent candidates="+choices.length);
     try {
      Intent i=new Intent().setClassName("com.tj.kidsdownloader","com.tj.kidsdownloader.DownloadActivity");
      i.putExtra("candidate_ids",choices); a.startActivity(i);
     }catch(Throwable e){XposedBridge.log("TJ Kids: unable to open helper: "+e.getClass().getSimpleName());}
    }
   });
  }catch(Throwable e){XposedBridge.log("TJ Kids: key hook unavailable");}
 }
}
