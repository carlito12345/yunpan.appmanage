package com.yunpan.appmanage.carui;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;

/** Surface appearance only. Wallpaper pixels and foreground opacity are independent. */
final class Appearance {
    static final String[] STYLES={"主题默认","纯色包边","多彩渐变","流光飞舞"};
    static final String[] NAMES={"冰蓝","霓虹紫","暖金","薄荷","樱粉","银白"};
    static final int[] COLORS={0xFF65E4FF,0xFFAA8AFF,0xFFFFC466,0xFF80EDB2,0xFFFF88B8,0xFFE9F2FF};
    static final class Config {
        int transparency,style,color;
        Config copy(){Config c=new Config();c.transparency=transparency;c.style=style;c.color=color;return c;}
    }
    static Config load(Context c){android.content.SharedPreferences p=c.getSharedPreferences("car_ui_v1",0);Config a=new Config();a.transparency=Wallpapers.clamp(p.getInt("transparency",0),100);a.style=Wallpapers.clamp(p.getInt("borderStyle",0),3);a.color=Wallpapers.clamp(p.getInt("borderColor",0),5);return a;}
    static void save(Context c,Config a){c.getSharedPreferences("car_ui_v1",0).edit().putInt("transparency",Wallpapers.clamp(a.transparency,100)).putInt("borderStyle",Wallpapers.clamp(a.style,3)).putInt("borderColor",Wallpapers.clamp(a.color,5)).apply();}
    static int alpha(int alpha,Config a){return Math.round(alpha*(100-Wallpapers.clamp(a.transparency,100))/100f);}
    static int color(int color,Config a){return (alpha(Color.alpha(color),a)<<24)|(color&0xFFFFFF);}
    static GradientDrawable background(Context c,int color,float radius,Config config){return background(c,color,radius,config,true);}
    static GradientDrawable background(Context c,int color,float radius,Config config,boolean rim){return new Edge(c,color,radius,config,rim);}
    static final class Edge extends GradientDrawable {
        final Config config;final Paint paint=new Paint(3);final Path path=new Path();final PathMeasure measure=new PathMeasure();final Matrix matrix=new Matrix();final float[] point=new float[2];
        final float radius,line;final boolean olderAnimationsAllowed;Shader shader;float rimLength;int ownAlpha=255;
        final GlassMaterial.Panel glass;
        final boolean rim;
        // Constant-speed decoration; it never changes layout or moves readable content.
        static final long PERIOD=8000,FRAME=33;
        final Runnable tick=new Runnable(){@Override public void run(){if(isVisible()&&getCallback()!=null)invalidateSelf();}};
        Edge(Context context,int color,float radius,Config config,boolean rim) {
            this.config = config.copy();
            this.rim = rim;
            olderAnimationsAllowed = Build.VERSION.SDK_INT >= 26 || CarMotion.enabled(context);
            CarUi.Skin skin = CarUi.skin(context);
            this.radius = CarUi.dp(context, radius * (skin.glass == null ? 1f : skin.glass.radius));
            line = Math.max(1, CarUi.dp(context, 2));
            glass = skin.glass != null && (color == skin.surface || color == skin.rail)
                    ? new GlassMaterial.Panel(skin, color, this.radius) : null;
            setColor(Appearance.color(color, config));
            setCornerRadius(this.radius);
        }
        @Override protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            if (glass != null) glass.bounds(bounds);
            if (config.style == 0) return;
            // Reserve the extent of the stroke and one pixel for antialiasing.
            float inset = line * (config.style == 3 ? 1.5f : .5f) + 1f;
            RectF rimBounds = new RectF(bounds);
            rimBounds.inset(inset, inset);
            path.reset();
            if (!rimBounds.isEmpty()) {
                float corner = Math.max(0f, radius - inset);
                path.addRoundRect(rimBounds, corner, corner, Path.Direction.CW);
            }
            measure.setPath(path, true);
            rimLength = measure.getLength();
            if (config.style >= 2 && rimLength > 0f) {
                int i = config.color;
                shader = new SweepGradient(bounds.exactCenterX(), bounds.exactCenterY(),
                        new int[]{COLORS[i], COLORS[(i+1)%6], COLORS[(i+3)%6], COLORS[i]}, null);
            }
        }
        boolean animated(){return config.style==3&&(Build.VERSION.SDK_INT<26?olderAnimationsAllowed:android.animation.ValueAnimator.areAnimatorsEnabled());}
        @Override public void draw(Canvas c) {
            for (int state : getState()) {
                if (state == android.R.attr.state_focused || state == android.R.attr.state_pressed) {
                    super.draw(c);
                    return;
                }
            }
            if (glass == null) super.draw(c);
            else glass.draw(c, getCallback(), Appearance.alpha(ownAlpha, config), rim && config.style == 0,
                            Math.max(1f, line / 2f));
            if (rimLength <= 0f) return;
            drawEdge(c,animated()?SystemClock.uptimeMillis()%PERIOD/(float)PERIOD:0);
            if(animated()&&isVisible()&&getCallback()!=null){
                unscheduleSelf(tick);scheduleSelf(tick,SystemClock.uptimeMillis()+FRAME);
            }
        }
        void drawEdge(Canvas canvas, float phase) {
            if (rimLength <= 0f) return;
            paint.setStyle(Paint.Style.STROKE);
            if (shader == null) paint.setColor(COLORS[config.color]);
            else {
                matrix.setRotate(phase * 360, getBounds().exactCenterX(), getBounds().exactCenterY());
                shader.setLocalMatrix(matrix);
                paint.setShader(shader);
            }
            if (config.style == 3) {
                paint.setStrokeWidth(line * 3);
                paint.setAlpha(Math.round(ownAlpha * .16f));
                canvas.drawPath(path, paint);
            }
            paint.setStrokeWidth(line);
            paint.setAlpha(ownAlpha);
            canvas.drawPath(path, paint);
            paint.setShader(null);
            if (config.style == 3) {
                paint.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 2; i++) {
                    measure.getPosTan(((phase + i * .5f) % 1) * rimLength, point, null);
                    paint.setColor(i == 0 ? Color.WHITE : COLORS[config.color]);
                    paint.setAlpha(ownAlpha);
                    canvas.drawCircle(point[0], point[1], line * 1.3f, paint);
                }
            }
            paint.setAlpha(255);
        }
        @Override public void setAlpha(int alpha){ownAlpha=alpha;super.setAlpha(alpha);}
        @Override public boolean setVisible(boolean visible,boolean restart){if(!visible)unscheduleSelf(tick);return super.setVisible(visible,restart);}
    }
}
