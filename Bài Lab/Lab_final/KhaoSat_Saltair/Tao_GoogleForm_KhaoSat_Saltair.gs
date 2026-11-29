/**
 * TẠO GOOGLE FORM KHẢO SÁT SALTAIR (18 câu, 4 phần A-D).
 * Cách dùng: vào https://script.google.com -> Dự án mới -> dán toàn bộ file này
 * -> chọn hàm taoFormKhaoSat -> Chạy -> cấp quyền -> xem liên kết ở Nhật ký thực thi.
 * Form nằm trong Google Drive của tài khoản đang chạy; ai có liên kết người trả lời đều gửi được.
 */
var FORM_TITLE = "Khảo sát nhu cầu mua quần áo basic trực tuyến - Saltair";
var FORM_DESC = "Nhóm 06 - Lớp SD21308 (FPT Polytechnic) đang xây dựng website bán quần áo basic Saltair cho đồ án môn Dự án Java 1. Khảo sát ẩn danh, không thu thập họ tên hay email, mất khoảng 3 phút. Phần A, B, C tìm hiểu nhu cầu mua sắm của bạn; Phần D chỉ cần trả lời sau khi bạn đã dùng thử website. Cảm ơn bạn đã giúp nhóm!";
var FORM_DONE = "Cảm ơn bạn đã dành thời gian! Ý kiến của bạn giúp nhóm hoàn thiện Saltair tốt hơn.";
var SECTIONS = [
  {
    "key": "A",
    "title": "Phần A: Về bạn",
    "questions": [
      {
        "id": "A1",
        "text": "Độ tuổi của bạn?",
        "kind": "radio",
        "required": true,
        "options": [
          "Dưới 18",
          "18 - 22",
          "23 - 30",
          "31 - 40",
          "Trên 40"
        ]
      },
      {
        "id": "A2",
        "text": "Nghề nghiệp hiện tại của bạn?",
        "kind": "radio",
        "required": true,
        "options": [
          "Học sinh, sinh viên",
          "Nhân viên văn phòng",
          "Kinh doanh, lao động tự do",
          "Khác"
        ]
      },
      {
        "id": "A3",
        "text": "Bạn mua quần áo trực tuyến thường xuyên đến mức nào?",
        "kind": "radio",
        "required": true,
        "options": [
          "Hầu như mỗi tuần",
          "1 - 2 lần mỗi tháng",
          "Vài lần mỗi năm",
          "Rất hiếm khi hoặc chưa bao giờ"
        ]
      },
      {
        "id": "A4",
        "text": "Bạn thường mua hàng trực tuyến bằng thiết bị nào?",
        "kind": "radio",
        "required": true,
        "options": [
          "Điện thoại",
          "Máy tính",
          "Cả hai như nhau"
        ]
      }
    ]
  },
  {
    "key": "B",
    "title": "Phần B: Khó khăn khi mua quần áo trực tuyến",
    "questions": [
      {
        "id": "B1",
        "text": "Bạn từng gặp những khó khăn nào khi mua quần áo trực tuyến? (chọn nhiều)",
        "kind": "check",
        "required": true,
        "options": [
          "Chọn nhầm size, mặc không vừa",
          "Màu thực tế khác màu trong ảnh",
          "Đặt xong mới biết hết hàng đúng màu, đúng size",
          "Khó tìm đúng món theo màu, size, tầm giá",
          "Phí ship không rõ ràng cho đến bước cuối",
          "Phải đăng ký tài khoản rườm rà mới đặt được hàng",
          "Không biết đơn hàng đang ở trạng thái nào",
          "Khó hủy hoặc sửa đơn sau khi đã đặt",
          "Đánh giá sản phẩm không đáng tin cậy"
        ],
        "other": true
      },
      {
        "id": "B2",
        "text": "Trong các khó khăn trên, điều nào khiến bạn bỏ giỏ hàng, không mua nữa nhiều nhất?",
        "kind": "radio",
        "required": true,
        "options": [
          "Chọn nhầm size, mặc không vừa",
          "Màu thực tế khác màu trong ảnh",
          "Đặt xong mới biết hết hàng đúng màu, đúng size",
          "Khó tìm đúng món theo màu, size, tầm giá",
          "Phí ship không rõ ràng cho đến bước cuối",
          "Phải đăng ký tài khoản rườm rà mới đặt được hàng",
          "Không biết đơn hàng đang ở trạng thái nào",
          "Khó hủy hoặc sửa đơn sau khi đã đặt",
          "Đánh giá sản phẩm không đáng tin cậy",
          "Chưa bao giờ bỏ giỏ hàng"
        ]
      },
      {
        "id": "B3",
        "text": "Bạn thường thanh toán bằng cách nào? (chọn nhiều)",
        "kind": "check",
        "required": true,
        "options": [
          "Thanh toán khi nhận hàng (COD)",
          "Chuyển khoản, quét mã QR",
          "Ví điện tử",
          "Thẻ ngân hàng"
        ],
        "other": true
      },
      {
        "id": "B4",
        "text": "Trước khi quyết định mua, bạn xem thông tin nào nhiều nhất? (chọn tối đa 3)",
        "kind": "check",
        "required": true,
        "options": [
          "Ảnh sản phẩm",
          "Giá",
          "Đánh giá của người mua trước",
          "Chất liệu, mô tả",
          "Còn hàng đúng màu, size hay không",
          "Mã giảm giá, phí ship"
        ],
        "max": 3
      },
      {
        "id": "B5",
        "text": "Bạn có sẵn sàng đặt hàng khi chưa có tài khoản không?",
        "kind": "radio",
        "required": true,
        "options": [
          "Có, nếu như vậy nhanh hơn",
          "Chỉ khi cửa hàng yêu cầu",
          "Không, tôi luôn muốn có tài khoản"
        ]
      }
    ]
  },
  {
    "key": "C",
    "title": "Phần C: Bạn cần những tính năng nào?",
    "questions": [
      {
        "id": "C1",
        "text": "Bạn đánh giá mức độ quan trọng của từng tính năng sau khi mua quần áo trực tuyến? (1 = không quan trọng, 5 = rất quan trọng)",
        "kind": "grid",
        "required": true,
        "rows": [
          "Lọc sản phẩm theo màu, size, khoảng giá",
          "Sắp xếp theo giá, mới nhất, bán chạy, đánh giá cao",
          "Ô tìm nhanh có gợi ý sản phẩm khi vừa gõ",
          "Hiển thị tồn kho theo từng màu và size",
          "Giỏ hàng được lưu lại khi đăng nhập ở thiết bị khác",
          "Đặt hàng chỉ cần email và địa chỉ, không phải đăng ký",
          "Chuyển khoản bằng mã QR, tự xác nhận khi tiền về",
          "Nhập mã giảm giá và biết ngay số tiền được giảm",
          "Theo dõi trạng thái đơn và xem lại lịch sử đơn hàng",
          "Tự hủy đơn khi đơn chưa được xác nhận",
          "Đánh giá sao, nhận xét sau khi nhận hàng (chỉ người đã mua)",
          "Danh sách yêu thích và sổ địa chỉ giao hàng",
          "Giao diện dùng thoải mái trên điện thoại",
          "Nhận email xác nhận khi đặt hàng thành công"
        ],
        "cols": [
          "1 - Không quan trọng",
          "2",
          "3",
          "4",
          "5 - Rất quan trọng"
        ]
      },
      {
        "id": "C2",
        "text": "Ngoài các tính năng trên, bạn còn mong muốn điều gì ở một website bán quần áo?",
        "kind": "text",
        "required": false
      }
    ]
  },
  {
    "key": "D",
    "title": "Phần D: Sau khi dùng thử Saltair (chỉ trả lời nếu bạn đã dùng thử website)",
    "questions": [
      {
        "id": "D1",
        "text": "Việc tìm đúng sản phẩm bằng bộ lọc và ô tìm kiếm trên Saltair thế nào?",
        "kind": "scale",
        "required": false,
        "low": "Rất khó",
        "high": "Rất dễ"
      },
      {
        "id": "D2",
        "text": "Thông tin màu, size, tồn kho ở trang chi tiết đã đủ để bạn quyết định mua chưa?",
        "kind": "scale",
        "required": false,
        "low": "Chưa đủ",
        "high": "Hoàn toàn đủ"
      },
      {
        "id": "D3",
        "text": "Quy trình đặt hàng và thanh toán có đơn giản không?",
        "kind": "scale",
        "required": false,
        "low": "Rất rườm rà",
        "high": "Rất đơn giản"
      },
      {
        "id": "D4",
        "text": "Giao diện trên điện thoại có dễ dùng không?",
        "kind": "scale",
        "required": false,
        "low": "Rất khó dùng",
        "high": "Rất dễ dùng"
      },
      {
        "id": "D5",
        "text": "Bạn có sẵn sàng giới thiệu Saltair cho bạn bè không?",
        "kind": "scale",
        "required": false,
        "low": "Chắc chắn không",
        "high": "Chắc chắn có"
      },
      {
        "id": "D6",
        "text": "Điều bạn thích nhất ở Saltair là gì?",
        "kind": "text",
        "required": false
      },
      {
        "id": "D7",
        "text": "Điều nào ở Saltair cần cải thiện nhất?",
        "kind": "text",
        "required": false
      }
    ]
  }
];

