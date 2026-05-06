package com.weatec.weatecportalv3.core.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.ui.theme.WeatecTheme

@Composable
fun HeadingWithText(
    modifier: Modifier,
    headingText: String,
    text: String,
    headingTextStyle: TextStyle? = null,
    textStyle: TextStyle? = null,
    maxLines: Int = Int.MAX_VALUE,
    isLoadingValue: Boolean = false,
    onTextOverflow: () -> Unit = {}
) {
    Column(
        modifier = modifier
    ) {
        Text(
            headingText,
            style = MaterialTheme.typography.labelSmall
                .copy(color = MaterialTheme.colorScheme.surfaceVariant, fontSize = 10.sp)
                .merge(headingTextStyle),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.heading_text_spacer_size)))
        if (isLoadingValue){
            SkeletonBar(
                modifier = Modifier.fillMaxWidth(0.6f) // looks like text length
            )
        } else {
            Text(
                text, style = MaterialTheme.typography.labelSmall
                    .merge(textStyle),
                modifier = Modifier.fillMaxWidth(),
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { textLayoutResult ->
                    if (textLayoutResult.hasVisualOverflow) {
                        onTextOverflow()
                    }
                }
            )
        }
    }
}



@Preview(showBackground = true)
@Composable
private fun HeadingWithTextPreview() {
    WeatecTheme {
        HeadingWithText(Modifier.fillMaxWidth(), "Heading here", "Detail text")
    }
}