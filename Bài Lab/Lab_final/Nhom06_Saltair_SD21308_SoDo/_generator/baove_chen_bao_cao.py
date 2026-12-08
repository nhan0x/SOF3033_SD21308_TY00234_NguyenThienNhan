# -*- coding: utf-8 -*-
"""Bổ sung vào chương 3: chia 3.5 thành 3.5.1-3.5.3 (quy ước, sơ đồ tổ chức giao diện, mockup) và thêm 3.6 Sơ đồ hoạt động.
Dùng: python3 baove_chen_bao_cao.py <docx_vào> <thư_mục_png> <docx_ra>
Hình 3.11-3.21 sinh bằng _generator/baove_bosung.py; nội dung lấy theo code nhánh main (b426e96).
"""
import copy
import re
import sys

import docx
from docx.oxml.ns import qn
from docx.shared import Emu
from docx.text.paragraph import Paragraph
from PIL import Image

SRC, FIG, DST = sys.argv[1:4]
doc = docx.Document(SRC)
body = doc.element.body
W14 = "http://schemas.microsoft.com/office/word/2010/wordml"

FULL_W = 5715000            # 15,875 cm như các hình có sẵn
MAX_H = int(21.5 * 360000)  # 21,5 cm


def txt(e):
    return "".join(t.text or "" for t in e.iter(qn("w:t")))


def sty(e):
    pp = e.find(qn("w:pPr"))
    if pp is not None and pp.find(qn("w:pStyle")) is not None:
        return pp.find(qn("w:pStyle")).get(qn("w:val"))
    return ""


def items():
    return list(body.iterchildren())


def one(pred):
    hits = [i for i, e in enumerate(items()) if e.tag == qn("w:p") and pred(e)]
    assert len(hits) == 1, hits
    return hits[0]


def clean(p):
    """Bỏ paraId/textId (tránh trùng) và lastRenderedPageBreak của đoạn sao chép."""
    for a in ("paraId", "textId"):
        p.attrib.pop("{%s}%s" % (W14, a), None)
    for x in list(p.iter(qn("w:lastRenderedPageBreak"))):
        x.getparent().remove(x)
    return p


def strip_runs(p):
    for r in list(p):
        if r.tag != qn("w:pPr"):
            p.remove(r)


def add_runs(p, text):
    """`mã` -> Consolas 11pt như đoạn 3.2; **đậm** -> in đậm; còn lại là chữ thường."""
    for part in re.split(r"(`[^`]+`|\*\*[^*]+\*\*)", text):
        if not part:
            continue
        r = p.makeelement(qn("w:r"), {})
        if part.startswith("`"):
            part = part[1:-1]
            rpr = r.makeelement(qn("w:rPr"), {})
            f = rpr.makeelement(qn("w:rFonts"), {qn("w:ascii"): "Consolas", qn("w:eastAsia"): "Consolas",
                                                 qn("w:hAnsi"): "Consolas", qn("w:cs"): "Consolas"})
            rpr.append(f)
            for tag in ("w:sz", "w:szCs"):
                rpr.append(rpr.makeelement(qn(tag), {qn("w:val"): "22"}))
            r.append(rpr)
        elif part.startswith("**"):
            part = part[2:-2]
            rpr = r.makeelement(qn("w:rPr"), {})
            rpr.append(rpr.makeelement(qn("w:b"), {}))
            rpr.append(rpr.makeelement(qn("w:bCs"), {}))
            r.append(rpr)
        t = r.makeelement(qn("w:t"), {})
        t.text = part
        if part != part.strip():
            t.set("{http://www.w3.org/XML/1998/namespace}space", "preserve")
        r.append(t)
        p.append(r)


