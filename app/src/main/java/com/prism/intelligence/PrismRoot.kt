
package com.prism.intelligence

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class PrismScreen {
    HOME, CREATE, PROFILE
}

@Composable
fun PrismRoot(
    repo: PrismRepository,
    auth: PrismAuth,
    onSignOut: () -> Unit
) {
    var screen by remember {
        mutableStateOf(PrismScreen.HOME)
    }

    var posts by remember {
        mutableStateOf<List<PrismPost>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var postText by remember {
        mutableStateOf("")
    }

    var message by remember {
        mutableStateOf("")
    }

    fun refreshFeed() {
        loading = true

        repo.loadFeed { success, result, info ->
            loading = false

            if (success) {
                posts = result
                message = if (result.isEmpty()) {
                    "No posts yet. Be the first to share something."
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
                    selected = screen == PrismScreen.HOME,
                    onClick = { screen = PrismScreen.HOME },
                    icon = { Text("⌂", fontSize = 22.sp) },
                    label = { Text("Home") }
                )

                NavigationBarItem(
                    selected = screen == PrismScreen.CREATE,
                    onClick = { screen = PrismScreen.CREATE },
                    icon = { Text("+", fontSize = 22.sp) },
                    label = { Text("Create") }
                )

                NavigationBarItem(
                    selected = screen == PrismScreen.PROFILE,
                    onClick = { screen = PrismScreen.PROFILE },
                    icon = { Text("○", fontSize = 22.sp) },
                    label = { Text("Profile") }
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "PRISM",
                        color = PrimaryText,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )

                    Text(
                        "Connect Beyond Communication",
                        color = SecondaryText,
                        fontSize = 11.sp
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Teal.copy(alpha = 0.15f)
                ) {
                    Text(
                        "●",
                        color = Teal,
                        modifier = Modifier.padding(9.dp),
                        fontSize = 12.sp
                    )
                }
            }

            when (screen) {

                PrismScreen.HOME -> {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Your Feed",
                            color = PrimaryText,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        TextButton(
                            onClick = { refreshFeed() },
                            enabled = !loading
                        ) {
                            Text("Refresh", color = Teal)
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
                            message,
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
                            "Create a post",
                            color = PrimaryText,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Share your thoughts with the PRISM community.",
                            color = SecondaryText,
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(22.dp))

                        OutlinedTextField(
                            value = postText,
                            onValueChange = { postText = it },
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

                        Spacer(Modifier.height(18.dp))

                        Button(
                            onClick = {
                                loading = true
                                message = ""

                                repo.createPost(postText) { success, info ->
                                    loading = false
                                    message = info

                                    if (success) {
                                        postText = ""
                                        screen = PrismScreen.HOME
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
                            Spacer(Modifier.height(12.dp))
                            Text(
                                message,
                                color = SecondaryText,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                PrismScreen.PROFILE -> {

                    val context =
                        androidx.compose.ui.platform.LocalContext.current

                    val prefs = remember {
                        context.getSharedPreferences(
                            PrismConfig.PREFS,
                            android.content.Context.MODE_PRIVATE
                        )
                    }

                    val email = prefs.getString(
                        PrismConfig.USER_EMAIL,
                        "PRISM Member"
                    ).orEmpty()

                    val userId = prefs.getString(
                        PrismConfig.USER_ID,
                        ""
                    ).orEmpty()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text(
                            "Your Profile",
                            color = PrimaryText,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(22.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SurfaceCard,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, SurfaceBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Text(
                                    email,
                                    color = PrimaryText,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "PRISM ID: $userId",
                                    color = SecondaryText,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        OutlinedButton(
                            onClick = onSignOut,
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
        border = BorderStroke(1.dp, SurfaceBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = SurfaceBorder
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "P",
                            color = Teal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Column {
                    Text(
                        "PRISM Member",
                        color = PrimaryText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )

                    Text(
                        post.authorId.take(12),
                        color = SecondaryText,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                post.body,
                color = PrimaryText,
                fontSize = 15.sp,
                lineHeight = 23.sp
            )
        }
    }
}
