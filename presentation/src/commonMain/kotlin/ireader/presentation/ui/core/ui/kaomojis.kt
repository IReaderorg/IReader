package ireader.presentation.ui.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ireader.presentation.ui.core.theme.ContentAlpha
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.add_sources

/** All credit belongs to tachiyomi**/
val kaomojis = listOf(
    "(･o･;)",
    "Σ(ಠ_ಠ)",
    "ಥ_ಥ",
    "(˘･_･˘)",
    "(；￣Д￣)",
    "(･Д･。"
)

@Composable
fun EmptyScreen(
    modifier: Modifier = Modifier,
    text: String,
    icon: ImageVector? = null,
    onButtonClicked : (() -> Unit)? = {}
) {
    val kaomoji = remember { kaomojis.random() }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .size(96.dp)
                    .padding(bottom = 16.dp),
                tint = LocalContentColor.current.copy(alpha = ContentAlpha.medium())
            )
        } else {
            Text(
                text = kaomoji,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = LocalContentColor.current.copy(alpha = ContentAlpha.medium()),
                    fontSize = 48.sp
                ),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = LocalContentColor.current.copy(alpha = ContentAlpha.medium())
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 16.dp)
                .padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (onButtonClicked != null ){
            androidx.compose.material3.Button(
                onClick = onButtonClicked
            ) {
                Text(text = localize(Res.string.add_sources))
            }
        }

    }
}
