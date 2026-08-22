package com.example.sneekerapp.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.widget.ImageView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageUtils {

    private static final ExecutorService executor = Executors.newFixedThreadPool(2);
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void loadBase64Image(ImageView imageView, String base64String) {
        if (base64String == null || base64String.isEmpty()) {
            imageView.setImageResource(android.R.color.darker_gray);
            return;
        }

        // Tag the ImageView so we can detect if it's been recycled by the time decoding finishes
        imageView.setTag(base64String);

        executor.execute(() -> {
            Bitmap bitmap = null;
            try {
                byte[] decodedBytes = Base64.decode(base64String, Base64.DEFAULT);
                bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            } catch (Exception ignored) {}

            Bitmap finalBitmap = bitmap;
            mainHandler.post(() -> {
                // Only set the image if this ImageView hasn't been reused for a different item since
                if (base64String.equals(imageView.getTag())) {
                    if (finalBitmap != null) {
                        imageView.setImageBitmap(finalBitmap);
                    } else {
                        imageView.setImageResource(android.R.color.darker_gray);
                    }
                }
            });
        });
    }
}