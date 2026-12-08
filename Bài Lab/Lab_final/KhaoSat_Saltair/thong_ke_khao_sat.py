#!/usr/bin/env python3
"""Thống kê khảo sát Saltair từ file CSV xuất từ Google Form.

Cách dùng:
  1. Mở Google Form -> tab "Câu trả lời" -> "Liên kết với Trang tính" (hoặc ba chấm -> "Tải câu trả lời xuống (.csv)").
  2. Chạy:  python3 thong_ke_khao_sat.py duong_dan/cau_tra_loi.csv
  3. Script in ra các con số cho: số phiếu, mục 1.4 (Bảng 1.3, Bảng 1.4, phần D, câu mở)
     và ghi thêm file ketqua_khaosat.json để dán/nạp vào báo cáo.

Chỉ dùng thư viện chuẩn. Số liệu lấy đúng từ file, script không tự tạo hay ước lượng phiếu nào.
"""
import csv
import json
import re
import sys
from collections import Counter

B1_OPTS = [
    "Chọn nhầm size, mặc không vừa",
    "Màu thực tế khác màu trong ảnh",
    "Đặt xong mới biết hết hàng đúng màu, đúng size",
    "Khó tìm đúng món theo màu, size, tầm giá",
    "Phí ship không rõ ràng cho đến bước cuối",
    "Phải đăng ký tài khoản rườm rà mới đặt được hàng",
    "Không biết đơn hàng đang ở trạng thái nào",
    "Khó hủy hoặc sửa đơn sau khi đã đặt",
    "Đánh giá sản phẩm không đáng tin cậy",
]
C1_ROWS = [
    ("C1.1", "Lọc sản phẩm theo màu, size, khoảng giá"),
    ("C1.2", "Sắp xếp theo giá, mới nhất, bán chạy, đánh giá cao"),
    ("C1.3", "Ô tìm nhanh có gợi ý sản phẩm khi vừa gõ"),
    ("C1.4", "Hiển thị tồn kho theo từng màu và size"),
    ("C1.5", "Giỏ hàng được lưu lại khi đăng nhập ở thiết bị khác"),
    ("C1.6", "Đặt hàng chỉ cần email và địa chỉ, không phải đăng ký"),
    ("C1.7", "Chuyển khoản bằng mã QR, tự xác nhận khi tiền về"),
    ("C1.8", "Nhập mã giảm giá và biết ngay số tiền được giảm"),
    ("C1.9", "Theo dõi trạng thái đơn và xem lại lịch sử đơn hàng"),
    ("C1.10", "Tự hủy đơn khi đơn chưa được xác nhận"),
    ("C1.11", "Đánh giá sao, nhận xét sau khi nhận hàng (chỉ người đã mua)"),
    ("C1.12", "Danh sách yêu thích và sổ địa chỉ giao hàng"),
    ("C1.13", "Giao diện dùng thoải mái trên điện thoại"),
    ("C1.14", "Nhận email xác nhận khi đặt hàng thành công"),
]
RADIO = ["A1", "A2", "A3", "A4", "B2", "B5"]
CHECK_OTHER = ["B3", "B4"]


def col(headers, prefix):
    """Chỉ số cột có tiêu đề bắt đầu bằng 'A1.' (khớp tiền tố mã câu hỏi)."""
    return [i for i, h in enumerate(headers) if h.strip().startswith(prefix + ".")]


def pct(n, total):
    return round(100.0 * n / total, 1) if total else 0.0


def fmt(x):
    return str(x).replace(".", ",")


