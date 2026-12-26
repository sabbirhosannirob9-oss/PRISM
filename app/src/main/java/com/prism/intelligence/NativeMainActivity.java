package com.prism.intelligence;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;

/**
 * PRISM offline demo experience.
 * All demo actions are persisted locally and never sent to real members.
 */
public class NativeMainActivity extends Activity {
    private static final int PICK_PHOTO=6101;
    private static final int BG=0xFF080E1A, PANEL=0xFF111B2B, PANEL2=0xFF19283C,
            CYAN=0xFF78E9FF, MUTED=0xFF9AADC1, WHITE=Color.WHITE, GREEN=0xFF58D6B2;
    private SharedPreferences prefs;
    private LinearLayout root, content;
    private PrismNavigation nav;
    private int tab=0, profileIndex=0;
    private boolean premium=false, verified=false, light=false;
    private String displayName="Demo Member", bio="Here to meet interesting people and have meaningful conversations.";
    private String interests="Music · Travel · Coffee";
    private String openChat="";
    private final String[] names={"Ariana","Maya","Nadia","Sara","Elina"};
    private final String[] ages={"24","22","25","23","26"};
    private final String[] cities={"Dhaka · 3 km away","Dhanmondi · 5 km away","Uttara · 8 km away","Mirpur · 6 km away","Gulshan · 4 km away"};
    private final String[] bios={"Creative mind. Coffee person. Always up for a meaningful conversation.","Books, late-night walks and discovering new places.","Building a life I love, one little adventure at a time.","Art, music and honest conversations. Here for something real.","Curious soul. Weekend explorer. Let's talk about everything."};
    private final int[] portraits={R.drawable.image1,R.drawable.image2,R.drawable.image3};

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs=getSharedPreferences(PrismConfig.PREFS,MODE_PRIVATE);
        displayName=prefs.getString("demo_name",prefs.getString("demo_display_name","Demo Member"));
        bio=prefs.getString("demo_bio",bio);
        interests=prefs.getString("demo_interests",interests);
        premium=prefs.getBoolean("demo_plus",false);
        verified=prefs.getBoolean("demo_verified",false);
        light=prefs.getBoolean("demo_light",false);
        profileIndex=prefs.getInt("demo_profile_index",0);
        tab=prefs.getInt("demo_tab",0);
        applySystemColors();
        buildShell();
    }

    private void applySystemColors() {
        getWindow().setStatusBarColor(light?0xFFF3F7FA:BG);
        getWindow().setNavigationBarColor(light?0xFFF3F7FA:BG);
        getWindow().getDecorView().setSystemUiVisibility(light?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
    }
    private int bg(){return light?0xFFF3F7FA:BG;}
    private int panel(){return light?Color.WHITE:PANEL;}
    private int panel2(){return light?0xFFE8F0F5:PANEL2;}
    private int ink(){return light?0xFF142333:WHITE;}
    private int muted(){return light?0xFF627386:MUTED;}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView text(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void pad(View v,int l,int t,int r,int b){v.setPadding(dp(l),dp(t),dp(r),dp(b));}
    private void gap(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private TextView button(String label,boolean primary){TextView v=text(label,14,primary?BG:CYAN,true);v.setGravity(Gravity.CENTER);v.setBackground(shape(primary?CYAN:panel2(),primary?0:0xFF29445A,15));pad(v,16,12,16,12);v.setClickable(true);v.setFocusable(true);return v;}
    private void buildShell(){
        root=column();root.setBackgroundColor(bg());setContentView(root);
        content=column();root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        nav=new PrismNavigation(this);root.addView(nav,new LinearLayout.LayoutParams(-1,dp(66)));
        nav.setListener(i->{openChat="";tab=i;prefs.edit().putInt("demo_tab",tab).apply();render();});
        render();
    }
    private void render(){
        content.removeAllViews();content.setBackgroundColor(bg());
        if(!openChat.isEmpty()){renderChat(openChat);return;}
        switch(tab){case 0:renderHome();break;case 1:renderDiscover();break;case 2:renderCore();break;case 3:renderMessages();break;default:renderProfile();}
        nav.setSelectedDestination(tab);
    }
    private ScrollView scroll(){ScrollView s=new ScrollView(this);s.setFillViewport(false);s.setClipToPadding(false);content.addView(s,new LinearLayout.LayoutParams(-1,-1));return s;}
    private LinearLayout page(ScrollView s){LinearLayout p=column();pad(p,16,12,16,18);s.addView(p);return p;}
    private void header(LinearLayout p,String eyebrow,String title,String action,Runnable click){
        LinearLayout r=row();LinearLayout left=column();left.addView(text(eyebrow.toUpperCase(),10,CYAN,true));left.addView(text(title,23,ink(),true));r.addView(left,new LinearLayout.LayoutParams(0,-2,1));
        if(action!=null&&!action.isEmpty()){TextView a=button(action,false);r.addView(a);if(click!=null)a.setOnClickListener(v->click.run());}
        p.addView(r);gap(p,14);
    }
    private void section(LinearLayout p,String title,String action,Runnable click){
        LinearLayout r=row();r.addView(text(title,16,ink(),true),new LinearLayout.LayoutParams(0,-2,1));
        if(action!=null){TextView a=text(action,12,CYAN,true);r.addView(a);a.setOnClickListener(v->click.run());}
        p.addView(r);gap(p,10);
    }
    private void card(LinearLayout p,View child){LinearLayout c=column();pad(c,13,13,13,13);c.setBackground(shape(panel(),light?0xFFD9E3EA:0xFF20364B,17));c.addView(child);p.addView(c,new LinearLayout.LayoutParams(-1,-2));}
    private int count(String key){return prefs.getInt(key,0);}
    private JSONArray array(String key){try{return new JSONArray(prefs.getString(key,"[]"));}catch(Exception e){return new JSONArray();}}
    private boolean contains(String key,int index){JSONArray a=array(key);for(int i=0;i<a.length();i++)if(a.optInt(i,-1)==index)return true;return false;}
    private void addIndex(String key,int index){JSONArray a=array(key);if(!contains(key,index))a.put(index);prefs.edit().putString(key,a.toString()).apply();}
    private int total(String key){return array(key).length();}
    private void resetDiscovery(){prefs.edit().putString("demo_likes","[]").putString("demo_passes","[]").putInt("demo_profile_index",0).apply();profileIndex=0;render();}

    private void renderHome(){
        ScrollView s=scroll();LinearLayout p=page(s);header(p,"PRISM","Find your people","⌕",()->{tab=1;render();});
        LinearLayout hero=column();pad(hero,17,16,17,16);hero.setBackground(shape(light?0xFFDDF5FA:0xFF12283B,light?0xFFB8E5EF:0xFF24516A,20));
        hero.addView(text("CONNECTION, WITH INTENTION",10,light?0xFF087B99:CYAN,true));gap(hero,7);hero.addView(text("Good connections start here.",21,ink(),true));gap(hero,6);
        hero.addView(text("Explore profiles, make choices and build your demo connections.",12,muted(),false));gap(hero,14);
        TextView explore=button("Explore people  →",true);hero.addView(explore,new LinearLayout.LayoutParams(-2,-2));explore.setOnClickListener(v->{tab=1;render();});p.addView(hero);gap(p,18);
        section(p,"Your daily picks","See all",()->{tab=1;render();});LinearLayout picks=row();
        for(int i=0;i<2;i++){final int ix=(profileIndex+i)%names.length;LinearLayout mini=column();mini.setBackground(shape(panel(),0xFF20364B,17));pad(mini,11,11,11,11);mini.addView(avatar(names[ix],dp(54)));gap(mini,7);mini.addView(text(names[ix]+", "+ages[ix],14,ink(),true));mini.addView(text(cities[ix],10,muted(),false));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(0,0,dp(8),0);picks.addView(mini,lp);mini.setOnClickListener(v->{profileIndex=ix;tab=1;render();});}
        p.addView(picks);gap(p,18);section(p,"Your activity",null,null);
        LinearLayout stats=row();stats.addView(stat(String.valueOf(total("demo_matches")),"Matches"));stats.addView(stat(String.valueOf(total("demo_likes")),"Likes sent"));stats.addView(stat(premium?"PLUS":"FREE","Membership"));p.addView(stats);
        gap(p,18);section(p,"Quick actions",null,null);
        quickAction(p,"Discover profiles","Browse the demo member collection",()->{tab=1;render();});
        quickAction(p,"Open messages","Continue your sample conversations",()->{tab=3;render();});
        quickAction(p,"Edit your profile","Update your local demo identity",()->editProfile());
    }
    private View stat(String value,String label){LinearLayout c=column();c.setGravity(Gravity.CENTER);c.setBackground(shape(panel(),0xFF20364B,15));pad(c,10,12,10,12);c.addView(text(value,18,CYAN,true));c.addView(text(label,10,muted(),false));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),0,dp(3),0);c.setLayoutParams(lp);return c;}
    private void quickAction(LinearLayout p,String title,String sub,Runnable action){LinearLayout r=row();r.setBackground(shape(panel(),0xFF20364B,14));pad(r,13,12,13,12);LinearLayout c=column();c.addView(text(title,14,ink(),true));c.addView(text(sub,11,muted(),false));r.addView(c,new LinearLayout.LayoutParams(0,-2,1));r.addView(text("›",25,CYAN,true));p.addView(r);gap(p,8);r.setOnClickListener(v->action.run());}
    private View avatar(String name,int size){TextView a=text(name.substring(0,1).toUpperCase(),24,CYAN,true);a.setGravity(Gravity.CENTER);a.setBackground(shape(light?0xFFDDF5FA:0xFF1B3A50,0xFF32647A,100));a.setLayoutParams(new LinearLayout.LayoutParams(size,size));return a;}

    private void renderDiscover(){
        ScrollView s=scroll();LinearLayout p=page(s);header(p,"DISCOVER","People worth meeting","Filters",()->filters());
        LinearLayout status=row();status.addView(text("Curated demo profiles",12,muted(),false),new LinearLayout.LayoutParams(0,-2,1));status.addView(text("● Demo mode",10,GREEN,true));p.addView(status);gap(p,12);
        int ix=profileIndex%names.length;
        if(contains("demo_passes",ix)||contains("demo_likes",ix)){profileIndex=findNextAvailable();prefs.edit().putInt("demo_profile_index",profileIndex).apply();ix=profileIndex;}
        final int cardIndex=ix;
        LinearLayout profile=column();profile.setBackground(shape(panel(),0xFF31516B,22));pad(profile,13,13,13,13);
        FrameLayout photo=new FrameLayout(this);photo.setBackground(shape(0xFF1A3B51,0xFF2A5B70,18));photo.setMinimumHeight(dp(300));
        ImageView portrait=new ImageView(this);portrait.setScaleType(ImageView.ScaleType.CENTER_CROP);portrait.setImageResource(portraits[ix%portraits.length]);photo.addView(portrait,new FrameLayout.LayoutParams(-1,-1));
        TextView tag=text("✦  PRISM PICK",10,BG,true);tag.setGravity(Gravity.CENTER);tag.setBackground(shape(CYAN,0,12));FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(-2,dp(29),Gravity.TOP|Gravity.LEFT);tp.setMargins(dp(11),dp(11),0,0);photo.addView(tag,tp);
        profile.addView(photo);gap(profile,12);
        LinearLayout nameRow=row();nameRow.addView(text(names[ix]+", "+ages[ix],23,ink(),true),new LinearLayout.LayoutParams(0,-2,1));nameRow.addView(text("● ACTIVE",9,GREEN,true));profile.addView(nameRow);
        gap(profile,5);profile.addView(text(cities[ix],11,muted(),false));gap(profile,10);profile.addView(text(bios[ix],13,ink(),false));gap(profile,10);profile.addView(text("Interests  ·  Travel  ·  Music  ·  Coffee",11,CYAN,true));p.addView(profile);gap(p,12);
        LinearLayout actions=row();TextView pass=button("✕  Pass",false),like=button("♥  Like",true),boost=button("✦",false);
        actions.addView(pass,new LinearLayout.LayoutParams(0,dp(49),1));LinearLayout.LayoutParams ml=new LinearLayout.LayoutParams(0,dp(49),1);ml.setMargins(dp(7),0,dp(7),0);actions.addView(like,ml);actions.addView(boost,new LinearLayout.LayoutParams(dp(52),dp(49)));p.addView(actions);
        pass.setOnClickListener(v->{addIndex("demo_passes",cardIndex);nextProfile();});
        like.setOnClickListener(v->sendDemoLike(cardIndex));
        boost.setOnClickListener(v->{if(!premium)showPremium();else{prefs.edit().putInt("demo_boosts",count("demo_boosts")+1).apply();toast("Demo boost activated.");}});
        gap(p,12);TextView hint=text("Swipe left to pass · Swipe right to like. Your choices are saved on this phone only.",10,muted(),false);p.addView(hint);
        photo.setOnTouchListener(new View.OnTouchListener(){float downX,downY;public boolean onTouch(View v,android.view.MotionEvent e){if(e.getAction()==0){downX=e.getX();downY=e.getY();return true;}if(e.getAction()==1){float dx=e.getX()-downX;if(Math.abs(dx)>dp(45)){if(dx>0)sendDemoLike(cardIndex);else{addIndex("demo_passes",cardIndex);nextProfile();}return true;}return true;}return true;}});
    }
    private int findNextAvailable(){for(int i=0;i<names.length;i++){int n=(profileIndex+i)%names.length;if(!contains("demo_passes",n)&&!contains("demo_likes",n))return n;}return 0;}
    private void nextProfile(){profileIndex=findNextAvailable();prefs.edit().putInt("demo_profile_index",profileIndex).apply();render();}
    private void sendDemoLike(int ix){
        if(contains("demo_likes",ix)){toast("You already liked this demo profile.");return;}
        addIndex("demo_likes",ix);
        // Deterministic mutual-match simulation for every second demo profile.
        if(ix%2==0){addIndex("demo_matches",ix);addIndex("demo_chats",ix);new AlertDialog.Builder(this).setTitle("It's a match!").setMessage("You and "+names[ix]+" liked each other in this demo simulation. A sample chat is now available.").setPositiveButton("Open chat",(d,w)->{openChat=names[ix];render();}).setNegativeButton("Continue",(d,w)->nextProfile()).show();}
        else{toast("Demo like saved.");nextProfile();}
    }
    private void filters(){
        LinearLayout box=column();pad(box,18,10,18,10);box.addView(text("Discovery preferences",18,ink(),true));gap(box,10);
        box.addView(text("Minimum age",12,muted(),true));SeekBar min=new SeekBar(this);min.setMax(30);min.setProgress(prefs.getInt("demo_min_age",18)-18);box.addView(min);
        box.addView(text("Maximum age",12,muted(),true));SeekBar max=new SeekBar(this);max.setMax(30);max.setProgress(prefs.getInt("demo_max_age",30)-18);box.addView(max);
        box.addView(text("Maximum distance",12,muted(),true));SeekBar distance=new SeekBar(this);distance.setMax(100);distance.setProgress(prefs.getInt("demo_distance",30));box.addView(distance);
        CheckBox verifiedOnly=new CheckBox(this);verifiedOnly.setText("Show verified profiles first");verifiedOnly.setTextColor(ink());verifiedOnly.setChecked(prefs.getBoolean("demo_verified_first",false));box.addView(verifiedOnly);
        new AlertDialog.Builder(this).setTitle("Filters").setView(box).setNegativeButton("Cancel",null).setNeutralButton("Reset",(d,w)->{prefs.edit().remove("demo_min_age").remove("demo_max_age").remove("demo_distance").remove("demo_verified_first").apply();toast("Filters reset.");}).setPositiveButton("Apply",(d,w)->{int lo=18+min.getProgress(),hi=18+max.getProgress();if(hi<lo)hi=lo;prefs.edit().putInt("demo_min_age",lo).putInt("demo_max_age",hi).putInt("demo_distance",distance.getProgress()).putBoolean("demo_verified_first",verifiedOnly.isChecked()).apply();toast("Demo filters saved.");}).show();
    }

    private void renderCore(){
        ScrollView s=scroll();LinearLayout p=page(s);header(p,"PRISM CORE","Your premium space",null,null);
        LinearLayout hero=column();pad(hero,19,19,19,19);hero.setBackground(shape(light?0xFFDDF5FA:0xFF12364A,0xFF2C657B,22));
        hero.addView(text("PRISM  ✦  PLUS",11,CYAN,true));gap(hero,8);hero.addView(text("Make every connection count.",23,ink(),true));gap(hero,7);
        hero.addView(text("Unlock a richer demo experience with extra controls and discovery tools.",12,muted(),false));gap(hero,15);
        TextView upgrade=button(premium?"PRISM Plus is active":"Explore PRISM Plus",true);hero.addView(upgrade);upgrade.setOnClickListener(v->showPremium());p.addView(hero);gap(p,18);
        feature(p,"01","See who likes you","Review profiles you have liked in this demo.");feature(p,"02","Advanced discovery","Save age, distance and profile preferences.");feature(p,"03","Priority visibility","Activate a simulated profile boost.");feature(p,"04","Incognito mode","Preview profile visibility controls.");feature(p,"05","Unlimited rewinds","Reset your local discovery decisions.");
        gap(p,15);quickAction(p,"View likes",""+total("demo_likes")+" profiles liked",()->showLikes());quickAction(p,"Reset demo activity","Clear likes, passes and matches",()->new AlertDialog.Builder(this).setTitle("Reset demo?").setMessage("This clears your local likes, passes, matches and sample chats.").setNegativeButton("Cancel",null).setPositiveButton("Reset",(d,w)->{prefs.edit().remove("demo_likes").remove("demo_passes").remove("demo_matches").remove("demo_chats").remove("demo_messages").apply();profileIndex=0;render();}).show());
    }
    private void feature(LinearLayout p,String n,String title,String sub){LinearLayout r=row();TextView no=text(n,12,CYAN,true);no.setGravity(Gravity.CENTER);no.setBackground(shape(panel2(),0xFF29445A,11));r.addView(no,new LinearLayout.LayoutParams(dp(36),dp(36)));LinearLayout t=column();pad(t,11,0,0,0);t.addView(text(title,14,ink(),true));t.addView(text(sub,11,muted(),false));r.addView(t,new LinearLayout.LayoutParams(0,-2,1));p.addView(r,new LinearLayout.LayoutParams(-1,dp(54)));View line=new View(this);line.setBackgroundColor(light?0xFFDCE5EB:0xFF1B2A3D);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.topMargin=dp(5);lp.bottomMargin=dp(5);p.addView(line,lp);}
    private void showPremium(){new AlertDialog.Builder(this).setTitle("PRISM Plus · Demo").setMessage("Preview premium controls\n\n• Likes overview\n• Advanced discovery filters\n• Profile boost simulation\n• Incognito preview\n• Rewind discovery\n\nNo payment is collected.").setNegativeButton("Maybe later",null).setPositiveButton(premium?"Continue":"Activate demo Plus",(d,w)->{premium=true;prefs.edit().putBoolean("demo_plus",true).apply();toast("Demo Plus activated.");render();}).show();}
    private void showLikes(){JSONArray a=array("demo_likes");String[] values=new String[a.length()];for(int i=0;i<a.length();i++)values[i]=names[a.optInt(i,0)]+" · Demo like";if(values.length==0)values=new String[]{"No likes yet"};new AlertDialog.Builder(this).setTitle("Profiles you liked").setItems(values,(d,w)->{if(a.length()>0){profileIndex=a.optInt(w,0);tab=1;render();}}).setPositiveButton("Close",null).show();}

    private void renderMessages(){
        ScrollView s=scroll();LinearLayout p=page(s);header(p,"YOUR CONNECTIONS","Messages",null,null);
        JSONArray matches=array("demo_matches");
        if(matches.length()==0){LinearLayout empty=column();empty.setGravity(Gravity.CENTER);pad(empty,18,30,18,30);empty.setBackground(shape(panel(),0xFF20364B,20));empty.addView(avatar("P",dp(68)));gap(empty,13);empty.addView(text("Your story starts with a match.",18,ink(),true));gap(empty,7);TextView sub=text("Like a few demo profiles to create simulated matches and unlock conversations.",12,muted(),false);sub.setGravity(Gravity.CENTER);empty.addView(sub);gap(empty,14);TextView discover=button("Discover people",true);empty.addView(discover);discover.setOnClickListener(v->{tab=1;render();});p.addView(empty);}
        else{section(p,"Your demo matches",null,null);for(int i=0;i<matches.length();i++){int ix=matches.optInt(i);chatRow(p,ix);}}
        gap(p,16);section(p,"Sample conversations","Open",()->{openChat=names[0];render();});
        for(int i=0;i<2;i++){final int ix=i;chatRow(p,ix);}
        TextView note=text("All conversations are stored locally on this device. No message is sent to another person.",10,muted(),false);p.addView(note);
    }
    private void chatRow(LinearLayout p,int ix){LinearLayout item=row();item.setBackground(shape(panel(),0xFF20364B,16));pad(item,12,11,12,11);item.addView(avatar(names[ix],dp(45)));LinearLayout info=column();pad(info,11,0,0,0);info.addView(text(names[ix]+" · Demo",14,ink(),true));info.addView(text(lastMessage(ix),11,muted(),false));item.addView(info,new LinearLayout.LayoutParams(0,-2,1));item.addView(text("›",22,CYAN,true));p.addView(item);gap(p,8);item.setOnClickListener(v->{openChat=names[ix];render();});}
    private String lastMessage(int ix){JSONArray a=messages(ix);return a.length()==0?"Say hello in your demo chat":a.optJSONObject(a.length()-1).optString("text","Message");}
    private JSONArray messages(int ix){try{return new JSONArray(prefs.getString("demo_messages_"+ix,"[]"));}catch(Exception e){return new JSONArray();}}
    private void saveMessage(int ix,String value){JSONArray a=messages(ix);JSONObject m=new JSONObject();try{m.put("text",value);m.put("mine",true);m.put("time",System.currentTimeMillis());a.put(m);prefs.edit().putString("demo_messages_"+ix,a.toString()).apply();}catch(Exception ignored){}}
    private void renderChat(String name){
        int ix=0;for(int i=0;i<names.length;i++)if(names[i].equals(name))ix=i;final int person=ix;
        LinearLayout top=row();pad(top,13,10,13,10);TextView back=button("‹",false);top.addView(back);back.setOnClickListener(v->{openChat="";render();});
        LinearLayout who=column();pad(who,11,0,0,0);who.addView(text(name,16,ink(),true));who.addView(text("Demo conversation · Local only",10,muted(),false));top.addView(who,new LinearLayout.LayoutParams(0,-2,1));content.addView(top);
        View line=new View(this);line.setBackgroundColor(light?0xFFDCE5EB:0xFF20364B);content.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
        ScrollView sc=new ScrollView(this);LinearLayout messagesBox=column();pad(messagesBox,14,14,14,14);sc.addView(messagesBox);content.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        JSONArray saved=messages(person);
        if(saved.length()==0){bubble(messagesBox,"Hi! Nice to meet you.",false);bubble(messagesBox,"Hey! Great to connect.",true);}
        else for(int i=0;i<saved.length();i++){JSONObject m=saved.optJSONObject(i);if(m!=null)bubble(messagesBox,m.optString("text",""),m.optBoolean("mine",false));}
        LinearLayout composer=row();pad(composer,10,7,10,7);composer.setBackgroundColor(panel());
        EditText input=new EditText(this);input.setSingleLine(true);input.setTextSize(14);input.setHint("Write a message…");input.setTextColor(ink());input.setHintTextColor(muted());input.setBackground(shape(panel2(),0,18));pad(input,12,0,12,0);composer.addView(input,new LinearLayout.LayoutParams(0,dp(46),1));
        TextView send=button("Send",true);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-2,dp(46));sp.setMargins(dp(7),0,0,0);composer.addView(send,sp);content.addView(composer);
        send.setOnClickListener(v->{String value=input.getText().toString().trim();if(value.isEmpty())return;saveMessage(person,value);bubble(messagesBox,value,true);input.setText("");sc.post(()->sc.fullScroll(View.FOCUS_DOWN));});
    }
    private void bubble(LinearLayout p,String value,boolean mine){TextView b=text(value,13,ink(),false);pad(b,13,9,13,9);b.setMaxWidth(dp(270));b.setBackground(shape(mine?(light?0xFFD7F5FA:0xFF14536A):panel2(),0,15));LinearLayout wrap=row();wrap.setGravity(mine?Gravity.RIGHT:Gravity.LEFT);wrap.addView(b);p.addView(wrap);gap(p,7);}

    private void renderProfile(){
        ScrollView s=scroll();LinearLayout p=page(s);header(p,"YOUR IDENTITY","Profile","Edit",()->editProfile());
        LinearLayout hero=column();hero.setGravity(Gravity.CENTER);pad(hero,18,18,18,18);hero.setBackground(shape(panel(),0xFF20364B,20));
        hero.addView(profileAvatar(dp(82)));gap(hero,10);hero.addView(text(displayName,20,ink(),true));hero.addView(text(verified?"✓ Demo verified":"Demo member · Profile preview",11,verified?GREEN:muted(),false));gap(hero,7);
        TextView about=text(bio,12,muted(),false);about.setGravity(Gravity.CENTER);hero.addView(about);gap(hero,10);
        TextView edit=button("Edit profile",false);hero.addView(edit);edit.setOnClickListener(v->editProfile());p.addView(hero);gap(p,15);
        section(p,"Account & preferences",null,null);
        quickAction(p,"Profile details","Name, bio and interests",()->editProfile());
        quickAction(p,"Change profile photo","Choose an image from your phone",()->pickPhoto());
        quickAction(p,"Verification preview",verified?"Demo verification enabled":"Explore the demo verification flow",()->verificationDialog());
        quickAction(p,"Privacy & safety","Block, report and safety guidance",()->safetyDialog());
        quickAction(p,"Appearance",light?"Switch to dark appearance":"Switch to light appearance",()->{light=!light;prefs.edit().putBoolean("demo_light",light).apply();applySystemColors();render();});
        quickAction(p,"PRISM Plus",premium?"Demo Plus active":"Preview premium features",()->showPremium());
        quickAction(p,"Reset demo data","Restore the original demo experience",()->resetDemo());
        TextView logout=button("Exit demo account",false);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.topMargin=dp(10);p.addView(logout,lp);logout.setOnClickListener(v->signOut());
    }
    private View profileAvatar(int size){String uri=prefs.getString("demo_photo_uri","");if(uri.isEmpty())return avatar(displayName,size);ImageView image=new ImageView(this);image.setLayoutParams(new LinearLayout.LayoutParams(size,size));image.setScaleType(ImageView.ScaleType.CENTER_CROP);image.setBackground(shape(panel2(),0xFF32647A,100));image.setClipToOutline(true);try{image.setImageURI(Uri.parse(uri));}catch(Exception ignored){}return image;}
    private void editProfile(){
        LinearLayout form=column();pad(form,16,5,16,5);
        EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Display name");name.setText(displayName);form.addView(name);
        EditText about=new EditText(this);about.setHint("Short bio");about.setText(bio);form.addView(about);
        EditText likes=new EditText(this);likes.setHint("Interests");likes.setText(interests);form.addView(likes);
        new AlertDialog.Builder(this).setTitle("Edit demo profile").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
            String n=name.getText().toString().trim();if(n.isEmpty()){toast("Name cannot be empty.");return;}
            displayName=n;bio=about.getText().toString().trim();interests=likes.getText().toString().trim();
            prefs.edit().putString("demo_name",displayName).putString("demo_bio",bio).putString("demo_interests",interests).apply();toast("Demo profile saved.");render();
        }).show();
    }
    private void pickPhoto(){Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);pick.addCategory(Intent.CATEGORY_OPENABLE);pick.setType("image/*");startActivityForResult(pick,PICK_PHOTO);}
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){super.onActivityResult(requestCode,resultCode,data);if(requestCode==PICK_PHOTO&&resultCode==RESULT_OK&&data!=null&&data.getData()!=null){Uri uri=data.getData();try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}prefs.edit().putString("demo_photo_uri",uri.toString()).apply();toast("Demo profile photo updated.");render();}}
    private void verificationDialog(){new AlertDialog.Builder(this).setTitle("Verification · Demo").setMessage("This is a visual preview only. No identity document is collected and no real verification badge is issued.").setNegativeButton("Close",null).setPositiveButton(verified?"Turn off preview":"Enable preview",(d,w)->{verified=!verified;prefs.edit().putBoolean("demo_verified",verified).apply();render();}).show();}
    private void safetyDialog(){new AlertDialog.Builder(this).setTitle("Privacy & safety").setItems(new String[]{"Block a sample profile","Report a sample profile","Safety tips"},(d,w)->{if(w==2){new AlertDialog.Builder(this).setTitle("Stay safe on PRISM").setMessage("Never share passwords or financial details. Meet in public places and tell someone you trust. Report suspicious behaviour. This demo stores block/report actions locally only.").setPositiveButton("Close",null).show();}else{String[] options=names;new AlertDialog.Builder(this).setTitle(w==0?"Choose profile to block":"Choose profile to report").setItems(options,(dd,which)->{String key=w==0?"demo_blocked":"demo_reported";JSONArray a=array(key);a.put(which);prefs.edit().putString(key,a.toString()).apply();toast(w==0?"Profile blocked in demo.":"Demo report saved locally.");}).show();}}).show();}
    private void resetDemo(){new AlertDialog.Builder(this).setTitle("Reset PRISM demo?").setMessage("This clears your local demo profile, choices, conversations and preferences.").setNegativeButton("Cancel",null).setPositiveButton("Reset",(d,w)->{prefs.edit().clear().putBoolean("demo_mode",true).putBoolean("onboarding_done",true).putString("demo_display_name","Demo Member").apply();displayName="Demo Member";bio="Here to meet interesting people and have meaningful conversations.";interests="Music · Travel · Coffee";premium=false;verified=false;light=false;profileIndex=0;tab=0;openChat="";applySystemColors();render();}).show();}
    private void signOut(){new AlertDialog.Builder(this).setTitle("Exit demo?").setMessage("Your local demo activity will remain saved unless you reset it.").setNegativeButton("Stay",null).setPositiveButton("Exit",(d,w)->{prefs.edit().putBoolean("demo_mode",false).apply();Intent i=new Intent(this,AuthActivity.class);i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(i);finish();}).show();}
    private void toast(String value){Toast.makeText(this,value,Toast.LENGTH_SHORT).show();}
    @Override public void onBackPressed(){if(!openChat.isEmpty()){openChat="";render();}else if(tab!=0){tab=0;render();}else super.onBackPressed();}
}

// Demo experience is intentionally offline and uses on-device state only.
