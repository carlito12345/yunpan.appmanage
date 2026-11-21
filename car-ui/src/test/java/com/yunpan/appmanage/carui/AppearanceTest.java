package com.yunpan.appmanage.carui;
import android.app.Dialog;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowWindowManagerGlobal;
import org.robolectric.util.ReflectionHelpers;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=28,manifest=Config.NONE,qualifiers="w720dp-h960dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
public class AppearanceTest {
 final R4RegressionTest f=new R4RegressionTest();final WallpaperTest helper=new WallpaperTest();
 @Before public void setup()throws Exception{f.setup();Appearance.save(f.context,new Appearance.Config());}
 Bitmap render(Drawable d){Bitmap b=Bitmap.createBitmap(300,180,Bitmap.Config.ARGB_8888);d.setBounds(0,0,300,180);d.draw(new Canvas(b));return b;}
 @Test public void globalAlphaChangesOnlyMaterialPixelsAndClampsSavedValues()throws Exception{for(String theme:new String[]{"mono","cyan","warm"}){f.context.getSharedPreferences("car_ui_v1",0).edit().putString("theme",theme).putBoolean("dark",theme.equals("cyan")).commit();for(int value:new int[]{0,50,100}){Appearance.Config c=new Appearance.Config();c.transparency=value;Appearance.save(f.context,c);Bitmap b=render(CarUi.rounded(f.context,CarUi.skin(f.context).surface,18));assertEquals(Math.round(255*(100-value)/100f),Color.alpha(b.getPixel(150,90)));TextView text=CarUi.text(f.context,"应用管理",20,CarUi.skin(f.context).ink,true);assertEquals(255,Color.alpha(text.getCurrentTextColor()));b.recycle();}}FrameLayout owner=new FrameLayout(f.context);owner.setBackgroundColor(0xFF224466);f.activity.setContentView(owner);f.fixture.layout(f.activity.getWindow().getDecorView(),1440,1920);for(int transparency:new int[]{0,50,100}){Appearance.Config plate=new Appearance.Config();plate.transparency=transparency;Appearance.save(f.context,plate);Dialog d=new Dialog(f.context);d.setOwnerActivity(f.activity);d.setContentView(new TextView(f.context));d.show();CarUi.decorateDialog(d);Bitmap b=render(d.getWindow().getDecorView().getBackground());assertTrue("Dialog plate must use the same opacity budget",Math.abs(Color.alpha(b.getPixel(150,90))-Math.round(255*(100-transparency)/100f))<=1);b.recycle();d.dismiss();}
  Appearance.Config c=new Appearance.Config();c.transparency=999;c.style=999;c.color=-4;Appearance.save(f.context,c);c=Appearance.load(f.context);assertEquals(100,c.transparency);assertEquals(3,c.style);assertEquals(0,c.color);}
 SeekBar seek(View root){if(root instanceof SeekBar)return(SeekBar)root;if(root instanceof ViewGroup)for(int i=0;i<((ViewGroup)root).getChildCount();i++){SeekBar found=seek(((ViewGroup)root).getChildAt(i));if(found!=null)return found;}return null;}
 void slide(SeekBar bar,int value)throws Exception{java.lang.reflect.Field listener=SeekBar.class.getDeclaredField("mOnSeekBarChangeListener");listener.setAccessible(true);bar.setProgress(value);((SeekBar.OnSeekBarChangeListener)listener.get(bar)).onProgressChanged(bar,value,true);}
 @Test public void themeCenterDraftCancelAndApplyPreserveWallpaperAndFitBothDirections()throws Exception{
  f.activity.getSharedPreferences("car_wallpaper_v1",0).edit().putString("mode","particles").putInt("style",4).commit();
  ThemePicker.show(f.activity);Dialog d=ShadowDialog.getLatestDialog();View decor=d.getWindow().getDecorView();slide(seek(decor),65);helper.text(decor,"流光飞舞").performClick();helper.text(decor,"樱粉").performClick();assertEquals(0,Appearance.load(f.activity).transparency);helper.text(decor,"取消").performClick();assertEquals(0,Appearance.load(f.activity).style);
  ThemePicker.show(f.activity);d=ShadowDialog.getLatestDialog();decor=d.getWindow().getDecorView();slide(seek(decor),65);helper.text(decor,"多彩渐变").performClick();helper.text(decor,"樱粉").performClick();
  for(int[] size:new int[][]{{1440,1920},{1920,1440}}){f.fixture.layout(f.activity.getWindow().getDecorView(),size[0],size[1]);CarUi.refreshDialog(d);android.view.WindowManager.LayoutParams p=d.getWindow().getAttributes();f.fixture.layout(decor,p.width,p.height);View apply=helper.text(decor,"应用设置");assertTrue(apply.getHeight()>=CarUi.dp(f.activity,52));assertTrue(f.top(apply)+apply.getHeight()<=decor.getHeight()+f.top(decor));assertTrue(decor.getWidth()<=size[0]&&decor.getHeight()<=size[1]);f.capture(decor,decor.getWidth(),decor.getHeight(),"r7-theme-center-"+size[0]+".png");}
  helper.text(decor,"应用设置").performClick();Appearance.Config c=Appearance.load(f.activity);assertEquals(65,c.transparency);assertEquals(2,c.style);assertEquals(4,c.color);assertEquals("particles",Wallpapers.load(f.activity).mode);assertEquals(4,Wallpapers.load(f.activity).style);
  ThemePicker.show(f.activity);d=ShadowDialog.getLatestDialog();decor=d.getWindow().getDecorView();slide(seek(decor),35);helper.text(decor,"流光飞舞").performClick();helper.text(decor,"冰蓝").performClick();((View)helper.text(decor,"暖橙 · 奶油").getParent()).performClick();c=Appearance.load(f.activity);assertEquals(35,c.transparency);assertEquals(3,c.style);assertEquals(0,c.color);
 }
 @Test public void borderStylesRenderAndFlowStopsWhenHiddenOrMotionDisabled()throws Exception{
  java.util.HashSet<Integer> signatures=new java.util.HashSet<>();for(int style=0;style<4;style++){Appearance.Config c=new Appearance.Config();c.style=style;c.color=4;Bitmap b=render(Appearance.background(f.context,0xFF112233,18,c));int[] pixels=new int[300*180];b.getPixels(pixels,0,300,0,0,300,180);signatures.add(java.util.Arrays.hashCode(pixels));b.recycle();}assertEquals(4,signatures.size());
  Appearance.Config c=new Appearance.Config();c.style=3;Appearance.Edge edge=(Appearance.Edge)Appearance.background(f.context,0,18,c);edge.setBounds(0,0,300,180);Bitmap a=Bitmap.createBitmap(300,180,Bitmap.Config.ARGB_8888),b=Bitmap.createBitmap(300,180,Bitmap.Config.ARGB_8888);edge.drawEdge(new Canvas(a),0);edge.drawEdge(new Canvas(b),.25f);assertFalse(a.sameAs(b));a.recycle();b.recycle();
  final int[] callbacks={0,0};edge.setCallback(new Drawable.Callback(){@Override public void invalidateDrawable(Drawable d){}@Override public void scheduleDrawable(Drawable d,Runnable r,long when){callbacks[0]++;}@Override public void unscheduleDrawable(Drawable d,Runnable r){callbacks[1]++;}});Bitmap frame=render(edge);frame.recycle();assertTrue(callbacks[0]>0);edge.setVisible(false,false);int scheduled=callbacks[0];frame=render(edge);frame.recycle();assertEquals(scheduled,callbacks[0]);assertTrue(callbacks[1]>0);
  java.lang.reflect.Method scale=android.animation.ValueAnimator.class.getDeclaredMethod("setDurationScale",float.class);scale.setAccessible(true);try{scale.invoke(null,0f);assertFalse(edge.animated());}finally{scale.invoke(null,1f);}edge.setCallback(null);
 }