function taoFormKhaoSat() {
  var form = FormApp.create(FORM_TITLE);
  form.setDescription(FORM_DESC)
      .setConfirmationMessage(FORM_DONE)
      .setProgressBar(true)
      .setCollectEmail(false)
      .setAllowResponseEdits(false)
      .setShuffleQuestions(false);

  SECTIONS.forEach(function (sec, idx) {
    if (idx === 0) {
      form.addSectionHeaderItem().setTitle(sec.title);
    } else {
      form.addPageBreakItem().setTitle(sec.title);
    }
    sec.questions.forEach(function (q) {
      var item;
      var title = q.id + '. ' + q.text;
      if (q.kind === 'radio') {
        item = form.addMultipleChoiceItem();
        item.setTitle(title).setChoiceValues(q.options);
      } else if (q.kind === 'check') {
        item = form.addCheckboxItem();
        item.setTitle(title).setChoiceValues(q.options);
        if (q.other) item.showOtherOption(true);
        if (q.max) {
          item.setValidation(FormApp.createCheckboxValidation()
              .requireSelectAtMost(q.max)
              .setHelpText('Chọn tối đa ' + q.max + ' mục.').build());
        }
      } else if (q.kind === 'grid') {
        item = form.addGridItem();
        item.setTitle(title).setRows(q.rows).setColumns(q.cols);
      } else if (q.kind === 'scale') {
        item = form.addScaleItem();
        item.setTitle(title).setBounds(1, 5).setLabels(q.low, q.high);
      } else {
        item = form.addParagraphTextItem();
        item.setTitle(title);
      }
      item.setRequired(!!q.required);
    });
  });

  Logger.log('Liên kết cho người trả lời: ' + form.getPublishedUrl());
  Logger.log('Liên kết chỉnh sửa: ' + form.getEditUrl());
}
