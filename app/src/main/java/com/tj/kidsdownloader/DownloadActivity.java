package com.tj.kidsdownloader;

import android.app.Activity;
import android.app.KeyguardManager;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.*;
import java.util.LinkedHashSet;

public final class DownloadActivity extends Activity {
 private static final String PERM="com.termux.permission.RUN_COMMAND";
 private static final String HOME="/data/data/com.termux/files/home";
 private static final String BIN="/data/data/com.termux/files/usr/bin/bash";
 private String[] ids; private Spinner choice,quality; private EditText searchTitle; private CheckBox allowed; private TextView status; private boolean authenticated=false;
 @Override public void onCreate(Bundle b){super.onCreate(b);
  LinkedHashSet<String> valid=new LinkedHashSet<>(); String[] raw=getIntent().getStringArrayExtra("candidate_ids");
  if(raw!=null) for(String id:raw) if(id!=null&&id.matches("[A-Za-z0-9_-]{11}")&&valid.size()<8) valid.add(id);
  ids=valid.toArray(new String[0]);
  KeyguardManager km=(KeyguardManager)getSystemService(KEYGUARD_SERVICE);
  if(km==null||!km.isDeviceSecure()){new AlertDialog.Builder(this).setMessage("Set a device PIN/password first. Parent authentication is required.").setPositiveButton("Close",(d,w)->finish()).setOnCancelListener(d->finish()).show();return;}
  Intent auth=km.createConfirmDeviceCredentialIntent("Parent confirmation","Unlock to use the public video helper");
  if(auth==null){finish();return;} startActivityForResult(auth,10);
 }
 @Override protected void onActivityResult(int r,int c,Intent data){super.onActivityResult(r,c,data);if(r==10){if(c!=RESULT_OK){finish();return;} authenticated=true;showUi();}}
 private void showUi(){
  LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);v.setPadding(32,32,32,32);
  ScrollView scroll=new ScrollView(this);scroll.addView(v);setContentView(scroll);
  TextView title=new TextView(this);title.setText("TJ Kids Downloader V2");title.setTextSize(24);v.addView(title);
  status=new TextView(this);status.setText(ids.length==0?"No automatic ID found. Enter the exact public video title and channel below.":"Recent ID candidates (may include prefetched videos). Verify the title in Termux before downloading.");v.addView(status);
  choice=new Spinner(this);ArrayAdapter<String> ca=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,ids);choice.setAdapter(ca);if(ids.length>0)v.addView(choice);
  searchTitle=new EditText(this);searchTitle.setSingleLine(true);searchTitle.setHint("Video title + channel (optional if ID found)");searchTitle.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(180)});v.addView(searchTitle);
  quality=new Spinner(this);quality.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"360","480","720","1080"}));quality.setSelection(2);v.addView(quality);
  allowed=new CheckBox(this);allowed.setText("I have permission to download this public video.");v.addView(allowed);
  Button button=new Button(this);button.setText("Review title & download");v.addView(button);button.setOnClickListener(w->run());
 }
 private void run(){
  if(!authenticated||!allowed.isChecked()){status.setText("Confirm permission first.");return;}
  String query=searchTitle.getText().toString().trim();
  if(query.isEmpty()&&choice.getSelectedItem()==null){status.setText("Enter the public video title and channel.");return;}
  if(checkSelfPermission(PERM)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{PERM},12);status.setText("Grant Termux Run Command permission, then press the button again.");return;}
  String id=query.isEmpty()?choice.getSelectedItem().toString():"search",q=quality.getSelectedItem().toString();
  if(!(id.equals("search")||id.matches("[A-Za-z0-9_-]{11}"))||!q.matches("360|480|720|1080"))return;
  Intent i=new Intent("com.termux.RUN_COMMAND");i.setClassName("com.termux","com.termux.app.RunCommandService");
  i.putExtra("com.termux.RUN_COMMAND_PATH",BIN);
  i.putExtra("com.termux.RUN_COMMAND_ARGUMENTS",new String[]{HOME+"/.tj-kids/download.sh",id,q,query});
  i.putExtra("com.termux.RUN_COMMAND_WORKDIR",HOME);
  i.putExtra("com.termux.RUN_COMMAND_BACKGROUND",false);
  i.putExtra("com.termux.RUN_COMMAND_SESSION_ACTION","0");
  try{startService(i);status.setText("Request sent to Termux. Open its notification if necessary. Check the video title and confirm there.");}catch(Exception e){status.setText("Unable to start Termux. Check setup and permission.");}
 }
}
