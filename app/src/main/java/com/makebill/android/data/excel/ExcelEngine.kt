package com.makebill.android.data.excel

import com.makebill.android.data.model.DrugItem
import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.*
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object ExcelEngine {
    private fun getCellValueAsString(cell: Cell?): String {
        if (cell == null) return ""
        return when (cell.cellType) {
            CellType.STRING -> cell.stringCellValue
            CellType.NUMERIC -> {
                val d = cell.numericCellValue
                if (d == d.toInt().toDouble()) {
                    d.toInt().toString()
                } else {
                    d.toString()
                }
            }
            CellType.BOOLEAN -> cell.booleanCellValue.toString()
            CellType.FORMULA -> {
                try {
                    cell.stringCellValue ?: ""
                } catch (e: Exception) {
                    try {
                        cell.numericCellValue.toString()
                    } catch (e2: Exception) {
                        ""
                    }
                }
            }
            else -> ""
        }.trim()
    }

    fun generateExcel(items: List<DrugItem>, outputPath: String) {
        FileOutputStream(File(outputPath)).use { out ->
            generateExcel(items, out)
        }
    }

    fun generateExcel(items: List<DrugItem>, outputStream: java.io.OutputStream) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Sheet1")
        sheet.isDisplayGridlines = true

        val colorMap = DefaultIndexedColorMap()

        // Colors
        val headerBgColor = XSSFColor(byteArrayOf(0xE2.toByte(), 0xE8.toByte(), 0xF0.toByte()), colorMap)
        val headerTextColor = XSSFColor(byteArrayOf(0x1A.toByte(), 0x20.toByte(), 0x2C.toByte()), colorMap)
        val headerBorderColor = XSSFColor(byteArrayOf(0xCB.toByte(), 0xD5.toByte(), 0xE1.toByte()), colorMap)
        val dataBorderColor = XSSFColor(byteArrayOf(0xE2.toByte(), 0xE8.toByte(), 0xF0.toByte()), colorMap)

        // Fonts
        val headerFont = workbook.createFont().apply {
            bold = true
            fontHeightInPoints = 11.toShort()
            fontName = "Inter"
            setColor(headerTextColor)
        }

        val dataFont = workbook.createFont().apply {
            fontHeightInPoints = 10.toShort()
            fontName = "Inter"
        }

        // Header style
        val headerStyle = workbook.createCellStyle().apply {
            setFont(headerFont)
            setFillForegroundColor(headerBgColor)
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
            
            borderTop = BorderStyle.THIN
            borderBottom = BorderStyle.THIN
            borderLeft = BorderStyle.THIN
            borderRight = BorderStyle.THIN
            
            setTopBorderColor(headerBorderColor)
            setBottomBorderColor(headerBorderColor)
            setLeftBorderColor(headerBorderColor)
            setRightBorderColor(headerBorderColor)
        }

        // Data Left Style
        val dataLeftStyle = workbook.createCellStyle().apply {
            setFont(dataFont)
            alignment = HorizontalAlignment.LEFT
            verticalAlignment = VerticalAlignment.CENTER
            
            borderTop = BorderStyle.THIN
            borderBottom = BorderStyle.THIN
            borderLeft = BorderStyle.THIN
            borderRight = BorderStyle.THIN
            
            setTopBorderColor(dataBorderColor)
            setBottomBorderColor(dataBorderColor)
            setLeftBorderColor(dataBorderColor)
            setRightBorderColor(dataBorderColor)
        }

        // Data Center Style
        val dataCenterStyle = workbook.createCellStyle().apply {
            setFont(dataFont)
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
            
            borderTop = BorderStyle.THIN
            borderBottom = BorderStyle.THIN
            borderLeft = BorderStyle.THIN
            borderRight = BorderStyle.THIN
            
            setTopBorderColor(dataBorderColor)
            setBottomBorderColor(dataBorderColor)
            setLeftBorderColor(dataBorderColor)
            setRightBorderColor(dataBorderColor)
        }

        // Write headers
        val headers = listOf("STT", "Tên thuốc", "Thương hiệu", "Quy cách", "Số lượng")
        val headerRow = sheet.createRow(0)
        headerRow.heightInPoints = 26f
        for (i in headers.indices) {
            val cell = headerRow.createCell(i)
            cell.setCellValue(headers[i])
            cell.cellStyle = headerStyle
        }

        // Write data
        for (i in items.indices) {
            val item = items[i]
            val row = sheet.createRow(i + 1)
            row.heightInPoints = 20f

            val cellStt = row.createCell(0).apply {
                setCellValue(item.stt.toDouble())
                cellStyle = dataCenterStyle
            }
            val cellName = row.createCell(1).apply {
                setCellValue(item.name)
                cellStyle = dataLeftStyle
            }
            val cellBrand = row.createCell(2).apply {
                setCellValue(item.brand)
                cellStyle = dataLeftStyle
            }
            val cellQuyCach = row.createCell(3).apply {
                setCellValue(item.quyCach)
                cellStyle = dataLeftStyle
            }
            val cellQty = row.createCell(4).apply {
                setCellValue(item.quantity.toDouble())
                cellStyle = dataCenterStyle
            }
        }

        // Auto-fit column widths
        for (c in 0..4) {
            var maxLen = 10
            for (r in 0..sheet.lastRowNum) {
                val row = sheet.getRow(r) ?: continue
                val cell = row.getCell(c) ?: continue
                val cellVal = getCellValueAsString(cell)
                val runeLen = if (cellVal.isNotEmpty()) cellVal.codePointCount(0, cellVal.length) else 0
                val byteLen = cellVal.toByteArray(Charsets.UTF_8).size
                var calculatedLen = runeLen.toDouble()
                if (byteLen > runeLen) {
                    calculatedLen *= 1.15
                }
                val intLen = calculatedLen.toInt()
                if (intLen > maxLen) {
                    maxLen = intLen
                }
            }
            val finalWidth = maxLen + 4
            sheet.setColumnWidth(c, finalWidth * 256)
        }

        // Save
        workbook.write(outputStream)
        workbook.close()
    }

    fun importExcel(filePath: String): List<DrugItem> {
        val file = File(filePath)
        if (!file.exists()) throw IllegalArgumentException("file does not exist")

        return FileInputStream(file).use { fis ->
            importExcel(fis)
        }
    }

    fun importExcel(inputStream: java.io.InputStream): List<DrugItem> {
        val workbook = XSSFWorkbook(inputStream)
        if (workbook.numberOfSheets == 0) {
            throw IllegalArgumentException("no sheets found in excel file")
        }

        val sheet = workbook.getSheet("Sheet1") ?: workbook.getSheetAt(0)
        if (sheet.physicalNumberOfRows < 1) {
            throw IllegalArgumentException("Excel file does not match the standard template")
        }

        val headerRow = sheet.getRow(0) ?: throw IllegalArgumentException("Excel file does not match the standard template")
        val numCells = headerRow.lastCellNum.toInt()
        val headers = mutableListOf<String>()
        for (c in 0 until numCells) {
            headers.add(getCellValueAsString(headerRow.getCell(c)))
        }

        val isLegacy = if (headers.size == 4) {
            if (headers[0] == "STT" && headers[1] == "Tên thuốc" && headers[2] == "Quy cách" && headers[3] == "Số lượng") {
                true
            } else {
                throw IllegalArgumentException("Excel file does not match the standard template")
            }
        } else if (headers.size >= 5) {
            if (headers[0] != "STT" || headers[1] != "Tên thuốc" || headers[2] != "Thương hiệu" || headers[3] != "Quy cách" || headers[4] != "Số lượng") {
                throw IllegalArgumentException("Excel file does not match the standard template")
            }
            false
        } else {
            throw IllegalArgumentException("Excel file does not match the standard template")
        }

        val items = mutableListOf<DrugItem>()
        for (r in 1..sheet.lastRowNum) {
            val row = sheet.getRow(r) ?: continue

            // Check if row is completely empty
            var isEmpty = true
            for (c in 0 until row.lastCellNum) {
                val cellVal = getCellValueAsString(row.getCell(c))
                if (cellVal.isNotEmpty()) {
                    isEmpty = false
                    break
                }
            }
            if (isEmpty) continue

            val sttVal = getCellValueAsString(row.getCell(0))
            val nameVal = getCellValueAsString(row.getCell(1))
            var brandVal = ""
            var quyCachVal = ""
            var qtyVal = ""

            if (isLegacy) {
                quyCachVal = getCellValueAsString(row.getCell(2))
                qtyVal = getCellValueAsString(row.getCell(3))
            } else {
                brandVal = getCellValueAsString(row.getCell(2))
                quyCachVal = getCellValueAsString(row.getCell(3))
                qtyVal = getCellValueAsString(row.getCell(4))
            }

            val stt = sttVal.toDoubleOrNull()?.toInt() ?: sttVal.toIntOrNull() ?: throw IllegalArgumentException("invalid STT format: $sttVal")
            val qty = qtyVal.toDoubleOrNull()?.toInt() ?: qtyVal.toIntOrNull() ?: throw IllegalArgumentException("invalid quantity format: $qtyVal")
            if (qty < 1) {
                throw IllegalArgumentException("invalid quantity format: $qtyVal")
            }

            if (brandVal == "Dược phẩm An Thiên (A.T PHARMA CORP)") {
                brandVal = "An Thiên"
            }

            items.add(DrugItem(stt, nameVal, brandVal, quyCachVal, qty))
        }
        workbook.close()
        return items
    }
}
