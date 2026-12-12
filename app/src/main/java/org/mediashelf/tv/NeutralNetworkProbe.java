package org.mediashelf.tv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.widget.Toast;
import java.util.concurrent.ExecutorService;
import org.jsoup.Connection;
import org.jsoup.Jsoup;

/** Independent, neutral endpoint test. Does not change the application's source adapters. */
final class NeutralNetworkProbe {
    private static final String URL = "https://example.com/";
    private NeutralNetworkProbe(){}
    static void show(Activity activity,AlertDialog.Builder builder,ExecutorService worker){
        new Session(activity,builder,worker).start();
    }
    private static final class Session {
        final Activity activity;
        final AlertDialog.Builder builder;
        final ExecutorService worker;
        final Handler handler=new Handler(Looper.getMainLooper());
        AlertDialog dialog;
        WebView view;
        String jsoup="выполняется…", web="выполняется…";
        boolean webDone,closed;
        long webStart;
        final Runnable timeout=()->finishWeb("тайм-аут 20 с");
        Session(Activity activity,AlertDialog.Builder builder,ExecutorService worker){
            this.activity=activity;this.builder=builder;this.worker=worker;
        }
        String report(){
            return "Ресурс: "+URL+"\n\nJsoup\n"+jsoup+"\n\nAndroid WebView\n"+web+
                "\n\nWebView не предоставляет код успешного ответа через onPageFinished. "+
                "Тест не меняет сетевые настройки и не проверяет другие сайты.";
        }
        void refresh(){if(!closed && dialog!=null && dialog.isShowing())dialog.setMessage(report());}
        void start(){
            dialog=builder.setTitle("Сетевой тест").setMessage(report())
                .setPositiveButton("Закрыть",null)
                .setNeutralButton("Копировать",null).create();
            dialog.setOnDismissListener(d->{closed=true;handler.removeCallbacks(timeout);destroyView();});
            dialog.show();
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{
                ClipboardManager cm=(ClipboardManager)activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if(cm!=null){cm.setPrimaryClip(ClipData.newPlainText("Network test",report()));
                    Toast.makeText(activity,"Скопировано",Toast.LENGTH_SHORT).show();}
            });
            worker.execute(()->{
                long start=SystemClock.elapsedRealtime();
                String result;
                try{
                    Connection.Response r=Jsoup.connect(URL).timeout(15000)
                        .followRedirects(true).ignoreHttpErrors(true)
                        .maxBodySize(65536).execute();
                    result="HTTP "+r.statusCode()+" "+r.statusMessage()+
                        "\nКонечный URL: "+r.url()+"\nТип: "+r.contentType();
                }catch(Exception e){result=e.getClass().getSimpleName()+": "+e.getMessage();}
                final String message=result+"\nВремя: "+(SystemClock.elapsedRealtime()-start)+" мс";
                handler.post(()->{if(!closed){jsoup=message;refresh();}});
            });
            webStart=SystemClock.elapsedRealtime();
            try{
                view=new WebView(activity);
                view.getSettings().setJavaScriptEnabled(false);
                view.getSettings().setAllowFileAccess(false);
                view.getSettings().setAllowContentAccess(false);
                view.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
                view.setWebViewClient(new WebViewClient(){
                    @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest request){
                        if(!"example.com".equalsIgnoreCase(request.getUrl().getHost()) ||
                            !"https".equalsIgnoreCase(request.getUrl().getScheme())){
                            if(request.isForMainFrame())finishWeb("неожиданный переход (остановлен)");
                            return true;
                        }
                        return false;
                    }
                    @Override public void onReceivedHttpError(WebView v,WebResourceRequest request,WebResourceResponse response){
                        if(request.isForMainFrame())finishWeb("HTTP "+response.getStatusCode()+" "+response.getReasonPhrase());
                    }
                    @Override public void onReceivedError(WebView v,WebResourceRequest request,WebResourceError error){
                        if(request.isForMainFrame())finishWeb("Ошибка "+error.getErrorCode()+": "+error.getDescription());
                    }
                    @Override public void onPageFinished(WebView v,String url){
                        if(!webDone && URL.equals(url))finishWeb("Страница загружена; HTTP-ошибок не получено\nЗаголовок: "+v.getTitle());
                        else if(!webDone)finishWeb("Загрузка завершена с другим URL: "+url);
                    }
                });
                handler.postDelayed(timeout,20000);
                view.loadUrl(URL);
            }catch(RuntimeException e){finishWeb(e.getClass().getSimpleName()+": "+e.getMessage());}
        }
        void finishWeb(String result){
            if(closed||webDone)return;
            webDone=true;
            handler.removeCallbacks(timeout);
            web=result+"\nВремя: "+(SystemClock.elapsedRealtime()-webStart)+" мс";
            refresh();
            handler.post(this::destroyView);
        }
        void destroyView(){
            if(view!=null){WebView old=view;view=null;old.stopLoading();old.destroy();}
        }
    }
}