# ---------------------------------------------------------------- mẫu định dạng lấy từ chính báo cáo
i35 = one(lambda e: sty(e) == "Heading2" and txt(e).startswith("3.5. Thiết kế giao diện"))
i_cap310 = one(lambda e: txt(e).startswith("Hình 3.10. "))
i_h3 = one(lambda e: sty(e) == "Heading3" and txt(e).startswith("3.2.1. "))
its = items()
H2_TPL = copy.deepcopy(its[i35])
BODY_TPL = copy.deepcopy(its[i35 + 1])
assert BODY_TPL.find(qn("w:pPr")).find(qn("w:jc")).get(qn("w:val")) == "both"
IMG_PPR = copy.deepcopy(its[i_cap310 - 1].find(qn("w:pPr")))
CAP_TPL = copy.deepcopy(its[i_cap310])
H3_TPL = copy.deepcopy(its[i_h3])


def para(text, keep=False):
    """keep=True: đoạn dẫn đi cùng trang với hình ngay sau nó (keepNext)."""
    p = clean(copy.deepcopy(BODY_TPL))
    strip_runs(p)
    add_runs(p, text)
    if keep:
        ppr = p.find(qn("w:pPr"))
        ppr.insert(0, ppr.makeelement(qn("w:keepNext"), {}))
    return p


def h3(text):
    p = clean(copy.deepcopy(H3_TPL))
    strip_runs(p)
    add_runs(p, text)
    return p


def h2(text, bm_name, bm_id):
    p = clean(copy.deepcopy(H2_TPL))
    bs, be = p.find(qn("w:bookmarkStart")), p.find(qn("w:bookmarkEnd"))
    bs.set(qn("w:name"), bm_name)
    bs.set(qn("w:id"), str(bm_id))
    be.set(qn("w:id"), str(bm_id))
    rs = p.findall(qn("w:r"))
    assert len(rs) == 1
    rs[0].find(qn("w:t")).text = text
    return p


def figure(png, caption):
    """Chèn [đoạn ảnh, đoạn chú thích] theo đúng định dạng Hình 3.10 ngay sau CUR.
    Đoạn ảnh phải nằm trong cây XML trước khi add_picture để id của ảnh (docPr) không trùng."""
    p = body.makeelement(qn("w:p"), {})
    p.append(copy.deepcopy(IMG_PPR))
    put([p])
    w, h = Image.open(png).size
    cx = FULL_W
    cy = round(cx * h / w)
    if cy > MAX_H:
        cy = MAX_H
        cx = round(cy * w / h)
    run = Paragraph(p, doc._body).add_run()
    rpr = run._r.get_or_add_rPr()
    rpr.append(rpr.makeelement(qn("w:noProof"), {}))
    run.add_picture(png, width=Emu(cx), height=Emu(cy))
    c = clean(copy.deepcopy(CAP_TPL))
    rs = c.findall(qn("w:r"))
    assert len(rs) == 1
    rs[0].find(qn("w:t")).text = caption
    put([c])


def insert_after(anchor, elems):
    for e in elems:
        anchor.addnext(e)
        anchor = e
    return anchor


CUR = None


def put(elems):
    global CUR
    CUR = insert_after(CUR, elems)


PNG = lambda name: "%s/%s.png" % (FIG, name)

# ---------------------------------------------------------------- 3.5: đoạn dẫn + 3.5.1
its = items()
h35 = its[i35]
old_intro = its[i35 + 1]
assert txt(old_intro).startswith("Giao diện theo phong cách sáng, phẳng")
insert_after(h35, [
    para("Mục này gồm ba phần: quy ước giao diện dùng chung cho toàn site, sơ đồ tổ chức giao diện (website có những trang "
         "nào và đi từ trang nào sang trang nào) và mockup bố cục các trang chính."),
    h3("3.5.1. Quy ước giao diện"),
])

# ---------------------------------------------------------------- 3.5.2 và 3.5.3 sau Bảng 3.11
i_tbl = one(lambda e: txt(e).startswith("Bảng 3.11. Quy ước giao diện")) + 1
its = items()
assert its[i_tbl].tag == qn("w:tbl")
spacer = its[i_tbl + 1]
assert spacer.tag == qn("w:p") and txt(spacer) == "" and spacer.find(qn("w:r")) is None
i_ch4 = one(lambda e: sty(e) == "Heading1" and txt(e).startswith("CHƯƠNG 4."))
assert i_ch4 == i_tbl + 2, (i_ch4, i_tbl)

