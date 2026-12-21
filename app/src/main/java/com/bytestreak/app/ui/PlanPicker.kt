package com.bytestreak.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bytestreak.app.model.PracticePlan

@Composable
fun PlanPicker(current: PracticePlan, onDismiss: () -> Unit, onSelect: (PracticePlan) -> Unit) {
    val custom = current.takeUnless { it in PracticePlan.options }
    var url by rememberSaveable { mutableStateOf(custom?.url.orEmpty()) }
    var name by rememberSaveable { mutableStateOf(custom?.name.orEmpty()) }
    val plan = PracticePlan.custom(name, url)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择练习题单") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("组件和提醒会打开所选题单。每天通过任意一题即可打卡。")
                PracticePlan.options.forEach { option ->
                    Text(
                        text = (if (option == current) "✓  " else "    ") + option.name,
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(option) }
                            .padding(vertical = 14.dp),
                    )
                }
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it.take(512) },
                    singleLine = true,
                    label = { Text("自定义力扣国服题单链接") },
                    isError = url.isNotBlank() && plan == null,
                    supportingText = { Text("支持 leetcode.cn 的 studyplan、problem-list 和 list 链接") },
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(20) },
                    singleLine = true,
                    label = { Text("题单名称（可选）") },
                )
            }
        },
        confirmButton = {
            TextButton(enabled = plan != null, onClick = { plan?.let(onSelect) }) {
                Text("使用自定义题单")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}
