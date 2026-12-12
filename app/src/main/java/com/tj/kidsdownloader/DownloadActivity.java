package com.tj.kidsdownloader;

import android.app.Activity;
import android.app.KeyguardManager;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import java.util.LinkedHashSet;

public final class DownloadActivity extends Activity {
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
  TextView title=new TextView(this);title.setText("TJ Kids Downloader V4");title.setTextSize(24);v.addView(title);
  status=new TextView(this);status.setText(ids.length==0?"No automatic ID found. Enter the exact public video title and channel below.":"Recent ID candidates (may include prefetched videos). Verify the title in Termux before downloading.");v.addView(status);
  choice=new Spinner(this);ArrayAdapter<String> ca=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,ids);choice.setAdapter(ca);if(ids.length>0)v.addView(choice);
  searchTitle=new EditText(this);searchTitle.setSingleLine(true);searchTitle.setHint("Video title + channel (optional if ID found)");searchTitle.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(180)});v.addView(searchTitle);
  String auto=getIntent().getStringExtra("candidate_title");
  if(auto!=null&&!auto.trim().isEmpty()){searchTitle.setText(auto);status.setText("Possible playing title detected. Check it before downloading.");}
  quality=new Spinner(this);quality.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"360","480","720","1080"}));quality.setSelection(2);v.addView(quality);
  allowed=new CheckBox(this);allowed.setText("I have permission to download this public video.");v.addView(allowed);
  Button button=new Button(this);button.setText("Review title & download");v.addView(button);button.setOnClickListener(w->run());
 }
 private void run(){
  if(!authenticated||!allowed.isChecked()){status.setText("Confirm permission first.");return;}
  String query=searchTitle.getText().toString().trim();
  if(query.isEmpty()&&choice.getSelectedItem()==null){status.setText("Enter the public video title and channel.");return;}
  String id=query.isEmpty()?choice.getSelectedItem().toString():"search",q=quality.getSelectedItem().toString();
  if(!(id.equals("search")||id.matches("[A-Za-z0-9_-]{11}"))||!q.matches("360|480|720|1080"))return;
  Uri.Builder url=new Uri.Builder().scheme("https").authority("www.youtube.com");
  if(id.equals("search")) url.path("/results").appendQueryParameter("search_query",query);
  else url.path("/watch").appendQueryParameter("v",id);
  url.appendQueryParameter("tj_quality",q);
  Intent i=new Intent(Intent.ACTION_SEND).setType("text/plain").setPackage("com.termux");
  i.putExtra(Intent.EXTRA_TEXT,url.build().toString());
  try{startActivity(i);status.setText("Sent public URL to Termux. Review the result and confirm in Termux.");}
  catch(Exception e){status.setText("Termux share receiver unavailable. Check your Termux installation.");}
 }
}
