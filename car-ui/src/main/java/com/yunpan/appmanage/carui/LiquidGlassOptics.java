package com.yunpan.appmanage.carui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/** Kyant's lens shader on API 33+, with GD's sampled mesh renderer on older Android. */
final class LiquidGlassOptics {
    private static final int COLUMNS = 24, ROWS = 20;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint[] channels = new Paint[3];
    private final float[][] vertices = new float[3][(COLUMNS + 1) * (ROWS + 1) * 2];
    private final RectF lastArea = new RectF(), lastImage = new RectF();
    private final Matrix matrix = new Matrix();
    private Bitmap lastBitmap;
    private Bitmap panelSource;
    private final Bitmap[] componentSources = new Bitmap[3];
    private int[] pixels, componentPixels;
    private int lastGeneration = -1;
    private BitmapShader source;
    private float lastRadius = -1f, lastDensity = -1f, lastMagnification = -1f, lastStrength = -1f;
    private Object runtimeShader;
    private boolean shaderUnavailable;

    LiquidGlassOptics() {
        for (int channel = 0; channel < 3; channel++) {
            channels[channel] = new Paint(Paint.FILTER_BITMAP_FLAG);
            if (channel != 0) channels[channel].setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        }
    }

    void draw(Context context, Canvas canvas, Bitmap bitmap, RectF area, RectF image,
              float radius, int opacity) {
        draw(context, canvas, bitmap, area, image, radius, opacity, 1f, 1f);
    }

    void draw(Context context, Canvas canvas, Bitmap bitmap, RectF area, RectF image,
              float radius, int opacity, float magnification, float strength) {
        if (bitmap == null || bitmap.isRecycled() || area.isEmpty() || image.isEmpty() || opacity <= 0) return;
        if (lastBitmap != bitmap) {
            lastBitmap = bitmap;
            source = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            lastArea.setEmpty();
            lastGeneration = -1;
        }
        int saved = canvas.saveLayerAlpha(area, opacity, Canvas.ALL_SAVE_FLAG);
        boolean drawn = false;
        if (Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated() && !shaderUnavailable) {
            try {
                if (runtimeShader == null) runtimeShader = Api33.create(context);
                matrix.setScale(image.width() / bitmap.getWidth(), image.height() / bitmap.getHeight());
                matrix.postTranslate(image.left, image.top);
                matrix.postScale(magnification, magnification, area.centerX(), area.centerY());
                source.setLocalMatrix(matrix);
                Api33.draw(runtimeShader, source, paint, canvas, area, radius,
                        context.getResources().getDisplayMetrics().density, strength);
                drawn = true;
            } catch (RuntimeException | LinkageError error) {
                shaderUnavailable = true;
            }
        }
        if (!drawn) {
            float density = context.getResources().getDisplayMetrics().density;
            if (!lastArea.equals(area) || !lastImage.equals(image) || lastRadius != radius || lastDensity != density
                    || lastMagnification != magnification || lastStrength != strength) {
                prepare(area, image, radius, density, magnification, strength);
                lastGeneration = -1;
            }
            if (panelSource == null || lastGeneration != bitmap.getGenerationId()) sample(bitmap, area, image);
            mesh(canvas);
        }
        canvas.restoreToCount(saved);
    }

