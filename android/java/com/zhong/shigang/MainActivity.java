package com.zhong.shigang;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {

    private static final String HOST = "appassets.local";
    private static final int REQ_FILE = 1001;

    private WebView web;
    private ValueCallback<Uri[]> fileCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setTextZoom(100);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        // 导出/存为文件：WebView 不支持 <a download>，必须由原生落盘
        web.addJavascriptInterface(new SaveBridge(), "QuizNative");

        web.setBackgroundColor(Color.parseColor("#FBF7F0"));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);

        // 用自定义 https 源加载本地资源，保证 localStorage 与安全上下文正常
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && HOST.equals(uri.getHost())) {
                    String path = uri.getPath();
                    if (path == null || "/".equals(path)) {
                        path = "/index.html";
                    }
                    try {
                        InputStream in = getAssets().open(path.substring(1));
                        String mime = path.endsWith(".html") ? "text/html" : "application/octet-stream";
                        return new WebResourceResponse(mime, "utf-8", in);
                    } catch (IOException e) {
                        return null;
                    }
                }
                return null;
            }
        });

        // 让网页里的 <input type="file"> 能调起系统文件选择器
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (fileCallback != null) {
                    fileCallback.onReceiveValue(null);
                }
                fileCallback = callback;
                // 按网页 accept 决定类型：选图片时只列图片，避免在一堆文件里翻
                String[] accept = params.getAcceptTypes();
                String mime = "*/*";
                boolean multi = params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE;
                if (accept != null) {
                    for (String a : accept) {
                        if (a == null) continue;
                        String low = a.toLowerCase();
                        if (low.contains("image")) { mime = "image/*"; multi = true; break; }
                        if (low.contains("json")) { mime = "application/json"; }
                        else if (low.contains("audio")) { mime = "audio/*"; }
                        else if (low.contains("text")) { mime = "text/*"; }
                    }
                }
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType(mime);
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, multi);
                try {
                    startActivityForResult(Intent.createChooser(intent, "选择文件"), REQ_FILE);
                } catch (Exception e) {
                    fileCallback = null;
                    return false;
                }
                return true;
            }
        });

        ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        setContentView(web, lp);

        web.loadUrl("https://" + HOST + "/index.html");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_FILE) {
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null) {
                if (data.getData() != null) {
                    result = new Uri[]{data.getData()};
                } else if (data.getClipData() != null) {
                    int n = data.getClipData().getItemCount();
                    result = new Uri[n];
                    for (int i = 0; i < n; i++) {
                        result[i] = data.getClipData().getItemAt(i).getUri();
                    }
                }
            }
            if (fileCallback != null) {
                fileCallback.onReceiveValue(result);
                fileCallback = null;
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    // 返回键先交给网页：弹层开着就关弹层，不退出 App
    @Override
    public void onBackPressed() {
        if (web == null) {
            super.onBackPressed();
            return;
        }
        web.evaluateJavascript("(window.__onBack && window.__onBack()) || 'pass'", value -> {
            String v = value == null ? "pass" : value.replace("\"", "");
            if (!"handled".equals(v)) {
                if (web != null && web.canGoBack()) web.goBack();
                else finish();
            }
        });
    }

    /* ---- 网页调用：QuizNative.saveFile(name, base64, mime) ---- */
    public class SaveBridge {
        @JavascriptInterface
        public void saveFile(final String name, final String b64, final String mime) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        byte[] data = Base64.decode(b64, Base64.DEFAULT);
                        String where = writeToDownloads(name, mime, data);
                        notifySaved(true, where);
                    } catch (Throwable t) {
                        String m = t.getMessage();
                        notifySaved(false, (m == null || m.length() == 0) ? t.toString() : m);
                    }
                }
            }).start();
        }
    }

    private String writeToDownloads(String name, String mime, byte[] data) throws Exception {
        String safe = (name == null || name.length() == 0) ? "导出文件" : name;
        safe = safe.replaceAll("[\\\\/:*?\"<>|]", "_");
        if (safe.length() > 96) safe = safe.substring(0, 96);
        String type = (mime == null) ? "" : mime;
        int semi = type.indexOf(';');
        if (semi > 0) type = type.substring(0, semi);
        if (type.length() == 0) type = "application/octet-stream";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+：直接写系统「下载」目录，不需要任何权限
            Uri uri = null;
            try {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, safe);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, type);
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/刷题器");
                cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new IOException("系统拒绝写入下载目录");
                OutputStream os = getContentResolver().openOutputStream(uri);
                if (os == null) throw new IOException("打不开输出流");
                try {
                    os.write(data);
                    os.flush();
                } finally {
                    try { os.close(); } catch (IOException ignored) { }
                }
                cv.clear();
                cv.put(MediaStore.MediaColumns.IS_PENDING, 0);
                getContentResolver().update(uri, cv, null, null);
                return "下载/刷题器/" + safe;
            } catch (Exception e) {
                // 个别系统会拦 MediaStore，清掉半截记录后落 App 目录再试一次
                if (uri != null) {
                    try { getContentResolver().delete(uri, null, null); } catch (Exception ignored) { }
                }
            }
        }

        // Android 7-9：写 App 自己的外部目录，免运行时权限
        File base = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (base == null) base = getFilesDir();
        File dir = new File(base, "刷题器");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("无法创建目录");
        File f = new File(dir, safe);
        FileOutputStream fos = new FileOutputStream(f);
        try {
            fos.write(data);
            fos.flush();
        } finally {
            try { fos.close(); } catch (IOException ignored) { }
        }
        MediaScannerConnection.scanFile(this, new String[]{f.getAbsolutePath()}, new String[]{type}, null);
        return f.getAbsolutePath();
    }

    private void notifySaved(final boolean ok, final String msg) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                // 成功时交给网页 toast（能显示完整路径），失败才用系统 Toast 兜底
                if (!ok) {
                    Toast.makeText(MainActivity.this, "保存失败：" + msg, Toast.LENGTH_LONG).show();
                }
                if (web != null) {
                    String js = "window.__saved&&window.__saved(" + (ok ? "true" : "false")
                            + "," + JSONObject.quote(msg == null ? "" : msg) + ")";
                    web.evaluateJavascript(js, null);
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
