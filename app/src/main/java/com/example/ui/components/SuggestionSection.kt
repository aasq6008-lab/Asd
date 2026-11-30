package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ArabicFormatting
import com.example.model.FeatureSuggestion
import com.example.model.SuggestionCategory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SuggestionSectionBlock(
    suggestions: List<FeatureSuggestion>,
    useArabicDigits: Boolean,
    onSubmitSuggestion: (category: String, title: String, details: String) -> Unit,
    onDeleteSuggestion: (String) -> Unit,
    onShowStatusMessage: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val supportNumber = stringResource(R.string.support_whatsapp_number)

    fun sendViaWhatsApp(category: String, title: String, details: String) {
        val message = buildString {
            appendLine("السلام عليكم، لدي اقتراح جديد لتطوير تطبيق درب النجاة:")
            appendLine("التصنيف: $category")
            if (title.isNotBlank()) appendLine("العنوان: $title")
            if (details.isNotBlank()) appendLine("التفاصيل: $details")
        }.trim()
        val uri = Uri.parse("https://wa.me/963994688489?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            clipboardManager.setText(AnnotatedString(message))
            onShowStatusMessage("تم حفظ الاقتراح ونسخ نصه، يمكنك إرساله لرقم الدعم $supportNumber")
        } catch (_: Exception) {
            clipboardManager.setText(AnnotatedString(message))
            onShowStatusMessage("تم حفظ الاقتراح ونسخ نصه لإرساله للدعم")
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.Lightbulb,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.suggest_section_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.suggest_section_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            FilledTonalButton(
                onClick = { showDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_suggestion_dialog_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AddCircleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.suggest_add_button))
            }

            if (suggestions.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                Text(
                    text = ArabicFormatting.localizeDigits(
                        "اقتراحاتي المحفوظة (${suggestions.size})",
                        useArabicDigits
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.forEach { suggestion ->
                        SuggestionItemCard(
                            suggestion = suggestion,
                            useArabicDigits = useArabicDigits,
                            onSendWhatsApp = {
                                sendViaWhatsApp(
                                    category = suggestion.category,
                                    title = suggestion.title,
                                    details = suggestion.details
                                )
                            },
                            onDelete = { onDeleteSuggestion(suggestion.id) }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        FeatureSuggestionDialog(
            onDismiss = { showDialog = false },
            onSaveOnly = { category, title, details ->
                onSubmitSuggestion(category, title, details)
                showDialog = false
            },
            onSaveAndSendWhatsApp = { category, title, details ->
                onSubmitSuggestion(category, title, details)
                showDialog = false
                sendViaWhatsApp(category, title, details)
            }
        )
    }
}

@Composable
private fun SuggestionItemCard(
    suggestion: FeatureSuggestion,
    useArabicDigits: Boolean,
    onSendWhatsApp: () -> Unit,
    onDelete: () -> Unit
) {
    val dateText = remember(suggestion.createdAtMillis, useArabicDigits) {
        if (suggestion.createdAtMillis <= 0L) {
            ""
        } else {
            val fmt = SimpleDateFormat("yyyy/MM/dd", Locale("ar"))
            ArabicFormatting.localizeDigits(fmt.format(Date(suggestion.createdAtMillis)), useArabicDigits)
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = suggestion.category,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (dateText.isNotEmpty()) {
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = suggestion.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            if (suggestion.details.isNotBlank() && suggestion.details != suggestion.title) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = suggestion.details,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onSendWhatsApp,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "إرسال عبر واتساب",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "حذف الاقتراح",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeatureSuggestionDialog(
    onDismiss: () -> Unit,
    onSaveOnly: (category: String, title: String, details: String) -> Unit,
    onSaveAndSendWhatsApp: (category: String, title: String, details: String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(SuggestionCategory.NEW_FEATURE) }
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    val isValid = title.isNotBlank() || details.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اقتراح شيء جديد في التطبيق") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "تصنيف الاقتراح",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SuggestionCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.arabicTitle) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الاقتراح") },
                    placeholder = { Text("مثال: إضافة قراءة القرآن أو ورد يومي") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("suggestion_title_input")
                )

                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("تفاصيل الاقتراح (اختياري)") },
                    placeholder = { Text("اشرح كيف تود أن تعمل الميزة...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("suggestion_details_input")
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        onSaveAndSendWhatsApp(selectedCategory.arabicTitle, title, details)
                    },
                    enabled = isValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("suggestion_send_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حفظ وإرسال عبر واتساب")
                }

                OutlinedButton(
                    onClick = {
                        onSaveOnly(selectedCategory.arabicTitle, title, details)
                    },
                    enabled = isValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("suggestion_save_only_button")
                ) {
                    Text("حفظ في قائمة اقتراحاتي")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
