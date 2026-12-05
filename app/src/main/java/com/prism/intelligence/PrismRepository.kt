package com.prism.intelligence
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class PrismRepository(private val c:Context){
 private val p get()=c.getSharedPreferences(PrismConfig.PREFS,Context.MODE_PRIVATE)
 val uid get()=p.getString(PrismConfig.USER_ID,"").orEmpty()
 fun session(done:(Boolean)->Unit){
  if(uid.isBlank()||p.getString(PrismConfig.REFRESH_TOKEN,"").isNullOrBlank()){done(false);return}
  // PrismApi performs refresh-token rotation + one retry on HTTP 401.
  PrismApi.get(c,"profiles?select=id&id=eq.$uid&limit=1"){ok,_->done(ok)}
 }
 fun rows(path:String,done:(List<JSONObject>)->Unit){
  PrismApi.get(c,path){ok,b->try{val a=if(ok)JSONArray(b)else JSONArray();done((0 until a.length()).mapNotNull{a.optJSONObject(it)})}catch(_:Exception){done(emptyList())}}
 }
 fun feed(d:(List<JSONObject>)->Unit)=rows("posts?select=id,author_id,body,media_url,created_at,profiles!posts_author_id_fkey(username,display_name,avatar_url)&order=created_at.desc&limit=30",d)
 fun online(d:(List<JSONObject>)->Unit)=rows("presence?select=user_id,is_online,profiles!inner(id,username,display_name,avatar_url)&is_online=eq.true&limit=30",d)
 fun requests(d:(List<JSONObject>)->Unit)=rows("friendships?select=id,requester_id,profiles!friendships_requester_id_fkey(username,display_name)&addressee_id=eq.$uid&status=eq.pending",d)
 fun spaces(d:(List<JSONObject>)->Unit)=rows("shared_space_members?select=space_id,shared_spaces!inner(id,title,description)&user_id=eq.$uid",d)
 fun chats(d:(List<JSONObject>)->Unit)=rows("conversation_members?select=conversation_id,conversations!inner(id,title,conversation_type)&user_id=eq.$uid",d)
 fun profile(d:(JSONObject?)->Unit){PrismApi.get(c,"profiles?select=id,username,display_name,bio,avatar_url&id=eq.$uid&limit=1"){ok,b->try{d(if(ok)JSONArray(b).optJSONObject(0) else null)}catch(_:Exception){d(null)}}}
 fun like(id:String,d:(Boolean)->Unit)=PrismApi.post(c,"post_reactions",PrismApi.obj("post_id",id,"user_id",uid,"reaction","like")){ok,_->d(ok)}
 fun save(id:String,d:(Boolean)->Unit)=PrismApi.post(c,"saved_posts",PrismApi.obj("post_id",id,"user_id",uid)){ok,_->d(ok)}
 fun accept(id:String,d:(Boolean)->Unit)=PrismApi.patch(c,"friendships?id=eq.$id",PrismApi.obj("status","accepted")){ok,_->d(ok)}
}
