package com.example.eventrsvp.util;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;

public class ShareUtils {
    public static void shareBitmap(Context ctx, Bitmap bmp, String filename) throws Exception {
        File cachePath = new File(ctx.getCacheDir(), "images");
        cachePath.mkdirs();
        File file = new File(cachePath, filename);
        FileOutputStream stream = new FileOutputStream(file);
        bmp.compress(Bitmap.CompressFormat.PNG, 100, stream);
        stream.close();

        // Use FileProvider for Android 7.0+ compatibility
        Uri contentUri = FileProvider.getUriForFile(ctx, 
            ctx.getPackageName() + ".fileprovider", file);
        
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("image/png");
        share.putExtra(Intent.EXTRA_STREAM, contentUri);
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        ctx.startActivity(Intent.createChooser(share, "Share QR"));
    }
}
