package com.whoareyou.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.vector.ImageVector

private val Night = Color(0xFFF5F1E8)
private val Panel = Color(0xFFFFFDF8)
private val Panel2 = Color(0xFFDCE5D7)
private val Muted = Color(0xFF77796F)
private val Gold = Color(0xFFE66C43)
private val Cyan = Color(0xFFDCE7EA)
private val Pink = Color(0xFFE8E0EF)
private val Green = Color(0xFFDCE5D7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WhoAreYouApp() }
    }
}

private data class Quiz(
    val id: Int, val title: String, val subtitle: String, val emoji: String,
    val tint: Color, val questions: List<Question>, val premium: Boolean = false
)
private data class Question(val prompt: String, val options: List<String>)

private val quizzes = listOf(
    Quiz(1, "Which movie character are you?", "Find your on-screen alter ego", "🎬", Pink, listOf(
        Question("Your plan suddenly falls apart. What now?", listOf("Improvise something brilliant", "Keep everyone calm", "Find a secret way around it", "Turn it into an adventure")),
        Question("Your friends need a leader. You…", listOf("Take charge immediately", "Bring everyone together", "Make a clever strategy", "Inspire them to take a risk")),
        Question("Choose your perfect movie setting.", listOf("A buzzing city at night", "A cosy coastal town", "A mysterious old library", "A world nobody has explored")),
        Question("Your biggest strength is…", listOf("Confidence", "Empathy", "Curiosity", "Courage"))
    )),
    Quiz(2, "What would your life look like in 2050?", "Take a peek into your future", "🚀", Cyan, listOf(
        Question("A new opportunity appears. You…", listOf("Build something huge", "Bring people along", "Research every possibility", "Follow your curiosity")),
        Question("Pick a future home.", listOf("A smart city apartment", "A peaceful green home", "A travelling tiny house", "A home by the ocean")),
        Question("What would you love to create?", listOf("A world-changing company", "A community space", "A new invention", "A creative universe")),
        Question("Your future motto?", listOf("Dream bigger", "Stay connected", "Keep discovering", "Enjoy the journey"))
    )),
    Quiz(3, "What type of friend are you?", "The role you play in your circle", "🫶", Green, listOf(
        Question("A friend texts 'we need to talk'. You…", listOf("Call them right away", "Send a comforting message", "Ask what happened", "Show up with snacks")),
        Question("In a group trip, you are the…", listOf("Adventure planner", "Peacekeeper", "Hidden gem finder", "Mood maker")),
        Question("A friend achieves something big. You…", listOf("Celebrate loudly", "Write a heartfelt note", "Make a thoughtful gift", "Plan a surprise")),
        Question("Your friends count on you for…", listOf("Taking action", "Listening", "Honest ideas", "Making memories"))
    )),
    Quiz(4, "Find your hidden talent", "A surprise skill may be waiting", "✨", Gold, listOf(
        Question("At a creative workshop, you head for…", listOf("The stage", "The writing table", "The puzzle corner", "The design studio")),
        Question("Which activity feels effortless?", listOf("Performing for people", "Understanding people", "Solving tricky things", "Making beautiful things")),
        Question("Pick a weekend challenge.", listOf("Learn a dance", "Write a short story", "Build a small gadget", "Create an illustration")),
        Question("People often praise your…", listOf("Energy", "Thoughtfulness", "Ideas", "Eye for detail"))
    )),
    Quiz(5, "Your fantasy-world identity", "Who would you be in another realm?", "🪄", Color(0xFFB99BFF), listOf(
        Question("Choose a magical companion.", listOf("A tiny dragon", "A moonlit fox", "A wise owl", "A playful sprite")),
        Question("You discover a hidden door. You…", listOf("Push it open", "Check who might need help", "Study its symbols", "Listen for music inside")),
        Question("Choose a magical tool.", listOf("A glowing sword", "A healing pendant", "An ancient map", "A shape-shifting compass")),
        Question("Your realm needs you to…", listOf("Protect it", "Unite it", "Understand it", "Explore it"))
    ))
)

