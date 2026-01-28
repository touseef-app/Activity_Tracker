package com.weatec.weatecportalv3.features.email_templates.presentation.edit_Email_template

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.filled.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.weatec.weatecportalv3.R
import com.weatec.weatecportalv3.core.presentation.AppFilledButton
import com.weatec.weatecportalv3.core.presentation.CustomElevatedCard
import com.weatec.weatecportalv3.core.presentation.FormTextField
import com.weatec.weatecportalv3.core.utils.SideBorder
import com.weatec.weatecportalv3.core.utils.drawBorder
import com.weatec.weatecportalv3.ui.theme.LocalColors
import com.weatec.weatecportalv3.ui.theme.primaryFontFamily
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.rememberRichTextState


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TextEditor(htmlString: State<String>, onSave: (String) -> Unit) {
    Column(
        modifier = Modifier, verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "Email Message", style = TextStyle(
                color = LocalColors.current.dialogColor,
                fontFamily = primaryFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            )
        )

        val state = rememberRichTextState()
        val showLinkDialog = remember { mutableStateOf(false) }
        val selectedLinkText = remember { mutableStateOf<TextLink?>(null) }
        val isLink = state.isLink

        LaunchedEffect(Unit) {
//            println(htmlString.value)
            state.setHtml(quillToComposeHtml(htmlString.value))
//            state.setHtml(htmlString.value)
        }

//        CustomElevatedCard {
//            Column(
//                modifier = Modifier, verticalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                RichEditorToolbar(
//                    state,
//                    onAddLink = { linkInfo ->
//                        selectedLinkText.value = linkInfo
//                        showLinkDialog.value = true
//                    }
//                )
//                RichTextEditor(
//                    state = state,
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(300.dp)
//                        .background(Color.Transparent),
//                    colors = RichTextEditorDefaults.richTextEditorColors(
//                        containerColor = Color.Transparent,
//                        unfocusedIndicatorColor = Color.Transparent,
//                        focusedIndicatorColor = Color.Transparent
//                    )
//                )
//                AppFilledButton(text = "Save") {
//                    println(state.toHtml())
//                    onSave(state.toHtml())
//                }
//            }
//        }

        if (showLinkDialog.value && selectedLinkText.value != null) {
            AddLinkDialog(
                textLink = selectedLinkText.value!!,
                onSaveClick = {
//                    state.removeSelectedText()
//                    state.addLink(it.text, it.link ?: it.text)
//                    state.selection = state.selection.let { current ->
//                        TextRange(current.end, current.end)
//                    }
                    if (isLink) {
                        state.updateLink(it.link ?: "")
                    } else {
                        state.addLinkToSelection(it.link ?: "")
                    }
                    selectedLinkText.value = null
                    showLinkDialog.value = false
                },
                onBackClick = {
                    showLinkDialog.value = false
                }
            )
        }
    }
}

@Composable
fun ToolbarIconButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    contentDescription: String?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    TextButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else LocalColors.current.textFieldHint
        )
    }
}

data class TextLink(var text: String, var link: String?)