def main(path):
    with open(path, encoding="utf-8-sig", newline="") as f:
        rows = list(csv.reader(f))
    headers, data = rows[0], [r for r in rows[1:] if any(c.strip() for c in r)]
    n = len(data)
    out = {"so_phieu": n}

    # Thời gian thu (cột đầu: "Dấu thời gian", định dạng d/m/yyyy hoặc yyyy/mm/dd)
    stamps = [r[0].split(" ")[0] for r in data if r and r[0].strip()]
    if stamps:
        out["thoi_gian"] = {"dau": stamps[0], "cuoi": stamps[-1]}

    # Câu chọn một
    for q in RADIO:
        ix = col(headers, q)
        if not ix:
            continue
        c = Counter(r[ix[0]].strip() for r in data if r[ix[0]].strip())
        tot = sum(c.values())
        out[q] = {k: {"n": v, "pct": pct(v, tot)} for k, v in c.most_common()}

    # B1: chọn nhiều, tên lựa chọn có dấu phẩy nên khớp theo chuỗi con
    ix = col(headers, "B1")
    if ix:
        c = Counter()
        khac = []
        for r in data:
            cell = r[ix[0]]
            rest = cell
            for o in B1_OPTS:
                if o in cell:
                    c[o] += 1
                    rest = rest.replace(o, "")
            rest = rest.strip(" ,")
            if rest:
                khac.append(rest)
        out["B1"] = {o: {"n": c[o], "pct": pct(c[o], n)} for o in B1_OPTS}
        out["B1_khac"] = khac

    # B3, B4: chọn nhiều, tách theo dấu phẩy (lựa chọn của hai câu này không chứa dấu phẩy, trừ B4 nên khớp chuỗi con)
    b4 = ["Ảnh sản phẩm", "Giá", "Đánh giá của người mua trước", "Chất liệu, mô tả",
          "Còn hàng đúng màu, size hay không", "Mã giảm giá, phí ship"]
    b3 = ["Thanh toán khi nhận hàng (COD)", "Chuyển khoản, quét mã QR", "Ví điện tử", "Thẻ ngân hàng"]
    for q, opts in (("B3", b3), ("B4", b4)):
        ix = col(headers, q)
        if not ix:
            continue
        c = Counter()
        for r in data:
            cell = r[ix[0]]
            for o in sorted(opts, key=len, reverse=True):
                if o in cell:
                    c[o] += 1
                    cell = cell.replace(o, "")
        out[q] = {o: {"n": c[o], "pct": pct(c[o], n)} for o in opts}

    # C1: ma trận 1..5, mỗi dòng một cột "C1. ... [tên tính năng]"
    c1 = {}
    for code, label in C1_ROWS:
        ix = [i for i, h in enumerate(headers)
              if h.strip().startswith("C1.") and "[" + label in h]
        if not ix:
            continue
        vals = []
        for r in data:
            m = re.match(r"\s*([1-5])", r[ix[0]])
            if m:
                vals.append(int(m.group(1)))
        if vals:
            c1[code] = {"tb": round(sum(vals) / len(vals), 2), "so_phieu": len(vals),
                        "tu_4_tro_len_pct": pct(sum(v >= 4 for v in vals), len(vals))}
    out["C1"] = c1

    # D1..D5: thang 1-5, không bắt buộc
    for q in ["D1", "D2", "D3", "D4", "D5"]:
        ix = col(headers, q)
        if not ix:
            continue
        vals = [int(r[ix[0]]) for r in data if r[ix[0]].strip().isdigit()]
        if vals:
            out[q] = {"tb": round(sum(vals) / len(vals), 2), "so_phieu": len(vals)}

    # Câu mở C2, D6, D7: giữ nguyên lời người trả lời
    for q in ["C2", "D6", "D7"]:
        ix = col(headers, q)
        if ix:
            out[q] = [r[ix[0]].strip() for r in data if r[ix[0]].strip()]

    with open("ketqua_khaosat.json", "w", encoding="utf-8") as f:
        json.dump(out, f, ensure_ascii=False, indent=2)

    # In ra màn hình
    print(f"Số phiếu: {n}   Thời gian thu: {out.get('thoi_gian')}")
    for q in ("A1", "A2", "A3", "A4", "B2", "B5"):
        if q in out:
            print(f"\n{q}:", "; ".join(f"{k} {v['n']} ({fmt(v['pct'])}%)" for k, v in out[q].items()))
    if "B1" in out:
        print("\nBảng 1.3 (B1, chọn nhiều, tỉ lệ trên số phiếu):")
        for o, v in sorted(out["B1"].items(), key=lambda kv: -kv[1]["n"]):
            print(f"  {v['n']:>3}  {fmt(v['pct']):>5}%  {o}")
    for q in ("B3", "B4"):
        if q in out:
            print(f"\n{q}:", "; ".join(f"{k} {v['n']} ({fmt(v['pct'])}%)" for k, v in out[q].items()))
    if c1:
        print("\nBảng 1.4 (C1, điểm TB):")
        for code, label in C1_ROWS:
            if code in c1:
                v = c1[code]
                print(f"  {code:<6} {fmt(v['tb']):>5}  ({v['so_phieu']} phiếu)  {label}")
    for q in ("D1", "D2", "D3", "D4", "D5"):
        if q in out:
            print(f"{q}: TB {fmt(out[q]['tb'])} ({out[q]['so_phieu']} phiếu)")
    print("\nĐã ghi ketqua_khaosat.json")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    main(sys.argv[1])