@Composable
private fun WhoAreYouApp() {
    var selected by remember { mutableStateOf<Quiz?>(null) }
    var answers by remember { mutableStateOf(listOf<Int>()) }
    var result by remember { mutableStateOf(false) }
    var xp by remember { mutableIntStateOf(120) }
    var userName by remember { mutableStateOf("") }
    var userEmail by remember { mutableStateOf("") }
    var authMessage by remember { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun back() { if (result) result = false else if (selected != null) { selected = null; answers = emptyList() } }
    BackHandler(selected != null || result) { back() }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Gold, onBackground = Color(0xFF20231F),
        onSurface = Color(0xFF20231F), secondary = Cyan
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
            AnimatedContent(targetState = when { result -> "result"; selected != null -> "quiz"; tab == 1 -> "discover"; tab == 2 -> "profile"; else -> "home" }, label = "screen") { screen ->
                when (screen) {
                    "quiz" -> QuizScreen(quiz = selected!!, answers = answers, onAnswer = { answers = answers + it }, onNext = {
                        if (answers.size == selected!!.questions.size) { result = true; xp += 50 }
                    }, onBack = ::back)
                    "result" -> ResultScreen(quiz = selected!!, answers = answers, xp = xp, onDone = { result = false; selected = null; answers = emptyList(); tab = 0 })
                    "discover" -> DiscoverScreen(onSelect = { selected = it; answers = emptyList() }, onBack = { tab = 0 })
                    "profile" -> ProfileScreen(name = userName, email = userEmail, xp = xp, message = authMessage, onGoogle = {
                        scope.launch {
                            try {
                                val googleIdOption = GetGoogleIdOption.Builder()
                                    .setFilterByAuthorizedAccounts(false)
                                    .setServerClientId(context.getString(R.string.default_web_client_id))
                                    .setAutoSelectEnabled(false).build()
                                val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
                                val credential = CredentialManager.create(context).getCredential(context, request).credential
                                val googleCredential = com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.createFrom(credential.data)
                                val firebaseCredential = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
                                FirebaseAuth.getInstance().signInWithCredential(firebaseCredential).addOnSuccessListener {
                                    userName = it.user?.displayName.orEmpty(); userEmail = it.user?.email.orEmpty(); authMessage = "Signed in successfully"
                                }.addOnFailureListener { authMessage = it.localizedMessage ?: "Sign-in failed" }
                            } catch (e: Exception) { authMessage = e.localizedMessage ?: "Google sign-in setup required" }
                        }
                    }, onBack = { tab = 0 })
                    else -> HomeScreen(xp = xp, onStart = { selected = it; answers = emptyList() }, onDiscover = { tab = 1 }, onProfile = { tab = 2 }, userName = userName)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(xp: Int, userName: String, onStart: (Quiz) -> Unit, onDiscover: () -> Unit, onProfile: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(Pink, Color(0xFFE66C43)))), contentAlignment = Alignment.Center) { Text("✦", fontSize = 23.sp, color = Color(0xFF20231F)) }
            Spacer(Modifier.width(10.dp)); Text("whoareyou", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF20231F))
            Spacer(Modifier.weight(1f)); IconButton(onClick = onProfile) { Icon(Icons.Rounded.AccountCircle, null, tint = Color(0xFF20231F), modifier = Modifier.size(29.dp)) }
        }
        LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 104.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Text(if (userName.isBlank()) "A GOOD QUESTION TO START WITH" else "Hey, ${userName.substringBefore(" ")} 👋", color = Muted, fontSize = 14.sp)
                Spacer(Modifier.height(5.dp)); Text("Discover your\nhidden side.", fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF20231F))
                Spacer(Modifier.height(8.dp)); Text("Short quizzes. Surprisingly good conversations.", color = Muted, fontSize = 13.sp)
            }
            item {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Brush.horizontalGradient(listOf(Color(0xFFE8E0EF), Color(0xFFF5F1E8)))).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text("YOUR JOURNEY", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp); Spacer(Modifier.height(5.dp)); Text("$xp XP", color = Gold, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold); Text("Keep exploring to level up", color = Muted, fontSize = 11.sp) }
                    Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0xFFDCE5D7)), contentAlignment = Alignment.Center) { Text("🏆", fontSize = 30.sp) }
                }
            }
            item { Row(verticalAlignment = Alignment.CenterVertically) { Text("Pick your curiosity", color = Color(0xFF20231F), fontSize = 20.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.weight(1f)); Text("ALL QUIZZES", color = Gold, fontSize = 12.sp, modifier = Modifier.clickable { onDiscover() }) } }
            items(quizzes.take(4)) { quiz -> QuizCard(quiz, onClick = { onStart(quiz) }) }
            item { Text("No right answers. Just interesting ones.", color = Muted, modifier = Modifier.fillMaxWidth().padding(top = 5.dp), textAlign = TextAlign.Center, fontSize = 12.sp) }
        }
        BottomBar(0, onDiscover, { /* home */ }, onProfile)
    }
}

