package com.gks.koreanvisa.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** The declaration notice text printed above the signature line on the paper form. */
@Composable
fun DeclarationNotice() {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Declaration / 서약",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = "I declare that I agree with the notice above, that the statements made in this " +
                    "application are true and correct, and that I will comply with the Immigration Act " +
                    "of the Republic of Korea.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp),
            )
            Text(
                text = "본인은 위의 유의사항에 동의하며, 이 신청서에 기재된 내용이 거짓 없이 정확하게 작성되었음을 " +
                    "확인하고, 대한민국 「출입국관리법」을 준수할 것을 서약합니다.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

/** Required agreement checkbox for the declaration. */
@Composable
fun AgreementCheckbox(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, onValueChange = onChange, role = Role.Checkbox)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(
            text = "I agree to the declaration / 위 서약에 동의합니다 *",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}
