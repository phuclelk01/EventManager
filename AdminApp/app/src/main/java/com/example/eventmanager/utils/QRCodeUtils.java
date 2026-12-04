
package com.example.eventmanager.utils;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.HashMap;
import java.util.Map;

public class QRCodeUtils {

    public static Bitmap generateQRCode(
            String content,
            int size) throws WriterException {

        QRCodeWriter writer = new QRCodeWriter();

        Map<EncodeHintType, Object> hints =
                new HashMap<>();

        hints.put(
                EncodeHintType.CHARACTER_SET,
                "UTF-8"
        );

        hints.put(
                EncodeHintType.MARGIN,
                2
        );

        BitMatrix bitMatrix = writer.encode(
                content,
                BarcodeFormat.QR_CODE,
                size,
                size,
                hints
        );

        Bitmap bitmap = Bitmap.createBitmap(
                size,
                size,
                Bitmap.Config.ARGB_8888
        );

        for (int x = 0; x < size; x++) {

            for (int y = 0; y < size; y++) {

                bitmap.setPixel(
                        x,
                        y,
                        bitMatrix.get(x, y)
                                ? Color.BLACK
                                : Color.WHITE
                );
            }
        }

        return bitmap;
    }
}