 @Test public void glowingBorderHasRoomOnACompactControl() {
  Appearance.Config config = new Appearance.Config();
  config.style = 3;
  Appearance.Edge edge = (Appearance.Edge) Appearance.background(f.context, Color.TRANSPARENT, 14, config);
  Bitmap bitmap = Bitmap.createBitmap(150, 42, Bitmap.Config.ARGB_8888);
  edge.setBounds(0, 0, bitmap.getWidth(), bitmap.getHeight());
  edge.drawEdge(new Canvas(bitmap), .15f);
  assertTrue(edge.rimLength > 0f);
  assertEquals(Color.TRANSPARENT, bitmap.getPixel(75, 0));
  assertEquals(Color.TRANSPARENT, bitmap.getPixel(75, 41));
  assertEquals(Color.TRANSPARENT, bitmap.getPixel(0, 21));
  assertEquals(Color.TRANSPARENT, bitmap.getPixel(149, 21));
  assertTrue(Color.alpha(bitmap.getPixel(75, Math.round(edge.line * 1.5f + 1f))) > 100);
  bitmap.eraseColor(Color.TRANSPARENT);
  edge.setBounds(0, 0, 8, 8);
  edge.drawEdge(new Canvas(bitmap), .5f);
  assertEquals(0f, edge.rimLength, 0f);
  assertEquals(Color.TRANSPARENT, bitmap.getPixel(2, 2));
  bitmap.recycle();
 }