CUR = spacer
put([
    h3("3.5.2. Sơ đồ tổ chức giao diện"),
    para("Website có hai khu vực dùng chung một trang đăng nhập `/login`: cửa hàng cho khách (Hình 3.11) và trang quản trị "
         "cho Admin (Hình 3.12). Dưới tên mỗi trang là đường dẫn của servlet xử lý trang đó. Header và footer có trên mọi "
         "trang của cửa hàng, nên từ trang nào cũng đi được tới các trang cấp 1."),
    para("Quyền vào trang do bộ lọc (filter) kiểm tra trước khi tới servlet. `AuthFilter` chặn `/order`, `/orders`, "
         "`/profile`, `/addresses`, `/wishlist` khi chưa đăng nhập và chuyển sang `/login?redirect=…` để đăng nhập xong quay "
         "lại đúng trang đó. `AdminFilter` chặn `/admin` và `/admin/*`: chưa đăng nhập thì chuyển sang `/login`, đã đăng nhập "
         "nhưng không phải Admin thì trả lỗi 403. Giỏ hàng, thanh toán và trang đặt hàng thành công không cần đăng nhập vì "
         "khách vãng lai vẫn có giỏ lưu trong session."),
])
figure(PNG("sitemap_khach"), "Hình 3.11. Sơ đồ tổ chức giao diện phía khách hàng")
figure(PNG("sitemap_admin"), "Hình 3.12. Sơ đồ tổ chức giao diện trang quản trị")
put([
    h3("3.5.3. Mockup các trang chính"),
    para("Năm mockup dưới đây là wireframe đen trắng của các trang chính, chỉ thể hiện bố cục và thành phần: ô có dấu X là "
         "vị trí ảnh, thanh xám là vị trí chữ, khung nét đứt là phần được rút gọn hoặc chỉ hiện trong một số trường hợp "
         "(form viết đánh giá, hộp thoại hủy đơn). Các wireframe này được vẽ lại theo giao diện đã làm xong, không phải bản "
         "phác thảo trước khi code, nên bố cục khớp với ảnh chụp màn hình thật ở chương 4 (số hình ghi trong chú thích). "
         "Số liệu trên mockup trang thanh toán lấy đúng theo đơn ở Hình 4.6."),
])
figure(PNG("wf_trang_chu"), "Hình 3.13. Mockup trang chủ (ảnh thật: Hình 4.1)")
figure(PNG("wf_san_pham"), "Hình 3.14. Mockup trang danh sách sản phẩm khi mở bộ lọc (ảnh thật: Hình 4.2)")
figure(PNG("wf_chi_tiet"), "Hình 3.15. Mockup trang chi tiết sản phẩm (ảnh thật: Hình 4.4)")
figure(PNG("wf_thanh_toan"), "Hình 3.16. Mockup trang thanh toán (ảnh thật: Hình 4.6)")
figure(PNG("wf_admin_don"), "Hình 3.17. Mockup trang chi tiết đơn hàng phía Admin (ảnh thật: Hình 4.19)")

