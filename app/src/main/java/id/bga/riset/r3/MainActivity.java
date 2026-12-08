package id.bga.riset.r3;

import android.Manifest;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.MimeTypeMap;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/** Research Agronomy Region 3 — aplikasi offline (WebView berisi seluruh data dashboard). */
public class MainActivity extends Activity {
    private static final String START = "file:///android_asset/www/index.html";
    private static final String SUBFOLDER = "Riset R3";
    private static final int REQ_FILE = 41;
    private static final int REQ_PERM = 42;

    private WebView web;
    private ValueCallback<Uri[]> fileCb;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Window w = getWindow();
        w.setStatusBarColor(Color.parseColor("#1D4A1F"));
        w.setNavigationBarColor(Color.parseColor("#1D4A1F"));

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#F4F7F2"));
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setTextZoom(100);

        web.addJavascriptInterface(new Bridge(), "R3Android");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                return openOutside(req.getUrl());
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (fileCb != null) fileCb.onReceiveValue(null);
                fileCb = cb;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, p.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
                try {
                    startActivityForResult(Intent.createChooser(i, "Pilih file"), REQ_FILE);
                } catch (ActivityNotFoundException e) {
                    fileCb = null;
                    toast("Tidak ada aplikasi pemilih file di HP ini.");
                    return false;
                }
                return true;
            }
        });
        web.setDownloadListener((url, ua, cd, mime, len) -> {
            if (url != null && url.startsWith("http")) openOutside(Uri.parse(url));
        });

        if (Build.VERSION.SDK_INT < 29
                && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_PERM);
        }

        if (state != null) web.restoreState(state);
        else web.loadUrl(START);
    }

    /** Tautan internet dibuka di browser HP; berkas lokal tetap di aplikasi. */
    private boolean openOutside(Uri u) {
        String sc = u.getScheme() == null ? "" : u.getScheme();
        if (sc.equals("file") || sc.equals("blob") || sc.equals("data") || sc.equals("about") || sc.equals("javascript")) return false;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, u));
        } catch (ActivityNotFoundException e) {
            toast("Tidak ada aplikasi untuk membuka tautan ini.");
        }
        return true;
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_FILE || fileCb == null) return;
        Uri[] r = null;
        if (res == RESULT_OK && data != null) {
            if (data.getClipData() != null) {
                int n = data.getClipData().getItemCount();
                r = new Uri[n];
                for (int i = 0; i < n; i++) r[i] = data.getClipData().getItemAt(i).getUri();
            } else if (data.getData() != null) {
                r = new Uri[]{data.getData()};
            }
        }
        fileCb.onReceiveValue(r);
        fileCb = null;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        String js = "(function(){var d=document.querySelectorAll('dialog[open]');if(d.length){d[d.length-1].close();return 1}"
                + "var m=document.querySelectorAll('.menu.open');if(m.length){m.forEach(function(x){x.classList.remove('open')});return 1}"
                + "var s=document.getElementById('scrim');if(s&&s.classList.contains('on')){s.click();return 1}"
                + "var a=document.querySelector('.nav-on');if(a){a.classList.remove('nav-on');return 1}return 0})()";
        web.evaluateJavascript(js, v -> {
            if ("1".equals(v)) return;
            if (web.canGoBack()) web.goBack();
            else finish();
        });
    }

    private void toast(final String m) {
        runOnUiThread(() -> Toast.makeText(this, m, Toast.LENGTH_LONG).show());
    }

    private static String mimeOf(String name, String given) {
        if (given != null && !given.isEmpty() && !given.equals("application/octet-stream")) return given;
        int i = name.lastIndexOf('.');
        String ext = i >= 0 ? name.substring(i + 1).toLowerCase() : "";
        String m = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
        return m != null ? m : "application/octet-stream";
    }

    private static String cleanName(String n) {
        String s = n == null ? "" : n.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        return s.isEmpty() ? "berkas" : s;
    }

    /** Simpan ke Download/Riset R3 lalu tawarkan untuk dibuka. */
    private void writeDownload(String name, String mime, byte[] data) throws Exception {
        name = cleanName(name);
        mime = mimeOf(name, mime);
        Uri uri;
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + SUBFOLDER);
            uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new Exception("tidak dapat membuat berkas");
            try (OutputStream o = cr.openOutputStream(uri)) {
                if (o == null) throw new Exception("tidak dapat menulis berkas");
                o.write(data);
            }
        } else {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                runOnUiThread(() -> requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_PERM));
                throw new Exception("izin penyimpanan belum diberikan, izinkan lalu coba lagi");
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), SUBFOLDER);
            if (!dir.exists() && !dir.mkdirs()) throw new Exception("folder Download tidak dapat dibuat");
            File f = new File(dir, name);
            int k = 2;
            int dot = name.lastIndexOf('.');
            while (f.exists() && k < 200) {
                String nn = dot > 0 ? name.substring(0, dot) + " (" + k + ")" + name.substring(dot) : name + " (" + k + ")";
                f = new File(dir, nn);
                k++;
            }
            try (FileOutputStream o = new FileOutputStream(f)) {
                o.write(data);
            }
            DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            long id = dm.addCompletedDownload(f.getName(), "Research Agronomy Region 3", true, mime, f.getAbsolutePath(), data.length, true);
            uri = dm.getUriForDownloadedFile(id);
            name = f.getName();
        }
        final Uri u = uri;
        final String nm = name, mt = mime;
        runOnUiThread(() -> {
            Toast.makeText(this, "Tersimpan di Download/" + SUBFOLDER + ": " + nm, Toast.LENGTH_LONG).show();
            if (u == null) return;
            Intent v = new Intent(Intent.ACTION_VIEW);
            v.setDataAndType(u, mt);
            v.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                startActivity(Intent.createChooser(v, "Buka " + nm));
            } catch (ActivityNotFoundException ignored) {
            }
        });
    }

    /** Jembatan JavaScript → Android (dipanggil oleh skrip penyesuai di index.html). */
    private class Bridge {
        @JavascriptInterface
        public String save(String name, String mime, String b64) {
            try {
                writeDownload(name, mime, Base64.decode(b64, Base64.DEFAULT));
                return "ok";
            } catch (Throwable e) {
                toast("Gagal menyimpan: " + e.getMessage());
                return "gagal";
            }
        }

        @JavascriptInterface
        public String saveAsset(String path, String name) {
            try (InputStream in = getAssets().open("www/" + path)) {
                ByteArrayOutputStream b = new ByteArrayOutputStream();
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) b.write(buf, 0, n);
                writeDownload(name, null, b.toByteArray());
                return "ok";
            } catch (Throwable e) {
                toast("Gagal menyimpan: " + e.getMessage());
                return "gagal";
            }
        }

        @JavascriptInterface
        public void copy(String text) {
            runOnUiThread(() -> {
                android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(android.content.ClipData.newPlainText("Riset R3", text));
                Toast.makeText(MainActivity.this, "Disalin ke clipboard", Toast.LENGTH_SHORT).show();
            });
        }

        @JavascriptInterface
        public void toast(String m) {
            MainActivity.this.toast(m);
        }

        @JavascriptInterface
        public void print() {
            runOnUiThread(() -> {
                PrintManager pm = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                PrintDocumentAdapter a = web.createPrintDocumentAdapter("Research Agronomy Region 3");
                pm.print("Research Agronomy Region 3", a, new PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4).build());
            });
        }

        @JavascriptInterface
        public String version() {
            return "3.8.0";
        }
    }
}
