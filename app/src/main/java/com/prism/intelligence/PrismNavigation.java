package com.prism.intelligence;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

/** Compact, labelled native bottom navigation with a clear active destination. */
public final class PrismNavigation extends LinearLayout {
    public interface Listener { void onDestinationSelected(int index); }
    private final NavItem[] items=new NavItem[5];
    private int selected=0;
    private Listener listener;
    private static final String[] LABELS={"Home","Discover","Core","Messages","Profile"};

    public PrismNavigation(Context c){
        super(c);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER);
        setPadding(dp(8),dp(5),dp(8),dp(5));
        setBackgroundColor(0xFF080F1C);
        setElevation(dp(12));
        for(int i=0;i<5;i++){
            final int index=i;
            NavItem item=new NavItem(c,i);
            LayoutParams lp=new LayoutParams(0,-1,1f);
            lp.setMargins(dp(2),0,dp(2),0);
            addView(item,lp);
            items[i]=item;
            item.setOnClickListener(v->{if(listener!=null && selected!=index)listener.onDestinationSelected(index);});
        }
        setSelectedDestination(0);
    }
    public void setListener(Listener l){listener=l;}
    public void setSelectedDestination(int index){
        selected=Math.max(0,Math.min(4,index));
        for(int i=0;i<items.length;i++)items[i].setActive(i==selected);
    }
    public int getSelectedDestination(){return selected;}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}

    private final class NavItem extends View{
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int type;
        private boolean active;
        NavItem(Context c,int type){super(c);this.type=type;setLayerType(View.LAYER_TYPE_SOFTWARE,null);setContentDescription(LABELS[type]);setFocusable(true);}
        void setActive(boolean value){if(active!=value){active=value;invalidate();}}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            float w=getWidth(),h=getHeight(),cx=w/2f;
            float iconY=dp(22);
            p.setStyle(Paint.Style.FILL);
            p.setColor(active?0xFF153B50:Color.TRANSPARENT);
            canvas.drawRoundRect(new RectF(cx-dp(24),dp(2),cx+dp(24),dp(43)),dp(15),dp(15),p);
            p.setColor(active?0xFF78E9FF:0xFF9EADC0);
            p.setStrokeWidth(dp(2.1f));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);
            canvas.save();canvas.translate(cx,iconY);canvas.scale(dp(18)/24f,dp(18)/24f);
            switch(type){case 0:home(canvas);break;case 1:people(canvas);break;case 2:core(canvas);break;case 3:chat(canvas);break;default:profile(canvas);}
            canvas.restore();
            p.setStyle(Paint.Style.FILL);
            p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            p.setTextSize(dp(10));
            p.setTextAlign(Paint.Align.CENTER);
            p.setColor(active?0xFF78E9FF:0xFF9EADC0);
            canvas.drawText(LABELS[type],cx,h-dp(5),p);
        }
        private void home(Canvas c){Path a=new Path();a.moveTo(-10,0);a.lineTo(0,-9);a.lineTo(10,0);a.moveTo(-7,-2);a.lineTo(-7,9);a.lineTo(7,9);a.lineTo(7,-2);c.drawPath(a,p);c.drawRect(-2,3,2,9,p);}
        private void people(Canvas c){c.drawCircle(-5,-5,4,p);c.drawCircle(6,-3,3.5f,p);c.drawArc(new RectF(-12,0,-1,10),180,180,false,p);c.drawArc(new RectF(1,1,12,10),180,180,false,p);}
        private void core(Canvas c){Path a=new Path();a.moveTo(0,-10);a.lineTo(9,-5);a.lineTo(9,5);a.lineTo(0,10);a.lineTo(-9,5);a.lineTo(-9,-5);a.close();c.drawPath(a,p);c.drawLine(-9,-5,0,0,p);c.drawLine(9,-5,0,0,p);c.drawLine(0,0,0,10,p);}
        private void chat(Canvas c){c.drawRoundRect(new RectF(-10,-8,10,6),4,4,p);Path a=new Path();a.moveTo(-5,6);a.lineTo(-8,11);a.lineTo(0,6);c.drawPath(a,p);c.drawLine(-5,-2,5,-2,p);c.drawLine(-5,2,2,2,p);}
        private void profile(Canvas c){c.drawCircle(0,-5,4.5f,p);c.drawArc(new RectF(-9,1,9,15),180,180,false,p);}
    }
}