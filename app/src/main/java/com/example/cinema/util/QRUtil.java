package com.example.cinema.util;

import android.graphics.Bitmap;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class QRUtil {

    public static Bitmap generate(String content) {
        try {
            BitMatrix matrix = new MultiFormatWriter().encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    700,
                    700
            );
            return new BarcodeEncoder().createBitmap(matrix);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
