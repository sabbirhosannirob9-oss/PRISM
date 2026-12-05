package com.prism.intelligence
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import org.json.JSONObject

@Composable private fun CardBox(content:@Composable ColumnScope.()->Unit){Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp)).background(SurfaceCard).border(1.dp,SurfaceBorder,RoundedCornerShape(19.dp)).padding(15.dp),content=content)}
@Composable private fun Label(t:String){Text(t.uppercase(),color=MutedText,fontSize=11.sp,fontWeight=FontWeight.SemiBold,letterSpacing=1.5.sp)}
@Composable private fun Avatar(t:String,online:Boolean=false){Box(Modifier.size(46.dp)){Box(Modifier.fillMaxSize().clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF164E63),Color(0xFF115E59)))),contentAlignment=Alignment.Center){Text(t.take(1).uppercase(),color=Color.White,fontWeight=FontWeight.Bold)};if(online)Box(Modifier.align(Alignment.BottomEnd).size(11.dp).clip(CircleShape).background(Color(0xFF22C55E)).border(2.dp,SurfaceCard,CircleShape))}}
@Composable private fun Empty(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,sub:String){CardBox{Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(icon,null,tint=Teal,modifier=Modifier.size(35.dp));Spacer(Modifier.height(12.dp));Text(title,color=PrimaryText,fontWeight=FontWeight.SemiBold);Text(sub,color=SecondaryText,fontSize=12.sp)}}}
@Composable private fun Skeleton(){CardBox{repeat(3){Box(Modifier.fillMaxWidth(if(it==2).55f else 1f).height(13.dp).clip(CircleShape).background(SurfaceBorder));Spacer(Modifier.height(10.dp))}}}

@Composable fun PrismRoot(repo:PrismRepository,onSignOut:()->Unit){
 var tab by remember{mutableIntStateOf(0)};var toast by remember{mutableStateOf("")};val ctx= LocalContext.current
 Scaffold(containerColor=Midnight,topBar={Row(Modifier.fillMaxWidth().padding(horizontal=20.dp, vertical=12.dp),verticalAlignment=Alignment.CenterVertically){Text("PRISM",fontSize=24.sp,fontWeight=FontWeight.ExtraBold,style=LocalTextStyle.current.copy(brush=Brush.linearGradient(listOf(Cyan,Teal))));Spacer(Modifier.weight(1f));IconButton(onClick={toast="No new notifications"}){BadgedBox(badge={Badge(containerColor=Teal)}){Icon(Icons.Default.NotificationsNone,null,tint=PrimaryText)}}}},bottomBar={Row(Modifier.fillMaxWidth().padding(14.dp).clip(RoundedCornerShape(22.dp)).background(SurfaceCard).border(1.dp,SurfaceBorder,RoundedCornerShape(22.dp)).padding(6.dp),horizontalArrangement=Arrangement.SpaceEvenly){val haptic=LocalHapticFeedback.current
 val icons=listOf(Icons.Default.Home,Icons.Default.PeopleAlt,Icons.Default.Hub,Icons.Default.ChatBubbleOutline,Icons.Default.PersonOutline)
 icons.forEachIndexed{i,ic->Box(Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(15.dp))
  .background(if(tab==i)Brush.linearGradient(listOf(Color(0xFF0E7490),Teal)) else Brush.linearGradient(listOf(Color.Transparent,Color.Transparent)))
  .clickable{haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove);tab=i},
  contentAlignment=Alignment.Center){Icon(ic,null,tint=if(tab==i)Color.White else SecondaryText)}}}}){pad->Box(Modifier.padding(pad)){when(tab){0->Home(repo){toast=it};1->Connect(repo){toast=it};2->Core(repo);3->Messages(repo);else->Profile(repo,onSignOut)}}}
 if(toast.isNotBlank())LaunchedEffect(toast){Toast.makeText(ctx,toast,Toast.LENGTH_SHORT).show();toast=""}
}

