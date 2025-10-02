package com.example.weatec.features.email_templates.presentation.edit_Email_template

import WebViewQuillEditor
import android.R.attr.textColor
import android.R.attr.value
import android.system.Os.link
import android.text.TextUtils.substring
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.filled.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatec.R
import com.example.weatec.core.data.DefaultUiEvent
import com.example.weatec.core.presentation.AppFilledButton
import com.example.weatec.core.presentation.AppOutlinedFilledButton
import com.example.weatec.core.presentation.CustomElevatedCard
import com.example.weatec.core.presentation.FormTextField
import com.example.weatec.core.presentation.NavBar
import com.example.weatec.core.presentation.ProgressDialog
import com.example.weatec.core.utils.NotEmptyValidator
import com.example.weatec.core.utils.SideBorder
import com.example.weatec.core.utils.Validator
import com.example.weatec.core.utils.drawBorder
import com.example.weatec.features.email_templates.data.EmailTemplate
import com.example.weatec.features.email_templates.presentation.PreviewEmailTemplateDialog
import com.example.weatec.ui.theme.LocalColors
import com.example.weatec.ui.theme.primaryFontFamily
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditor
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditorDefaults
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun EditEmailTemplateScreen(
    viewModel: EditEmailTemplateViewModel = hiltViewModel(),
    template: EmailTemplate? = null,
    onBackClick: () -> Unit,
    onEdit: () -> Unit
) {

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.populate(template)
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is DefaultUiEvent.Loading -> {
                    viewModel.showLoader.value = true
                }

                is DefaultUiEvent.Success -> {
                    viewModel.showLoader.value = false
                }

                is DefaultUiEvent.SuccessWithMessage -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    onEdit()
                }

                is DefaultUiEvent.Error -> {
                    viewModel.showLoader.value = false
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                else -> {}
            }
        }
    }



    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        NavBar(
            stringResource(
                id = if (template != null) R.string.edit_email_template else R.string.new_email_template
            ), onLeftClick = {
                onBackClick()
            }, rightView = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            })

        Column(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_screens))
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_content))
        ) {

            if (viewModel.isPopulated.value) {
                CustomElevatedCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.padding_cards_content)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
                    ) {
                        FormTextField(
                            viewModel.templateName.value,
                            onValueChange = { viewModel.templateName.value = it },
                            label = stringResource(R.string.template_name) + "*",
                            validator = NotEmptyValidator(stringResource(R.string.template_name)),
                            isFormSubmit = viewModel.validateForm.value,
                        )

                        FormTextField(
                            viewModel.templateDescription.value,
                            onValueChange = { viewModel.templateDescription.value = it },
                            label = stringResource(R.string.template_description) + "*",
                            validator = NotEmptyValidator(stringResource(R.string.template_description)),
                            isFormSubmit = viewModel.validateForm.value,
                        )

                        FormTextField(
                            viewModel.templateSubject.value,
                            onValueChange = { viewModel.templateSubject.value = it },
                            label = stringResource(R.string.subject) + "*",
                            validator = NotEmptyValidator(stringResource(R.string.subject)),
                            isFormSubmit = viewModel.validateForm.value,
                        )

                        FormTextField(
                            viewModel.templateFrom.value,
                            onValueChange = { viewModel.templateFrom.value = it },
                            label = stringResource(R.string.sender_name)
                        )

                        QuillEditor(
                            viewModel.body.value,
                            {
                                viewModel.body.value = it
                            },
                            showCodes = template != null,
                            validator = NotEmptyValidator("Email Message"),
                            isFormSubmit = viewModel.validateForm.value,
                        )
                    }
                }

                AppFilledButton(text = "Save", modifier = Modifier.fillMaxWidth()) {
                    viewModel.validateForm(template ?: EmailTemplate())?.let {
                            viewModel.save(it)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

        }
    }

    if (viewModel.showLoader.value) {
        ProgressDialog()
    }

}

@Composable
fun QuillEditor(
    initialText: String,
    onTextChange: (String) -> Unit,
    showCodes: Boolean = true,
    validator: Validator<String>? = null,
    isFormSubmit: Boolean = false,
) {

    val insertFlow = remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val isDarkTheme = isSystemInDarkTheme()

    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }


    LaunchedEffect(isFormSubmit) {
        if (isFormSubmit) {
            val result = validator?.validate(initialText)
            errorMessage = result?.errorMessage
        }
    }

//    LaunchedEffect(requestHtml.value) {
//        if (requestHtml.value) {
//            println("Launch")
////            requestFlow.emit(Unit)
//            requestHtml.value = false
//        }
//    }

    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_between_form_components))
    ) {
        Column(
            modifier = Modifier, verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Email Message*", style = TextStyle(
                    color = LocalColors.current.dialogColor,
                    fontFamily = primaryFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            )
            Box(
                modifier = Modifier.height(400.dp)
            ) {
                WebViewQuillEditor(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            1.dp,
                            color = when {
                                errorMessage != null -> MaterialTheme.colorScheme.error
                                else -> LocalColors.current.textFieldHint
                            },
                            RoundedCornerShape(dimensionResource(R.dimen.padding_8))
                        ),
                    initialHtml = initialText,
                    onLinkClick = { href ->
                        println("Link clicked: $href")
                    },
                    insertPlaceholder = insertFlow.value,
                    onHtmlReceived = { html ->
                        val it = stripHtml(html)
                        onTextChange(html)
                        val result = validator?.validate(it)
                        errorMessage = result?.errorMessage
                    },
                    isDarkTheme = isDarkTheme
                )
            }
            if (!errorMessage.isNullOrEmpty()) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    fontFamily = primaryFontFamily,
                )
            }
        }

        if (showCodes) {
            Column(
                modifier = Modifier, verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(R.string.short_codes), style = TextStyle(
                        color = LocalColors.current.dialogColor,
                        fontFamily = primaryFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                )

                val placeholders = listOf(
                    "{order_id}",
                    "{first_name}",
                    "{Payment_mod}",
                    "{Payment_address}",
                    "{order_id}",
                    "{first_name}",
                    "{Payment_mod}",
                    "{Payment_address}",
                    "{order_id}",
                    "{first_name}",
                    "{Payment_mod}",
                    "{Payment_address}"
                )
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    maxItemsInEachRow = Int.MAX_VALUE,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    placeholders.forEach { item ->
                        AppOutlinedFilledButton(
                            modifier = Modifier
                                .height(30.dp)
                                .padding(horizontal = 4.dp),
                            text = item,
                            contentPadding = PaddingValues(vertical = 0.dp, horizontal = 4.dp),
                            textStyle = TextStyle(
                                fontSize = 12.sp,
                                color = LocalColors.current.dialogColor
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = LocalColors.current.dialogColor,
                            ),
                        ) {
                            scope.launch {
                                insertFlow.value = item
                                delay(100)
                                insertFlow.value = null
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun stripHtml(input: String): String {
    return input.replace(Regex("<[^>]*>"), "").trim()
}