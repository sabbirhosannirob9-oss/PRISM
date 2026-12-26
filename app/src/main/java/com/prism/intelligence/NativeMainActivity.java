package com.prism.intelligence;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.MotionEvent;
import android.net.Uri;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.view.ViewGroup;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;

/** Lightweight, fully native PRISM dating/discovery frontend for Android 6+. */
public class NativeMainActivity extends Activity {
    private static final ExecutorService PHOTO_IO=Executors.newFixedThreadPool(2);
    private static final int PICK_PROFILE_IMAGE=6101;
    private static final int BG=0xFF070D18, PANEL=0xFF101B2B, PANEL2=0xFF14243A,
            CYAN=0xFF70E8FF, MUTED=0xFF9AACC1, WHITE=Color.WHITE, GREEN=0xFF58D6B2;
    private FrameLayout host; private LinearLayout root, content; private PrismNavigation nav;
    private int tab=0, profileIndex=0, likes=0; private boolean premium=false, verified=false;
    private String displayName="Your profile"; private String openChat="";
    private final String[] names={"Ariana","Maya","Nadia","Sara","Elina"};
    private final String[] ages={"24","22","25","23","26"};
    private final String[] cities={"Dhaka · 3 km away","Dhanmondi · 5 km away","Uttara · 8 km away","Mirpur · 6 km away","Gulshan · 4 km away"};
    private final String[] bios={"Creative mind. Coffee person. Always up for a meaningful conversation.","Books, late-night walks and discovering new places.","Building a life I love, one little adventure at a time.","Art, music and honest conversations. Here for something real.","Curious soul. Weekend explorer. Let's talk about everything."};

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        android.content.SharedPreferences prefs=getSharedPreferences(PrismConfig.PREFS,MODE_PRIVATE);
        if(prefs.getBoolean("demo_mode",false)) displayName=prefs.getString("demo_display_name","Demo Member");
        showApp();
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
    private void gap(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private TextView button(String label,boolean primary){TextView v=text(label,14,primary?BG:CYAN,true);v.setGravity(Gravity.CENTER);v.setBackground(shape(primary?CYAN:PANEL2,primary?0:0xFF29445A,16));pad(v,18,13,18,13);v.setClickable(true);return v;}
    private void showApp(){host=new FrameLayout(this);root=column();root.setBackgroundColor(BG);host.addView(root);setContentView(host);
        LinearLayout body=column();root.addView(body,new LinearLayout.LayoutParams(-1,0,1));content=column();body.addView(content,new LinearLayout.LayoutParams(-1,-1));
        nav=new PrismNavigation(this);root.addView(nav,new LinearLayout.LayoutParams(-1,dp(64)));nav.setListener(i->{tab=i;openChat="";render();});render();}
    private void render(){content.removeAllViews();if(!openChat.isEmpty()){renderChat(openChat);return;}switch(tab){case 0:renderHome();break;case 1:renderDiscover();break;case 2:renderCore();break;case 3:renderMessages();break;default:renderProfile();}nav.setSelectedDestination(tab);}
    private ScrollView scroll(){ScrollView s=new ScrollView(this);s.setFillViewport(false);content.addView(s,new LinearLayout.LayoutParams(-1,-1));return s;}
    private LinearLayout page(ScrollView s){LinearLayout p=column();pad(p,16,10,16,16);s.addView(p);return p;}
    private void header(LinearLayout p,String eyebrow,String title,String right,Runnable action){LinearLayout r=row();LinearLayout left=column();left.addView(text(eyebrow.toUpperCase(),10,CYAN,true));left.addView(text(title,23,WHITE,true));r.addView(left,new LinearLayout.LayoutParams(0,-2,1));if(right!=null){TextView b=button(right,false);r.addView(b);if(action!=null)b.setOnClickListener(v->action.run());}p.addView(r);gap(p,12);}
    private void section(LinearLayout p,String title,String action,Runnable run){LinearLayout r=row();r.addView(text(title,16,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));if(action!=null){TextView a=text(action,12,CYAN,true);r.addView(a);a.setOnClickListener(v->run.run());}p.addView(r);gap(p,10);}
    private void card(LinearLayout p,View child){LinearLayout box=column();pad(box,12,12,12,12);box.setBackground(shape(PANEL,0xFF20364B,16));box.addView(child);p.addView(box,new LinearLayout.LayoutParams(-1,-2));}
    private void renderHome(){ScrollView s=scroll();LinearLayout p=page(s);header(p,"PRISM","Find your people","⌕",()->{tab=1;render();});
        LinearLayout hero=column();pad(hero,16,15,16,15);hero.setBackground(shape(0xFF12283B,0xFF24516A,18));hero.addView(text("CONNECTION, WITH INTENTION",10,CYAN,true));gap(hero,8);hero.addView(text("Good connections start here.",21,WHITE,true));gap(hero,8);hero.addView(text("Meet people who share your interests and energy.",12,MUTED,false));gap(hero,16);TextView explore=button("Explore people  →",true);hero.addView(explore,new LinearLayout.LayoutParams(-2,-2));explore.setOnClickListener(v->{tab=1;render();});p.addView(hero);gap(p,22);
        section(p,"Your daily picks","See all",()->{tab=1;render();});LinearLayout picks=row();for(int i=0;i<2;i++){final int ix=(profileIndex+i)%names.length;LinearLayout mini=column();mini.setBackground(shape(PANEL,0xFF20364B,18));pad(mini,13,13,13,13);mini.addView(avatar(names[ix],dp(64)));gap(mini,8);mini.addView(text(names[ix]+", "+ages[ix],15,WHITE,true));mini.addView(text(cities[ix],11,MUTED,false));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(0,0,dp(8),0);picks.addView(mini,lp);mini.setOnClickListener(v->{profileIndex=ix;tab=1;render();});}p.addView(picks);gap(p,22);
        section(p,"Your connection goals",null,null);card(p,goalRow("01","Meet someone genuine","Meaningful conversations, shared values."));gap(p,10);card(p,goalRow("02","Discover new perspectives","People and stories beyond your usual circle."));gap(p,20);
        LinearLayout stats=row();stats.addView(stat("0","Matches"));stats.addView(stat(String.valueOf(likes),"Likes sent"));stats.addView(stat(premium?"PLUS":"FREE","Membership"));p.addView(stats);
    }
    private View goalRow(String n,String title,String sub){LinearLayout r=row();TextView no=text(n,16,CYAN,true);r.addView(no);LinearLayout c=column();pad(c,12,0,0,0);c.addView(text(title,15,WHITE,true));c.addView(text(sub,12,MUTED,false));r.addView(c);return r;}
    private View stat(String value,String label){LinearLayout c=column();c.setGravity(Gravity.CENTER);c.setBackground(shape(PANEL,0xFF20364B,16));pad(c,12,12,12,12);c.addView(text(value,18,CYAN,true));c.addView(text(label,10,MUTED,false));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),0,dp(3),0);c.setLayoutParams(lp);return c;}
    private View avatar(String name,int size){TextView a=text(name.substring(0,1).toUpperCase(),25,CYAN,true);a.setGravity(Gravity.CENTER);a.setBackground(shape(0xFF1B3A50,0xFF32647A,100));a.setLayoutParams(new LinearLayout.LayoutParams(size,size));return a;}
    private void renderDiscover(){ScrollView s=scroll();LinearLayout p=page(s);header(p,"DISCOVER","People worth meeting","Filters",()->filters());LinearLayout r=row();r.addView(text("Curated for your vibe",13,MUTED,false),new LinearLayout.LayoutParams(0,-2,1));r.addView(text("● Online now",11,GREEN,true));p.addView(r);gap(p,14);
        int ix=profileIndex%names.length;LinearLayout profile=column();profile.setBackground(shape(0xFF13243A,0xFF31516B,24));pad(profile,18,18,18,18);
        FrameLayout photo=new FrameLayout(this);photo.setBackground(shape(0xFF1A3B51,0xFF2A5B70,20));photo.setMinimumHeight(dp(340));ImageView portrait=new ImageView(this);portrait.setScaleType(ImageView.ScaleType.CENTER_CROP);int[] portraits={R.drawable.image1,R.drawable.image2,R.drawable.image3};portrait.setImageResource(portraits[ix%portraits.length]);photo.addView(portrait,new FrameLayout.LayoutParams(-1,-1));
        final float[] touchStart=new float[2];
        photo.setOnTouchListener((v,event)->{
            if(event.getAction()==MotionEvent.ACTION_DOWN){touchStart[0]=event.getX();touchStart[1]=event.getY();return true;}
            if(event.getAction()==MotionEvent.ACTION_UP){
                float dx=event.getX()-touchStart[0],dy=event.getY()-touchStart[1];
                if(Math.abs(dx)>dp(55)){if(dx>0){likes++;Toast.makeText(this,"Like saved in preview.",Toast.LENGTH_SHORT).show();}nextProfile();return true;}
                if(dy<-dp(55)){if(!premium)showPremium();else Toast.makeText(this,"Boost preview activated.",Toast.LENGTH_SHORT).show();return true;}
                return true;
            }
            return true;
        });
        TextView tag=text("✦  PRISM PICK",10,BG,true);tag.setGravity(Gravity.CENTER);tag.setBackground(shape(CYAN,0,12));FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(-2,dp(30),Gravity.TOP|Gravity.LEFT);tp.setMargins(dp(12),dp(12),0,0);photo.addView(tag,tp);profile.addView(photo);gap(profile,15);
        LinearLayout nameRow=row();nameRow.addView(text(names[ix]+", "+ages[ix],24,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));nameRow.addView(text("✓ VERIFIED",10,GREEN,true));profile.addView(nameRow);gap(profile,5);profile.addView(text(cities[ix],12,MUTED,false));gap(profile,12);profile.addView(text(bios[ix],14,0xFFD4DFEA,false));gap(profile,12);profile.addView(text("Interests  ·  Travel  ·  Music  ·  Coffee",11,CYAN,true));p.addView(profile);gap(p,15);
        LinearLayout actions=row();TextView pass=button("✕  Pass",false),like=button("♥  Like",true),boost=button("✦",false);actions.addView(pass,new LinearLayout.LayoutParams(0,dp(52),1));LinearLayout.LayoutParams ml=new LinearLayout.LayoutParams(0,dp(52),1);ml.setMargins(dp(8),0,dp(8),0);actions.addView(like,ml);actions.addView(boost,new LinearLayout.LayoutParams(dp(54),dp(52)));p.addView(actions);
        pass.setOnClickListener(v->nextProfile());like.setOnClickListener(v->{likes++;new AlertDialog.Builder(this).setTitle("Like sent").setMessage("Your like has been saved in this demo experience. A match happens when both people like each other.").setPositiveButton("Continue",(d,w)->nextProfile()).show();});boost.setOnClickListener(v->{if(!premium)showPremium();else{new AlertDialog.Builder(this).setMessage("Your profile boost is ready.").setPositiveButton("OK",null).show();}});
        gap(p,14);TextView note=text("Demo profiles are sample content. Real discovery requires published member profiles and matching backend policies.",10,MUTED,false);p.addView(note);
    }
    private void nextProfile(){profileIndex=(profileIndex+1)%names.length;render();}
    private void filters(){LinearLayout box=column();pad(box,18,8,18,8);box.addView(text("Discovery preferences",18,WHITE,true));gap(box,12);box.addView(text("Age range",13,MUTED,true));SeekBar age=new SeekBar(this);age.setMax(30);age.setProgress(12);box.addView(age);box.addView(text("Distance",13,MUTED,true));SeekBar dist=new SeekBar(this);dist.setMax(100);dist.setProgress(25);box.addView(dist);CheckBox verifiedOnly=new CheckBox(this);verifiedOnly.setText("Show verified profiles first");verifiedOnly.setTextColor(WHITE);box.addView(verifiedOnly);new AlertDialog.Builder(this).setView(box).setNegativeButton("Cancel",null).setPositiveButton("Apply",(d,w)->Toast.makeText(this,"Preferences applied to this preview.",Toast.LENGTH_SHORT).show()).show();}
    private void renderCore(){ScrollView s=scroll();LinearLayout p=page(s);header(p,"PRISM CORE","More than a match","",null);LinearLayout hero=column();pad(hero,22,22,22,22);hero.setBackground(shape(0xFF12364A,0xFF2C657B,24));hero.addView(text("PRISM  ✦  PLUS",11,CYAN,true));gap(hero,10);hero.addView(text("Make every connection count.",24,WHITE,true));gap(hero,8);hero.addView(text("A calmer, smarter way to meet people—with more control over your experience.",13,0xFFD0E4EF,false));gap(hero,18);TextView upgrade=button(premium?"You're on PRISM Plus":"Explore PRISM Plus",true);hero.addView(upgrade);upgrade.setOnClickListener(v->showPremium());p.addView(hero);gap(p,20);
        feature(p,"01","See who likes you","Know when someone is interested in meeting you.");feature(p,"02","Advanced discovery","More precise age, distance and interest filters.");feature(p,"03","Priority visibility","A boost to help your profile get noticed.");feature(p,"04","Incognito mode","Choose when your profile appears in discovery.");feature(p,"05","Unlimited rewinds","Revisit a profile you accidentally passed.");gap(p,16);p.addView(text("Membership checkout is a preview. No payment is collected in this build.",10,MUTED,false));}
    private void feature(LinearLayout p,String n,String title,String sub){LinearLayout r=row();TextView no=text(n,13,CYAN,true);no.setGravity(Gravity.CENTER);no.setBackground(shape(PANEL2,0xFF29445A,12));r.addView(no,new LinearLayout.LayoutParams(dp(38),dp(38)));LinearLayout t=column();pad(t,12,0,0,0);t.addView(text(title,14,WHITE,true));t.addView(text(sub,11,MUTED,false));r.addView(t,new LinearLayout.LayoutParams(0,-2,1));p.addView(r,new LinearLayout.LayoutParams(-1,dp(54)));View line=new View(this);line.setBackgroundColor(0xFF1B2A3D);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.topMargin=dp(5);lp.bottomMargin=dp(5);p.addView(line,lp);}
    private void showPremium(){new AlertDialog.Builder(this).setTitle("PRISM Plus").setMessage("Premium experience preview\n\n• See who likes you\n• Advanced discovery filters\n• Profile boost\n• Incognito discovery\n• Unlimited rewinds\n\nPayments are not enabled in this demo build.").setNegativeButton("Maybe later",null).setPositiveButton("Preview Plus",(d,w)->{premium=true;Toast.makeText(this,"Plus preview enabled.",Toast.LENGTH_SHORT).show();render();}).show();}
    private void renderMessages(){ScrollView s=scroll();LinearLayout p=page(s);header(p,"YOUR CONNECTIONS","Messages","New",()->Toast.makeText(this,"New conversations appear after a mutual match.",Toast.LENGTH_SHORT).show());LinearLayout empty=column();empty.setGravity(Gravity.CENTER);pad(empty,18,45,18,45);empty.setBackground(shape(PANEL,0xFF20364B,22));empty.addView(avatar("P",dp(76)));gap(empty,16);empty.addView(text("Your story starts with a match.",19,WHITE,true));gap(empty,8);TextView sub=text("When you and someone like each other, your conversation will appear here.",13,MUTED,false);sub.setGravity(Gravity.CENTER);empty.addView(sub);gap(empty,16);TextView discover=button("Discover people",true);empty.addView(discover);discover.setOnClickListener(v->{tab=1;render();});p.addView(empty);gap(p,20);section(p,"Preview conversations",null,null);for(int i=0;i<2;i++){final int ix=i;LinearLayout item=row();item.setBackground(shape(PANEL,0xFF20364B,17));pad(item,13,13,13,13);item.addView(avatar(names[ix],dp(48)));LinearLayout info=column();pad(info,12,0,0,0);info.addView(text(names[ix]+" · Sample",14,WHITE,true));info.addView(text("A conversation preview is not connected.",11,MUTED,false));item.addView(info,new LinearLayout.LayoutParams(0,-2,1));p.addView(item);gap(p,8);item.setOnClickListener(v->{openChat=names[ix];render();});}}
    private void renderChat(String name){LinearLayout top=row();pad(top,16,12,16,12);TextView back=button("‹",false);top.addView(back);back.setOnClickListener(v->{openChat="";render();});LinearLayout who=column();pad(who,12,0,0,0);who.addView(text(name,17,WHITE,true));who.addView(text("Sample conversation",10,MUTED,false));top.addView(who);content.addView(top);View line=new View(this);line.setBackgroundColor(0xFF20364B);content.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));LinearLayout messages=column();pad(messages,16,16,16,16);content.addView(messages,new LinearLayout.LayoutParams(-1,0,1));messages.addView(text("This is a conversation preview. Real-time messaging becomes active when the matching conversation service is connected.",12,MUTED,false));gap(messages,20);bubble(messages,"Hi! Nice to meet you.",false);bubble(messages,"Hey! Great to connect.",true);gap(messages,12);LinearLayout composer=row();pad(composer,12,8,12,8);EditText input=new EditText(this);input.setSingleLine(true);input.setHint("Write a message…");input.setTextColor(WHITE);input.setHintTextColor(MUTED);input.setBackground(shape(PANEL,0,18));pad(input,12,0,12,0);composer.addView(input,new LinearLayout.LayoutParams(0,dp(48),1));TextView send=button("Send",true);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-2,dp(48));sp.setMargins(dp(8),0,0,0);composer.addView(send,sp);content.addView(composer);send.setOnClickListener(v->{String value=input.getText().toString().trim();if(value.isEmpty())return;bubble(messages,value,true);input.setText("");Toast.makeText(this,"Preview only — message not sent to a server.",Toast.LENGTH_SHORT).show();});}
    private void bubble(LinearLayout p,String value,boolean mine){TextView b=text(value,13,WHITE,false);pad(b,14,10,14,10);b.setBackground(shape(mine?0xFF14536A:PANEL2,0,16));LinearLayout wrap=row();wrap.setGravity(mine?Gravity.RIGHT:Gravity.LEFT);wrap.addView(b);p.addView(wrap);gap(p,8);}
    private void renderProfile(){ScrollView s=scroll();LinearLayout p=page(s);header(p,"YOUR IDENTITY","Profile","Edit",()->editProfile());LinearLayout hero=column();hero.setGravity(Gravity.CENTER);pad(hero,20,20,20,20);hero.setBackground(shape(PANEL,0xFF20364B,22));hero.addView(profileAvatar(dp(82)));gap(hero,12);hero.addView(text(displayName,21,WHITE,true));hero.addView(text(verified?"✓ Verified member":"Complete your profile to build trust",12,verified?GREEN:MUTED,false));gap(hero,14);TextView edit=button("Edit profile",false);hero.addView(edit);edit.setOnClickListener(v->editProfile());p.addView(hero);gap(p,18);
        feature(p,"01","Profile details","Photos, bio, interests and prompts.");feature(p,"02","Verification","Build trust with profile verification.");feature(p,"03","Privacy & safety","Control visibility, block and report.");feature(p,"04","Notifications","Manage likes, matches and messages.");feature(p,"05","Membership",""+(premium?"PRISM Plus active":"Free membership"));gap(p,12);
        TextView photo=button("Change profile photo",false);p.addView(photo);photo.setOnClickListener(v->{Intent pick=new Intent(Intent.ACTION_GET_CONTENT);pick.setType("image/*");startActivityForResult(Intent.createChooser(pick,"Choose profile photo"),PICK_PROFILE_IMAGE);});
        TextView verify=button(verified?"Verified ✓":"Start profile verification",false);p.addView(verify);verify.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Profile verification").setMessage("Verification requires a secure identity/photo verification provider. This preview does not claim to verify your identity.").setPositiveButton("Got it",null).show());
        TextView safety=button("Safety centre",false);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.topMargin=dp(9);p.addView(safety,lp);safety.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Stay safe on PRISM").setMessage("• Keep personal and financial information private.\n• Meet in a public place.\n• Tell someone you trust about your plans.\n• Block or report suspicious behaviour.").setPositiveButton("Close",null).show());
        TextView logout=button("Sign out",false);lp=new LinearLayout.LayoutParams(-1,dp(48));lp.topMargin=dp(9);p.addView(logout,lp);logout.setOnClickListener(v->signOut());}
    private void editProfile(){EditText field=new EditText(this);field.setText(displayName);field.setHint("Display name");new AlertDialog.Builder(this).setTitle("Edit your profile").setView(field).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{String n=field.getText().toString().trim();if(!n.isEmpty()){displayName=n;PrismApi.patch(this,"profiles?id=eq."+getSharedPreferences(PrismConfig.PREFS,MODE_PRIVATE).getString(PrismConfig.USER_ID,""),PrismApi.obj("display_name",n),(ok,r)->Toast.makeText(this,ok?"Profile updated.":"Saved locally; profile sync failed.",Toast.LENGTH_SHORT).show());}render();}).show();}

    private View profileAvatar(int size){
        String url=getSharedPreferences(PrismConfig.PREFS,MODE_PRIVATE).getString("profile_photo_url","");
        if(url.isEmpty())return avatar(displayName,size);
        ImageView image=new ImageView(this);
        image.setLayoutParams(new LinearLayout.LayoutParams(size,size));
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(shape(PANEL2,0xFF32647A,100));
        image.setClipToOutline(true);
        PHOTO_IO.execute(()->{
            HttpURLConnection connection=null;
            try{
                connection=(HttpURLConnection)new URL(url).openConnection();
                connection.setConnectTimeout(10000);connection.setReadTimeout(12000);
                Bitmap bitmap=BitmapFactory.decodeStream(connection.getInputStream());
                if(bitmap!=null)image.post(()->image.setImageBitmap(bitmap));
            }catch(Exception ignored){}finally{if(connection!=null)connection.disconnect();}
        });
        return image;
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==PICK_PROFILE_IMAGE&&resultCode==RESULT_OK&&data!=null&&data.getData()!=null){
            Toast.makeText(this,"Uploading profile photo…",Toast.LENGTH_SHORT).show();
            PrismMediaUploader.upload(this,data.getData(),"profiles",(ok,url)->{
                if(!ok){Toast.makeText(this,url,Toast.LENGTH_LONG).show();return;}
                String id=getSharedPreferences(PrismConfig.PREFS,MODE_PRIVATE).getString(PrismConfig.USER_ID,"");
                PrismApi.patch(this,"profiles?id=eq."+id,PrismApi.obj("avatar_url",url),(saved,message)->{
                    if(saved){getSharedPreferences(PrismConfig.PREFS,MODE_PRIVATE).edit().putString("profile_photo_url",url).apply();Toast.makeText(this,"Profile photo updated.",Toast.LENGTH_SHORT).show();render();}
                    else Toast.makeText(this,"Photo uploaded but profile sync failed: "+message,Toast.LENGTH_LONG).show();
                });
            });
        }
    }

    private void signOut(){new AlertDialog.Builder(this).setTitle("Sign out?").setMessage("You can sign in again at any time.").setNegativeButton("Cancel",null).setPositiveButton("Sign out",(d,w)->{getSharedPreferences(PrismConfig.PREFS,MODE_PRIVATE).edit().clear().apply();Intent i=new Intent(this,AuthActivity.class);i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(i);finish();}).show();}
    @Override public void onBackPressed(){if(!openChat.isEmpty()){openChat="";render();}else if(tab!=0){tab=0;render();}else super.onBackPressed();}
}
