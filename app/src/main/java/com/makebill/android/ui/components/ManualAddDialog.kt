package com.makebill.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.makebill.android.ui.theme.*

@Composable
fun ManualAddDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var quyCach by remember { mutableStateOf("") }
    var quantityInput by remember { mutableStateOf("1") }

    var nameError by remember { mutableStateOf(false) }
    var quantityError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Thêm thuốc thủ công",
                style = AppTypography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tên thuốc
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (nameError && it.isNotBlank()) nameError = false
                    },
                    label = { Text("Tên thuốc (*)") },
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Tên thuốc không được để trống", color = AccentRed) }
                    } else null,
                    textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("InputDrugName"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = CardBorderGlass,
                        focusedLabelColor = NeonCyan,
                        unfocusedLabelColor = TextSecondary
                    )
                )

                // Thương hiệu
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Thương hiệu") },
                    textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("InputBrand"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = CardBorderGlass,
                        focusedLabelColor = NeonCyan,
                        unfocusedLabelColor = TextSecondary
                    )
                )

                // Quy cách
                OutlinedTextField(
                    value = quyCach,
                    onValueChange = { quyCach = it },
                    label = { Text("Quy cách") },
                    textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("InputQuyCach"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = CardBorderGlass,
                        focusedLabelColor = NeonCyan,
                        unfocusedLabelColor = TextSecondary
                    )
                )

                // Số lượng
                OutlinedTextField(
                    value = quantityInput,
                    onValueChange = {
                        quantityInput = it
                        if (quantityError && (it.toIntOrNull() ?: 0) > 0) quantityError = false
                    },
                    label = { Text("Số lượng (*)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = quantityError,
                    supportingText = if (quantityError) {
                        { Text("Số lượng phải là số nguyên dương", color = AccentRed) }
                    } else null,
                    textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("InputQuantity"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = CardBorderGlass,
                        focusedLabelColor = NeonCyan,
                        unfocusedLabelColor = TextSecondary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                modifier = Modifier.testTag("DialogConfirmAddButton"),
                onClick = {
                    val isNameInvalid = name.isBlank()
                    val qty = quantityInput.toIntOrNull()
                    val isQtyInvalid = qty == null || qty <= 0

                    nameError = isNameInvalid
                    quantityError = isQtyInvalid

                    if (!isNameInvalid && !isQtyInvalid) {
                        onConfirm(name, brand, quyCach, qty!!)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = BackgroundDark)
            ) {
                Text("Lưu", style = AppTypography.titleMedium.copy(fontWeight = FontWeight.Bold, color = BackgroundDark))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
            ) {
                Text("Hủy", style = AppTypography.titleMedium)
            }
        },
        containerColor = TableHeaderBg,
        shape = RoundedCornerShape(16.dp)
    )
}