# ---------------------------------------------------------------- 3.6 Sơ đồ hoạt động
ids = [int(b.get(qn("w:id"))) for b in body.iter(qn("w:bookmarkStart"))]
names = {b.get(qn("w:name")) for b in body.iter(qn("w:bookmarkStart"))}
BM_NAME, BM_ID = "_Toc247274382", max(ids) + 1
assert BM_NAME not in names
put([
    h2("3.6. Sơ đồ hoạt động", BM_NAME, BM_ID),
    para("Bốn sơ đồ hoạt động dưới đây mô tả các luồng nghiệp vụ chính theo từng bước, chia làn theo bên thực hiện (khách "
         "hàng, Admin, hệ thống Saltair, payOS). Các bước và điều kiện rẽ nhánh lấy theo code hiện tại. Luồng thanh toán "
         "chuyển khoản và luồng đăng ký còn có sơ đồ tuần tự ở mục 3.4 (Hình 3.9, Hình 3.10)."),
    para("Hình 3.18 là luồng đặt hàng. Khách chưa đăng nhập vẫn đặt được: hệ thống tìm hoặc tạo tài khoản theo email nhưng "
         "không tự đăng nhập. Lưu đơn, trừ tồn kho, cộng lượt dùng mã giảm giá và xóa giỏ nằm trong một transaction, nên khi "
         "có lỗi (ví dụ sản phẩm vừa hết hàng) thì không bước nào được ghi.", keep=True),
])
figure(PNG("hd_dat_hang"), "Hình 3.18. Sơ đồ hoạt động đặt hàng")
put([
    para("Hình 3.19 là luồng thanh toán chuyển khoản qua payOS. Đơn chỉ chuyển sang Đã thanh toán sau bước so khớp: giao dịch "
         "phải đúng mã đơn và đủ tiền. Thông tin giao dịch đến từ webhook có chữ ký đúng; khi chạy trên máy cá nhân, webhook "
         "không tới được nên trang tự hỏi payOS rồi đi qua cùng bước so khớp. Mã giao dịch lưu ở cột `payment_tx_id` có "
         "ràng buộc UNIQUE, nên một giao dịch chỉ được ghi nhận một lần.", keep=True),
])
figure(PNG("hd_payos"), "Hình 3.19. Sơ đồ hoạt động thanh toán chuyển khoản qua payOS")
put([
    para("Hình 3.20 là luồng đăng ký. Khách chỉ nhập họ tên và Gmail; tài khoản chỉ có mật khẩu sau khi khách mở link trong "
         "mail. Token trong link là chuỗi ngẫu nhiên 32 byte, CSDL chỉ lưu SHA-256 của token, link hết hạn sau 30 phút và "
         "chỉ dùng được một lần.", keep=True),
])
figure(PNG("hd_dang_ky"), "Hình 3.20. Sơ đồ hoạt động đăng ký tài khoản và đặt mật khẩu")
put([
    para("Hình 3.21 là luồng Admin xử lý đơn. Trạng thái chỉ đi một chiều Chờ xác nhận → Đang giao → Hoàn thành. Mỗi thao "
         "tác khóa dòng đơn (`SELECT … FOR UPDATE`) trước khi kiểm tra, nên hai yêu cầu cùng lúc trên một đơn không làm "
         "sai tồn kho. Khi hủy, hệ thống cộng trả tồn kho và trả lượt dùng mã giảm giá.", keep=True),
])
figure(PNG("hd_admin_don"), "Hình 3.21. Sơ đồ hoạt động Admin xử lý đơn hàng")


# ---------------------------------------------------------------- mục lục: thêm dòng 3.6 sau dòng 3.5
sdt = next(e for e in items() if e.tag == qn("w:sdt"))
toc35 = [p for p in sdt.iter(qn("w:p")) if txt(p).startswith("3.5. Thiết kế giao diện")]
assert len(toc35) == 1
t36 = clean(copy.deepcopy(toc35[0]))
t36.find(qn("w:hyperlink")).set(qn("w:anchor"), BM_NAME)
ins = [x for x in t36.iter(qn("w:instrText"))]
assert len(ins) == 1 and "_Toc247274343" in ins[0].text
ins[0].text = ins[0].text.replace("_Toc247274343", BM_NAME)
ts = list(t36.iter(qn("w:t")))
assert len(ts) == 2
ts[0].text = "3.6. Sơ đồ hoạt động"
ts[1].text = "0"   # điền số trang sau khi dựng PDF
toc35[0].addnext(t36)

doc.save(DST)
print("ok", BM_NAME, BM_ID)
