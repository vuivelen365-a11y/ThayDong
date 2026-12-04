package com.brightpath.studymentor;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.content.Intent;
import android.net.Uri;
import android.content.SharedPreferences;
import android.widget.EditText;
import android.widget.LinearLayout;

/** Android Studio project: on-device client for a server running on a student laptop or hosted endpoint. */
public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private static final int PICK_FILE=22;
    private static final String DEFAULT_URL="http://10.0.2.2:8765"; // emulator talks to host laptop
    @Override public void onCreate(Bundle state){super.onCreate(state);
        web = new WebView(this);setContentView(web);web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> callback, FileChooserParams params){
                if(fileCallback!=null)fileCallback.onReceiveValue(null);
                fileCallback=callback;
                try{startActivityForResult(params.createIntent(),PICK_FILE);return true;}
                catch(Exception e){fileCallback=null;return false;}
            }
        });
        WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);
        String saved=getPreferences(MODE_PRIVATE).getString("server",DEFAULT_URL);
        showServerDialog(saved);
    }
    private void showServerDialog(String saved){
        EditText input=new EditText(this);input.setText(saved);input.setSingleLine(true);
        input.setHint("http://192.168.1.5:8765");
        LinearLayout box=new LinearLayout(this);box.setPadding(36,18,36,8);box.addView(input);
        new AlertDialog.Builder(this).setTitle("Connect to Study Mentor server")
        .setMessage("Android emulator: http://10.0.2.2:8765. Physical phone: use your laptop's LAN IP and HOST=0.0.0.0. Use only a trusted private Wi-Fi network.")
        .setView(box).setCancelable(false)
        .setPositiveButton("Connect",(d,w)->{
            String url=input.getText().toString().trim();
            if(!(url.startsWith("http://")||url.startsWith("https://"))){showServerDialog(saved);return;}
            getPreferences(MODE_PRIVATE).edit().putString("server",url).apply();web.loadUrl(url);
        }).setNegativeButton("Cancel",(d,w)->finish()).show();
    }
    @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);
        if(req==PICK_FILE&&fileCallback!=null){Uri[] uris=result==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null;
            fileCallback.onReceiveValue(uris);fileCallback=null;}}
    @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else new AlertDialog.Builder(this).setMessage("Exit AI Study Mentor?").setPositiveButton("Exit",(d,w)->finish()).setNegativeButton("Stay",null).show();}
    @Override protected void onDestroy(){if(web!=null)web.destroy();super.onDestroy();}
}
