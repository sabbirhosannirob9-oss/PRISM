package com.prism.intelligence;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;

public class MainActivity extends Activity {
    private final int BG=0xFF070D1B, PANEL=0xFF101D32, CYAN=0xFF70E8FF, MUTED=0xFF9EADC1;
    private LinearLayout root, body, nav;
    private int tab=0; private long lastBack=0;
    private String myId="";
    private final String[] names={"Home","Connect","Core","Messages","Profile"};
    @Override public void onCreate(Bundle b){super.onCreate(b);
        myId=getSharedPreferences(PrismConfig.PREFS,0).getString(PrismConfig.USER_ID,"");
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(BG);setContentView(root);
        body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(18),dp(24),dp(18),dp(12));
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);nav.setBackgroundColor(0xFF0D192B);root.addView(nav,new LinearLayout.LayoutParams(-1,dp(62)));
        showTab();
    }
    private void showTab(){
        body.removeAllViews();nav.removeAllViews();
        TextView brand=text("PRISM  /  CONNECT BEYOND COMMUNICATION",11,CYAN,true);body.addView(brand);
        TextView heading=text(names[tab],29,Color.WHITE,true);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.topMargin=dp(18);body.addView(heading,hp);
        switch(tab){
            case 0: home();break; case 1: connect();break;case 2: core();break;case 3: messages();break;case 4: profile();break;
        }
        for(int i=0;i<5;i++){final int x=i;TextView v=text((i==tab?"◆ ":"")+names[i],11,i==tab?CYAN:MUTED,i==tab);v.setGravity(17);nav.addView(v,new LinearLayout.LayoutParams(0,-1,1));v.setOnClickListener(w->{tab=x;showTab();});}
    }
    private void home(){
        TextView intro=text("Your world, in one signal.",18,Color.WHITE,true);margin(intro,4,18,0,10);body.addView(intro);
        Button create=button("＋  Create a post");body.addView(create);create.setOnClickListener(v->compose());
        TextView label=text("YOUR FEED",11,CYAN,true);margin(label,22,8,0,8);body.addView(label);
        PrismApi.get(this,"prism_posts?select=id,user_id,body,image_url,created_at&order=created_at.desc&limit=40",(ok,data)->runOnUiThread(()->{
            if(!ok){card("Feed unavailable",data);return;}
            try{JSONArray a=new JSONArray(data);if(a.length()==0){card("Your feed is quiet","Create the first post and start a conversation.");return;}
                for(int i=0;i<a.length();i++){JSONObject p=a.getJSONObject(i);postCard(p);}
            }catch(Exception e){card("Feed error","Please check the database migration.");}
        }));
    }
    private void compose(){
        EditText input=new EditText(this);input.setHint("What would you like to share?");input.setTextColor(Color.WHITE);input.setHintTextColor(MUTED);input.setMinLines(3);input.setGravity(48);input.setBackground(panel());input.setPadding(dp(14),dp(12),dp(14),dp(12));
        new AlertDialog.Builder(this).setTitle("Create a post").setView(input).setNegativeButton("Cancel",null).setPositiveButton("Publish",(d,w)->{
            String s=input.getText().toString().trim();if(s.isEmpty())return;
            PrismApi.post(this,"prism_posts",PrismApi.obj("user_id",myId,"body",s), (ok,res)->runOnUiThread(()->{toast(ok?"Post published":"Post failed: "+res);showTab();}));
        }).show();
    }
    private void postCard(JSONObject p){
        LinearLayout box=cardBox();String uid=p.optString("user_id");
        TextView who=text("PRISM MEMBER  ·  "+shortId(uid),12,CYAN,true);box.addView(who);
        TextView content=text(p.optString("body"),16,Color.WHITE,false);margin(content,10,6,0,8);box.addView(content);
        LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView like=text("♡  Like",13,CYAN,true);actions.addView(like,new LinearLayout.LayoutParams(0,-2,1));
        TextView comments=text("Comment",13,MUTED,true);actions.addView(comments,new LinearLayout.LayoutParams(0,-2,1));
        box.addView(actions);
        like.setOnClickListener(v->PrismApi.post(this,"prism_post_likes",PrismApi.obj("post_id",p.optString("id"),"user_id",myId),(ok,r)->runOnUiThread(()->toast(ok?"Liked":"Could not like: "+r))));
        comments.setOnClickListener(v->commentDialog(p.optString("id")));
    }
    private void commentDialog(String postId){
        EditText e=new EditText(this);e.setHint("Write a comment");new AlertDialog.Builder(this).setTitle("Comment").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Send",(d,w)->PrismApi.post(this,"prism_comments",PrismApi.obj("post_id",postId,"user_id",myId,"body",e.getText().toString().trim()),(ok,r)->runOnUiThread(()->toast(ok?"Comment added":"Comment failed: "+r)))).show();
    }
    private void connect(){
        TextView hint=text("Find people by username or display name.",14,MUTED,false);margin(hint,8,12,0,10);body.addView(hint);
        EditText q=field("Search people");body.addView(q);Button search=button("Search");body.addView(search);
        search.setOnClickListener(v->{String term=q.getText().toString().trim();if(term.length()<2){toast("Enter at least 2 characters");return;}
            String enc=android.net.Uri.encode("%"+term+"%");
            PrismApi.get(this,"profiles?select=id,username,display_name&or=(username.ilike."+enc+",display_name.ilike."+enc+")&limit=30",(ok,data)->runOnUiThread(()->{
                if(!ok){card("Search unavailable",data);return;}try{JSONArray a=new JSONArray(data);for(int i=0;i<a.length();i++){JSONObject u=a.getJSONObject(i);String id=u.optString("id");if(id.equals(myId))continue;LinearLayout c=cardBox();c.addView(text(u.optString("display_name",u.optString("username")),16,Color.WHITE,true));c.addView(text("@"+u.optString("username"),12,MUTED,false));Button add=button("Add friend");c.addView(add);add.setOnClickListener(w->PrismApi.post(this,"prism_friend_requests",PrismApi.obj("sender_id",myId,"receiver_id",id),(yes,r)->runOnUiThread(()->toast(yes?"Friend request sent":r))));}if(a.length()==0)card("No results","Try another search.");}catch(Exception e){card("Search error","Check profiles table permissions.");}
            }));
        });
    }
    private void core(){card("Your personal command center","A private space for notes, focus and goals. More tools can be enabled after the corresponding database modules are installed.");}
    private void messages(){card("Private messages","Conversation UI is ready for the messaging module. This release migration prepares secure conversations and messages; realtime subscriptions and FCM delivery need the separate push deployment.");}
    private void profile(){
        String email=getSharedPreferences(PrismConfig.PREFS,0).getString(PrismConfig.USER_EMAIL,"");
        card("Your digital identity",email.isEmpty()?"PRISM member":email);
        Button signout=button("Sign out");body.addView(signout);signout.setOnClickListener(v->{getSharedPreferences(PrismConfig.PREFS,0).edit().clear().apply();startActivity(new Intent(this,AuthActivity.class));finish();});
    }
    private void card(String title,String detail){LinearLayout c=cardBox();c.addView(text(title,16,Color.WHITE,true));TextView d=text(detail,13,MUTED,false);margin(d,8,6,0,0);c.addView(d);}
    private LinearLayout cardBox(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(16),dp(16),dp(16),dp(16));c.setBackground(panel());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(12);body.addView(c,p);return c;}
    private void margin(View v,int t,int b,int l,int r){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(t);p.bottomMargin=dp(b);p.leftMargin=dp(l);p.rightMargin=dp(r);v.setLayoutParams(p);}
    private TextView text(String s,int z,int col,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(col);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF12627F));return b;}
    private EditText field(String h){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(h);e.setTextColor(Color.WHITE);e.setHintTextColor(MUTED);e.setBackground(panel());return e;}
    private android.graphics.drawable.Drawable panel(){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(PANEL);d.setCornerRadius(dp(16));d.setStroke(dp(1),0xFF203650);return d;}
    private String shortId(String s){return s.length()>8?s.substring(0,8):s;}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    @Override public void onBackPressed(){if(tab!=0){tab=0;showTab();return;}long now=System.currentTimeMillis();if(now-lastBack<2000){super.onBackPressed();return;}lastBack=now;toast("Press back again to exit PRISM");}
}
