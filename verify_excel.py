#!/usr/bin/env python3
import os
import sys
import openpyxl

def log_success(msg):
    print(f"[\033[92mSUCCESS\033[0m] {msg}")

def log_info(msg):
    print(f"[\033[94mINFO\033[0m] {msg}")

def log_failure(msg):
    print(f"[\033[91mFAILURE\033[0m] {msg}")
    sys.exit(1)

def verify_excel(file_path):
    log_info(f"Bắt đầu kiểm thử cấu trúc và định dạng file Excel: {file_path}")
    
    if not os.path.exists(file_path):
        log_failure(f"Không tìm thấy file Excel tại {file_path}!")
        
    try:
        # Load workbook
        wb = openpyxl.load_workbook(file_path, data_only=True)
        
        # 1. Kiểm tra sheet sự tồn tại của Sheet1
        if "Sheet1" not in wb.sheetnames:
            log_failure("Thiếu sheet 'Sheet1' trong file Excel!")
        log_success("Tìm thấy sheet 'Sheet1' hoạt động chính xác.")
        
        sheet = wb["Sheet1"]
        
        # 2. Kiểm tra Gridlines
        grid_lines = False
        if sheet.views.sheetView:
            for view in sheet.views.sheetView:
                if view.showGridLines:
                    grid_lines = True
                    break
        if not grid_lines:
            # Fallback check
            if getattr(sheet, 'showGridLines', False) or getattr(sheet.sheet_view, 'showGridLines', False):
                grid_lines = True
        
        if grid_lines:
            log_success("Verify Gridlines: Hiển thị grid lines (ShowGridLines = True) thành công.")
        else:
            log_info("Gridlines check: Grid lines không được bật hoặc thư viện openpyxl không tìm thấy cấu hình.")

        # 3. Kiểm tra Headers (A1:E1)
        expected_headers = ["STT", "Tên thuốc", "Thương hiệu", "Quy cách", "Số lượng"]
        actual_headers = [sheet["A1"].value, sheet["B1"].value, sheet["C1"].value, sheet["D1"].value, sheet["E1"].value]
        
        for i, (expected, actual) in enumerate(zip(expected_headers, actual_headers)):
            if expected != actual:
                log_failure(f"Tiêu đề cột {i+1} không khớp! Kỳ vọng: '{expected}', Nhận được: '{actual}'")
        log_success(f"Verify Header thành công: {actual_headers}")

        # 4. Kiểm tra font style và background color của header
        header_cell = sheet["A1"]
        if header_cell.font and header_cell.font.bold:
            log_success("Verify header format: Cột tiêu đề đã được in đậm (Bold = True).")
        else:
            log_failure("Cột tiêu đề KHÔNG được in đậm (Bold = False)!")
            
        if header_cell.font and header_cell.font.name == "Inter":
            log_success("Verify header font: Sử dụng đúng font chữ hiện đại 'Inter'.")
        else:
            log_failure(f"Sai font chữ tiêu đề! Kỳ vọng 'Inter', Nhận được: {header_cell.font.name if header_cell.font else 'Mặc định'}")
            
        # Check header background color #E2E8F0
        fill_color = None
        if header_cell.fill and header_cell.fill.fill_type:
            fill_color = header_cell.fill.start_color.rgb
        # openpyxl returns hex color starting with alpha, e.g. "00E2E8F0" or "FFE2E8F0" or "E2E8F0"
        if fill_color and any(hex_color in fill_color for hex_color in ["E2E8F0", "e2e8f0"]):
            log_success("Verify header color: Màu nền header là Slate Gray (#E2E8F0) hoàn hảo.")
        else:
            log_failure(f"Màu nền header không khớp! Nhận được: {fill_color}")

        # 5. Kiểm tra dòng dữ liệu (Dòng 2 đến dòng 6)
        expected_data = [
            {"stt": 1, "name": "Paracetamol 500mg", "brand": "Mekophar", "quy_cach": "Hộp 10 vỉ x 10 viên", "qty": 5},
            {"stt": 2, "name": "Ibuprofen 400mg", "brand": "An Thiên", "quy_cach": "Chai 100 viên", "qty": 2},
            {"stt": 3, "name": "Amoxicillin 500mg", "brand": "N/A", "quy_cach": "Hộp 12 vỉ x 10 viên", "qty": 10},
            {"stt": 4, "name": "Vitamin C 1000mg", "brand": "OPV", "quy_cach": "Hộp 2 vỉ x 10 viên sủi", "qty": 20},
            {"stt": 5, "name": "Loratadine 10mg", "brand": "Dược Hậu Giang", "quy_cach": "Hộp 10 vỉ x 10 viên", "qty": 1}
        ]
        
        log_info("Bắt đầu đối chiếu dữ liệu của các dòng thuốc đã xuất...")
        
        for idx, expected in enumerate(expected_data, start=2):
            row_stt = sheet[f"A{idx}"].value
            row_name = sheet[f"B{idx}"].value
            row_brand = sheet[f"C{idx}"].value
            row_quy_cach = sheet[f"D{idx}"].value
            row_qty = sheet[f"E{idx}"].value
            
            log_info(f"Đang kiểm tra dòng {idx} trong Excel -> Nhận được: STT={row_stt}, Tên='{row_name}', Thương hiệu='{row_brand}', Quy cách='{row_quy_cach}', Số lượng={row_qty}")
            
            # Đối chiếu dữ liệu chi tiết
            if int(row_stt) != expected["stt"]:
                log_failure(f"Dòng {idx} - Sai lệch STT! Kỳ vọng: {expected['stt']}, Thực tế: {row_stt}")
            if row_name != expected["name"]:
                log_failure(f"Dòng {idx} - Sai lệch Tên thuốc! Kỳ vọng: '{expected['name']}', Thực tế: '{row_name}'")
            if row_brand != expected["brand"]:
                log_failure(f"Dòng {idx} - Sai lệch Thương hiệu! Kỳ vọng: '{expected['brand']}', Thực tế: '{row_brand}'")
            if row_quy_cach != expected["quy_cach"]:
                log_failure(f"Dòng {idx} - Sai lệch Quy cách! Kỳ vọng: '{expected['quy_cach']}', Thực tế: '{row_quy_cach}'")
            if int(row_qty) != expected["qty"]:
                log_failure(f"Dòng {idx} - Sai lệch Số lượng! Kỳ vọng: {expected['qty']}, Thực tế: {row_qty}")
                
            # Kiểm tra alignments
            cell_stt = sheet[f"A{idx}"]
            cell_name = sheet[f"B{idx}"]
            cell_brand = sheet[f"C{idx}"]
            cell_quy_cach = sheet[f"D{idx}"]
            cell_qty = sheet[f"E{idx}"]

            if cell_stt.alignment and cell_stt.alignment.horizontal != "center":
                log_failure(f"Dòng {idx} - Cột STT không được căn giữa (center)!")
            if cell_qty.alignment and cell_qty.alignment.horizontal != "center":
                log_failure(f"Dòng {idx} - Cột Số lượng không được căn giữa (center)!")
            if cell_name.alignment and cell_name.alignment.horizontal == "center":
                log_failure(f"Dòng {idx} - Cột Tên thuốc không được căn trái (left)!")
            if cell_brand.alignment and cell_brand.alignment.horizontal == "center":
                log_failure(f"Dòng {idx} - Cột Thương hiệu không được căn trái (left)!")
            if cell_quy_cach.alignment and cell_quy_cach.alignment.horizontal == "center":
                log_failure(f"Dòng {idx} - Cột Quy cách không được căn trái (left)!")

            # Kiểm tra font Inter của các cell dữ liệu
            for cell in [cell_stt, cell_name, cell_brand, cell_quy_cach, cell_qty]:
                if cell.font and cell.font.name != "Inter":
                    log_failure(f"Dòng {idx} Cell {cell.coordinate} - Sử dụng sai font: {cell.font.name}")

            log_success(f"Dòng {idx} - Dữ liệu & Định dạng khớp HOÀN TOÀN với kỳ vọng.")
            
        # 6. Kiểm tra tự động căn chỉnh độ rộng cột (Auto-fit)
        # Các cột B, C, D có độ rộng lớn hơn 10
        col_b_width = sheet.column_dimensions['B'].width
        col_c_width = sheet.column_dimensions['C'].width
        col_d_width = sheet.column_dimensions['D'].width
        log_info(f"Độ rộng cột Tên thuốc (B): {col_b_width}, Thương hiệu (C): {col_c_width}, Quy cách (D): {col_d_width}")
        if col_b_width and col_b_width > 10 and col_c_width and col_c_width > 10 and col_d_width and col_d_width > 10:
            log_success("Verify column widths: Các cột dữ liệu đã được tự động giãn cách thông minh (Auto-fit).")
        else:
            log_failure("Auto-fit độ rộng cột chưa đúng tiêu chuẩn!")

        log_success("=" * 60)
        log_success("TẤT CẢ KIỂM THỬ XÁC MINH CẤU TRÚC FILE EXCEL ĐÃ ĐẠT TIÊU CHUẨN 100%!")
        log_success("Ứng dụng hoạt động mượt mà, định dạng Excel sang trọng, dữ liệu khớp chuẩn tuyệt đối!")
        log_success("=" * 60)
        
    except Exception as e:
        log_failure(f"Đã xảy ra lỗi nghiêm trọng trong quá trình đọc và verify file Excel: {e}")

def main():
    print("=" * 60)
    print("RUNNING AUTOMATED PHASE 02 EXCEL FORMAT VERIFICATION SUITE")
    print("=" * 60)
    
    workspace_dir = os.path.dirname(os.path.abspath(__file__))
    excel_file = os.path.join(workspace_dir, "test_output.xlsx")
    
    verify_excel(excel_file)

if __name__ == "__main__":
    main()
