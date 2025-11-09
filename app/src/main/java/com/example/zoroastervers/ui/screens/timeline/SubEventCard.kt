import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.zoroastervers.ui.common.SubEvent
import com.example.zoroastervers.ui.theme.LocalTimelineColors

@Composable
fun SubEventCard(subEvent: SubEvent, color: Color, currentReadingChapterId: String?) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(6.dp),
        modifier = Modifier.clickable(
            onClick = { expanded = !expanded },
            indication = null,
            interactionSource = remember { MutableInteractionSource() })
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = subEvent.title,
                color = LocalTimelineColors.current.textPrimary,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subEvent.description.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subEvent.description!!,
                    color = LocalTimelineColors.current.textPrimary.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (subEvent.chapterId == currentReadingChapterId) {
                Spacer(Modifier.height(4.dp))
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Currently Reading",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(animationSpec = tween(300)),
                exit = fadeOut() + shrinkVertically(animationSpec = tween(300))
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    subEvent.details.forEach { detail ->
                        Text(
                            text = "- $detail",
                            color = LocalTimelineColors.current.textPrimary.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