    private void prepare(RectF area, RectF image, float radius, float density, float magnification, float strength) {
        lastArea.set(area); lastImage.set(image); lastRadius = radius; lastDensity = density;
        lastMagnification = magnification; lastStrength = strength;
        float width = area.width(), height = area.height();
        float corner = Math.min(radius, Math.min(width, height) * .5f);
        float band = Math.max(1f, Math.min(18f * density, corner * .8f));
        int i = 0;
        for (int y = 0; y <= ROWS; y++) for (int x = 0; x <= COLUMNS; x++) {
            float px = width * x / COLUMNS, py = height * y / ROWS;
            float cx = px - width * .5f, cy = py - height * .5f;
            float qx = Math.abs(cx) - (width * .5f - corner);
            float qy = Math.abs(cy) - (height * .5f - corner);
            float ox = Math.max(qx, 0f), oy = Math.max(qy, 0f);
            float length = (float) Math.hypot(ox, oy);
            float distance = length + Math.min(Math.max(qx, qy), 0f) - corner;
            float nx = length > 0f ? ox / length * Math.signum(cx) : qx > qy ? Math.signum(cx) : 0f;
            float ny = length > 0f ? oy / length * Math.signum(cy) : qy >= qx ? Math.signum(cy) : 0f;
            float depth = Math.max(0f, Math.min(1f, -distance / band));
            float bend = (float) Math.pow(1f - depth, 2.5f);
            for (int channel = 0; channel < 3; channel++) {
                float shift = bend * density * strength * (12f + (1 - channel) * 2.2f);
                // Moving the sampled mesh outward makes the material look inward at its edge.
                vertices[channel][i] = area.centerX() + cx * magnification + nx * shift;
                vertices[channel][i + 1] = area.centerY() + cy * magnification + ny * shift;
            }
            i += 2;
        }
    }

    private void sample(Bitmap bitmap, RectF area, RectF image) {
        float scale = Math.min(1f, (float) Math.sqrt(40000f / (area.width() * area.height())));
        int width = Math.max(1, (int) (area.width() * scale));
        int height = Math.max(1, (int) (area.height() * scale));
        if (panelSource == null || panelSource.getWidth() != width || panelSource.getHeight() != height)
            panelSource = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        panelSource.eraseColor(android.graphics.Color.TRANSPARENT);
        Canvas target = new Canvas(panelSource);
        target.scale(width / area.width(), height / area.height());
        target.translate(-area.left, -area.top);
        paint.setShader(null); paint.setAlpha(255);
        target.drawBitmap(bitmap, null, image, paint);
        int count = width * height;
        if (pixels == null || pixels.length != count) {
            pixels = new int[count];
            componentPixels = new int[count];
        }
        panelSource.getPixels(pixels, 0, width, 0, 0, width, height);
        for (int channel = 0; channel < 3; channel++) {
            if (componentSources[channel] == null || componentSources[channel].getWidth() != width
                    || componentSources[channel].getHeight() != height)
                componentSources[channel] = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            int mask = 0x00FF0000 >> (channel * 8);
            for (int i = 0; i < count; i++) componentPixels[i] = (pixels[i] & 0xFF000000) | (pixels[i] & mask);
            componentSources[channel].setPixels(componentPixels, 0, width, 0, 0, width, height);
        }
        lastGeneration = bitmap.getGenerationId();
    }

    private void mesh(Canvas canvas) {
        for (int channel = 0; channel < 3; channel++) {
            canvas.drawBitmapMesh(componentSources[channel], COLUMNS, ROWS, vertices[channel], 0, null, 0, channels[channel]);
        }
    }

    private static final class Api33 {
        static android.graphics.RuntimeShader create(Context context) {
            try (InputStream input = context.getAssets().open("carui/liquid/kyant-lens.agsl");
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096]; int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                return new android.graphics.RuntimeShader(output.toString("UTF-8"));
            } catch (java.io.IOException error) {
                throw new IllegalStateException("Liquid lens shader unavailable", error);
            }
        }

        static void draw(Object object, Shader source, Paint paint, Canvas canvas, RectF bounds,
                         float radius, float density, float strength) {
            android.graphics.RuntimeShader shader = (android.graphics.RuntimeShader) object;
            shader.setInputShader("content", source);
            shader.setFloatUniform("size", bounds.width(), bounds.height());
            shader.setFloatUniform("offset", -bounds.left, -bounds.top);
            float r = Math.min(radius, Math.min(bounds.width(), bounds.height()) * .5f);
            shader.setFloatUniform("cornerRadii", r, r, r, r);
            shader.setFloatUniform("refractionHeight", Math.max(1f, Math.min(18f * density, r * .8f)));
            shader.setFloatUniform("refractionAmount", -12f * density * strength);
            shader.setFloatUniform("depthEffect", 0f);
            shader.setFloatUniform("chromaticAberration", 1f);
            paint.setShader(shader);
            canvas.drawRoundRect(bounds, r, r, paint);
            paint.setShader(null);
        }
    }
}
