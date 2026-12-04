package com.yunpan.appmanage.carui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Looper;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.LooperMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=28, manifest=Config.NONE, qualifiers="w720dp-h960dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
public class LiquidGlassOpticsTest {
    private final R4RegressionTest fixture = new R4RegressionTest();

    @Before public void setup() throws Exception {
        fixture.setup();
        fixture.activity.getSharedPreferences("car_ui_v1", 0).edit().clear().commit();
    }

    @Test public void actualBackdropIsRefractedAndNewPixelsAreSampled() {
        Bitmap source = Bitmap.createBitmap(320, 192, Bitmap.Config.ARGB_8888);
        Canvas sample = new Canvas(source);
        Paint stripe = new Paint();
        for (int y = 0; y < 192; y += 4) {
            stripe.setColor((y / 4) % 2 == 0 ? Color.rgb(244, 60, 20) : Color.rgb(12, 125, 220));
            sample.drawRect(0, y, 320, y + 4, stripe);
        }
        RectF bounds = new RectF(32, 32, 288, 160);
        RectF image = new RectF(0, 0, 320, 192);
        LiquidGlassOptics optics = new LiquidGlassOptics();
        Bitmap result = Bitmap.createBitmap(320, 192, Bitmap.Config.ARGB_8888);
        optics.draw(fixture.activity, new Canvas(result), source, bounds, image, 24f, 255);
        int changedEdge = 0;
        for (int y = 33; y < 50; y++) for (int x = 65; x < 255; x++)
            if (result.getPixel(x, y) != source.getPixel(x, y)) changedEdge++;
        assertTrue("The edge must refract the sampled background", changedEdge > 400);
        assertEquals("The center stays clear", source.getPixel(160, 95), result.getPixel(160, 95));

        source.eraseColor(Color.RED);
        optics.draw(fixture.activity, new Canvas(result), source, bounds, image, 24f, 255);
        assertEquals(Color.RED, result.getPixel(160, 95));
        source.eraseColor(Color.BLUE);
        optics.draw(fixture.activity, new Canvas(result), source, bounds, image, 24f, 255);
        assertEquals("A reused bitmap must not freeze the scene", Color.BLUE, result.getPixel(160, 95));
    }

    @Test public void particleBackdropKeepsMovingWithinTheSamplingBudget() {
        CarUi.chooseTheme(fixture.activity, "liquid-glass", true);
        Wallpapers.Config config = new Wallpapers.Config();
        config.mode = "particles";
        config.style = 5;
        WallpaperView wallpaper = new WallpaperView(fixture.activity, false);
        wallpaper.configure(config);
        fixture.activity.setContentView(wallpaper);
        fixture.fixture.layout(wallpaper, 1440, 1920);
        wallpaper.sampledBy(wallpaper);
        Bitmap first = wallpaper.liquidFrame().copy(Bitmap.Config.ARGB_8888, false);
        assertTrue((long) first.getWidth() * first.getHeight() <= 180000);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(600, TimeUnit.MILLISECONDS);
        Bitmap later = wallpaper.liquidFrame();
        assertFalse("The glass must follow the particle scene", first.sameAs(later));
        config.still = true;
        wallpaper.configure(config);
        Bitmap stopped = wallpaper.liquidFrame().copy(Bitmap.Config.ARGB_8888, false);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(600, TimeUnit.MILLISECONDS);
        assertTrue("Still mode must stop refreshing the scene", stopped.sameAs(wallpaper.liquidFrame()));
    }

    @Test public void pressedLensMagnifiesTheActualScene() {
        Bitmap source = Bitmap.createBitmap(320, 192, Bitmap.Config.ARGB_8888);
        Canvas sourceCanvas = new Canvas(source);
        Paint stripe = new Paint();
        for (int x = 0; x < 320; x++) {
            stripe.setColor(Color.rgb(x * 255 / 319, 60, 170));
            sourceCanvas.drawRect(x, 0, x + 1, 192, stripe);
        }
        Bitmap output = Bitmap.createBitmap(320, 192, Bitmap.Config.ARGB_8888);
        new LiquidGlassOptics().draw(fixture.activity, new Canvas(output), source,
                new RectF(32, 32, 288, 160), new RectF(0, 0, 320, 192), 24, 255, 1.28f, 1.8f);
        assertTrue("Magnification must pull visible content towards the center",
                Color.red(output.getPixel(100, 96)) > Color.red(source.getPixel(100, 96)) + 5);
    }

    @Test public void springSettlesAndCanBeCancelled() {
        assertEquals(0f, CarMotion.LAUNCH_SPRING.getInterpolation(0f), .0001f);
        assertEquals(1f, CarMotion.LAUNCH_SPRING.getInterpolation(1f), .0001f);
        float maximum = 0f;
        for (int i = 0; i <= 100; i++) maximum = Math.max(maximum, CarMotion.LAUNCH_SPRING.getInterpolation(i / 100f));
        assertTrue("The launch curve has a small spring overshoot", maximum > 1f && maximum < 1.08f);
        android.view.View view = new android.view.View(fixture.activity);
        CarMotion.launch(view);
        CarMotion.finishLaunch(view);
        assertEquals(1f, view.getScaleX(), 0f);
        assertEquals(1f, view.getScaleY(), 0f);
        assertEquals(1f, view.getAlpha(), 0f);
    }
}
