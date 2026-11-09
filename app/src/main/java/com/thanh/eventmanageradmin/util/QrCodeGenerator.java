package com.thanh.eventmanageradmin.util;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.Collections;

/**
 * Turns text into a QR code image using the ZXing library.
 */
public final class QrCodeGenerator {

    private QrCodeGenerator() {
    }

    /**
     * Creates a square black-on-white QR code.
     *
     * @param text the text to encode
     * @param size width and height in pixels
     * @return the image, or null if the text could not be encoded
     */
    public static Bitmap generate(String text, int size) {
        try {
            BitMatrix matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size,
                    Collections.singletonMap(EncodeHintType.CHARACTER_SET, "UTF-8"));
            int[] pixels = new int[size * size];
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    pixels[y * size + x] = matrix.get(x, y) ? Color.BLACK : Color.WHITE;
                }
            }
            return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.RGB_565);
        } catch (WriterException e) {
            return null;
        }
    }
}
