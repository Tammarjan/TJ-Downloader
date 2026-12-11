package com.gale.quicksave;
import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.view.View;
import android.widget.*;
import java.util.regex.*;
public class MainActivity extends Activity {
 private EditText link; private Spinner quality; private Switch quick; private SharedPreferences prefs;
 private String pending; private boolean pendingUpdate;
 private final String[] labels={"1080p","720p","480p","360p","Best available"};
 private final int[] heights={1080,720,480,360,0};
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 @Override public void onCreate(Bundle state){
 super.onCreate(state);
 getWindow().setStatusBarColor(Color.WHITE);getWindow().setNavigationBarColor(Color.WHITE);
 getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
 prefs=getSharedPreferences("settings",MODE_PRIVATE);
 ScrollView scroll=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(24),dp(24),dp(24),dp(24));root.setBackgroundColor(Color.WHITE);scroll.addView(root);setContentView(scroll);
 TextView title=new TextView(this);title.setText("TJ Downloader");title.setTextSize(28);title.setTextColor(0xff167d71);root.addView(title);
 TextView note=new TextView(this);note.setText("Share or paste a video link. Save only videos you own or have permission to download.");note.setPadding(0,dp(12),0,dp(18));root.addView(note);
 link=new EditText(this);link.setHint("https://…");link.setInputType(17);root.addView(link);
 quality=new Spinner(this);quality.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));quality.setSelection(Math.max(0,Math.min(4,prefs.getInt("quality",0))));root.addView(quality);
 quality.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int i,long id){prefs.edit().putInt("quality",i).apply();}public void onNothingSelected(AdapterView<?> p){}});
 quick=new Switch(this);quick.setText("One-tap download from Share");quick.setChecked(prefs.getBoolean("quick",true));quick.setOnCheckedChangeListener((v,b)->prefs.edit().putBoolean("quick",b).apply());root.addView(quick);
 Button download=new Button(this);download.setText("Download to Gallery");download.setOnClickListener(v->submit(link.getText().toString(),false));root.addView(download);
 Button update=new Button(this);update.setText("Update download engine");update.setOnClickListener(v->submit(null,true));root.addView(update);
 TextView folder=new TextView(this);folder.setText("Gallery album: Movies / TJ Downloader\nDownload status appears in notifications.\nVersion 1.0 • ARM64 • No root");folder.setPadding(0,dp(20),0,0);root.addView(folder);
 if(state==null&&Intent.ACTION_SEND.equals(getIntent().getAction())){String url=extract(getIntent().getStringExtra(Intent.EXTRA_TEXT));if(url!=null){link.setText(url);if(quick.isChecked())submit(url,false);}else Toast.makeText(this,"No supported video link found",Toast.LENGTH_LONG).show();}
 }
 static String extract(String input){
 if(input==null)return null;
 Matcher m=Pattern.compile("https://[^\\s<>\"\\\\]+",Pattern.CASE_INSENSITIVE).matcher(input);
 while(m.find()){String s=m.group().replaceAll("[.,!;)\\]]+$","");Uri u=Uri.parse(s);String h=u.getHost();if(h==null||u.getUserInfo()!=null)continue;h=h.toLowerCase(java.util.Locale.ROOT);
 for(String d:new String[]{"youtube.com","youtu.be","facebook.com","fb.watch","fb.com","instagram.com","tiktok.com"})if(h.equals(d)||h.endsWith("."+d))return s;}
 return null;
 }
 private void submit(String raw,boolean update){pending=update?null:extract(raw);pendingUpdate=update;if(!update&&pending==null){Toast.makeText(this,"Paste a supported HTTPS video link",Toast.LENGTH_LONG).show();return;}if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7);return;}launch();}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==7)launch();}
 private void launch(){Intent i=new Intent(this,DownloadService.class);i.putExtra("url",pending);i.putExtra("height",heights[quality.getSelectedItemPosition()]);i.putExtra("update",pendingUpdate);startForegroundService(i);Toast.makeText(this,pendingUpdate?"Updating engine":"Download queued",Toast.LENGTH_SHORT).show();if(Intent.ACTION_SEND.equals(getIntent().getAction()))finish();}
}
