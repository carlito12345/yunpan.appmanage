package com.yunpan.appmanage.carui;

import android.app.Activity;
import android.app.Dialog;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

/** Bounded live preview, grouped controls and explicit Apply/Cancel. */
final class WallpaperPicker {
    static void show(final Activity activity){show(activity,Wallpapers.load(activity),"");}
    static void show(Activity activity,Wallpapers.Config draft,String grant){new Editor(activity,draft,grant).show();}
    static boolean resize(Dialog dialog){if(!(dialog instanceof Editor))return false;((Editor)dialog).resize();return true;}
    private static final class Editor extends Dialog {
        final Activity activity;String unusedGrant;boolean applied,handingOff;final Wallpapers.Config draft;final WallpaperView preview;final LinearLayout controls;final CarUi.Skin skin;final TextView status;
        Editor(Activity a,Wallpapers.Config initial,String grant){super(a);activity=a;unusedGrant=grant;skin=CarUi.skin(a);draft=initial.copy();requestWindowFeature(Window.FEATURE_NO_TITLE);
            LinearLayout panel=col();panel.setTag(CarUi.OWN);panel.setPadding(d(22),d(18),d(22),d(18));
            LinearLayout heading=row();heading.addView(text("壁纸中心",26,true),new LinearLayout.LayoutParams(0,-2,1));heading.addView(button("关闭",new View.OnClickListener(){@Override public void onClick(View v){dismiss();}}));panel.addView(heading,new LinearLayout.LayoutParams(-1,-2));
            status=text("预览不会改变当前壁纸，点击应用后保存",15,false);status.setTextColor(skin.muted);status.setPadding(0,d(8),0,d(12));panel.addView(status);
            preview=new WallpaperView(a,true);preview.setContentDescription("动态壁纸实时预览");
            controls = col();
            controls.setPadding(d(4), d(8), d(4), d(8));
            ScrollView scroll = CarUi.editorScroll(a, controls);
            Work work=new Work(a,preview,scroll);panel.addView(work,new LinearLayout.LayoutParams(-1,0,1));
            LinearLayout footer=row();footer.setPadding(0,d(14),0,0);footer.addView(button("取消",new View.OnClickListener(){@Override public void onClick(View v){dismiss();}}),new LinearLayout.LayoutParams(0,-2,1));TextView apply=button("应用壁纸",new View.OnClickListener(){@Override public void onClick(View v){if(draft.mode.equals("video")&&draft.uri.isEmpty()){CarUi.message(activity,"请先选择一个本地视频");return;}if(draft.mode.equals("static")&&draft.staticImage>=2&&!preview.staticAvailable()){CarUi.message(activity,"图片不可读取，请重新选择静态壁纸");return;}if(!unusedGrant.equals(draft.uri))Wallpapers.releaseGrant(activity,unusedGrant);Wallpapers.save(activity,draft);applied=true;dismiss();}});apply.setTextColor(skin.onAccent);apply.setBackground(CarUi.buttonBackground(a,skin.accent,skin.pressedAccent,skin.onAccent,22));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.leftMargin=d(12);footer.addView(apply,p);panel.addView(footer);setContentView(panel);populate();
        }
        int d(int n){return CarUi.dp(activity,n);}LinearLayout col(){LinearLayout l=new LinearLayout(activity);l.setOrientation(1);return l;}LinearLayout row(){LinearLayout l=new LinearLayout(activity);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
        TextView text(String value,int size,boolean bold){return CarUi.text(activity,value,size,skin.ink,bold);}
        TextView button(String title,View.OnClickListener click){TextView t=text(title,17,true);t.setGravity(Gravity.CENTER);t.setPadding(d(12),d(12),d(12),d(12));t.setMinimumHeight(d(52));t.setFocusable(true);t.setClickable(true);t.setBackground(CarUi.buttonBackground(activity,skin.soft,skin.surface,skin.ink,18));t.setOnClickListener(click);return t;}
        void section(String name){TextView t=text(name,19,true);t.setPadding(0,d(18),0,d(10));controls.addView(t);}
        void choices(String[] labels,int selected,final Choice callback){
            int columns=labels.length==4?2:3;
            for(int start=0;start<labels.length;start+=columns){
                LinearLayout row=row();
                int end=Math.min(start+columns,labels.length);
                for(int i=start;i<end;i++){
                    final int index=i;
                    TextView t=button(labels[i]+(i==selected?" ✓":""),view -> {callback.choose(index);populate();});
                    if(i==selected){t.setTextColor(skin.onAccent);t.setBackground(CarUi.buttonBackground(activity,skin.accent,skin.pressedAccent,skin.onAccent,18));}
                    LinearLayout.LayoutParams position=new LinearLayout.LayoutParams(0,-2,1);
                    if(i+1<end)position.setMarginEnd(d(8));
                    row.addView(t,position);
                }
                LinearLayout.LayoutParams rowPosition=new LinearLayout.LayoutParams(-1,-2);
                rowPosition.bottomMargin=d(8);
                controls.addView(row,rowPosition);
            }
        }
        void slider(final String label,int value,final Choice callback){final TextView t=text(label+" · "+value,16,false);controls.addView(t);SeekBar seek=CarUi.editorSlider(activity,skin,label,value);controls.addView(seek,new LinearLayout.LayoutParams(-1,d(52)));seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){@Override public void onProgressChanged(SeekBar s,int value,boolean user){if(user){callback.choose(value);t.setText(label+" · "+value);preview.configure(draft);}}@Override public void onStartTrackingTouch(SeekBar s){}@Override public void onStopTrackingTouch(SeekBar s){}});}
        void populate(){controls.removeAllViews();section("壁纸来源");choices(new String[]{"关闭","静态","粒子","视频"},draft.mode.equals("off")?0:draft.mode.equals("static")?1:draft.mode.equals("particles")?2:3,new Choice(){public void choose(int i){if(i==3&&draft.uri.isEmpty()){pickVideo();return;}draft.mode=i==0?"off":i==1?"static":i==2?"particles":"video";}});
            if(draft.mode.equals("static")){section("静态壁纸");controls.addView(button("选择静态壁纸 · 按屏幕裁切",new View.OnClickListener(){@Override public void onClick(View v){handingOff=true;dismiss();Wallpapers.chooseImage(activity,draft,unusedGrant);}}),new LinearLayout.LayoutParams(-1,-2));controls.addView(button("恢复默认星月",new View.OnClickListener(){@Override public void onClick(View v){Wallpapers.discardImage(activity,draft.imageUri);draft.imageUri="";draft.staticImage=0;populate();}}),new LinearLayout.LayoutParams(-1,-2));controls.addView(button("使用纯色背景",new View.OnClickListener(){@Override public void onClick(View v){Wallpapers.discardImage(activity,draft.imageUri);draft.imageUri="";draft.staticImage=1;populate();}}),new LinearLayout.LayoutParams(-1,-2));if(Wallpapers.legacyImage(activity)!=null)controls.addView(button("使用原有自定义背景",new View.OnClickListener(){@Override public void onClick(View v){draft.staticImage=2;populate();}}),new LinearLayout.LayoutParams(-1,-2));if(!draft.imageUri.isEmpty())controls.addView(button("移除所选图片",new View.OnClickListener(){@Override public void onClick(View v){Wallpapers.discardImage(activity,draft.imageUri);draft.imageUri="";draft.staticImage=0;populate();}}),new LinearLayout.LayoutParams(-1,-2));}
            if(draft.mode.equals("particles")){section("粒子样式");choices(Wallpapers.STYLES,draft.style,new Choice(){public void choose(int i){draft.style=i;}});section("粒子颜色");choices(Wallpapers.COLOR_NAMES,draft.color,new Choice(){public void choose(int i){draft.color=i;}});}
            if(draft.mode.equals("video")){section("本地视频");TextView info=text("静音循环 · 居中裁切填满 · 离开应用暂停",15,false);info.setTextColor(skin.muted);controls.addView(info);}
            if(!draft.mode.equals("off")){section("背景配色");choices(Wallpapers.BACKGROUND_NAMES,draft.background,new Choice(){public void choose(int i){draft.background=i;}});section("播放与显示");if(draft.mode.equals("particles")){slider("运动速度",draft.speed,new Choice(){public void choose(int i){draft.speed=i;}});slider("粒子密度",draft.density,new Choice(){public void choose(int i){draft.density=i;}});}if(!draft.mode.equals("static")){CheckBox still=new CheckBox(activity);still.setText("静态模式（节能）");still.setTextColor(skin.ink);if(android.os.Build.VERSION.SDK_INT>=21)still.setButtonTintList(new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{skin.accent,skin.muted}));still.setMinimumHeight(d(52));still.setChecked(draft.still);still.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener(){@Override public void onCheckedChanged(android.widget.CompoundButton b,boolean value){draft.still=value;preview.configure(draft);}});controls.addView(still);}}
            section("视频文件");controls.addView(button("选择本地视频",new View.OnClickListener(){@Override public void onClick(View v){pickVideo();}}),new LinearLayout.LayoutParams(-1,-2));if(!draft.uri.isEmpty())controls.addView(button("移除已选视频",new View.OnClickListener(){@Override public void onClick(View v){draft.uri="";draft.mode="off";populate();}}),new LinearLayout.LayoutParams(-1,-2));TextView help=text("选定视频后可先预览，点击应用才保存。壁纸按原始颜色显示，不叠加主题遮罩。",14,false);help.setTextColor(skin.muted);help.setPadding(0,d(10),0,d(10));controls.addView(help);preview.configure(draft);status.setText(draft.mode.equals("off")?"当前预览：使用主题背景":"当前预览："+(draft.mode.equals("video")?"本地视频":draft.mode.equals("static")?(draft.staticImage==0?"原装星月":draft.staticImage==1?"纯色背景":draft.staticImage==2?"原有自定义背景":"已裁切图片"):Wallpapers.STYLES[draft.style])+" · 点击应用保存");
        }
        void pickVideo(){handingOff=true;dismiss();Wallpapers.chooseVideo(activity,draft,unusedGrant);}
        void resize(){int[] bounds=CarUi.windowBounds(activity);getWindow().setLayout(Math.min(bounds[0]-d(40),d(860)),Math.min(bounds[1]-d(48),d(840)));}
        @Override public void dismiss(){if(!applied&&!handingOff){Wallpapers.discardImage(activity,draft.imageUri);Wallpapers.releaseGrant(activity,unusedGrant);unusedGrant="";}super.dismiss();}
        @Override public void show(){super.show();resize();CarUi.decorateDialog(this);}
    }
    private interface Choice{void choose(int i);}
    private static final class Work extends LinearLayout {
        final View preview,controls;Work(Activity a,View preview,View controls){super(a);this.preview=preview;this.controls=controls;addView(preview);addView(controls);}
        @Override protected void onMeasure(int w, int h) {
            boolean wide = MeasureSpec.getSize(w) >= CarUi.dp(getContext(), 720);
            int gap = CarUi.dp(getContext(), 12);
            setOrientation(wide ? HORIZONTAL : VERTICAL);
            int previewHeight = CarUi.dp(getContext(), 180);
            if (MeasureSpec.getMode(h) != MeasureSpec.UNSPECIFIED) {
                previewHeight = Math.min(previewHeight, Math.round(MeasureSpec.getSize(h) * .35f));
            }
            preview.setLayoutParams(wide ? new LinearLayout.LayoutParams(0, -1, .42f)
                    : new LinearLayout.LayoutParams(-1, previewHeight));
            LinearLayout.LayoutParams form = wide ? new LinearLayout.LayoutParams(0, -1, .58f)
                    : new LinearLayout.LayoutParams(-1, 0, 1);
            if (wide) form.setMarginStart(gap);
            else form.topMargin = gap;
            controls.setLayoutParams(form);
            super.onMeasure(w, h);
        }
    }
}