 @Test public void pickerSlidersShowFocusAndAdjustWithDirectionKeysInBothOrientations() throws Exception {
  ReflectionHelpers.callStaticMethod(ShadowWindowManagerGlobal.class, "setInTouchMode",
          ReflectionHelpers.ClassParameter.from(boolean.class, false));
  CarUi.chooseTheme(f.context, "gd-prism", true);
  Appearance.Config appearance = new Appearance.Config();
  appearance.transparency = 40;
  appearance.style = 3;
  Appearance.save(f.context, appearance);
  Wallpapers.Config wallpaper = new Wallpapers.Config();
  wallpaper.mode = "particles";
  wallpaper.speed = 35;
  wallpaper.still = true;
  Wallpapers.save(f.context, wallpaper);
  for (int[] size : new int[][]{{1152, 2560}, {1920, 1080}}) {
   f.fixture.layout(f.activity.getWindow().getDecorView(), size[0], size[1]);
   ThemePicker.show(f.activity);
   Dialog theme = ShadowDialog.getLatestDialog();
   View decor = layoutPicker(theme);
   checkSliderFocus(theme, seek(decor));
   assertNotNull(helper.text(decor, "面板透明度：45%"));
   if (size[0] > size[1]) f.capture(decor, decor.getWidth(), decor.getHeight(), "theme-slider-remote-focus.png");
   theme.dismiss();

   WallpaperPicker.show(f.activity);
   Dialog picker = ShadowDialog.getLatestDialog();
   decor = layoutPicker(picker);
   SeekBar speed = seek(decor);
   assertEquals("运动速度", speed.getContentDescription());
   checkSliderFocus(picker, speed);
   assertNotNull(helper.text(decor, "运动速度 · 40"));
   View density = speed.focusSearch(View.FOCUS_DOWN);
   assertTrue(density instanceof SeekBar);
   assertEquals("粒子密度", density.getContentDescription());
   checkSliderFocus(picker, (SeekBar) density);
   if (size[0] < size[1]) f.capture(decor, decor.getWidth(), decor.getHeight(), "wallpaper-slider-remote-focus.png");
   picker.dismiss();
  }
 }

 @Test public void choiceRowsKeepTheWholeTopBorderInsideTheRow() throws Exception {
  CarUi.chooseTheme(f.context, "gd-glow", true);
  Appearance.Config appearance = new Appearance.Config();
  appearance.transparency = 36;
  appearance.style = 3;
  Appearance.save(f.context, appearance);
  Wallpapers.Config wallpaper = new Wallpapers.Config();
  wallpaper.mode = "particles";
  wallpaper.still = true;
  Wallpapers.save(f.context, wallpaper);
  for (int[] size : new int[][]{{1152, 1536}, {1920, 1080}}) {
   f.fixture.layout(f.activity.getWindow().getDecorView(), size[0], size[1]);
   ThemePicker.show(f.activity);
   Dialog theme = ShadowDialog.getLatestDialog();
   try {
    View decor = layoutPicker(theme);
    assertUnclippedChoiceRow(helper.text(decor, "主题默认"));
    assertUnclippedChoiceRow(helper.text(decor, "暖金"));
   } finally {
    theme.dismiss();
   }
   WallpaperPicker.show(f.activity);
   Dialog picker = ShadowDialog.getLatestDialog();
   try {
    View decor = layoutPicker(picker);
    assertUnclippedChoiceRow(helper.text(decor, "静态"));
    assertUnclippedChoiceRow(helper.text(decor, "连线星网"));
    assertUnclippedChoiceRow(helper.text(decor, "青碧"));
   } finally {
    picker.dismiss();
   }
  }
 }

