package br.com.pautaviva.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.webkit.WebViewAssetLoader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
  private static final int PICK_FILES=4318;
  private static final String HOME="https://appassets.androidplatform.net/assets/www/index.html";
  private WebView web;
  private ValueCallback<Uri[]> fileCallback;
  private WebViewAssetLoader loader;

  @Override public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    immersive();
    loader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
    web=new WebView(this);
    web.setBackgroundColor(0xff272c34);
    web.setOverScrollMode(View.OVER_SCROLL_NEVER);
    WebSettings s=web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setAllowFileAccess(false);
    s.setAllowContentAccess(true);
    s.setMediaPlaybackRequiresUserGesture(true);
    s.setSupportMultipleWindows(false);
    s.setBuiltInZoomControls(false);
    s.setDisplayZoomControls(false);
    s.setUseWideViewPort(true);
    s.setLoadWithOverviewMode(false);
    web.addJavascriptInterface(new AndroidBridge(),"AndroidApp");
    web.setWebViewClient(new WebViewClient(){
      @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest req){ return loader.shouldInterceptRequest(req.getUrl()); }
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req){
        Uri u=req.getUrl();
        if ("appassets.androidplatform.net".equals(u.getHost())) return false;
        openInBrowser(u.toString());return true;
      }
    });
    web.setWebChromeClient(new WebChromeClient(){
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> callback, FileChooserParams params){
        if(fileCallback!=null)fileCallback.onReceiveValue(null);
        fileCallback=callback;
        try {
          Intent i=params.createIntent();
          startActivityForResult(i,PICK_FILES);
          return true;
        } catch(Exception e){
          fileCallback=null;callback.onReceiveValue(null);toast("Não foi possível abrir arquivos.");return true;
        }
      }
    });
    setContentView(web);
    web.loadUrl(HOME);
  }

  private void immersive(){
    getWindow().getDecorView().setSystemUiVisibility(
      View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|
      View.SYSTEM_UI_FLAG_FULLSCREEN|
      View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|
      View.SYSTEM_UI_FLAG_LAYOUT_STABLE|
      View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|
      View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
  }
  @Override public void onWindowFocusChanged(boolean hasFocus){super.onWindowFocusChanged(hasFocus);if(hasFocus)immersive();}

  @Override protected void onActivityResult(int request,int result,Intent data){
    super.onActivityResult(request,result,data);
    if(request==PICK_FILES&&fileCallback!=null){
      fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));
      fileCallback=null;
    }
  }

  private void openInBrowser(String url){
    try{startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));}
    catch(ActivityNotFoundException e){toast("Nenhum navegador encontrado.");}
  }
  private void toast(String msg){runOnUiThread(()->Toast.makeText(this,msg,Toast.LENGTH_SHORT).show());}

  public class AndroidBridge {
    @JavascriptInterface public void openExternal(String url){
      if(url!=null&&(url.startsWith("https://")||url.startsWith("http://")))runOnUiThread(()->openInBrowser(url));
    }
    @JavascriptInterface public void saveFile(String filename,String mime,String b64){
      // Executa numa thread da bridge, sem travar a interface.
      String safe=(filename==null?"partitura":filename).replaceAll("[^\\p{L}\\p{N}._ -]","_");
      if(safe.length()>120)safe=safe.substring(safe.length()-120);
      if(safe.isEmpty())safe="partitura.pviva";
      try{
        byte[] bytes=Base64.decode(b64,Base64.DEFAULT);
        String type=(mime!=null&&mime.matches("[a-zA-Z0-9.+-]+/[a-zA-Z0-9.+-]+(?:;.*)?"))?mime:"application/octet-stream";
        if(Build.VERSION.SDK_INT>=29){
          ContentValues cv=new ContentValues();
          cv.put(MediaStore.Downloads.DISPLAY_NAME,safe);
          cv.put(MediaStore.Downloads.MIME_TYPE,type);
          cv.put(MediaStore.Downloads.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS+"/PautaViva/");
          cv.put(MediaStore.Downloads.IS_PENDING,1);
          Uri uri=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,cv);
          if(uri==null)throw new Exception("Sem acesso a Downloads");
          try(OutputStream out=getContentResolver().openOutputStream(uri)){if(out==null)throw new Exception("Fluxo indisponível");out.write(bytes);}
          cv.clear();cv.put(MediaStore.Downloads.IS_PENDING,0);
          getContentResolver().update(uri,cv,null,null);
          toast("Salvo em Downloads/PautaViva: "+safe);
        }else{
          File dest=new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),safe);
          try(OutputStream out=new FileOutputStream(dest)){out.write(bytes);}
          toast("Salvo nos arquivos do aplicativo: "+safe);
        }
      }catch(Exception ex){toast("Erro ao salvar: "+ex.getMessage());}
    }
  }

  @Override public void onBackPressed(){
    if(web!=null){
      web.evaluateJavascript("(function(){var k=document.querySelector('#gpBottomKeyboard'),d=document.querySelector('#gpDrawer');if(k&&!k.hidden){document.querySelector('#gpKeyboardBtn')?.click();return 'closed';}if(d&&!d.hidden){document.querySelector('#gpCloseDrawer')?.click();return 'closed';}return 'none';})()", result ->{
        if(!"\"closed\"".equals(result)){
          if(web.canGoBack())web.goBack();else MainActivity.super.onBackPressed();
        }
      });
    }else super.onBackPressed();
  }
  @Override protected void onDestroy(){if(web!=null){web.destroy();web=null;}super.onDestroy();}
}
