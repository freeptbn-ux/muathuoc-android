package com.makebill.android.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.makebill.android.data.model.DrugItem
import com.makebill.android.ui.components.GlassCard
import com.makebill.android.ui.components.ManualAddDialog
import com.makebill.android.ui.components.ReactiveDrugTable
import com.makebill.android.ui.theme.*
import com.makebill.android.ui.viewmodel.DrugViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DrugViewModel,
    onImportExcel: () -> Unit,
    onExportExcel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val drugs by viewModel.drugList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var urlInput by remember { mutableStateOf("") }
    var defaultQuantity by remember { mutableStateOf(1) }
    var showManualDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header / App Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Drugs Maker",
                        style = AppTypography.displayLarge.copy(
                            fontSize = 28.sp,
                            brush = Brush.linearGradient(
                                colors = listOf(NeonCyan, NeonPurple)
                            )
                        ),
                        modifier = Modifier.testTag("AppTitle")
                    )
                    Text(
                        text = "Trình quản lý & Tạo hóa đơn thuốc",
                        style = AppTypography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // Top Console: URL Parser input and default quantity counter
            GlassCard(
                modifier = Modifier.fillMaxWidth().testTag("TopConsoleCard")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "NHẬP TỪ WEBSITE (trungtamthuoc.com)",
                        style = AppTypography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NeonCyan
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            placeholder = { Text("Dán link chi tiết sản phẩm...", color = TextSecondary) },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(color = TextPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("UrlInputField"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = CardBorderGlass,
                                focusedContainerColor = Color(0x0DFFFFFF),
                                unfocusedContainerColor = Color(0x0DFFFFFF)
                            )
                        )

                        // Companion starting quantity counter
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x1AFFFFFF))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = { if (defaultQuantity > 1) defaultQuantity-- },
                                modifier = Modifier.size(24.dp).testTag("DefaultQtyDecrement")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Decrease Default Qty",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Text(
                                text = defaultQuantity.toString(),
                                style = AppTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = NeonCyan,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp)
                                    .testTag("DefaultQtyValue")
                            )

                            IconButton(
                                onClick = { defaultQuantity++ },
                                modifier = Modifier.size(24.dp).testTag("DefaultQtyIncrement")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Increase Default Qty",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (urlInput.isNotBlank()) {
                                    viewModel.fetchAndAddFromUrl(urlInput, defaultQuantity)
                                    urlInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = BackgroundDark
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("ParseUrlButton")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Parse Link",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tải", fontWeight = FontWeight.Bold, color = BackgroundDark)
                        }
                    }
                }
            }

            // Quick Action Bar
            Row(
                modifier = Modifier.fillMaxWidth().testTag("QuickActionBar"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Nhập danh sách mẫu
                Button(
                    onClick = {
                        val mockList = listOf(
                            DrugItem(stt = 1, name = "Panadol Extra", brand = "GSK", quyCach = "Hộp 12 vỉ", quantity = 2, id = 0L),
                            DrugItem(stt = 2, name = "Hapacol 250", brand = "Dược Hậu Giang", quyCach = "Hộp 24 gói", quantity = 5, id = 0L),
                            DrugItem(stt = 3, name = "Decolgen Forte", brand = "United Pharma", quyCach = "Hộp 100 viên", quantity = 3, id = 0L)
                        )
                        viewModel.importFromList(mockList)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ImportListButton"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nhập mẫu", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // Thêm thủ công
                Button(
                    onClick = { showManualDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonPurple,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ManualAddButton"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Thêm", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // Xóa tất cả
                Button(
                    onClick = { viewModel.clearList() },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ClearAllButton"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Xóa hết", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            // Quick Action Bar - Row 2 (SAF Excel Import/Export)
            Row(
                modifier = Modifier.fillMaxWidth().testTag("ExcelActionBar"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Nhập Excel
                Button(
                    onClick = onImportExcel,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)), // Forest Green
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ImportExcelButton"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nhập Excel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // Xuất Excel
                Button(
                    onClick = onExportExcel,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)), // Indigo
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ExportExcelButton"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Xuất Excel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            // Main Spreadsheet Grid
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("TableContainer")
            ) {
                ReactiveDrugTable(
                    drugs = drugs,
                    onIncrement = { viewModel.incrementQuantity(it) },
                    onDecrement = { viewModel.decrementQuantity(it) },
                    onUpdateQty = { id, qty -> viewModel.updateQuantity(id, qty) },
                    onDelete = { viewModel.deleteDrug(it) }
                )
            }
        }

        // Floating Glassmorphic Spinner Loading Overlay
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier.width(220.dp).testTag("LoadingSpinnerCard"),
                    padding = 24.dp
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = NeonCyan,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Đang tải dữ liệu...",
                            style = AppTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Vui lòng đợi trong giây lát",
                            style = AppTypography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Error message popup
        errorMessage?.let { error ->
            AlertDialog(
                onDismissRequest = { viewModel.clearError() },
                icon = { Icon(Icons.Default.Info, contentDescription = null, tint = AccentRed) },
                title = { Text("Lỗi tải trang", style = AppTypography.titleLarge, color = TextPrimary) },
                text = { Text(error, style = AppTypography.bodyMedium, color = TextSecondary) },
                confirmButton = {
                    Button(
                        onClick = { viewModel.clearError() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                    ) {
                        Text("OK", color = BackgroundDark)
                    }
                },
                containerColor = TableHeaderBg,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("ErrorDialog")
            )
        }

        // Manual Add Dialog popup
        if (showManualDialog) {
            ManualAddDialog(
                onDismiss = { showManualDialog = false },
                onConfirm = { name, brand, quyCach, qty ->
                    viewModel.addDrug(name, brand, quyCach, qty)
                }
            )
        }
    }
}