 private static void assertUnclippedChoiceRow(View choice) {
  assertNotNull(choice);
  LinearLayout row = (LinearLayout) choice.getParent();
  for (int i = 0; i < row.getChildCount(); i++) {
   TextView button = (TextView) row.getChildAt(i);
   assertTrue(button.getText() + " top inside row (was " + button.getTop() + ")", button.getTop() >= 0);
   assertTrue(button.getText() + " bottom inside row", button.getBottom() <= row.getHeight());
  }
  Bitmap frame = Bitmap.createBitmap(row.getWidth(), row.getHeight(), Bitmap.Config.ARGB_8888);
  row.draw(new Canvas(frame));
  int x = choice.getLeft() + choice.getWidth() / 2;
  int inset = Math.round(CarUi.dp(choice.getContext(), 2) * 1.5f + 1f);
  assertTrue("Top rim visible", Color.alpha(frame.getPixel(x, choice.getTop() + inset)) > 180);
  assertTrue("Bottom rim visible", Color.alpha(frame.getPixel(x, choice.getBottom() - inset - 1)) > 180);
  frame.recycle();
 }

 private View layoutPicker(Dialog dialog) {
  View decor = dialog.getWindow().getDecorView();
  WindowManager.LayoutParams size = dialog.getWindow().getAttributes();
  f.fixture.layout(decor, size.width, size.height);
  return decor;
 }

 private void checkSliderFocus(Dialog dialog, SeekBar slider) {
  assertNotNull(slider);
  View decor = dialog.getWindow().getDecorView();
  assertTrue(helper.text(decor, "取消").requestFocus());
  Drawable thumb = slider.getThumb();
  int size = thumb.getIntrinsicWidth();
  assertEquals(CarUi.dp(slider.getContext(), 28), size);
  assertEquals(Color.TRANSPARENT, thumbPixel(thumb, 3, size / 2));
  ScrollView scroll = (ScrollView) slider.getParent().getParent();
  scroll.setSmoothScrollingEnabled(false);
  assertTrue(slider.requestFocus());
  layoutPicker(dialog);
  assertSame(slider, decor.findFocus());
  assertEquals(size, thumb.getIntrinsicWidth());
  assertEquals(CarUi.skin(slider.getContext()).ink, thumbPixel(thumb, size / 2, size / 2));
  assertTrue(Color.alpha(thumbPixel(thumb, 3, size / 2)) > 200);
  assertTrue(slider.getBackground().getCurrent() instanceof android.graphics.drawable.GradientDrawable);
  int[] position = new int[2], viewport = new int[2];
  slider.getLocationInWindow(position);
  scroll.getLocationInWindow(viewport);
  assertTrue(position[1] >= viewport[1]);
  assertTrue(position[1] + slider.getHeight() <= viewport[1] + scroll.getHeight());
  int previous = slider.getProgress();
  assertTrue(dialog.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT)));
  dialog.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_RIGHT));
  assertEquals(previous + slider.getKeyProgressIncrement(), slider.getProgress());
  assertSame(slider, decor.findFocus());
 }

 private static int thumbPixel(Drawable thumb, int x, int y) {
  Rect bounds = thumb.copyBounds();
  Bitmap bitmap = Bitmap.createBitmap(thumb.getIntrinsicWidth(), thumb.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
  thumb.setBounds(0, 0, bitmap.getWidth(), bitmap.getHeight());
  thumb.draw(new Canvas(bitmap));
  int color = bitmap.getPixel(x, y);
  bitmap.recycle();
  thumb.setBounds(bounds);
  return color;
 }
}
