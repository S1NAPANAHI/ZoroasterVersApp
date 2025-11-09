package com.example.zoroastervers.ui.author.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Dummy data classes
data class Supporter(val name: String, val amount: Float)
data class EngagedUser(val name: String, val engagement: Int)
data class Comment(val user: String, val comment: String)
data class Message(val user: String, val message: String)

@Composable
fun AuthorStatsSection(
    totalContent: Int,
    totalReads: Int,
    totalFollowers: Int,
    totalLikes: Int,
    totalComments: Int,
    totalEarnings: Float
) {
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            StatItem("Content", totalContent.toString(), Icons.Default.Book)
            StatItem("Reads", totalReads.toString(), Icons.Default.Visibility)
            StatItem("Followers", totalFollowers.toString(), Icons.Default.People)
            StatItem("Likes", totalLikes.toString(), Icons.Default.ThumbUp)
            StatItem("Comments", totalComments.toString(), Icons.Default.Comment)
            StatItem("Earnings", "$${'"'}%.2f${'"'}.format(totalEarnings)}", Icons.Default.AttachMoney)
        }
    }
}

@Composable
fun StatItem(title: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(imageVector = icon, contentDescription = title)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(text = title, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun AudienceInsightsSection() {
    val topSupporters = remember {
        listOf(
            Supporter("Alice", 50f),
            Supporter("Bob", 30f),
            Supporter("Charlie", 20f)
        )
    }
    val mostEngagedUsers = remember {
        listOf(
            EngagedUser("David", 120),
            EngagedUser("Eve", 95),
            EngagedUser("Frank", 80)
        )
    }

    Column {
        Text("Audience Insights", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Top Supporters")
                LazyColumn {
                    items(topSupporters) { supporter ->
                        SupporterItem(supporter)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Most Engaged Users")
                LazyColumn {
                    items(mostEngagedUsers) { user ->
                        EngagedUserItem(user)
                    }
                }
            }
        }
    }
}

@Composable
fun CommunityEngagementSection() {
    val recentComments = remember {
        listOf(
            Comment("Grace", "Great chapter!"),
            Comment("Heidi", "I love this character."),
            Comment("Ivan", "When is the next part?")
        )
    }
    val recentMessages = remember {
        listOf(
            Message("Judy", "I have a question about your last post."),
            Message("Mallory", "Just wanted to say thank you for your work!")
        )
    }

    Column {
        Text("Community Engagement", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Recent Comments")
                LazyColumn {
                    items(recentComments) { comment ->
                        CommentItem(comment)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Recent Messages")
                LazyColumn {
                    items(recentMessages) { message ->
                        MessageItem(message)
                    }
                }
            }
        }
    }
}

@Composable
fun SupporterItem(supporter: Supporter) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(8.dp))
        Text(text = supporter.name, modifier = Modifier.weight(1f))
        Text(text = "$${supporter.amount}", fontWeight = FontWeight.Bold)
    }
}

@Composable
fun EngagedUserItem(user: EngagedUser) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(8.dp))
        Text(text = user.name, modifier = Modifier.weight(1f))
        Text(text = "${user.engagement} interactions", fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CommentItem(comment: Comment) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = comment.user, fontWeight = FontWeight.Bold)
        Text(text = comment.comment)
    }
}

@Composable
fun MessageItem(message: Message) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = message.user, fontWeight = FontWeight.Bold)
        Text(text = message.message)
    }
}