@Composable
private fun DiscoverScreen(onSelect: (Quiz) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Header("Discover", onBack)
        LazyColumn(contentPadding = PaddingValues(20.dp, 4.dp, 20.dp, 100.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Text("Find a quiz that feels like you.", color = Muted, fontSize = 13.sp); Spacer(Modifier.height(5.dp)) }
            items(quizzes) { QuizCard(it, onClick = { onSelect(it) }) }
            item { Text("More quiz worlds are on the way ✨", color = Muted, modifier = Modifier.fillMaxWidth().padding(15.dp), textAlign = TextAlign.Center) }
        }
        BottomBar(1, {}, onBack, { })
    }
}

@Composable
private fun QuizCard(quiz: Quiz, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Panel).clickable(onClick = onClick).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(70.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(quiz.tint.copy(alpha = .32f), Panel2))), contentAlignment = Alignment.Center) { Text(quiz.emoji, fontSize = 34.sp) }
        Spacer(Modifier.width(14.dp)); Column(Modifier.weight(1f)) {
            Text(quiz.title, color = Color(0xFF20231F), fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 19.sp)
            Spacer(Modifier.height(4.dp)); Text(quiz.subtitle, color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Text("4 questions", color = quiz.tint, fontSize = 10.sp); Text("  ·  ", color = Muted); Text("+50 XP", color = Gold, fontSize = 10.sp) }
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Muted)
    }
}

