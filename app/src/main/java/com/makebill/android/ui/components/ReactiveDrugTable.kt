package com.makebill.android.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.makebill.android.data.model.DrugItem
import com.makebill.android.ui.theme.*

@Composable
fun ReactiveDrugTable(
    modifier: Modifier = Modifier,
    drugs: List<DrugItem>,
    onIncrement: (Long) -> Unit,
    onDecrement: (Long) -> Unit,
    onUpdateQty: (Long, Int) -> Unit,
    onDelete: (Long) -> Unit
) {
    var showEditQtyDialog by remember { mutableStateOf<DrugItem?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(TableHeaderBg.copy(alpha = 0.5f))
    ) {
        val horizontalScrollState = rememberScrollState()

        Column(modifier = Modifier.fillMaxSize()) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(horizontalScrollState)
                    .background(TableHeaderBg)
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TableHeaderCell("STT", 45.dp, TextAlign.Center)
                TableHeaderCell("Tên thuốc", 160.dp, TextAlign.Left)
                TableHeaderCell("Thương hiệu", 100.dp, TextAlign.Left)
                TableHeaderCell("Quy cách", 100.dp, TextAlign.Left)
                TableHeaderCell("Số lượng", 130.dp, TextAlign.Center)
                TableHeaderCell("Hành động", 70.dp, TextAlign.Center)
            }

            if (drugs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Chưa có thuốc nào trong danh sách",
                        style = AppTypography.bodyMedium,
                        color = TextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .horizontalScroll(horizontalScrollState)
                        .testTag("DrugList")
                ) {
                    items(drugs, key = { it.id }) { item ->
                        var isVisible by remember { mutableStateOf(true) }

                        AnimatedVisibility(
                            visible = isVisible,
                            exit = shrinkVertically(animationSpec = tween(durationMillis = 300))
                        ) {
                            DrugRow(
                                item = item,
                                onIncrement = { onIncrement(item.id) },
                                onDecrement = { onDecrement(item.id) },
                                onEditQty = { showEditQtyDialog = item },
                                onDelete = {
                                    isVisible = false
                                    // Delay to let shrink animation complete
                                    onDelete(item.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Direct Quantity Edit Dialog
    showEditQtyDialog?.let { item ->
        var qtyInput by remember { mutableStateOf(item.quantity.toString()) }
        AlertDialog(
            onDismissRequest = { showEditQtyDialog = null },
            title = { Text("Nhập số lượng", style = AppTypography.titleLarge, color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = qtyInput,
                    onValueChange = { qtyInput = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                    modifier = Modifier.testTag("QtyInputDialog")
                )
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.testTag("QtyDialogConfirmButton"),
                    onClick = {
                        val parsed = qtyInput.toIntOrNull()
                        if (parsed != null && parsed > 0) {
                            onUpdateQty(item.id, parsed)
                        }
                        showEditQtyDialog = null
                    }
                ) {
                    Text("OK", color = NeonCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditQtyDialog = null }) {
                    Text("Hủy", color = TextSecondary)
                }
            },
            containerColor = TableHeaderBg,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun TableHeaderCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    textAlign: TextAlign
) {
    Text(
        text = text,
        style = AppTypography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
        color = TextPrimary,
        textAlign = textAlign,
        modifier = Modifier.width(width).padding(horizontal = 4.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun DrugRow(
    item: DrugItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onEditQty: () -> Unit,
    onDelete: () -> Unit
) {
    val bgColor = if (item.stt % 2 == 0) RowAlternateBg else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(vertical = 10.dp)
            .testTag("DrugRow_${item.stt}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // STT
        Text(
            text = item.stt.toString(),
            style = AppTypography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(45.dp).padding(horizontal = 4.dp)
        )

        // Tên thuốc
        Text(
            text = item.name,
            style = AppTypography.bodyMedium.copy(color = TextPrimary, fontWeight = FontWeight.Medium),
            textAlign = TextAlign.Left,
            modifier = Modifier.width(160.dp).padding(horizontal = 4.dp).testTag("DrugNameCell_${item.stt}"),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        // Thương hiệu
        Text(
            text = item.brand,
            style = AppTypography.bodyMedium,
            textAlign = TextAlign.Left,
            modifier = Modifier.width(100.dp).padding(horizontal = 4.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        // Quy cách
        Text(
            text = item.quyCach,
            style = AppTypography.bodyMedium,
            textAlign = TextAlign.Left,
            modifier = Modifier.width(100.dp).padding(horizontal = 4.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        // Quantity Adjuster
        Row(
            modifier = Modifier.width(130.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDecrement,
                modifier = Modifier
                    .size(28.dp)
                    .background(Color(0x1AFFFFFF), CircleShape)
                    .testTag("DecrementButton_${item.stt}"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = TextPrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Decrement",
                    modifier = Modifier.size(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .width(44.dp)
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0x0DFFFFFF))
                    .clickable { onEditQty() }
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.quantity.toString(),
                    style = AppTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = NeonCyan,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("QtyCell_${item.stt}")
                )
            }

            IconButton(
                onClick = onIncrement,
                modifier = Modifier
                    .size(28.dp)
                    .background(Color(0x1AFFFFFF), CircleShape)
                    .testTag("IncrementButton_${item.stt}"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = TextPrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Increment",
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Action: Delete
        Box(
            modifier = Modifier.width(70.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp).testTag("DeleteButton_${item.stt}"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = AccentRed)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Item",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
