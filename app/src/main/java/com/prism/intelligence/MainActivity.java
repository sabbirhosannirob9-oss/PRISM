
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
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private static final int BG=0xFF070D1B, PANEL=0xFF101D32, CYAN=0xFF70E8FF, MUTED=0xFF9EADC1, WHITE=Color.WHITE;
    private LinearLayout root, content;
    private ScrollView scroll;
    private PrismNavigation navigation;
    private int tab=0;
    private String userId="", username="";
    private long lastBack=0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        userId=getSharedPreferences(PrismConfig.PREFS,0).getString(PrismConfig.USER_ID,"");
        buildShell();
        openTab(0);
        updatePresence(true);
    }

    private void buildShell() {
        root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        setContentView(root);

        LinearLayout top=new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(20),dp(12),dp(20),dp(8));
        TextView brand=label("PRISM",20,CYAN,true);
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView notification=label("Notifications",12,WHITE,true);
        notification.setPadding(dp(12),dp(9),dp(12),dp(9));
        notification.setBackground(round(PANEL,dp(12),0xFF203650));
        top.addView(notification);
        notification.setOnClickListener(v->openNotifications());
        root.addView(top);

        scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        content=new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18),dp(12),dp(18),dp(22));
        scroll.addView(content);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        navigation=new PrismNavigation(this);
        navigation.setListener(this::openTab);
        root.addView(navigation,new LinearLayout.LayoutParams(-1,dp(64)));
    }

    private void openTab(int index) {
        tab=index;
        navigation.setSelectedDestination(index);
        content.removeAllViews();
        scroll.scrollTo(0,0);
        if(index==0) home();
        else if(index==1) connect();
        else if(index==2) core();
        else if(index==3) messages();
        else profile();
    }

    private void home() {
        heading("Your space. Your people.");
        TextView sub=label("A live view of the PRISM community.",13,MUTED,false);
        add(sub,0,14);

        LinearLayout welcome=card();
        welcome.addView(label("STAY CONNECTED",10,CYAN,true));
        welcome.addView(label("Discover people who are here right now.",17,WHITE,true));

        Button refresh=button("Refresh community");
        welcome.addView(refresh);
        refresh.setOnClickListener(v->openTab(0));

        section("ACTIVE PEOPLE");
        PrismApi.get(this,"presence?select=user_id,is_online,last_seen_at,status_text,profiles!inner(id,username,display_name,avatar_url)&is_online=eq.true&order=updated_at.desc&limit=40",(ok,data)->{
            if(!ok){infoCard("Active people unavailable",data);return;}
            try {
                JSONArray a=new JSONArray(data);
                if(a.length()==0) infoCard("No one is online yet","When members become active, they will appear here.");
                for(int i=0;i<a.length();i++) {
                    JSONObject p=a.getJSONObject(i), profile=p.optJSONObject("profiles");
                    if(profile==null) continue;
                    String id=profile.optString("id");
                    if(id.equals(userId)) continue;
                    personCard(profile,true);
                }
            } catch(Exception e){infoCard("Could not load people","Please check the database migration and profile permissions.");}
        });

        section("COMMUNITY FEED");
        Button create=button("Create a post");
        add(create,0,4);
        create.setOnClickListener(v->composePost());
        loadFeed();
    }

    private void loadFeed() {
        PrismApi.get(this,"posts?select=id,author_id,body,media_url,visibility,created_at,profiles!posts_author_id_fkey(username,display_name,avatar_url)&order=created_at.desc&limit=30",(ok,data)->{
            if(!ok){infoCard("Feed could not load",data);return;}
            try {
                JSONArray a=new JSONArray(data);
                if(a.length()==0) infoCard("Your feed is waiting","Share an update to start the conversation.");
                for(int i=0;i<a.length();i++) postCard(a.getJSONObject(i));
            } catch(Exception e){infoCard("Feed format error","The post query needs to match your database relation name.");}
        });
    }

    private void postCard(JSONObject post) {
        LinearLayout c=card();
        JSONObject author=post.optJSONObject("profiles");
        String name=author==null?"PRISM Member":author.optString("display_name","PRISM Member");
        String handle=author==null?"":author.optString("username","");
        c.addView(label(name+"  @"+handle,13,CYAN,true));

        TextView body=label(post.optString("body"),15,WHITE,false);
        add(body,0,10);

        String media=post.optString("media_url","");
        if(!media.isEmpty()) {
            TextView mediaLabel=label("Post includes media",12,MUTED,false);
            c.addView(mediaLabel);
        }

        LinearLayout actions=new LinearLayout(this);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView like=actionText("Like");
        TextView comment=actionText("Comment");
        TextView save=actionText("Save");

        actions.addView(like,new LinearLayout.LayoutParams(0,dp(40),1));
        actions.addView(comment,new LinearLayout.LayoutParams(0,dp(40),1));
        actions.addView(save,new LinearLayout.LayoutParams(0,dp(40),1));
        c.addView(actions);

        String id=post.optString("id");
        like.setOnClickListener(v->PrismApi.post(this,"post_reactions",PrismApi.obj("post_id",id,"user_id",userId,"reaction","like"),(yes,r)->toast(yes?"Reaction saved":friendlyError(r))));
        comment.setOnClickListener(v->commentDialog(id));
        save.setOnClickListener(v->PrismApi.post(this,"saved_posts",PrismApi.obj("post_id",id,"user_id",userId),(yes,r)->toast(yes?"Post saved":friendlyError(r))));
    }

    private void composePost() {
        EditText input=multiline("Write something worth sharing...");
        new AlertDialog.Builder(this).setTitle("Create a post").setView(input)
            .setNegativeButton("Cancel",null).setPositiveButton("Publish",(d,w)->{
                String body=input.getText().toString().trim();
                if(body.isEmpty()){toast("Write something before publishing.");return;}
                PrismApi.post(this,"posts",PrismApi.obj("author_id",userId,"body",body,"visibility","public"),(ok,r)->{
                    toast(ok?"Your post is live.":friendlyError(r));
                    if(ok) openTab(0);
                });
            }).show();
    }

    private void commentDialog(String postId) {
        EditText input=multiline("Write a comment...");
        new AlertDialog.Builder(this).setTitle("Comments").setView(input)
            .setNegativeButton("Close",null).setPositiveButton("Send",(d,w)->{
                String value=input.getText().toString().trim();
                if(value.isEmpty()) return;
                PrismApi.post(this,"post_comments",PrismApi.obj("post_id",postId,"author_id",userId,"body",value),(ok,r)->toast(ok?"Comment added":friendlyError(r)));
            }).show();
    }

    private void connect() {
        heading("Find your people");
        add(label("Search by name or username, then open a profile or send a request.",13,MUTED,false),0,14);

        EditText search=field("Search people");
        add(search,0,8);

        Button go=button("Search");
        add(go,0,10);
        go.setOnClickListener(v->searchPeople(search.getText().toString().trim()));

        section("FRIEND REQUESTS");
        PrismApi.get(this,"friendships?select=id,requester_id,addressee_id,status,profiles!friendships_requester_id_fkey(username,display_name)&addressee_id=eq."+userId+"&status=eq.pending&order=created_at.desc",(ok,data)->{
            if(!ok){infoCard("Requests unavailable",data);return;}
            try {
                JSONArray a=new JSONArray(data);
                if(a.length()==0) infoCard("No pending requests","New friend requests will appear here.");
                for(int i=0;i<a.length();i++) requestCard(a.getJSONObject(i));
            } catch(Exception e){infoCard("Could not read requests","Check the friendships relation and permissions.");}
        });

        section("YOUR FRIENDS");
        PrismApi.get(this,"friendships?select=id,requester_id,addressee_id,status&status=eq.accepted&or=(requester_id.eq."+userId+",addressee_id.eq."+userId+")&limit=50",(ok,data)->{
            if(!ok)return;
            try {
                JSONArray a=new JSONArray(data);
                for(int i=0;i<a.length();i++){
                    JSONObject f=a.getJSONObject(i);
                    String other=f.optString("requester_id").equals(userId)?f.optString("addressee_id"):f.optString("requester_id");
                    loadPerson(other);
                }
            } catch(Exception ignored){}
        });
    }

    private void searchPeople(String term) {
        if(term.length()<2){toast("Enter at least two characters.");return;}
        String pattern="ilike."+PrismApi.q("*"+term+"*");
        String path="profiles?select=id,username,display_name,bio,avatar_url&or=(username."+pattern+",display_name."+pattern+")&limit=30";

        PrismApi.get(this,path,(ok,data)->{
            if(!ok){infoCard("Search unavailable",friendlyError(data));return;}
            try {
                JSONArray a=new JSONArray(data);
                if(a.length()==0) infoCard("No matching people","Try another name or username.");
                for(int i=0;i<a.length();i++){
                    JSONObject p=a.getJSONObject(i);
                    if(!p.optString("id").equals(userId)) personCard(p,false);
                }
            } catch(Exception e){infoCard("Search error","The profile response could not be read.");}
        });
    }

    private void loadPerson(String id) {
        PrismApi.get(this,"profiles?select=id,username,display_name,bio,avatar_url&id=eq."+id+"&limit=1",(ok,data)->{
            if(!ok)return;
            try{
                JSONArray a=new JSONArray(data);
                if(a.length()>0)personCard(a.getJSONObject(0),false);
            }catch(Exception ignored){}
        });
    }

    private void personCard(JSONObject p, boolean online) {
        String id=p.optString("id");
        LinearLayout c=card();
        c.addView(label(p.optString("display_name","PRISM Member"),16,WHITE,true));
        c.addView(label("@"+p.optString("username","member"),12,CYAN,false));
        c.addView(label("PRISM ID  "+id,11,MUTED,false));

        String bio=p.optString("bio","");
        if(!bio.isEmpty()) c.addView(label(bio,13,MUTED,false));

        LinearLayout row=new LinearLayout(this);
        Button profile=smallButton("View profile");
        Button request=smallButton("Add friend");

        row.addView(profile,new LinearLayout.LayoutParams(0,dp(42),1));
        row.addView(request,new LinearLayout.LayoutParams(0,dp(42),1));
        c.addView(row);

        profile.setOnClickListener(v->showPublicProfile(p));
        request.setOnClickListener(v->sendFriendRequest(id));
    }

    private void showPublicProfile(JSONObject p) {
        String id=p.optString("id");
        String message=p.optString("display_name")+"\n@"+p.optString("username")+"\nPRISM ID: "+id+"\n\n"+p.optString("bio");

        new AlertDialog.Builder(this).setTitle("Profile").setMessage(message)
            .setPositiveButton("Add friend",(d,w)->sendFriendRequest(id))
            .setNeutralButton("Block",(d,w)->blockUser(id))
            .setNegativeButton("Close",null).show();
    }

    private void sendFriendRequest(String target) {
        if(target.isEmpty()||target.equals(userId))return;
        PrismApi.post(this,"friendships",PrismApi.obj("requester_id",userId,"addressee_id",target,"status","pending"),(ok,r)->toast(ok?"Friend request sent.":friendlyError(r)));
    }

    private void requestCard(JSONObject f) {
        LinearLayout c=card();
        String id=f.optString("id"), sender=f.optString("requester_id");

        c.addView(label("Incoming friend request",14,WHITE,true));
        c.addView(label("From "+sender,11,MUTED,false));

        LinearLayout row=new LinearLayout(this);
        Button accept=smallButton("Accept"), decline=smallButton("Decline");

        row.addView(accept,new LinearLayout.LayoutParams(0,dp(42),1));
        row.addView(decline,new LinearLayout.LayoutParams(0,dp(42),1));
        c.addView(row);

        accept.setOnClickListener(v->PrismApi.patch(this,"friendships?id=eq."+id,PrismApi.obj("status","accepted"),(ok,r)->{
            toast(ok?"Friend added.":friendlyError(r));
            if(ok)openTab(1);
        }));

        decline.setOnClickListener(v->PrismApi.patch(this,"friendships?id=eq."+id,PrismApi.obj("status","declined"),(ok,r)->{
            toast(ok?"Request declined.":friendlyError(r));
            if(ok)openTab(1);
        }));
    }

    private void blockUser(String target) {
        PrismApi.post(this,"user_blocks",PrismApi.obj("blocker_id",userId,"blocked_id",target),(ok,r)->toast(ok?"User blocked.":friendlyError(r)));
    }

    private void core() {
        heading("Your PRISM Core");
        add(label("Create shared spaces for projects, notes and private collaboration.",13,MUTED,false),0,12);

        Button create=button("Create shared space");
        add(create,0,10);
        create.setOnClickListener(v->createSpace());

        section("YOUR SPACES");
        PrismApi.get(this,"shared_space_members?select=space_id,member_role,shared_spaces!inner(id,title,description,created_by,space_type)&user_id=eq."+userId+"&order=joined_at.desc",(ok,data)->{
            if(!ok){infoCard("Spaces unavailable",friendlyError(data));return;}
            try{
                JSONArray a=new JSONArray(data);
                if(a.length()==0)infoCard("No shared spaces yet","Create a space and invite a friend to collaborate.");

                for(int i=0;i<a.length();i++){
                    JSONObject item=a.getJSONObject(i).optJSONObject("shared_spaces");
                    if(item==null)continue;

                    LinearLayout c=card();
                    c.addView(label(item.optString("title"),16,WHITE,true));
                    c.addView(label(item.optString("description"),13,MUTED,false));

                    Button notes=smallButton("Open notes");
                    c.addView(notes);
                    notes.setOnClickListener(v->spaceNotes(item.optString("id"),item.optString("title")));
                }
            }catch(Exception e){infoCard("Could not load spaces","Check shared-space database permissions.");}
        });

        section("SAVED POSTS");
        Button saved=smallButton("View saved posts");
        add(saved,0,6);
        saved.setOnClickListener(v->showSavedPosts());
    }

    private void createSpace() {
        EditText title=field("Space name");
        EditText desc=field("Description");

        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(10),dp(5),dp(10),dp(5));
        box.addView(title);
        box.addView(desc);

        new AlertDialog.Builder(this).setTitle("New shared space").setView(box)
            .setNegativeButton("Cancel",null).setPositiveButton("Create",(d,w)->{
                String t=title.getText().toString().trim();
                if(t.isEmpty())return;
                PrismApi.post(this,"shared_spaces",PrismApi.obj("created_by",userId,"title",t,"description",desc.getText().toString().trim(),"space_type","shared"),(ok,r)->{
                    toast(ok?"Space created.":friendlyError(r));
                    if(ok)openTab(2);
                });
            }).show();
    }

    private void spaceNotes(String spaceId,String title) {
        EditText note=multiline("Write a shared note...");
        new AlertDialog.Builder(this).setTitle(title).setView(note)
            .setNegativeButton("Close",null).setPositiveButton("Save note",(d,w)->{
                String value=note.getText().toString().trim();
                if(value.isEmpty())return;
                PrismApi.post(this,"shared_notes",PrismApi.obj("space_id",spaceId,"created_by",userId,"title","Note","content",value),(ok,r)->toast(ok?"Note saved.":friendlyError(r)));
            }).show();
    }

    private void showSavedPosts() {
        PrismApi.get(this,"saved_posts?select=post_id,posts!inner(id,body,author_id,created_at)&user_id=eq."+userId+"&order=created_at.desc",(ok,data)->{
            if(!ok){infoCard("Saved posts unavailable",friendlyError(data));return;}
            try{
                JSONArray a=new JSONArray(data);
                if(a.length()==0)infoCard("Nothing saved yet","Save posts from your feed to find them here.");

                for(int i=0;i<a.length();i++){
                    JSONObject p=a.getJSONObject(i).optJSONObject("posts");
                    if(p!=null){
                        LinearLayout c=card();
                        c.addView(label(p.optString("body"),14,WHITE,false));
                    }
                }
            }catch(Exception ignored){}
        });
    }

    private void messages() {
        heading("Messages");
        add(label("Private conversations with your friends.",13,MUTED,false),0,12);

        Button newChat=button("Start a conversation");
        add(newChat,0,10);
        newChat.setOnClickListener(v->startChatDialog());

        PrismApi.get(this,"conversation_members?select=conversation_id,member_role,conversations!inner(id,title,conversation_type,last_message_at)&user_id=eq."+userId+"&order=joined_at.desc",(ok,data)->{
            if(!ok){infoCard("Messages unavailable",friendlyError(data));return;}
            try{
                JSONArray a=new JSONArray(data);
                if(a.length()==0)infoCard("No conversations yet","Start a conversation with someone you have connected with.");

                for(int i=0;i<a.length();i++){
                    JSONObject conv=a.getJSONObject(i).optJSONObject("conversations");
                    if(conv==null)continue;

                    LinearLayout c=card();
                    String cid=conv.optString("id");
                    c.addView(label(conv.optString("title","Private conversation"),15,WHITE,true));
                    c.addView(label(conv.optString("conversation_type"),11,MUTED,false));

                    Button open=smallButton("Open conversation");
                    c.addView(open);
                    open.setOnClickListener(v->openConversation(cid,conv.optString("title","Conversation")));
                }
            }catch(Exception e){infoCard("Could not load conversations","Check conversation membership permissions.");}
        });
    }

    private void startChatDialog() {
        EditText target=field("Friend's exact PRISM ID");
        new AlertDialog.Builder(this).setTitle("Start a conversation").setMessage("Enter the UUID shown on the friend's profile.")
            .setView(target).setNegativeButton("Cancel",null).setPositiveButton("Continue",(d,w)->createConversation(target.getText().toString().trim())).show();
    }

    private void createConversation(String other) {
        if(other.isEmpty()||other.equals(userId)){
            toast("Enter a valid friend's PRISM ID.");
            return;
        }

        PrismApi.post(this,"conversations",PrismApi.obj("created_by",userId,"conversation_type","direct"),(ok,data)->{
            if(!ok){toast(friendlyError(data));return;}
            try{
                JSONArray a=new JSONArray(data);
                String cid=a.getJSONObject(0).optString("id");

                PrismApi.post(this,"conversation_members",PrismApi.obj("conversation_id",cid,"user_id",other,"member_role","member"),(yes,r)->{
                    if(!yes){
                        toast("Could not add the other member: "+friendlyError(r));
                        return;
                    }
                    openConversation(cid,"Private conversation");
                });
            }catch(Exception e){toast("Conversation response could not be read.");}
        });
    }

    private void openConversation(String conversationId,String title) {
        content.removeAllViews();
        heading(title);

        Button refresh=smallButton("Refresh messages");
        add(refresh,0,8);

        LinearLayout messagesBox=new LinearLayout(this);
        messagesBox.setOrientation(LinearLayout.VERTICAL);
        add(messagesBox,0,10);

        final Runnable[] loader = new Runnable[1];
        loader[0] = () -> loadConversationMessages(conversationId, messagesBox, loader);

        refresh.setOnClickListener(v->loader[0].run());

        EditText compose=field("Write a message...");
        Button send=button("Send");
        add(compose,0,5);
        add(send,0,10);

        send.setOnClickListener(v->{
            String value=compose.getText().toString().trim();
            if(value.isEmpty())return;

            PrismApi.post(this,"messages",PrismApi.obj("conversation_id",conversationId,"sender_id",userId,"body",value,"message_type","text"),(ok,r)->{
                if(ok){
                    compose.setText("");
                    loader[0].run();
                }else{
                    toast(friendlyError(r));
                }
            });
        });

        loader[0].run();
    }

    private void loadConversationMessages(String conversationId, LinearLayout messagesBox, Runnable[] loader) {
        messagesBox.removeAllViews();

        PrismApi.get(this,"messages?select=id,sender_id,body,created_at,reply_to_id,edited_at,deleted_at&conversation_id=eq."+conversationId+"&order=created_at.asc&limit=100",(ok,data)->{
            if(!ok){
                addTo(messagesBox,label(friendlyError(data),12,MUTED,false));
                return;
            }

            try{
                JSONArray a=new JSONArray(data);
                for(int i=0;i<a.length();i++){
                    JSONObject m=a.getJSONObject(i);

                    LinearLayout bubble=new LinearLayout(this);
                    bubble.setOrientation(LinearLayout.VERTICAL);
                    bubble.setPadding(dp(12),dp(10),dp(12),dp(10));
                    bubble.setBackground(round(m.optString("sender_id").equals(userId)?0xFF123B52:PANEL,dp(14),0xFF203650));

                    TextView msg=label(m.optString("body"),14,WHITE,false);
                    bubble.addView(msg);

                    if(m.optString("sender_id").equals(userId)){
                        TextView delete=label("Delete",10,CYAN,true);
                        bubble.addView(delete);
                        delete.setOnClickListener(v->PrismApi.patch(this,"messages?id=eq."+m.optString("id"),PrismApi.obj("deleted_at",java.time.Instant.now().toString(),"body","Message removed"),(yes,r)->{
                            if(yes)loader[0].run();
                            else toast(friendlyError(r));
                        }));
                    }

                    LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);
                    bp.topMargin=dp(7);
                    messagesBox.addView(bubble,bp);
                }
            }catch(Exception e){
                addTo(messagesBox,label("Could not read messages.",12,MUTED,false));
            }
        });
    }

    private void profile() {
        heading("Your profile");

        PrismApi.get(this,"profiles?select=id,username,display_name,bio,avatar_url,cover_url,presence_mode,account_visibility&id=eq."+userId+"&limit=1",(ok,data)->{
            if(!ok){infoCard("Profile unavailable",friendlyError(data));return;}
            try{
                JSONArray a=new JSONArray(data);
                if(a.length()==0){
                    infoCard("Profile not found","Sign out and sign in again.");
                    return;
                }

                JSONObject p=a.getJSONObject(0);
                username=p.optString("username");

                LinearLayout c=card();
                c.addView(label(p.optString("display_name"),21,WHITE,true));
                c.addView(label("@"+username,13,CYAN,true));
                c.addView(label("PRISM ID  "+userId,11,MUTED,false));
                c.addView(label(p.optString("bio"),14,WHITE,false));

                Button edit=smallButton("Edit profile");
                c.addView(edit);
                edit.setOnClickListener(v->editProfile(p));

                Button privacy=smallButton("Privacy and presence");
                c.addView(privacy);
                privacy.setOnClickListener(v->privacyDialog(p));
            }catch(Exception e){infoCard("Profile error","Could not display your profile.");}
        });

        Button notifications=button("Notification settings");
        add(notifications,0,8);
        notifications.setOnClickListener(v->openNotifications());

        Button signout=button("Sign out");
        add(signout,0,8);
        signout.setOnClickListener(v->{
            updatePresence(false);
            getSharedPreferences(PrismConfig.PREFS,0).edit().clear().apply();
            startActivity(new Intent(this,AuthActivity.class));
            finish();
        });
    }

    private void editProfile(JSONObject p) {
        EditText name=field("Display name");
        name.setText(p.optString("display_name"));

        EditText bio=multiline("Bio");
        bio.setText(p.optString("bio"));

        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(name);
        box.addView(bio);

        new AlertDialog.Builder(this).setTitle("Edit profile").setView(box)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save",(d,w)->PrismApi.patch(this,"profiles?id=eq."+userId,PrismApi.obj("display_name",name.getText().toString().trim(),"bio",bio.getText().toString().trim()),(ok,r)->{
                toast(ok?"Profile updated.":friendlyError(r));
                if(ok)openTab(4);
            })).show();
    }

    private void privacyDialog(JSONObject p) {
        String[] visibility={"public","friends","private"};
        String current=p.optString("account_visibility","public");
        int selected=current.equals("friends")?1:current.equals("private")?2:0;

        new AlertDialog.Builder(this).setTitle("Who can view your profile?")
            .setSingleChoiceItems(visibility,selected,(d,which)->{
                PrismApi.patch(this,"profiles?id=eq."+userId,PrismApi.obj("account_visibility",visibility[which]),(ok,r)->toast(ok?"Privacy updated.":friendlyError(r)));
                d.dismiss();
            }).setNegativeButton("Cancel",null).show();
    }

    private void openNotifications() {
        content.removeAllViews();
        heading("Notifications");

        PrismApi.get(this,"notifications?select=id,actor_id,notification_type,title,body,is_read,created_at&user_id=eq."+userId+"&order=created_at.desc&limit=60",(ok,data)->{
            if(!ok){infoCard("Notifications unavailable",friendlyError(data));return;}
            try{
                JSONArray a=new JSONArray(data);
                if(a.length()==0)infoCard("All quiet","New activity will appear here.");

                for(int i=0;i<a.length();i++){
                    JSONObject n=a.getJSONObject(i);
                    LinearLayout c=card();
                    c.addView(label(n.optString("title"),15,WHITE,true));
                    c.addView(label(n.optString("body"),13,MUTED,false));

                    if(!n.optBoolean("is_read")){
                        PrismApi.patch(this,"notifications?id=eq."+n.optString("id"),PrismApi.obj("is_read","true"),(yes,r)->{});
                    }
                }
            }catch(Exception ignored){}
        });
    }

    private void updatePresence(boolean online) {
        if(userId.isEmpty())return;

        JSONObject value=PrismApi.obj("user_id",userId,"is_online",online?"true":"false","last_seen_at",java.time.Instant.now().toString());

        PrismApi.post(this,"presence",value,(ok,r)->{
            if(!ok && online) PrismApi.patch(this,"presence?user_id=eq."+userId,value,(yes,body)->{});
        });
    }

    @Override protected void onResume(){
        super.onResume();
        updatePresence(true);
    }

    @Override protected void onPause(){
        updatePresence(false);
        super.onPause();
    }

    private void heading(String value){
        add(label(value,27,WHITE,true),0,8);
    }

    private void section(String value){
        add(label(value,11,CYAN,true),20,7);
    }

    private void infoCard(String title,String body){
        LinearLayout c=card();
        c.addView(label(title,15,WHITE,true));
        c.addView(label(body,12,MUTED,false));
    }

    private LinearLayout card(){
        LinearLayout c=new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(15),dp(14),dp(15),dp(14));
        c.setBackground(round(PANEL,dp(17),0xFF203650));

        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=dp(9);
        content.addView(c,lp);
        return c;
    }

    private void add(View v,int top,int bottom){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.topMargin=dp(top);
        p.bottomMargin=dp(bottom);
        content.addView(v,p);
    }

    private void addTo(LinearLayout parent,View v){
        parent.addView(v);
    }

    private TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if(bold)t.setTypeface(null,Typeface.BOLD);
        return t;
    }

    private TextView actionText(String s){
        TextView t=label(s,12,CYAN,true);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private Button button(String s){
        Button b=new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF12627F));
        return b;
    }

    private Button smallButton(String s){
        Button b=button(s);
        b.setTextSize(12);
        return b;
    }

    private EditText field(String hint){
        EditText e=new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setTextColor(WHITE);
        e.setHintTextColor(MUTED);
        e.setPadding(dp(13),0,dp(13),0);
        e.setBackground(round(PANEL,dp(12),0xFF203650));
        return e;
    }

    private EditText multiline(String hint){
        EditText e=field(hint);
        e.setSingleLine(false);
        e.setMinLines(3);
        e.setGravity(Gravity.TOP);
        e.setPadding(dp(13),dp(12),dp(13),dp(12));
        return e;
    }

    private GradientDrawable round(int color,int radius,int stroke){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(dp(1),stroke);
        return d;
    }

    private int dp(float n){
        return (int)(n*getResources().getDisplayMetrics().density+.5f);
    }

    private String friendlyError(String raw){
        if(raw==null)return "Something went wrong.";
        if(raw.contains("duplicate key"))return "This action has already been completed.";
        if(raw.contains("row-level security"))return "Your account does not have permission for this action.";
        if(raw.contains("Could not find"))return "Database migration is missing or a table name is incorrect.";
        return raw.length()>220?raw.substring(0,220):raw;
    }

    private void toast(String value){
        Toast.makeText(this,value,Toast.LENGTH_LONG).show();
    }

    @Override public void onBackPressed(){
        if(tab!=0){
            openTab(0);
            return;
        }

        long now=System.currentTimeMillis();
        if(now-lastBack<2000){
            super.onBackPressed();
            return;
        }

        lastBack=now;
        toast("Press back again to exit PRISM");
    }
}
