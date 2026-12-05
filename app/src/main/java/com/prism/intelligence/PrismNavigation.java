package com.prism.intelligence;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

/** Icon-only five-tab navigation. Icons are drawn natively; no font or emoji dependency. */
public final class PrismNavigation extends LinearLayout {
    public interface Listener { void onDestinationSelected(int index); }
    private final IconView[] items=new IconView[5];
    private int selected=0; private Listener listener;
    public PrismNavigation(Context c){super(c);setOrientation(HORIZONTAL);setGravity(Gravity.CENTER);setPadding(dp(10),dp(7),dp(10),dp(7));setBackgroundColor(Color.rgb(5,12,24));
        for(int i=0;i<5;i++){final int index=i;IconView v=new IconView(c,i);LayoutParams p=new LayoutParams(0,-1,1);p.setMargins(dp(4),0,dp(4),0);addView(v,p);items[i]=v;v.setOnClickListener(w->{if(listener!=null)listener.onDestinationSelected(index);});}setSelectedDestination(0);}
    public void setListener(Listener l){listener=l;}
    public void setSelectedDestination(int i){selected=Math.max(0,Math.min(4,i));for(int n=0;n<5;n++)items[n].setActive(n==selected);}
    public int getSelectedDestination(){return selected;}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}

    private final class IconView extends View{
        private final Paint p=new Paint(3);private final int type;private boolean active;
        IconView(Context c,int t){super(c);type=t;setLayerType(View.LAYER_TYPE_SOFTWARE,null);setContentDescription(new String[]{"Home","Connect","Core","Messages","Profile"}[t]);}
        void setActive(boolean a){active=a;invalidate();}
        @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);float w=getWidth(),h=getHeight(),cx=w/2,cy=h/2;float s=Math.min(w,h)*.34f;
            p.setStyle(Paint.Style.FILL);p.setColor(active?0xFF12364B:Color.TRANSPARENT);canvas.drawRoundRect(new RectF(w*.12f,h*.08f,w*.88f,h*.92f),dp(15),dp(15),p);
            p.setColor(active?0xFF70E8FF:0xFFB5C4D7);p.setStrokeWidth(dp(2));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);
            canvas.save();canvas.translate(cx,cy);canvas.scale(s/24f,s/24f);
            switch(type){case 0: home(canvas);break;case 1: people(canvas);break;case 2: core(canvas);break;case 3: chat(canvas);break;default:profile(canvas);}
            canvas.restore();}
        private void home(Canvas c){Path a=new Path();a.moveTo(-10,0);a.lineTo(0,-9);a.lineTo(10,0);a.moveTo(-7,-2);a.lineTo(-7,9);a.lineTo(7,9);a.lineTo(7,-2);c.drawPath(a,p);c.drawRect(-2,3,2,9,p);}
        private void people(Canvas c){c.drawCircle(-5,-5,4,p);c.drawCircle(6,-3,3.5f,p);c.drawArc(new RectF(-12,0,-1,10),180,180,false,p);c.drawArc(new RectF(1,1,12,10),180,180,false,p);}
        private void core(Canvas c){Path a=new Path();a.moveTo(0,-10);a.lineTo(9,-5);a.lineTo(9,5);a.lineTo(0,10);a.lineTo(-9,5);a.lineTo(-9,-5);a.close();c.drawPath(a,p);c.drawLine(-9,-5,0,0,p);c.drawLine(9,-5,0,0,p);c.drawLine(0,0,0,10,p);}
        private void chat(Canvas c){c.drawRoundRect(new RectF(-10,-8,10,6),4,4,p);Path a=new Path();a.moveTo(-5,6);a.lineTo(-8,11);a.lineTo(0,6);c.drawPath(a,p);c.drawLine(-5,-2,5,-2,p);c.drawLine(-5,2,2,2,p);}
        private void profile(Canvas c){c.drawCircle(0,-5,4.5f,p);c.drawArc(new RectF(-9,1,9,15),180,180,false,p);}
    }
}