@Composable
private fun AddLinkDialog(
    textLink: TextLink,
    onSaveClick: (TextLink) -> Unit = {},
    onBackClick: () -> Unit = {},
) {
    val paddingTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val paddingBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Dialog(
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ), onDismissRequest = {

        }) {
        CustomElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(
                    top = paddingTop,
                    bottom = paddingBottom.times(2.0f) + paddingTop
                ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_cards_content)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBorder(SideBorder.BOTTOM, LocalColors.current.horizontalDivider),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Spacer(modifier = Modifier.width(40.dp))

                    Text(
                        stringResource(R.string.edit_link),
                        modifier = Modifier,
                        style = TextStyle(
                            fontFamily = primaryFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    IconButton(
                        onBackClick,
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_cross),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                val link = remember { mutableStateOf(textLink.link ?: textLink.text) }
                FormTextField(link.value, onValueChange = { link.value = it }, label = "Enter Link")

                AppFilledButton(
                    text = stringResource(R.string.save),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    onSaveClick(textLink.copy(link = link.value))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RichEditorToolbar(state: RichTextState, onAddLink: (TextLink) -> Unit) {
    val current = state.currentSpanStyle

    val isBold = current.fontWeight == FontWeight.Bold
    val isItalic = current.fontStyle == FontStyle.Italic
    val isUnderline = current.textDecoration?.contains(TextDecoration.Underline) == true
    val isStrike = current.textDecoration?.contains(TextDecoration.LineThrough) == true
    val isLeftAlign =
        state.currentParagraphStyle.textAlign == TextAlign.Left || state.currentParagraphStyle.textAlign == TextAlign.Unspecified
    val isCenterAlign = state.currentParagraphStyle.textAlign == TextAlign.Center
    val isRightAlign = state.currentParagraphStyle.textAlign == TextAlign.Right
    val isJustifyAlign = state.currentParagraphStyle.textAlign == TextAlign.Justify
    val isOrderedList = state.isOrderedList
    val isUnorderedList = state.isUnorderedList
    val isLink = state.isLink

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth()
    ) {
        val boxWithConstraintsScope = this
        val itemWidth = maxWidth / 7
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .drawBorder(SideBorder.BOTTOM, LocalColors.current.horizontalDivider),
            maxItemsInEachRow = 7,
//            horizontalArrangement = Arrangement.spacedBy()
        ) {
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.Default.FormatBold,
                "Bold",
                isBold
            ) {
                state.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold))
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.Default.FormatItalic,
                "Italic",
                isItalic
            ) {
                state.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic))
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.Default.FormatUnderlined,
                "Underline",
                isUnderline
            ) {
                state.toggleSpanStyle(SpanStyle(textDecoration = TextDecoration.Underline))
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.Default.FormatStrikethrough,
                "Strikethrough",
                isStrike
            ) {
                state.toggleSpanStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.Filled.FormatListNumbered,
                "OrderedList",
                isOrderedList
            ) {
                state.toggleOrderedList()
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.AutoMirrored.Filled.FormatListBulleted,
                "UnOrderedList",
                isUnorderedList
            ) {
                state.toggleUnorderedList()
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.Default.Link,
                "Link",
                isLink
            ) {
                val isTextSelected = state.selection.let { it.start != it.end }
                if (isTextSelected) {
                    onAddLink(TextLink(state.selection.let {
                        state.annotatedString.substring(it.start, it.end)
                    }, state.selectedLinkUrl))
                }
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.AutoMirrored.Filled.FormatIndentDecrease,
                "FormatIndentDecrease",
                false
            ) {
                if (state.canDecreaseListLevel) {
                    state.decreaseListLevel()
                }
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.AutoMirrored.Filled.FormatIndentIncrease,
                "FormatIndentIncrease",
                false
            ) {
                if (state.canIncreaseListLevel) {
                    state.increaseListLevel()
                }
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.AutoMirrored.Default.FormatAlignLeft,
                "Align Left",
                isLeftAlign
            ) {
                state.toggleParagraphStyle(ParagraphStyle(textAlign = TextAlign.Left))
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.Filled.FormatAlignCenter,
                "Align Center",
                isCenterAlign
            ) {
                state.toggleParagraphStyle(ParagraphStyle(textAlign = TextAlign.Center))
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.AutoMirrored.Default.FormatAlignRight,
                "Align Right",
                isRightAlign
            ) {
                state.toggleParagraphStyle(ParagraphStyle(textAlign = TextAlign.Right))
            }
            ToolbarIconButton(
                modifier = Modifier.width(itemWidth),
                Icons.Default.FormatAlignJustify,
                "Justify",
                isJustifyAlign
            ) {
                state.toggleParagraphStyle(ParagraphStyle(textAlign = TextAlign.Justify))
            }
        }
    }
}


private val quillSizeMap = mapOf(
    "small" to "12px",
    "large" to "20px",
    "huge" to "28px"
)

fun quillToComposeHtml(html: String): String {
    var processed = html

    // Replace font classes (ql-font-*)
    processed = processed.replace(Regex("class=\"ql-font-([^\"]+)\"")) { match ->
        val font = match.groupValues[1].replace("-", " ") // e.g. times-new-roman → Times New Roman
        "style=\"font-family:${font.replaceFirstChar { it.uppercase() }};\""
    }

    // Replace size classes (ql-size-*)
    processed = processed.replace(Regex("class=\"ql-size-([^\"]+)\"")) { match ->
        val sizeKey = match.groupValues[1]
        val sizeValue = quillSizeMap[sizeKey] ?: "16px" // fallback
        "style=\"font-size:$sizeValue;\""
    }

    return processed
}

fun composeToQuillHtml(html: String): String {
    var processed = html

    // Convert font-family back to ql-font-*
    processed = processed.replace(Regex("style=\"font-family:([^;]+);\"")) { match ->
        val font = match.groupValues[1].trim().lowercase().replace(" ", "-")
        "class=\"ql-font-$font\""
    }

    // Convert font-size back to ql-size-*
    quillSizeMap.forEach { (key, value) ->
        processed = processed.replace("style=\"font-size:$value;\"", "class=\"ql-size-$key\"")
    }

    return processed
}