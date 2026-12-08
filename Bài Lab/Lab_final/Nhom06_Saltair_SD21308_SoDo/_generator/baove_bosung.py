# -*- coding: utf-8 -*-
"""Hình bổ sung chương 3 báo cáo bảo vệ Saltair (08/12/2026).

Gồm sơ đồ tổ chức giao diện (2), wireframe các trang chính (5) và sơ đồ hoạt động (4).
Kiểu đen trắng giống Hình 3.8–3.10. Nội dung lấy từ code nhánh main (servlet, service, JSP).
Wireframe được vẽ lại theo giao diện đã làm; ảnh chụp giao diện thật nằm ở chương 4.

Chạy: python3 baove_bosung.py [thư mục ra]
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from dg import save_pages  # noqa: E402
from htmlrender import HDia as Dia, render  # noqa: E402

OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(HERE), "baove")

GEO = {}


def N(d, x, y, w, h, label="", style=""):
    """Khối có lưu tọa độ để tính điểm nối của mũi tên."""
    i = d.box(x, y, w, h, label, style)
    GEO[i] = (x, y, w, h)
    return i


def rel(i, p):
    x, y, w, h = GEO[i]
    return (round((p[0] - x) / w, 4), round((p[1] - y) / h, 4))


ACT = "rounded=1;arcSize=20;strokeColor=#000000;strokeWidth=2;fillColor=#FFFFFF;fontColor=#000000;fontSize=14;spacing=4;"
DEC = "rhombus;strokeColor=#000000;strokeWidth=2;fillColor=#FFFFFF;fontColor=#000000;fontSize=14;spacing=2;"
LANE = "strokeColor=#000000;strokeWidth=1.5;fillColor=none;"
LANEH = "strokeColor=#000000;strokeWidth=1.5;fillColor=#EFEFEF;fontColor=#000000;fontSize=15;fontStyle=1;"
NOTE = ("shape=note;size=12;strokeColor=#000000;strokeWidth=1.2;fillColor=#FFFFFF;fontSize=12;fontColor=#000000;"
        "align=left;verticalAlign=middle;spacingLeft=6;spacingRight=6;")


def E(d, a, b, sp=None, tp=None, pts=None, arrow=True, dashed=False, width=1.8):
    """Mũi tên đi đúng các điểm đã chọn (không để draw.io tự định tuyến)."""
    st = "edgeStyle=none;rounded=0;strokeColor=#000000;strokeWidth=%s;" % width
    st += "endArrow=block;endFill=1;endSize=7;" if arrow else "endArrow=none;"
    if dashed:
        st += "dashed=1;dashPattern=6 4;"
    if sp:
        st += "exitX=%s;exitY=%s;exitDx=0;exitDy=0;" % rel(a, sp)
    if tp:
        st += "entryX=%s;entryY=%s;entryDx=0;entryDy=0;" % rel(b, tp)
    return d.edge(a, b, "", st, pts=pts)


def T(d, x, y, w, h, s, size=13, align="center", italic=False, bold=False, under=False, color="#000000"):
    fs = (1 if bold else 0) | (2 if italic else 0) | (4 if under else 0)
    st = ("text;html=1;strokeColor=none;fillColor=none;whiteSpace=wrap;align=%s;verticalAlign=middle;"
          "fontSize=%d;fontColor=%s;fontStyle=%d;" % (align, size, color, fs))
    return d.box(x, y, w, h, s, st)


def title(d, W, s):
    T(d, 0, 6, W, 34, s, size=20, bold=True)


def START(d, cx, cy):
    return N(d, cx - 14, cy - 14, 28, 28, "", "ellipse;fillColor=#000000;strokeColor=#000000;")


def END(d, cx, cy):
    o = N(d, cx - 15, cy - 15, 30, 30, "", "ellipse;fillColor=#FFFFFF;strokeColor=#000000;strokeWidth=2;")
    d.box(cx - 9, cy - 9, 18, 18, "", "ellipse;fillColor=#000000;strokeColor=#000000;")
    return o


def FLOWEND(d, cx, cy):
    return N(d, cx - 12, cy - 12, 24, 24, "", "shape=sumEllipse;perimeter=ellipsePerimeter;fillColor=#FFFFFF;"
                                              "strokeColor=#000000;strokeWidth=2;")


def lanes(d, spec, y0, y1, hh=36):
    for name, x, w in spec:
        d.box(x, y0, w, y1 - y0, "", LANE)
        d.box(x, y0, w, hh, name, LANEH)


# =================================================================== SƠ ĐỒ HOẠT ĐỘNG
def hd_dat_hang():
    W = 860
    d = Dia("HD dat hang", W, 1140)
    title(d, W, "Hoạt động: đặt hàng (checkout)")
    lanes(d, [("Khách hàng", 20, 300), ("Hệ thống Saltair", 320, 520)], 52, 1125)
    st = START(d, 170, 120)
    k1 = N(d, 60, 150, 220, 50, "Mở trang thanh toán<br>từ giỏ hàng", ACT)
    k2 = N(d, 60, 230, 220, 60, "Nhập liên hệ, địa chỉ giao;<br>áp mã giảm giá (nếu có)", ACT)
    k3 = N(d, 60, 320, 220, 60, "Chọn COD hoặc chuyển<br>khoản, bấm «Đặt hàng»", ACT)
    d1 = N(d, 505, 312, 150, 76, "Đã đăng<br>nhập?", DEC)
    al = N(d, 340, 420, 220, 60, "Dùng địa chỉ trong sổ<br>hoặc địa chỉ mới nhập", ACT)
    ag = N(d, 590, 420, 235, 76, "Kiểm tra email, địa chỉ; tìm<br>hoặc tạo tài khoản theo email<br>(không tự đăng nhập)", ACT)
    v1 = N(d, 440, 530, 280, 50, "Kiểm tra giỏ, tồn kho,<br>mã giảm giá (7 bước)", ACT)
    d2 = N(d, 515, 605, 130, 70, "Hợp lệ?", DEC)
    e1 = N(d, 60, 610, 220, 60, "Sửa thông tin theo<br>lỗi hiện trên form", ACT)
    v2 = N(d, 400, 705, 360, 86, "<b>Transaction</b>: sinh mã đơn SAyyyyMMddNNN,<br>lưu đơn (Chờ xác nhận, Chưa thanh toán)<br>"
                                 "và chi tiết; trừ tồn kho; +1 lượt voucher;<br>xóa giỏ hàng", ACT)
    d3 = N(d, 515, 815, 130, 70, "Thành<br>công?", DEC)
    d4 = N(d, 495, 908, 170, 84, "Phương thức<br>thanh toán?", DEC)
    ac = N(d, 340, 1015, 220, 50, "Gửi mail cảm ơn<br>(chạy nền)", ACT)
    ab = N(d, 600, 1015, 225, 50, "Chuyển sang trang thanh<br>toán chuyển khoản", ACT)
    k4 = N(d, 60, 1015, 220, 50, "Xem trang đặt hàng<br>thành công, mã đơn", ACT)
    en1 = END(d, 170, 1092)
    en2 = END(d, 712.5, 1092)

    E(d, st, k1, (170, 134), (170, 150))
    E(d, k1, k2, (170, 200), (170, 230))
    E(d, k2, k3, (170, 290), (170, 320))
    E(d, k3, d1, (280, 350), (505, 350))
    E(d, d1, al, (580, 388), (450, 420), pts=[(580, 404), (450, 404)])
    T(d, 586, 386, 34, 16, "Có", align="left")
    E(d, d1, ag, (655, 350), (707.5, 420), pts=[(707.5, 350)])
    T(d, 660, 330, 50, 16, "Không")
    E(d, al, v1, (450, 480), (510, 530), pts=[(450, 505), (510, 505)])
    E(d, ag, v1, (707.5, 496), (650, 530), pts=[(707.5, 512), (650, 512)])
    E(d, v1, d2, (580, 580), (580, 605))
    E(d, d2, e1, (515, 640), (280, 640))
    T(d, 440, 620, 60, 16, "Không")
    E(d, e1, k2, (60, 640), (60, 260), pts=[(40, 640), (40, 260)])
    E(d, d2, v2, (580, 675), (580, 705))
    T(d, 586, 678, 34, 16, "Có", align="left")
    E(d, v2, d3, (580, 791), (580, 815))
    E(d, d3, e1, (515, 850), (170, 670), pts=[(170, 850)])
    T(d, 330, 855, 182, 34, "Không: rollback, báo «vừa<br>hết hàng / hết lượt»", size=12, align="left")
    E(d, d3, d4, (580, 885), (580, 908))
    T(d, 586, 886, 34, 16, "Có", align="left")
    E(d, d4, ac, (495, 950), (450, 1015), pts=[(450, 950)])
    T(d, 450, 930, 42, 16, "COD")
    E(d, d4, ab, (665, 950), (712.5, 1015), pts=[(712.5, 950)])
    T(d, 668, 930, 100, 16, "Chuyển khoản", align="left")
    E(d, ac, k4, (340, 1040), (280, 1040))
    E(d, k4, en1, (170, 1065), (170, 1077))
    E(d, ab, en2, (712.5, 1065), (712.5, 1077))
    return d


def hd_payos():
    W = 860
    d = Dia("HD thanh toan payOS", W, 1080)
    title(d, W, "Hoạt động: thanh toán chuyển khoản qua payOS")
    lanes(d, [("Khách hàng", 15, 215), ("Hệ thống Saltair", 230, 430), ("payOS", 660, 180)], 52, 1060)
    st = START(d, 130, 118)
    k1 = N(d, 40, 145, 180, 56, "Đặt hàng, chọn<br>chuyển khoản", ACT)
    s1 = N(d, 290, 145, 310, 56, "Mở /order-pay; hỏi payOS trước<br>(đã trả thì về trang thành công)", ACT)
    d2 = N(d, 350, 228, 190, 76, "Link trong phiên<br>còn ≥ 60 giây?", DEC)
    p1 = N(d, 670, 238, 160, 56, "Tạo link thanh toán<br>(mã QR, thời hạn)", ACT)
    s3 = N(d, 290, 335, 310, 76, "Hiện mã QR, tài khoản nhận tiền,<br>đồng hồ đếm ngược; trang tự hỏi<br>trạng thái mỗi vài giây", ACT)
    d3 = N(d, 50, 335, 160, 76, "Khách<br>chọn?", DEC)
    k2 = N(d, 40, 446, 180, 64, "Quét QR, chuyển<br>khoản bằng app<br>ngân hàng", ACT)
    p2 = N(d, 670, 440, 160, 76, "Tiền về; payOS gọi<br>webhook POST<br>/api/payment/payos", ACT)
    d4 = N(d, 370, 545, 150, 76, "Chữ ký<br>đúng?", DEC)
    r4 = N(d, 550, 560, 92, 46, "Trả 401,<br>bỏ qua", ACT)
    f1 = FLOWEND(d, 596, 632)
    s5 = N(d, 330, 650, 230, 66, "Khóa dòng đơn, so khớp<br>mã đơn và số tiền<br>(recordTransfer)", ACT)
    nt = N(d, 670, 636, 160, 118, "<i>Webhook không tới được (chạy trên máy cá nhân): trang tự hỏi payOS rồi cũng "
                                  "ghi nhận qua bước so khớp này.</i>", NOTE)
    d5 = N(d, 355, 740, 180, 80, "Khớp đơn,<br>đủ tiền?", DEC)
    s6 = N(d, 245, 850, 195, 80, "Đánh dấu Đã thanh toán;<br>lưu mã giao dịch (UNIQUE,<br>xử lý một lần); gửi mail<br>cảm ơn", ACT)
    s7 = N(d, 452, 850, 198, 80, "Ghi log để Admin đối<br>soát, hoàn tiền thủ công<br>(sai mã đơn, đơn COD, đơn<br>đã hủy, đã trả, thiếu tiền)", ACT)
    kd = N(d, 40, 862, 180, 56, "Trang tự chuyển sang<br>«Đặt hàng thành công»", ACT)
    en1 = END(d, 130, 950)
    f2 = FLOWEND(d, 551, 958)
    sc = N(d, 300, 985, 290, 56, "Hủy link ở payOS; đơn giữ nguyên,<br>hiện trang «Đã hủy thanh toán»", ACT)
    en2 = END(d, 630, 1013)

    E(d, st, k1, (130, 132), (130, 145))
    E(d, k1, s1, (220, 173), (290, 173))
    E(d, s1, d2, (445, 201), (445, 228))
    E(d, d2, p1, (540, 266), (670, 266))
    T(d, 552, 247, 50, 16, "Không")
    E(d, d2, s3, (445, 304), (445, 335))
    T(d, 452, 308, 140, 16, "Có (dùng lại link)", align="left")
    E(d, p1, s3, (750, 294), (600, 373), pts=[(750, 373)])
    E(d, s3, d3, (290, 373), (210, 373))
    E(d, d3, k2, (130, 411), (130, 446))
    T(d, 138, 416, 80, 16, "Thanh toán", align="left")
    E(d, k2, p2, (220, 478), (670, 478))
    E(d, p2, d4, (750, 516), (445, 545), pts=[(750, 530), (445, 530)])
    E(d, d4, r4, (520, 583), (550, 583))
    T(d, 503, 548, 46, 14, "Không", size=12)
    E(d, r4, f1, (596, 606), (596, 620))
    E(d, d4, s5, (445, 621), (445, 650))
    T(d, 452, 625, 30, 16, "Có", align="left")
    E(d, s5, nt, (560, 683), (670, 683), arrow=False, dashed=True, width=1.2)
    E(d, s5, d5, (445, 716), (445, 740))
    E(d, d5, s6, (355, 780), (342.5, 850), pts=[(342.5, 780)])
    T(d, 300, 790, 36, 16, "Có", align="right")
    E(d, d5, s7, (535, 780), (551, 850), pts=[(551, 780)])
    T(d, 558, 790, 50, 16, "Không", align="left")
    E(d, s6, kd, (245, 890), (220, 890))
    E(d, kd, en1, (130, 918), (130, 935))
    E(d, s7, f2, (551, 930), (551, 946))
    E(d, d3, sc, (50, 373), (300, 1013), pts=[(27, 373), (27, 1013)])
    T(d, 33, 600, 90, 34, "Hủy thanh<br>toán", align="left")
    E(d, sc, en2, (590, 1013), (615, 1013))
    return d


def hd_dang_ky():
    W = 860
    d = Dia("HD dang ky", W, 1130)
    title(d, W, "Hoạt động: đăng ký tài khoản và đặt mật khẩu qua email")
    lanes(d, [("Khách hàng", 20, 280), ("Hệ thống Saltair", 300, 540)], 52, 1115)
    st = START(d, 160, 118)
    k1 = N(d, 50, 145, 220, 56, "Mở /register, nhập họ tên<br>và email Gmail", ACT)
    s1 = N(d, 400, 145, 340, 56, "Chuẩn hóa email (bỏ khoảng trắng,<br>chữ thường), kiểm tra từng ô", ACT)
    d1 = N(d, 500, 240, 140, 76, "Hợp lệ?", DEC)
    T(d, 655, 226, 180, 104, "Email đuôi @gmail.com; họ tên 1–100 ký tự; email chưa thuộc tài khoản đã có "
                             "mật khẩu hoặc tài khoản Admin", size=12, italic=True, align="left")
    e1 = N(d, 50, 250, 220, 56, "Sửa theo lỗi hiện<br>ở từng ô", ACT)
    d2 = N(d, 445, 340, 250, 90, "Email thuộc tài khoản<br>khách vãng lai?", DEC)
    s2 = N(d, 320, 455, 210, 56, "Tạo tài khoản CUSTOMER<br>chưa có mật khẩu", ACT)
    s3 = N(d, 610, 455, 215, 56, "Giữ nguyên tài khoản<br>(chưa đổi họ tên)", ACT)
    s4 = N(d, 395, 540, 350, 70, "Tạo token ngẫu nhiên 32 byte (chỉ lưu SHA-256),<br>hạn 30 phút, hủy token cũ; gửi mail<br>"
                                 "link /reset-password?token=…", ACT)
    s5 = N(d, 420, 635, 300, 50, "Báo «đã gửi link», chưa đăng nhập", ACT)
    k2 = N(d, 50, 632, 220, 56, "Mở mail, bấm link<br>đặt mật khẩu", ACT)
    d3 = N(d, 490, 715, 160, 76, "Token còn<br>hiệu lực?", DEC)
    s6 = N(d, 690, 725, 145, 56, "Báo link hết hạn,<br>yêu cầu link mới", ACT)
    en1 = END(d, 762.5, 815)
    k3 = N(d, 50, 845, 220, 60, "Nhập mật khẩu mới<br>(8–64 ký tự) và nhập lại", ACT)
    d4 = N(d, 405, 837, 150, 76, "Hợp lệ?", DEC)
    s7 = N(d, 600, 843, 235, 64, "Dùng token (một lần), lưu<br>mật khẩu BCrypt, hủy mọi<br>token còn lại", ACT)
    e2 = N(d, 380, 945, 200, 56, "Báo lỗi theo ô<br>(token chưa bị dùng)", ACT)
    s8 = N(d, 620, 1000, 200, 50, "Chuyển về /login<br>kèm thông báo", ACT)
    k4 = N(d, 50, 997, 220, 56, "Đăng nhập bằng<br>mật khẩu mới", ACT)
    en2 = END(d, 160, 1085)

    E(d, st, k1, (160, 132), (160, 145))
    E(d, k1, s1, (270, 173), (400, 173))
    E(d, s1, d1, (570, 201), (570, 240))
    E(d, d1, e1, (500, 278), (270, 278))
    T(d, 430, 259, 56, 16, "Không")
    E(d, e1, k1, (160, 250), (160, 201))
    E(d, d1, d2, (570, 316), (570, 340))
    T(d, 577, 318, 30, 16, "Có", align="left")
    E(d, d2, s2, (445, 385), (425, 455), pts=[(425, 385)])
    T(d, 318, 398, 100, 34, "Không<br>(email mới)", align="right")
    E(d, d2, s3, (695, 385), (717.5, 455), pts=[(717.5, 385)])
    T(d, 724, 400, 30, 16, "Có", align="left")
    E(d, s2, s4, (425, 511), (482.5, 540), pts=[(425, 525), (482.5, 525)])
    E(d, s3, s4, (717.5, 511), (657.5, 540), pts=[(717.5, 525), (657.5, 525)])
    E(d, s4, s5, (570, 610), (570, 635))
    E(d, s5, k2, (420, 660), (270, 660))
    E(d, k2, d3, (160, 688), (490, 753), pts=[(160, 753)])
    E(d, d3, s6, (650, 753), (690, 753))
    T(d, 648, 733, 38, 16, "Không", size=12)
    E(d, s6, en1, (762.5, 781), (762.5, 800))
    E(d, d3, k3, (570, 791), (160, 845), pts=[(570, 805), (160, 805)])
    T(d, 577, 789, 30, 16, "Có", align="left")
    E(d, k3, d4, (270, 875), (405, 875))
    E(d, d4, s7, (555, 875), (600, 875))
    T(d, 560, 855, 36, 16, "Có")
    E(d, d4, e2, (480, 913), (480, 945))
    T(d, 487, 917, 50, 16, "Không", align="left")
    E(d, e2, k3, (380, 973), (110, 905), pts=[(110, 973)])
    E(d, s7, s8, (717.5, 907), (717.5, 1000))
    E(d, s8, k4, (620, 1025), (270, 1025))
    E(d, k4, en2, (160, 1053), (160, 1070))
    return d


def hd_admin_don():
    W = 860
    d = Dia("HD admin xu ly don", W, 1010)
    title(d, W, "Hoạt động: Admin xử lý đơn hàng")
    lanes(d, [("Admin", 20, 210), ("Hệ thống Saltair", 230, 610)], 52, 995)
    st = START(d, 125, 115)
    a1 = N(d, 35, 142, 180, 50, "Mở «Đơn hàng»", ACT)
    s0 = N(d, 300, 137, 340, 60, "Tìm theo mã đơn hoặc tên khách,<br>lọc trạng thái và thanh toán", ACT)
    a2 = N(d, 35, 225, 180, 50, "Mở chi tiết<br>một đơn", ACT)
    sd = N(d, 300, 295, 340, 60, "Hiện tiến trình, sản phẩm, khách hàng;<br>nút xử lý theo trạng thái hiện tại", ACT)
    a3 = N(d, 55, 395, 140, 80, "Admin<br>chọn?", DEC)
    s1 = N(d, 275, 525, 250, 56, "Khóa dòng đơn<br>(SELECT … FOR UPDATE)", ACT)
    d1 = N(d, 270, 605, 260, 100, "Đúng thứ tự<br>Chờ xác nhận → Đang giao<br>→ Hoàn thành?", DEC)
    s2 = N(d, 285, 735, 230, 70, "Cập nhật trạng thái; Hoàn<br>thành thì đặt Đã thanh toán<br>và ngày hoàn thành", ACT)
    d2 = N(d, 590, 455, 180, 80, "Lý do hủy<br>5–255 ký tự?", DEC)
    s4 = N(d, 570, 560, 220, 50, "Khóa dòng đơn", ACT)
    d3 = N(d, 580, 632, 200, 96, "Đang Chờ xác nhận<br>hoặc Đang giao?", DEC)
    s5 = N(d, 565, 750, 230, 80, "Cộng trả tồn kho, trả<br>1 lượt voucher, lưu lý do,<br>người hủy = ADMIN", ACT)
    s6 = N(d, 380, 870, 340, 60, "Hiện lại chi tiết đơn kèm thông báo<br>(thành công hoặc lỗi)", ACT)
    en = END(d, 550, 962)
    T(d, 30, 600, 190, 190, "Khách chỉ hủy được đơn Chờ xác nhận và chưa thanh toán; Admin hủy được cả đơn đã "
                           "thanh toán (hoàn tiền thủ công). Khách bấm «Đã nhận hàng» khi đơn Đang giao.",
      size=12, italic=True, align="left")

    E(d, st, a1, (125, 129), (125, 142))
    E(d, a1, s0, (215, 167), (300, 167))
    E(d, s0, a2, (470, 197), (215, 250), pts=[(470, 250)])
    E(d, a2, sd, (125, 275), (300, 325), pts=[(125, 325)])
    E(d, sd, a3, (470, 355), (125, 395), pts=[(470, 375), (125, 375)])
    E(d, a3, d2, (195, 435), (680, 455), pts=[(680, 435)])
    T(d, 238, 416, 160, 16, "Hủy đơn (nhập lý do)", align="left")
    E(d, a3, s1, (125, 475), (400, 525), pts=[(125, 505), (400, 505)])
    T(d, 131, 470, 95, 32, "Chuyển<br>trạng thái", size=12, align="left")
    E(d, s1, d1, (400, 581), (400, 605))
    E(d, d1, s2, (400, 705), (400, 735))
    T(d, 407, 708, 30, 16, "Có", align="left")
    E(d, s2, s6, (400, 805), (400, 870))
    E(d, d1, s6, (270, 655), (380, 900), pts=[(250, 655), (250, 900)])
    T(d, 254, 835, 50, 16, "Không", align="left")
    E(d, d2, s4, (680, 535), (680, 560))
    T(d, 687, 537, 30, 16, "Có", align="left")
    E(d, s4, d3, (680, 610), (680, 632))
    E(d, d3, s5, (680, 728), (680, 750))
    T(d, 687, 729, 30, 16, "Có", align="left")
    E(d, s5, s6, (680, 830), (680, 870))
    E(d, d2, s6, (770, 495), (720, 900), pts=[(815, 495), (815, 900)])
    T(d, 773, 476, 38, 16, "Không", size=12)
    E(d, d3, s6, (780, 680), (720, 900), pts=[(815, 680), (815, 900)])
    T(d, 773, 661, 38, 16, "Không", size=12)
    E(d, s6, en, (550, 930), (550, 947))
    return d


# =================================================================== SƠ ĐỒ TỔ CHỨC GIAO DIỆN
ROOT = "rounded=1;arcSize=12;fillColor=#000000;strokeColor=#000000;fontColor=#FFFFFF;fontSize=14;"
L1 = "rounded=1;arcSize=12;fillColor=#E6E6E6;strokeColor=#000000;strokeWidth=1.5;fontColor=#000000;fontSize=13;"
L2 = "rounded=1;arcSize=12;fillColor=#FFFFFF;strokeColor=#000000;strokeWidth=1.5;fontColor=#000000;fontSize=13;"


def lab(name, url=None, root=False):
    c = "#DDDDDD" if root else "#444444"
    s = "<b>%s</b>" % name
    if url:
        s += "<br><font style=\"font-size:11px\" color=\"%s\">%s</font>" % (c, url)
    return s


def tree_edge(d, a, b, trunk):
    ax, ay, aw, ah = GEO[a]
    bx, by, bw, bh = GEO[b]
    p0 = (ax + aw, ay + ah / 2)
    p1 = (bx, by + bh / 2)
    st = "edgeStyle=none;rounded=0;endArrow=none;strokeColor=#000000;strokeWidth=1.3;"
    st += "exitX=1;exitY=0.5;exitDx=0;exitDy=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;"
    return d.edge(a, b, "", st, pts=[(trunk, p0[1]), (trunk, p1[1])])


def sitemap_khach():
    W = 810
    d = Dia("So do to chuc giao dien khach", W, 900)
    title(d, W, "Tổ chức giao diện: website khách hàng")
    C0, C1, C2, C3 = (20, 120), (170, 172), (375, 185), (595, 195)
    H, P, Y0 = 40, 50, 90

    def at(col, row, label, style=L2, h=H):
        x, w = col
        cy = Y0 + P * row
        return N(d, x, cy - h / 2, w, h, label, style)

    root = at(C0, 7, lab("Trang chủ", "/home", root=True), ROOT, h=56)
    l1 = {
        "shop": at(C1, 0, lab("Cửa hàng", "/products"), L1),
        "search": at(C1, 1, lab("Tìm nhanh (ngăn kéo)", "/search/quick"), L1),
        "blog": at(C1, 2, lab("Blog", "/blog"), L1),
        "about": at(C1, 3, lab("Giới thiệu", "/about"), L1),
        "cart": at(C1, 4.5, lab("Giỏ hàng (ngăn kéo)", "/cart"), L1),
        "guest": at(C1, 7, lab("Tài khoản:<br>chưa đăng nhập"), L1, h=46),
        "user": at(C1, 11.5, lab("Tài khoản:<br>đã đăng nhập"), L1, h=46),
    }
    for k in l1.values():
        tree_edge(d, root, k, 155)
    pd = at(C2, 0, lab("Chi tiết sản phẩm", "/product?slug=…"))
    bd = at(C2, 2, lab("Chi tiết bài viết", "/blog/detail?slug=…"))
    co = at(C2, 4.5, lab("Thanh toán", "/checkout"))
    tree_edge(d, l1["shop"], pd, 357)
    tree_edge(d, l1["blog"], bd, 357)
    tree_edge(d, l1["cart"], co, 357)
    ok = at(C3, 4, lab("Đặt hàng thành công", "/order-success?code=…"))
    pay = at(C3, 5, lab("Thanh toán chuyển khoản", "/order-pay (hủy: trang Đã hủy)"))
    tree_edge(d, co, ok, 577)
    tree_edge(d, co, pay, 577)
    lg = at(C2, 6, lab("Đăng nhập", "/login"))
    rg = at(C2, 7, lab("Tạo tài khoản", "/register"))
    fg = at(C2, 8, lab("Quên mật khẩu", "/forgot-password"))
    for k in (lg, rg, fg):
        tree_edge(d, l1["guest"], k, 357)
    rp = at(C3, 7.5, lab("Đặt mật khẩu (link mail)", "/reset-password?token=…"))
    tree_edge(d, rg, rp, 577)
    tree_edge(d, fg, rp, 577)
    od = at(C2, 9, lab("Đơn hàng", "/orders"))
    rows = [(10, "Hồ sơ", "/profile"), (11, "Yêu thích", "/wishlist"), (12, "Sổ địa chỉ", "/addresses"),
            (13, "Trang quản trị (chỉ Admin)", "/admin, xem Hình 3.12"), (14, "Đăng xuất", "/logout")]
    tree_edge(d, l1["user"], od, 357)
    for r, n, u in rows:
        tree_edge(d, l1["user"], at(C2, r, lab(n, u)), 357)
    tree_edge(d, od, at(C3, 9, lab("Chi tiết đơn", "/order?code=…")), 577)
    T(d, 20, 828, 770, 52, "Header (menu Cửa hàng, Mới, Bán chạy, Blog, Giới thiệu; tìm kiếm; tài khoản; giỏ hàng) và "
                           "footer có trên mọi trang. «Mới», «Bán chạy» và từng danh mục là /products với tham số sort, "
                           "category. Trang lỗi dùng chung: 403, 404, 500.", size=12, italic=True, align="left")
    return d


def sitemap_admin():
    W = 810
    d = Dia("So do to chuc giao dien admin", W, 800)
    title(d, W, "Tổ chức giao diện: trang quản trị")
    C0, C1, C2, C3 = (20, 150), (200, 130), (365, 190), (590, 200)
    H, P, Y0 = 40, 50, 90

    def at(col, row, label, style=L2, h=H):
        x, w = col
        cy = Y0 + P * row
        return N(d, x, cy - h / 2, w, h, label, style)

    root = at(C0, 6, lab("Trang quản trị", "/admin (chỉ Admin)", root=True), ROOT, h=56)
    g = {
        "dash": at(C1, 0, lab("Tổng quan", "/admin"), L1),
        "sale": at(C1, 3, lab("Bán hàng"), L1),
        "content": at(C1, 7, lab("Nội dung"), L1),
        "sys": at(C1, 9.5, lab("Hệ thống"), L1),
        "site": at(C1, 11, lab("Xem website", "/home"), L1),
        "out": at(C1, 12, lab("Đăng xuất", "/logout"), L1),
    }
    for k in g.values():
        tree_edge(d, root, k, 185)
    sale = [(1, "Đơn hàng", "/admin/orders"), (2, "Sản phẩm", "/admin/products"), (3, "Danh mục", "/admin/categories"),
            (4, "Màu và Size", "/admin/attributes"), (5, "Voucher", "/admin/vouchers")]
    nodes = {}
    for r, n, u in sale:
        nodes[n] = at(C2, r, lab(n, u))
        tree_edge(d, g["sale"], nodes[n], 347)
    for r, n, u in [(6, "Banner", "/admin/banners"), (7, "Blog", "/admin/blogs"), (8, "Bình luận", "/admin/reviews")]:
        nodes[n] = at(C2, r, lab(n, u))
        tree_edge(d, g["content"], nodes[n], 347)
    for r, n, u in [(9, "Người dùng", "/admin/users"), (10, "Thùng rác", "/admin/trash")]:
        nodes[n] = at(C2, r, lab(n, u))
        tree_edge(d, g["sys"], nodes[n], 347)
    tree_edge(d, nodes["Đơn hàng"], at(C3, 1, lab("Chi tiết đơn", "/admin/order?code=…")), 572)
    tree_edge(d, nodes["Sản phẩm"], at(C3, 2, lab("Thêm, sửa sản phẩm", "/admin/products/form")), 572)
    tree_edge(d, nodes["Blog"], at(C3, 7, lab("Thêm, sửa bài viết", "/admin/blogs/form")), 572)
    T(d, 20, 728, 770, 52, "Vào từ /login hoặc /admin/login (dùng chung một trang). AdminFilter chặn mọi đường dẫn "
                           "/admin/*: chưa đăng nhập thì chuyển sang trang đăng nhập, đăng nhập nhưng không phải Admin "
                           "thì báo 403.", size=12, italic=True, align="left")
    return d


# =================================================================== WIREFRAME
def tx(d, x, y, w, h, s, size=12, bold=False, align="left", color="#000000", italic=False, under=False):
    return T(d, x, y, w, h, s, size=size, align=align, italic=italic, bold=bold, under=under, color=color)


def frame(d, x, y, w, h, url):
    d.box(x, y, w, h, "", "rounded=0;strokeColor=#000000;strokeWidth=2;fillColor=#FFFFFF;")
    d.box(x, y, w, 30, "", "rounded=0;strokeColor=#000000;strokeWidth=2;fillColor=#E9E9E9;")
    for i in range(3):
        d.box(x + 12 + i * 15, y + 10, 10, 10, "", "ellipse;strokeColor=#666666;fillColor=#FFFFFF;")
    d.box(x + 66, y + 6, w - 82, 18, url, "rounded=1;arcSize=50;strokeColor=#888888;fillColor=#FFFFFF;fontSize=11;"
                                          "align=left;spacingLeft=10;fontColor=#222222;")
    return y + 30


def hline(d, x1, x2, y, c="#BBBBBB"):
    d.edge(None, None, "", "endArrow=none;strokeColor=%s;strokeWidth=1;" % c, src_pt=(x1, y), tgt_pt=(x2, y))


def vline(d, x, y1, y2, c="#BBBBBB"):
    d.edge(None, None, "", "endArrow=none;strokeColor=%s;strokeWidth=1;" % c, src_pt=(x, y1), tgt_pt=(x, y2))


def ph(d, x, y, w, h, label="", fill="#F2F2F2", cross=True, size=11):
    d.box(x, y, w, h, label, "rounded=0;strokeColor=#8C8C8C;strokeWidth=1;fillColor=%s;fontSize=%d;fontColor=#555555;"
                             "whiteSpace=wrap;" % (fill, size))
    if cross:
        st = "endArrow=none;strokeColor=#BDBDBD;strokeWidth=1;"
        d.edge(None, None, "", st, src_pt=(x, y), tgt_pt=(x + w, y + h))
        d.edge(None, None, "", st, src_pt=(x + w, y), tgt_pt=(x, y + h))


def bar(d, x, y, w, h=7, c="#C8C8C8"):
    d.box(x, y, w, h, "", "rounded=1;arcSize=50;strokeColor=none;fillColor=%s;" % c)


def btn(d, x, y, w, h, s, filled=True, size=12):
    if filled:
        st = "rounded=1;arcSize=50;strokeColor=#111111;fillColor=#111111;fontColor=#FFFFFF;fontSize=%d;fontStyle=1;" % size
    else:
        st = "rounded=1;arcSize=50;strokeColor=#111111;strokeWidth=1.3;fillColor=#FFFFFF;fontColor=#111111;fontSize=%d;" % size
    d.box(x, y, w, h, s, st)


def chip(d, x, y, w, s, size=11, h=22):
    d.box(x, y, w, h, s, "rounded=1;arcSize=50;strokeColor=#777777;fillColor=#FFFFFF;fontSize=%d;fontColor=#111111;" % size)


def field(d, x, y, w, h, label, value=None):
    d.box(x, y, w, h, "", "rounded=1;arcSize=12;strokeColor=#9A9A9A;strokeWidth=1.2;fillColor=#FFFFFF;")
    tx(d, x + 10, y + 3, w - 20, 14, label, size=10, color="#666666")
    if value:
        tx(d, x + 10, y + 17, w - 20, 16, value, size=12)
    else:
        bar(d, x + 10, y + h - 14, w * 0.45, 6)


def card(d, x, y, w, ih):
    ph(d, x, y, w, ih)
    bar(d, x, y + ih + 9, w * 0.7)
    bar(d, x, y + ih + 22, w * 0.35, 7, "#9E9E9E")


def dot(d, cx, cy, r, fill="#FFFFFF", stroke="#555555"):
    d.box(cx - r, cy - r, 2 * r, 2 * r, "", "ellipse;strokeColor=%s;fillColor=%s;strokeWidth=1.2;" % (stroke, fill))


def shop_header(d, x, y, w):
    d.box(x, y, w, 24, "‹&nbsp;&nbsp;&nbsp;&nbsp;Phí ship cố định 30.000đ, miễn phí khi dùng mã giảm giá&nbsp;&nbsp;&nbsp;&nbsp;›",
          "strokeColor=none;fillColor=#2B2B2B;fontColor=#FFFFFF;fontSize=11;")
    y += 24
    tx(d, x + 16, y + 15, 320, 20, "Cửa hàng ▾&nbsp;&nbsp;&nbsp;Mới&nbsp;&nbsp;&nbsp;Bán chạy&nbsp;&nbsp;&nbsp;Blog"
                                   "&nbsp;&nbsp;&nbsp;Giới thiệu", size=12)
    cx = x + w / 2
    dot(d, cx, y + 18, 11, stroke="#000000")
    tx(d, cx - 40, y + 30, 80, 14, "Saltair", size=11, bold=True, align="center")
    tx(d, x + w - 246, y + 15, 230, 20, "Tài khoản&nbsp;&nbsp;&nbsp;Tìm kiếm&nbsp;&nbsp;&nbsp;Giỏ hàng (2)", size=12,
       align="right")
    hline(d, x, x + w, y + 50)
    return y + 50


def wf_trang_chu():
    W = 800
    d = Dia("WF trang chu", W, 1030)
    title(d, W, "Wireframe: Trang chủ (/home)")
    X, FW = 20, 760
    y = frame(d, X, 50, FW, 965, "saltair…/home")
    y = shop_header(d, X, y, FW)
    d.box(X, y, FW, 210, "", "strokeColor=none;fillColor=#E3E3E3;")
    tx(d, X + FW - 270, y + 8, 260, 16, "Ảnh banner (slider, Admin quản lý)", size=11, italic=True, color="#555555",
       align="right")
    tx(d, X + 30, y + 108, 200, 16, "BỘ SƯU TẬP MỚI", size=11)
    tx(d, X + 30, y + 126, 380, 36, "Basic cho ngày nắng.", size=26, bold=True)
    btn(d, X + 30, y + 168, 104, 28, "Mua ngay", filled=False)
    for i in range(3):
        dot(d, X + FW - 64 + i * 14, y + 190, 4, fill="#FFFFFF" if i else "#555555")
    y += 210
    cw = FW / 4
    for i, s in enumerate(["4,7/5 từ khách hàng", "Phí ship 30.000đ", "Miễn phí ship với mã giảm giá", "Ưu đãi đơn đầu tiên"]):
        d.box(X + i * cw, y, cw, 46, s, "strokeColor=#BBBBBB;fillColor=#FFFFFF;fontSize=11;whiteSpace=wrap;")
    y += 46
    tx(d, X + 20, y + 12, 220, 24, "Hàng mới về", size=16, bold=True)
    tx(d, X + FW - 90, y + 12, 70, 24, "‹&nbsp;&nbsp;&nbsp;›", size=15, align="right")
    cw = (FW - 40 - 3 * 14) / 4
    for i in range(4):
        card(d, X + 20 + i * (cw + 14), y + 44, cw, 110)
    y += 190
    d.box(X, y, FW, 64, "<b>Thứ đầu tiên bạn mặc vào mỗi sáng nên thật dễ chịu.</b><br>"
                        "<font style=\"font-size:11px\">Đoạn giới thiệu chất liệu, form dáng</font>",
          "strokeColor=none;fillColor=#2B2B2B;fontColor=#FFFFFF;fontSize=13;")
    y += 76
    hw = (FW - 40 - 14) / 2
    for i, t in enumerate(["Áo nỉ và Hoodie", "Áo khoác"]):
        bx = X + 20 + i * (hw + 14)
        d.box(bx, y, hw, 104, "", "strokeColor=#8C8C8C;fillColor=#E3E3E3;")
        tx(d, bx + 16, y + 38, 220, 18, t, size=13, bold=True)
        btn(d, bx + 16, y + 64, 90, 24, "Khám phá", filled=False, size=11)
        tx(d, bx + hw - 160, y + 6, 152, 16, "Ảnh danh mục", size=10, italic=True, color="#555555", align="right")
    y += 118
    rest = [("Nhóm danh mục", "các ô ảnh vuông, bấm để lọc sản phẩm"),
            ("Nổi bật, Bán chạy", "băng chuyền sản phẩm giống «Hàng mới về»"),
            ("Đánh giá của khách", "điểm trung bình và các đánh giá mới nhất"),
            ("Không chỉ là đồ basic", "thẻ các bài blog mới nhất"),
            ("Mã ưu đãi WELCOME10", "ô email, chuyển sang trang Đăng nhập"),
            ("Footer", "liên kết Cửa hàng, Giới thiệu, Blog, Đơn hàng của tôi, Yêu thích")]
    for t, s in rest:
        d.box(X + 20, y, FW - 40, 28, "<b>%s</b>: %s" % (t, s), "rounded=0;strokeColor=#9A9A9A;dashed=1;"
              "fillColor=#F7F7F7;fontSize=12;align=left;spacingLeft=10;")
        y += 34
    return d


def wf_san_pham():
    W = 800
    d = Dia("WF san pham", W, 800)
    title(d, W, "Wireframe: Danh sách sản phẩm (/products)")
    X, FW = 20, 760
    y = frame(d, X, 50, FW, 725, "saltair…/products?category=…&sort=…")
    y = shop_header(d, X, y, FW)
    top = y
    tx(d, X, y + 18, FW, 30, "Tất cả sản phẩm", size=22, bold=True, align="center")
    tx(d, X, y + 52, FW, 18, "Đồ basic nhẹ, thoáng và dễ phối cho những ngày nắng.", size=12, align="center",
       color="#444444")
    hline(d, X, X + FW, y + 84)
    y += 84
    tx(d, X + 20, y + 10, 150, 20, "24 sản phẩm", size=12)
    d.box(X + 360, y + 14, 12, 12, "", "strokeColor=#666666;fillColor=none;")
    d.box(X + 378, y + 14, 12, 12, "", "strokeColor=#666666;fillColor=#666666;")
    tx(d, X + 396, y + 10, 130, 20, "☰ Lọc và sắp xếp", size=12)
    y += 40
    chip(d, X + 20, y, 120, "Áo thun và Polo ✕")
    chip(d, X + 148, y, 116, "Dưới 300.000đ ✕")
    y += 34
    cw = (FW - 40 - 3 * 14) / 4
    for r in range(2):
        for c in range(4):
            card(d, X + 20 + c * (cw + 14), y + r * 196, cw, 150)
    y += 2 * 196
    tx(d, X, y + 2, 560, 22, "‹&nbsp;&nbsp;&nbsp;&nbsp;<b><u>1</u></b>&nbsp;&nbsp;&nbsp;&nbsp;2&nbsp;&nbsp;&nbsp;&nbsp;›"
                            "&nbsp;&nbsp;&nbsp;(12 sản phẩm/trang)", size=12, align="center")
    # ngăn kéo Lọc và sắp xếp (đang mở), phủ lên cột thứ tư
    DX, DY, DW, DH = X + FW - 200, top, 200, 50 + 725 - top
    d.box(DX, DY, DW, DH, "", "strokeColor=#000000;strokeWidth=2;fillColor=#FFFFFF;")
    ix = DX + 14
    yy = DY + 12
    tx(d, ix, yy, 150, 22, "Lọc và sắp xếp", size=14, bold=True)
    tx(d, DX + DW - 34, yy, 22, 22, "✕", size=13, align="center")
    yy += 34
    tx(d, ix, yy, 170, 16, "Sắp xếp", size=12, bold=True)
    yy += 20
    for i, s in enumerate(["Mới nhất", "Bán chạy", "Đánh giá cao", "Giá tăng dần", "Giá giảm dần"]):
        dot(d, ix + 6, yy + 8, 5, fill="#333333" if i == 0 else "#FFFFFF")
        tx(d, ix + 18, yy, 150, 16, s, size=11)
        yy += 18
    yy += 10
    tx(d, ix, yy, 170, 16, "Danh mục", size=12, bold=True)
    yy += 20
    for s in ["Áo thun và Polo", "Áo nỉ và Hoodie", "Áo khoác", "Quần"]:
        d.box(ix + 1, yy + 3, 10, 10, "", "strokeColor=#555555;fillColor=#FFFFFF;")
        tx(d, ix + 18, yy, 150, 16, s, size=11)
        yy += 18
    yy += 10
    tx(d, ix, yy, 170, 16, "Khoảng giá (đ)", size=12, bold=True)
    yy += 20
    field(d, ix, yy, 80, 30, "Thấp nhất")
    field(d, ix + 92, yy, 80, 30, "Cao nhất")
    yy += 38
    chip(d, ix, yy, 84, "Dưới 300.000đ", size=10, h=20)
    chip(d, ix + 88, yy, 84, "Trên 500.000đ", size=10, h=20)
    yy += 24
    chip(d, ix, yy, 120, "300.000đ - 500.000đ", size=10, h=20)
    yy += 32
    tx(d, ix, yy, 170, 16, "Màu", size=12, bold=True)
    yy += 22
    for i, c in enumerate(["#FFFFFF", "#DDDDDD", "#AAAAAA", "#777777", "#444444", "#111111"]):
        dot(d, ix + 9 + i * 26, yy + 9, 9, fill=c)
    yy += 30
    tx(d, ix, yy, 170, 16, "Size", size=12, bold=True)
    yy += 22
    for i, s in enumerate(["S", "M", "L", "XL"]):
        chip(d, ix + i * 42, yy, 36, s, size=11)
    yy += 36
    btn(d, ix, DY + DH - 50, DW - 28, 34, "Áp dụng")
    return d


def wf_chi_tiet():
    W = 800
    d = Dia("WF chi tiet san pham", W, 1040)
    title(d, W, "Wireframe: Chi tiết sản phẩm (/product)")
    X, FW = 20, 760
    y = frame(d, X, 50, FW, 975, "saltair…/product?slug=…")
    y = shop_header(d, X, y, FW)
    gx, gy, gw, gh = X + 20, y + 20, 194, 190
    for r in range(2):
        for c in range(2):
            ph(d, gx + c * (gw + 12), gy + r * (gh + 12), gw, gh)
    tx(d, gx, gy + 2 * gh + 16, 400, 16, "Ảnh sản phẩm (lưới 2 cột khi có nhiều ảnh)", size=11, italic=True,
       color="#555555")
    ix, iw = X + 450, 290
    yy = y + 20
    tx(d, ix, yy, iw, 24, "Tên sản phẩm", size=18, bold=True)
    tx(d, ix, yy + 28, iw, 20, "549.000đ", size=15, bold=True)
    tx(d, ix, yy + 54, iw, 16, "★★★★★&nbsp;&nbsp;5,0 · 1 đánh giá", size=11)
    tx(d, ix, yy + 82, iw, 16, "Màu: Trắng ngà", size=12)
    for i, c in enumerate(["#FFFFFF", "#CCCCCC", "#999999"]):
        dot(d, ix + 13 + i * 34, yy + 116, 13, fill=c, stroke="#000000" if i == 0 else "#888888")
    tx(d, ix, yy + 140, iw, 16, "Size: S", size=12)
    for i, s in enumerate(["S", "M", "L", "XL"]):
        d.box(ix + i * 56, yy + 162, 48, 28, s, "rounded=1;arcSize=50;fillColor=#FFFFFF;fontSize=12;strokeColor=%s;"
              "strokeWidth=%s;" % (("#000000", 1.6) if i == 0 else ("#BBBBBB", 1)))
    tx(d, ix, yy + 198, iw, 16, "Còn hàng.", size=11, color="#555555")
    tx(d, ix, yy + 222, iw, 16, "✎ Bảng size", size=12, under=True)
    btn(d, ix, yy + 250, iw, 40, "Thêm vào giỏ", size=13)
    tx(d, ix, yy + 298, iw - 80, 32, "Phí ship cố định 30.000đ · Miễn phí khi dùng mã giảm giá", size=11)
    tx(d, ix + iw - 76, yy + 306, 76, 16, "♡ Yêu thích", size=11, under=True, align="right")
    for i, s in enumerate(["Mô tả", "Chất liệu"]):
        hline(d, ix, ix + iw, yy + 340 + i * 32, "#999999")
        tx(d, ix, yy + 346 + i * 32, iw - 30, 20, s, size=12, bold=True)
        tx(d, ix + iw - 24, yy + 346 + i * 32, 20, 20, "+", size=14, align="center")
    hline(d, ix, ix + iw, yy + 404, "#999999")
    y = gy + 2 * gh + 12 + 30
    hline(d, X, X + FW, y)
    tx(d, X + 20, y + 12, 200, 24, "Đánh giá", size=16, bold=True)
    bx, by = X + 20, y + 46
    d.box(bx, by, 250, 150, "", "rounded=0;strokeColor=#BBBBBB;fillColor=#FAFAFA;")
    tx(d, bx + 14, by + 10, 80, 34, "5,0", size=26, bold=True)
    tx(d, bx + 90, by + 12, 150, 16, "★★★★★", size=12)
    tx(d, bx + 90, by + 28, 150, 16, "1 đánh giá", size=11, color="#555555")
    for i in range(5):
        tx(d, bx + 14, by + 54 + i * 18, 30, 14, "%d★" % (5 - i), size=10)
        bar(d, bx + 46, by + 58 + i * 18, 180, 7, "#E0E0E0")
        if i == 0:
            bar(d, bx + 46, by + 58, 180, 7, "#555555")
    rx, rw = X + 290, 450
    tx(d, rx, by, 200, 16, "<b>Tên khách</b>&nbsp;&nbsp;<font color=\"#777777\">12/11/2026</font>", size=11)
    tx(d, rx, by + 18, 120, 16, "★★★★★", size=11)
    bar(d, rx, by + 42, rw * 0.9)
    bar(d, rx, by + 56, rw * 0.6)
    d.box(rx, by + 76, rw, 112, "", "rounded=0;strokeColor=#9A9A9A;dashed=1;fillColor=#FFFFFF;")
    tx(d, rx + 12, by + 82, rw - 24, 18, "<b>Viết đánh giá</b> (chỉ khi khách có đơn Hoàn thành chứa sản phẩm)", size=11)
    tx(d, rx + 12, by + 102, 120, 16, "☆☆☆☆☆", size=13)
    d.box(rx + 12, by + 122, rw - 140, 54, "", "rounded=1;arcSize=8;strokeColor=#9A9A9A;fillColor=#FFFFFF;")
    btn(d, rx + rw - 118, by + 146, 106, 30, "Gửi đánh giá", size=11)
    y = by + 206
    tx(d, X + 20, y, 300, 22, "Có thể bạn cũng thích", size=15, bold=True)
    cw = (FW - 40 - 3 * 14) / 4
    for i in range(4):
        card(d, X + 20 + i * (cw + 14), y + 32, cw, 90)
    return d


def wf_thanh_toan():
    W = 800
    d = Dia("WF thanh toan", W, 880)
    title(d, W, "Wireframe: Thanh toán (/checkout)")
    X, FW = 20, 760
    FH = 820
    y = frame(d, X, 50, FW, FH, "saltair…/checkout")
    dot(d, X + FW / 2, y + 20, 11, stroke="#000000")
    tx(d, X + FW / 2 - 40, y + 32, 80, 14, "Saltair", size=11, bold=True, align="center")
    hline(d, X, X + FW, y + 52)
    y += 52
    rx = X + 420
    d.box(rx, y, FW - 420, 50 + FH - y, "", "strokeColor=none;fillColor=#F2F2F2;")
    vline(d, rx, y, 50 + FH)
    lx, lw = X + 30, 370
    yy = y + 18
    tx(d, lx, yy, 200, 22, "Liên hệ", size=15, bold=True)
    tx(d, lx + lw - 90, yy, 90, 22, "Đăng nhập", size=12, under=True, align="right")
    field(d, lx, yy + 28, lw, 40, "Email", "khach@gmail.com")
    tx(d, lx, yy + 72, lw, 16, "Dùng để xem lại đơn hàng: đăng ký tài khoản bằng chính email này.", size=10,
       color="#555555")
    yy += 100
    tx(d, lx, yy, 200, 22, "Giao hàng", size=15, bold=True)
    tx(d, lx, yy + 22, lw, 16, "Đã đăng nhập: chọn địa chỉ trong sổ hoặc «Địa chỉ khác»", size=10, italic=True,
       color="#555555")
    yy += 42
    field(d, lx, yy, lw, 38, "Họ và tên người nhận")
    field(d, lx, yy + 44, lw, 38, "Số nhà, tên đường")
    field(d, lx, yy + 88, (lw - 10) / 2, 38, "Phường, xã")
    field(d, lx + (lw + 10) / 2, yy + 88, (lw - 10) / 2, 38, "Quận, huyện")
    field(d, lx, yy + 132, lw, 38, "Tỉnh, thành phố")
    field(d, lx, yy + 176, lw, 38, "Số điện thoại")
    yy += 228
    tx(d, lx, yy, 250, 20, "Phương thức vận chuyển", size=13, bold=True)
    d.box(lx, yy + 24, lw, 44, "", "rounded=1;arcSize=12;strokeColor=#9A9A9A;fillColor=#F2F2F2;")
    tx(d, lx + 12, yy + 28, 250, 18, "Giao hàng tiêu chuẩn", size=12)
    tx(d, lx + 12, yy + 46, 250, 16, "Giao trong 2 đến 4 ngày làm việc", size=10, color="#555555")
    tx(d, lx + lw - 110, yy + 36, 100, 18, "Miễn phí", size=12, bold=True, align="right")
    yy += 82
    tx(d, lx, yy, 250, 22, "Thanh toán", size=15, bold=True)
    for i, s in enumerate(["Thanh toán khi nhận hàng (COD)", "Chuyển khoản ngân hàng (mã QR qua payOS)"]):
        d.box(lx, yy + 26 + i * 36, lw, 36, "", "rounded=0;strokeColor=#9A9A9A;fillColor=#FFFFFF;")
        dot(d, lx + 16, yy + 44 + i * 36, 6, fill="#333333" if i == 0 else "#FFFFFF")
        tx(d, lx + 30, yy + 34 + i * 36, lw - 40, 20, s, size=12)
    yy += 108
    tx(d, lx, yy, 200, 20, "Ghi chú", size=13, bold=True)
    d.box(lx, yy + 24, lw, 46, "", "rounded=1;arcSize=10;strokeColor=#9A9A9A;fillColor=#FFFFFF;")
    btn(d, lx, yy + 84, lw, 42, "Đặt hàng", size=14)
    px, pw = rx + 26, FW - 420 - 52
    yy = y + 22
    for i, (n, v, p) in enumerate([("Quần linen", "Trắng ngà / S", "549.000đ")]):
        ph(d, px, yy + i * 70, 56, 56)
        d.box(px + 44, yy + i * 70 - 8, 20, 20, str(i + 1), "ellipse;fillColor=#111111;strokeColor=#111111;"
              "fontColor=#FFFFFF;fontSize=10;fontStyle=1;")
        tx(d, px + 70, yy + i * 70 + 10, 150, 18, n, size=12)
        tx(d, px + 70, yy + i * 70 + 28, 150, 16, v, size=10, color="#555555")
        tx(d, px + pw - 90, yy + i * 70 + 18, 90, 18, p, size=12, align="right")
    yy += 80
    field(d, px, yy, pw - 92, 40, "Mã giảm giá")
    btn(d, px + pw - 84, yy + 4, 84, 32, "Áp dụng", filled=False, size=12)
    chip(d, px, yy + 48, 118, "WELCOME10 ✕", size=11, h=24)
    yy += 90
    for i, (a, b) in enumerate([("Tạm tính · 1 sản phẩm", "549.000đ"), ("Giảm giá (WELCOME10)", "- 50.000đ"),
                                ("Vận chuyển", "Miễn phí")]):
        tx(d, px, yy + i * 26, 200, 18, a, size=12)
        tx(d, px + pw - 120, yy + i * 26, 120, 18, b, size=12, align="right")
    yy += 86
    tx(d, px, yy, 150, 24, "Tổng cộng", size=16, bold=True)
    tx(d, px + pw - 160, yy, 160, 24, "<font style=\"font-size:10px\" color=\"#666666\">VND</font> 499.000đ", size=16,
       bold=True, align="right")
    tx(d, px, yy + 40, pw, 62, "Mã giảm giá được kiểm tra 7 bước khi bấm «Áp dụng» và kiểm tra lại khi đặt hàng. Có mã giảm giá thì miễn phí vận chuyển.",
       size=10, italic=True, color="#555555")
    return d


def wf_admin_don():
    W = 800
    d = Dia("WF admin chi tiet don", W, 765)
    title(d, W, "Wireframe: Admin – chi tiết đơn hàng (/admin/order)")
    X, FW, FH = 20, 760, 700
    y0 = frame(d, X, 50, FW, FH, "saltair…/admin/order?code=SA20261203003")
    bottom = 50 + FH
    SW = 150
    vline(d, X + SW, y0, bottom, "#999999")
    dot(d, X + 26, y0 + 24, 10, stroke="#000000")
    tx(d, X + 42, y0 + 15, 100, 18, "<b>Saltair</b> Quản trị", size=11)
    hline(d, X, X + SW, y0 + 48, "#CCCCCC")
    yy = y0 + 58
    items = [("Tổng quan", 0), ("BÁN HÀNG", 1), ("Đơn hàng", 2), ("Sản phẩm", 0), ("Danh mục", 0), ("Màu và Size", 0),
             ("Voucher", 0), ("NỘI DUNG", 1), ("Banner", 0), ("Blog", 0), ("Bình luận", 0), ("HỆ THỐNG", 1),
             ("Người dùng", 0), ("Thùng rác", 0)]
    for s, kind in items:
        if kind == 1:
            tx(d, X + 14, yy + 4, SW - 20, 16, s, size=9, color="#777777", bold=True)
            yy += 24
            continue
        if kind == 2:
            d.box(X + 8, yy, SW - 16, 26, "", "rounded=1;arcSize=50;strokeColor=#111111;fillColor=#111111;")
            tx(d, X + 22, yy + 4, SW - 30, 18, s, size=12, color="#FFFFFF")
        else:
            tx(d, X + 22, yy + 4, SW - 30, 18, s, size=12)
        yy += 30
    hline(d, X, X + SW, bottom - 66, "#CCCCCC")
    tx(d, X + 22, bottom - 58, SW - 30, 18, "Xem website", size=12)
    tx(d, X + 22, bottom - 32, SW - 30, 18, "Đăng xuất", size=12)
    cx, cw = X + SW, FW - SW
    tx(d, cx + 20, y0 + 12, 300, 24, "Đơn SA20261203003", size=16, bold=True)
    tx(d, cx + cw - 190, y0 + 14, 140, 20, "Quản trị Saltair", size=12, align="right")
    dot(d, cx + cw - 30, y0 + 24, 13, fill="#111111", stroke="#111111")
    hline(d, cx, X + FW, y0 + 48, "#CCCCCC")
    top = y0 + 48
    d.box(cx + 1, top + 1, cw - 2, bottom - top - 2, "", "strokeColor=none;fillColor=#F2F2F2;")
    tx(d, cx + 20, top + 14, 260, 16, "Saltair / Đơn SA20261203003", size=10, color="#666666")
    btn(d, cx + cw - 150, top + 8, 130, 28, "← Danh sách đơn", filled=False, size=11)
    yy = top + 50
    xx = cx + 20
    for s, w in [("Chờ xác nhận", 96), ("Chưa thanh toán", 106), ("Đặt lúc 03/12/2026 19:10", 156),
                 ("Mã giảm giá WELCOME10", 156)]:
        chip(d, xx, yy, w, s, size=10, h=22)
        xx += w + 8
    card_st = "rounded=0;strokeColor=#C8C8C8;fillColor=#FFFFFF;"
    lx, lw = cx + 20, 380
    ry, rx2, rw = top + 86, cx + 412, cw - 432
    d.box(lx, ry, lw, 92, "", card_st)
    tx(d, lx + 16, ry + 10, 250, 20, "Tiến trình đơn hàng", size=13, bold=True)
    sx = [lx + 60, lx + lw / 2, lx + lw - 60]
    hline(d, sx[0], sx[2], ry + 46, "#BBBBBB")
    hline(d, sx[0], sx[1] - 40, ry + 46, "#111111")
    for i, (s, f) in enumerate([("Chờ xác nhận", "#111111"), ("Đang giao", "#FFFFFF"), ("Hoàn thành", "#FFFFFF")]):
        dot(d, sx[i], ry + 46, 7, fill=f, stroke="#555555")
        tx(d, sx[i] - 60, ry + 58, 120, 16, s, size=11, align="center", bold=(i == 0))
    py = ry + 104
    d.box(lx, py, lw, 250, "", card_st)
    tx(d, lx + 16, py + 10, 250, 20, "Sản phẩm (1)", size=13, bold=True)
    cols = [("Sản phẩm", 16, 130, "left"), ("Màu / Size", 150, 80, "left"), ("Đơn giá", 222, 62, "right"),
            ("SL", 288, 22, "center"), ("Thành tiền", 312, 56, "right")]
    for s, off, w, al in cols:
        tx(d, lx + off, py + 40, w, 16, s, size=10, color="#666666", align=al)
    hline(d, lx, lx + lw, py + 62, "#DDDDDD")
    ph(d, lx + 16, py + 70, 34, 40)
    tx(d, lx + 56, py + 80, 90, 18, "Quần linen", size=11)
    tx(d, lx + 150, py + 80, 80, 18, "Trắng ngà / S", size=10)
    tx(d, lx + 222, py + 80, 62, 18, "549.000đ", size=10, align="right")
    tx(d, lx + 288, py + 80, 22, 18, "1", size=10, align="center")
    tx(d, lx + 312, py + 80, 56, 18, "<b>549.000đ</b>", size=10, align="right")
    d.box(lx + 16, py + 122, lw - 32, 116, "", "strokeColor=none;fillColor=#F4F4F4;")
    for i, (a, b) in enumerate([("Tạm tính", "549.000đ"), ("Giảm giá WELCOME10", "- 50.000đ"),
                                ("Phí vận chuyển", "Miễn phí")]):
        tx(d, lx + 28, py + 130 + i * 24, 180, 18, a, size=11)
        tx(d, lx + lw - 150, py + 130 + i * 24, 122, 18, b, size=11, align="right")
    tx(d, lx + 28, py + 206, 150, 22, "Tổng cộng", size=14, bold=True)
    tx(d, lx + lw - 170, py + 206, 142, 22, "499.000đ", size=14, bold=True, align="right")
    d.box(rx2, ry, rw, 150, "", card_st)
    tx(d, rx2 + 14, ry + 10, rw - 28, 20, "Xử lý đơn", size=13, bold=True)
    btn(d, rx2 + 14, ry + 38, rw - 28, 34, "Xác nhận và giao hàng", size=11)
    tx(d, rx2 + 14, ry + 76, rw - 28, 30, "Đơn sẽ chuyển sang Đang giao.", size=10, color="#555555")
    btn(d, rx2 + 14, ry + 108, rw - 28, 30, "Hủy đơn", filled=False, size=11)
    yy = ry + 162
    for t, rows in [("Khách hàng", 3), ("Địa chỉ giao hàng", 2), ("Thanh toán", 2)]:
        h = 34 + rows * 20
        d.box(rx2, yy, rw, h, "", card_st)
        tx(d, rx2 + 14, yy + 8, rw - 28, 20, t, size=13, bold=True)
        for k in range(rows):
            bar(d, rx2 + 14, yy + 38 + k * 20, (rw - 28) * (0.8 if k % 2 == 0 else 0.55))
        yy += h + 12
    dy = py + 262
    d.box(lx, dy, lw, 124, "", "rounded=0;strokeColor=#000000;strokeWidth=1.6;fillColor=#FFFFFF;dashed=1;")
    tx(d, lx + 16, dy + 8, lw - 32, 18, "<b>Hộp thoại Hủy đơn hàng</b> (mở khi bấm «Hủy đơn»)", size=11)
    d.box(lx + 16, dy + 32, lw - 32, 44, "", "rounded=1;arcSize=10;strokeColor=#9A9A9A;fillColor=#FFFFFF;")
    tx(d, lx + 26, dy + 36, 250, 14, "Lý do hủy (5–255 ký tự)", size=10, color="#666666")
    btn(d, lx + lw - 220, dy + 84, 96, 28, "Không hủy", filled=False, size=11)
    btn(d, lx + lw - 114, dy + 84, 98, 28, "Hủy đơn", size=11)
    return d


PAGES = [
    ("sitemap_khach", sitemap_khach),
    ("sitemap_admin", sitemap_admin),
    ("wf_trang_chu", wf_trang_chu),
    ("wf_san_pham", wf_san_pham),
    ("wf_chi_tiet", wf_chi_tiet),
    ("wf_thanh_toan", wf_thanh_toan),
    ("wf_admin_don", wf_admin_don),
    ("hd_dat_hang", hd_dat_hang),
    ("hd_payos", hd_payos),
    ("hd_dang_ky", hd_dang_ky),
    ("hd_admin_don", hd_admin_don),
]

if __name__ == "__main__":
    import shutil
    import tempfile
    only = [x for x in os.environ.get("ONLY", "").split(",") if x]
    pages = [(n, f()) for n, f in PAGES]
    os.makedirs(OUT, exist_ok=True)
    path = os.path.join(OUT, "Saltair_BoSung_Chuong3.drawio")
    save_pages([p for _, p in pages], path)
    work = tempfile.mkdtemp(prefix="saltair_render_")
    for n, dia in pages:
        if only and n not in only:
            continue
        png = os.path.join(work, n + ".png")
        W, H = render(dia, os.path.join(work, n + ".html"), png, os.path.join(work, "chrome-profile"))
        shutil.copyfile(png, os.path.join(OUT, n + ".png"))
        print(n, W, H)
    shutil.rmtree(work, ignore_errors=True)
    print("ok", path)
