
package com.prism.intelligence

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow

private enum class PrismScreen {
    HOME,
    CREATE,
    PROFILE
}

@Composable
fun PrismRoot(
    repo: PrismRepository,
    auth: PrismAuth,
    onSignOut: () -> Unit
) {

    var currentScreen by remember {
        mutableStateOf(PrismScreen.HOME)
    }

    var posts by remember {
        mutableStateOf<List<PrismPost>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var message by remember {
        mutableStateOf("")
    }

    var postText by remember {
        mutableStateOf("")
    }

    fun refreshFeed() {
        loading = true

        repo.loadFeed { success, result, info ->
            loading = false

            if (success) {
                posts = result
                message = if (result.isEmpty()) {
                    "No posts yet. Start the conversation."
                } else {
                    info
                }
            } else {
                message = info
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshFeed()
    }

    Scaffold(
        containerColor = Midnight,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceCard,
                contentColor = PrimaryText
            ) {

                NavigationBarItem(
                    selected = currentScreen == PrismScreen.HOME,
                    onClick = {
                        currentScreen = PrismScreen.HOME
                    },
                    icon = {
                        Text("⌂", fontSize = 23.sp)
                    },
                    label = {
                        Text("Home")
                    }
                )

                NavigationBarItem(
                    selected = currentScreen == PrismScreen.CREATE,
                    onClick = {
                        currentScreen = PrismScreen.CREATE
                    },
                    icon = {
                        Text("+", fontSize = 23.sp)
                    },
                    label = {
                        Text("Create")
                    }
                )

                NavigationBarItem(
                    selected = currentScreen == PrismScreen.PROFILE,
                    onClick = {
                        currentScreen = PrismScreen.PROFILE
                    },
                    icon = {
                        Text("○", fontSize = 23.sp)
                    },
                    label = {
                        Text("Profile")
                    }
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Midnight)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column {
                    Text(
                        text = "PRISM",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryText,
                        letterSpacing = 3.sp
                    )

                    Text(
                        text = "Connect Beyond Communication",
                        fontSize = 11.sp,
                        color = SecondaryText
                    )
                }

                Text(
                    text = "●",
                    color = Teal,
                    fontSize = 15.sp
                )
            }

            when (currentScreen) {

                PrismScreen.HOME -> {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Your Feed",
                            color = PrimaryText,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        TextButton(
                            onClick = {
                                refreshFeed()
                            },
                            enabled = !loading
                        ) {
                            Text(
                                "Refresh",
                                color = Teal
                            )
                        }
                    }

                    if (loading) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            color = Teal,
                            trackColor = SurfaceBorder
                        )
                    }

                    if (message.isNotBlank()) {
                        Text(
                            text = message,
                            color = SecondaryText,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(
                                horizontal = 20.dp,
                                vertical = 8.dp
                            )
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        items(
                            items = posts,
                            key = { it.id }
                        ) { post ->

                            PostCard(post)
                        }
                    }
                }

                PrismScreen.CREATE -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {

                        Text(
                            text = "Create a post",
                            color = PrimaryText,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Share your thoughts with the PRISM community.",
                            color = SecondaryText,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        OutlinedTextField(
                            value = postText,
                            onValueChange = {
                                postText = it
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 160.dp),
                            placeholder = {
                                Text("What's on your mind?")
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PrimaryText,
                                unfocusedTextColor = PrimaryText,
                                focusedBorderColor = Teal,
                                unfocusedBorderColor = SurfaceBorder,
                                cursorColor = Teal,
                                focusedPlaceholderColor = MutedText,
                                unfocusedPlaceholderColor = MutedText
                            )
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                loading = true
                                message = ""

                                repo.createPost(postText) { success, info ->
                                    loading = false
                                    message = info

                                    if (success) {
                                        postText = ""
                                        currentScreen = PrismScreen.HOME
                                        refreshFeed()
                                    }
                                }
                            },
                            enabled = postText.isNotBlank() && !loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Teal,
                                contentColor = Color.White
                            )
                        ) {

                            if (loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    "Publish post",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (message.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = message,
                                color = SecondaryText,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                PrismScreen.PROFILE -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {

                        Text(
                            text = "Your Profile",
                            color = PrimaryText,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        val prefs = androidx.compose.ui.platform.LocalContext.current
                            .getSharedPreferences(
                                PrismConfig.PREFS,
                                android.content.Context.MODE_PRIVATE
                            )

                        val email = prefs.getString(
                            PrismConfig.USER_EMAIL,
                            "PRISM Member"
                        ).orEmpty()

                        Text(
                            text = email,
                            color = SecondaryText,
                            fontSize = 15.sp
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        OutlinedButton(
                            onClick = {
                                onSignOut()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                "Sign Out",
                                color = Color(0xFFFF7777)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostCard(post: PrismPost) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceCard
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            SurfaceBorder
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(50),
                    color = SurfaceBorder
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "P",
                            color = Teal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = "PRISM Member",
                        color = PrimaryText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )

                    Text(
                        text = post.userId.take(12),
                        color = SecondaryText,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = post.content,
                color = PrimaryText,
                fontSize = 15.sp,
                lineHeight = 23.sp
            )
        }
    }
}