@Composable
private fun QuizScreen(quiz: Quiz, answers: List<Int>, onAnswer: (Int) -> Unit, onNext: () -> Unit, onBack: () -> Unit) {
    val index = answers.size.coerceAtMost(quiz.questions.lastIndex)
    val progress by animateFloatAsState(answers.size.toFloat() / quiz.questions.size, label = "progress")
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, null, tint = Color(0xFF20231F)) }; Spacer(Modifier.width(8.dp)); Text("${quiz.emoji}  ${quiz.title}", color = Color(0xFF20231F), fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        Spacer(Modifier.height(22.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("QUESTION ${answers.size + 1} OF ${quiz.questions.size}", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text("${(progress * 100).toInt()}%", color = Gold, fontSize = 11.sp) }
        Spacer(Modifier.height(9.dp)); LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape), color = quiz.tint, trackColor = Panel2)
        Spacer(Modifier.height(34.dp)); Text("Let's find out", color = quiz.tint, fontSize = 13.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(10.dp))
        Text(quiz.questions[index].prompt, color = Color(0xFF20231F), fontSize = 27.sp, lineHeight = 33.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(25.dp))
        quiz.questions[index].options.forEachIndexed { i, option ->
            val selected = answers.lastOrNull() == i && answers.size > index
            Row(Modifier.fillMaxWidth().padding(bottom = 11.dp).clip(RoundedCornerShape(17.dp)).background(if (selected) quiz.tint.copy(alpha = .18f) else Panel).then(Modifier.clickable { if (answers.size == index) onAnswer(i) }).padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(30.dp).clip(CircleShape).background(if (selected) quiz.tint else Panel2), contentAlignment = Alignment.Center) { Text("${'A' + i}", color = if (selected) Night else Color(0xFF20231F), fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(13.dp)); Text(option, color = Color(0xFF20231F), fontSize = 14.sp, modifier = Modifier.weight(1f)); if (selected) Icon(Icons.Rounded.CheckCircle, null, tint = quiz.tint)
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onNext, enabled = answers.size == quiz.questions.size, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night), shape = RoundedCornerShape(17.dp)) { Text(if (answers.size == quiz.questions.size) "Reveal my result ✨" else "Choose an answer", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun ResultScreen(quiz: Quiz, answers: List<Int>, xp: Int, onDone: () -> Unit) {
    val traits = listOf("Creative Adventurer", "Quiet Strategist", "Curious Dreamer", "Heart-led Explorer")
    val result = traits[(answers.sum() + quiz.id) % traits.size]
    Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.CheckCircle, null, tint = Green); Spacer(Modifier.width(9.dp)); Text("COMPLETED ALL OF TEST", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(24.dp)); Box(Modifier.size(148.dp).clip(CircleShape).background(Brush.linearGradient(listOf(quiz.tint, Panel2))), contentAlignment = Alignment.Center) { Text(listOf("🧭", "🌙", "✨", "🦋")[(answers.sum() + quiz.id) % 4], fontSize = 70.sp) }
        Spacer(Modifier.height(22.dp)); Text("Your result", color = Muted, fontSize = 14.sp); Spacer(Modifier.height(5.dp)); Text(result, color = Color(0xFF20231F), fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp)); Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { listOf("Creative", "Curious", "Thoughtful").forEach { Box(Modifier.clip(CircleShape).background(Panel2).padding(horizontal = 12.dp, vertical = 8.dp)) { Text(it, color = Color(0xFF20231F), fontSize = 11.sp) } } }
        Spacer(Modifier.height(22.dp)); Text("You bring fresh ideas and a sense of wonder to the things around you. You like finding your own way, noticing little details, and turning ordinary moments into memorable ones.", color = Muted, fontSize = 13.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp)); Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF65512B), Color(0xFF3C304D)))).padding(16.dp), contentAlignment = Alignment.Center) { Text("+50 points rewarded  ✨", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold) }
        Spacer(Modifier.height(15.dp)); Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("YOUR DISCOVERY", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text("A little more you", color = Color(0xFF20231F), fontWeight = FontWeight.Bold, fontSize = 17.sp); Text("Keep exploring other sides of yourself.", color = Muted, fontSize = 11.sp) }; Text("🏅", fontSize = 35.sp) }
        Spacer(Modifier.weight(1f)); Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night), shape = RoundedCornerShape(17.dp)) { Text("Back to the quizzes", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun ProfileScreen(name: String, email: String, xp: Int, message: String, onGoogle: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Header("Your profile", onBack)
        Spacer(Modifier.height(28.dp)); Box(Modifier.size(86.dp).clip(CircleShape).background(Panel2), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Person, null, tint = Gold, modifier = Modifier.size(48.dp)) }
        Spacer(Modifier.height(15.dp)); Text(if (name.isBlank()) "Welcome, explorer" else name, color = Color(0xFF20231F), fontSize = 25.sp, fontWeight = FontWeight.ExtraBold); if (email.isNotBlank()) Text(email, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp)); Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(18.dp), verticalAlignment = Alignment.CenterVertically) { Text("🏆", fontSize = 28.sp); Spacer(Modifier.width(13.dp)); Column { Text("$xp XP", color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold); Text("Your discovery points", color = Muted, fontSize = 11.sp) } }
        Spacer(Modifier.height(20.dp)); Button(onClick = onGoogle, modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Night), shape = RoundedCornerShape(16.dp)) { Icon(Icons.Rounded.AccountCircle, null); Spacer(Modifier.width(10.dp)); Text(if (email.isBlank()) "Continue with Google" else "Google account connected", fontWeight = FontWeight.Bold) }
        if (message.isNotBlank()) { Spacer(Modifier.height(10.dp)); Text(message, color = Muted, fontSize = 12.sp) }
        Spacer(Modifier.height(15.dp)); Text("Your quiz results are for entertainment and self-reflection, not psychological assessment.", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun Header(title: String, onBack: () -> Unit) { Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, null, tint = Color(0xFF20231F)) }; Text(title, color = Color(0xFF20231F), fontWeight = FontWeight.Bold, fontSize = 21.sp) } }

@Composable
private fun BottomBar(selected: Int, onDiscover: () -> Unit, onHome: () -> Unit, onProfile: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(0xFFF5F1E8)).navigationBarsPadding().padding(horizontal = 24.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceAround) {
        NavItem("Home", Icons.Rounded.Home, selected == 0, onHome); NavItem("Discover", Icons.Rounded.Explore, selected == 1, onDiscover); NavItem("Profile", Icons.Rounded.Person, selected == 2, onProfile)
    }
}

@Composable
private fun NavItem(label: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(icon, null, tint = if (active) Gold else Muted); Text(label, color = if (active) Gold else Muted, fontSize = 10.sp) }
}
