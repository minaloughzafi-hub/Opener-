package com.zipview.app;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.MimeTypeMap;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Locale;

@CapacitorPlugin(name = "Files")
public class FilesPlugin extends Plugin {

    /** يحفظ ملفاً داخل مجلد التنزيلات (Download) مع الحفاظ على المجلدات الفرعية */
    @PluginMethod
    public void saveToDownloads(PluginCall call) {
        String path = call.getString("path");
        String data = call.getString("data");
        if (path == null || data == null) {
            call.reject("بيانات ناقصة");
            return;
        }
        try {
            byte[] bytes = Base64.decode(data, Base64.DEFAULT);
            String name = path, dir = "";
            int i = path.lastIndexOf('/');
            if (i >= 0) {
                dir = path.substring(0, i);
                name = path.substring(i + 1);
            }
            String ext = "";
            int d = name.lastIndexOf('.');
            if (d >= 0) ext = name.substring(d + 1).toLowerCase(Locale.ROOT);
            String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
            if (mime == null) mime = "application/octet-stream";

            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                v.put(MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS + (dir.isEmpty() ? "" : "/" + dir));
                ContentResolver r = getContext().getContentResolver();
                Uri u = r.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (u == null) throw new IOException("تعذّر إنشاء الملف");
                try (OutputStream os = r.openOutputStream(u)) {
                    os.write(bytes);
                }
            } else {
                File folder = new File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), dir);
                folder.mkdirs();
                try (FileOutputStream os = new FileOutputStream(new File(folder, name))) {
                    os.write(bytes);
                }
            }
            call.resolve();
        } catch (Exception e) {
            call.reject(String.valueOf(e.getMessage()));
        }
    }
}
