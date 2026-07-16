package com.gks.koreanvisa.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gks.koreanvisa.core.model.FormSection
import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.pdf.buildPdfContent
import com.gks.koreanvisa.core.validation.validate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    app: VisaApplication,
    onBack: () -> Unit,
    onEditSection: (Int) -> Unit,
    onExport: () -> Unit,
) {
    val content = buildPdfContent(app)
    val errors = validate(app)
    val complete = errors.isEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Review & Export / 검토 및 내보내기") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            // Completeness banner.
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                if (complete) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                    Text("  All required fields complete / 모든 필수 항목 완료",
                        style = MaterialTheme.typography.titleSmall)
                } else {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text("  ${errors.size} field(s) need attention / ${errors.size}개 항목 확인 필요",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error)
                }
            }

            content.sections.forEachIndexed { index, section ->
                val sectionErrors = errors.filter { it.section == FormSection.entries[index] }
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = { onEditSection(index) }) { Text("Edit / 수정") }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        section.fields.forEach { field ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                Text(
                                    text = "${field.labelEn} / ${field.labelKo}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(0.5f),
                                )
                                Text(
                                    text = field.value.ifBlank { "—" },
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(0.5f),
                                )
                            }
                        }
                        if (sectionErrors.isNotEmpty()) {
                            sectionErrors.forEach {
                                Text("• ${it.message}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onExport,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Text("  Export PDF / PDF 내보내기")
            }
            if (!complete) {
                Text(
                    text = "You can export now, but the visa office may reject an incomplete form.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}