@Composable private fun Screen(content:@Composable ColumnScope.()->Unit){Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(13.dp),content=content)}
@Composable private fun Home(r:PrismRepository,msg:(String)->Unit){
 var posts by remember{mutableStateOf<List<JSONObject>>(emptyList())};var people by remember{mutableStateOf<List<JSONObject>>(emptyList())};var loading by remember{mutableStateOf(true)}
 fun load(){loading=true;r.online{people=it};r.feed{posts=it;loading=false}}
 LaunchedEffect(Unit){load()}
 Screen{
  Text("Your space. Your people.",color=PrimaryText,fontSize=26.sp,fontWeight=FontWeight.Bold,letterSpacing=(-.5).sp)
  Text("A live view of the PRISM community.",color=SecondaryText)
  Row(verticalAlignment=Alignment.CenterVertically){Label("Active people");Spacer(Modifier.weight(1f));IconButton(onClick={load()}){Icon(Icons.Default.Refresh,null,tint=SecondaryText)}}
  LazyRow(horizontalArrangement=Arrangement.spacedBy(13.dp)){items(people){p->val u=p.optJSONObject("profiles")?:JSONObject();Column(horizontalAlignment=Alignment.CenterHorizontally){Avatar(u.optString("display_name",u.optString("username")),true);Text(u.optString("username"),color=SecondaryText,fontSize=10.sp,maxLines=1)}}}
  CardBox{Row(verticalAlignment=Alignment.CenterVertically){Avatar("P");Spacer(Modifier.width(10.dp));Text("Share something with PRISM...",color=SecondaryText);Spacer(Modifier.weight(1f));Icon(Icons.Default.AddCircle,null,tint=Teal)}}
  Label("Community feed")
  if(loading)repeat(3){Skeleton()} else if(posts.isEmpty())Empty(Icons.Default.DynamicFeed,"Your feed is quiet","Be the first to share with the community.") else posts.forEach{p->
   val u=p.optJSONObject("profiles")?:JSONObject();CardBox{
    Row(verticalAlignment=Alignment.CenterVertically){Avatar(u.optString("display_name","P"));Spacer(Modifier.width(10.dp));Column{Text(u.optString("display_name","PRISM member"),color=PrimaryText,fontWeight=FontWeight.SemiBold);Text("@"+u.optString("username","member"),color=SecondaryText,fontSize=11.sp)}}
    Spacer(Modifier.height(12.dp));Text(p.optString("body"),color=PrimaryText,fontSize=15.sp)
    val media=p.optString("media_url");if(media.isNotBlank()&&media!="null")Text("Media attached",color=Teal,fontSize=12.sp)
    HorizontalDivider(Modifier.padding(top=12.dp),color=SurfaceBorder)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){TextButton(onClick={r.like(p.optString("id")){msg(if(it)"Liked" else "Could not like")}}){Icon(Icons.Default.FavoriteBorder,null);Text("Like")};TextButton(onClick={msg("Comments panel is not wired in this UI pack")}){Icon(Icons.Default.ModeComment,null);Text("Comment")};TextButton(onClick={r.save(p.optString("id")){msg(if(it)"Saved" else "Could not save")}}){Icon(Icons.Default.BookmarkBorder,null);Text("Save")}}
   }
  }
 }
}
@Composable private fun Connect(r:PrismRepository,msg:(String)->Unit){
 var requests by remember{mutableStateOf<List<JSONObject>>(emptyList())};var query by remember{mutableStateOf("")};var people by remember{mutableStateOf<List<JSONObject>>(emptyList())}
 LaunchedEffect(Unit){r.requests{requests=it}}
 Screen{Text("Connect",color=PrimaryText,fontSize=26.sp,fontWeight=FontWeight.Bold)
  OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("Search people")},leadingIcon={Icon(Icons.Default.Search,null)},trailingIcon={if(query.isNotEmpty())IconButton(onClick={query=""}){Icon(Icons.Default.Close,null)}})
  Button(onClick={r.rows("profiles?select=id,username,display_name&or=(username.ilike.*$query*,display_name.ilike.*$query*)&limit=20"){people=it}},enabled=query.isNotBlank()){Text("Search")}
  Label("Friend requests")
  if(requests.isEmpty())Empty(Icons.Default.PeopleAlt,"No pending requests","New friend requests will appear here.") else requests.forEach{v->val u=v.optJSONObject("profiles")?:JSONObject();CardBox{Row(verticalAlignment=Alignment.CenterVertically){Avatar(u.optString("display_name","P"));Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(u.optString("display_name","Member"),color=PrimaryText);Text("@"+u.optString("username"),color=SecondaryText,fontSize=12.sp)};Button(onClick={r.accept(v.optString("id")){msg(if(it)"Request accepted" else "Could not accept")}}){Text("Accept")}}}}
  people.forEach{u->CardBox{Text(u.optString("display_name"),color=PrimaryText);Text("@"+u.optString("username"),color=SecondaryText)}}
 }
}
@Composable private fun Core(r:PrismRepository){var spaces by remember{mutableStateOf<List<JSONObject>>(emptyList())};LaunchedEffect(Unit){r.spaces{spaces=it}};Screen{Text("Your PRISM Core",color=PrimaryText,fontSize=25.sp,fontWeight=FontWeight.Bold);Text("Create shared spaces for projects, notes and private collaboration.",color=SecondaryText);Row{Button(onClick={}){Icon(Icons.Default.Add,null);Text("New Space")};Spacer(Modifier.width(8.dp));OutlinedButton(onClick={}){Icon(Icons.Default.BookmarkBorder,null);Text("Saved Posts")}};Label("Shared spaces");if(spaces.isEmpty())Empty(Icons.Default.Hub,"No shared spaces yet","Create a space for your projects and people.") else spaces.forEach{val s=it.optJSONObject("shared_spaces")?:JSONObject();CardBox{Text(s.optString("title"),color=PrimaryText,fontWeight=FontWeight.SemiBold);Text(s.optString("description"),color=SecondaryText)}}}}
@Composable private fun Messages(r:PrismRepository){var chats by remember{mutableStateOf<List<JSONObject>>(emptyList())};LaunchedEffect(Unit){r.chats{chats=it}};Screen{Row(verticalAlignment=Alignment.CenterVertically){Text("Messages",color=PrimaryText,fontSize=26.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));IconButton(onClick={}){Icon(Icons.Default.Edit,null,tint=Teal)}};if(chats.isEmpty())Empty(Icons.Default.ChatBubbleOutline,"No conversations yet","Start a conversation with a friend.") else chats.forEach{v->val c=v.optJSONObject("conversations")?:JSONObject();CardBox{Text(c.optString("title","Private conversation"),color=PrimaryText)}}}}
@Composable private fun Profile(r:PrismRepository,signOut:()->Unit){var p by remember{mutableStateOf<JSONObject?>(null)};val ctx= LocalContext.current;LaunchedEffect(Unit){r.profile{p=it}};val name=p?.optString("display_name").orEmpty().ifBlank{"Sabbir Hosan Nirob"};Screen{Text("Profile",color=PrimaryText,fontSize=26.sp,fontWeight=FontWeight.Bold);CardBox{Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){Avatar(name);Text(name,color=PrimaryText,fontSize=19.sp,fontWeight=FontWeight.Bold);Text("@"+(p?.optString("username")?: "sabbirhosannirob_937b53"),color=SecondaryText);Row(verticalAlignment=Alignment.CenterVertically){Text("PRISM ID  ${r.uid.take(6)}...${r.uid.takeLast(4)}",color=MutedText,fontSize=11.sp);IconButton(onClick={(ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("PRISM ID",r.uid));Toast.makeText(ctx,"PRISM ID copied",Toast.LENGTH_SHORT).show()}){Icon(Icons.Default.ContentCopy,null,tint=Teal)}}}};Label("Account");listOf("Edit Profile","Privacy & Presence","Notification Settings").forEach{CardBox{Row(verticalAlignment=Alignment.CenterVertically){Text(it,color=PrimaryText,modifier=Modifier.weight(1f));Icon(Icons.Default.ChevronRight,null,tint=SecondaryText)}}};OutlinedButton(onClick=signOut,modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Logout,null);Text("Sign Out")}}
}
