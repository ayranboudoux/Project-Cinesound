package com.example.cinesound.util;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Foto de perfil sem Firebase Storage: reduz a imagem (quadrada, 256px, JPEG) e guarda
 * como Base64 dentro do documento do usuário no Firestore (~20-40 KB; limite do doc é 1 MB).
 * Chame fora da thread principal.
 */
public final class ImagemUtil {
    private ImagemUtil() {}

    private static final int LADO = 256;

    public static String uriParaBase64(ContentResolver cr, Uri uri) throws Exception {
        // 1) só as dimensões, para decodificar já reduzido
        BitmapFactory.Options op = new BitmapFactory.Options();
        op.inJustDecodeBounds = true;
        try (InputStream in = cr.openInputStream(uri)) { BitmapFactory.decodeStream(in, null, op); }
        int amostra = 1;
        while (op.outWidth / (amostra * 2) >= LADO && op.outHeight / (amostra * 2) >= LADO) amostra *= 2;

        BitmapFactory.Options op2 = new BitmapFactory.Options();
        op2.inSampleSize = amostra;
        Bitmap bmp;
        try (InputStream in = cr.openInputStream(uri)) { bmp = BitmapFactory.decodeStream(in, null, op2); }
        if (bmp == null) throw new IllegalStateException("Imagem inválida");

        // 2) corrige rotação (fotos de câmera)
        int rot = 0;
        try (InputStream in = cr.openInputStream(uri)) {
            int o = new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            if (o == ExifInterface.ORIENTATION_ROTATE_90) rot = 90;
            else if (o == ExifInterface.ORIENTATION_ROTATE_180) rot = 180;
            else if (o == ExifInterface.ORIENTATION_ROTATE_270) rot = 270;
        } catch (Exception ignorar) {}
        if (rot != 0) {
            Matrix m = new Matrix(); m.postRotate(rot);
            bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
        }

        // 3) recorte quadrado central + escala
        int lado = Math.min(bmp.getWidth(), bmp.getHeight());
        Bitmap quad = Bitmap.createBitmap(bmp, (bmp.getWidth() - lado) / 2, (bmp.getHeight() - lado) / 2, lado, lado);
        Bitmap fim = Bitmap.createScaledBitmap(quad, LADO, LADO, true);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        fim.compress(Bitmap.CompressFormat.JPEG, 80, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    public static byte[] base64ParaBytes(String b64) {
        return Base64.decode(b64, Base64.DEFAULT);
    }
}
