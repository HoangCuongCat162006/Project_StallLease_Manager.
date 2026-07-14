import fs from "node:fs/promises";
import { SpreadsheetFile, Workbook } from "@oai/artifact-tool";

const outputDir = "C:/Java/Project_StallLease_Manager/StallLease Manager/outputs/stalllease_cost_report_20260710";
const outputPath = `${outputDir}/bao_cao_chi_phi_stalllease_manager_toi_uu_40_50tr.xlsx`;

const workbook = Workbook.create();
workbook.comments.setSelf({ displayName: "User" });

const colors = {
  ink: "#14211E",
  emerald: "#0F9F7A",
  emeraldDark: "#0B6F56",
  mint: "#E9FBF4",
  paper: "#F6FBF8",
  line: "#DCE7E2",
  goldSoft: "#FFF7D6",
  white: "#FFFFFF",
};

const moneyFormat = '#,##0 "VND"';

function colLetter(index) {
  let n = index + 1;
  let result = "";
  while (n > 0) {
    const remainder = (n - 1) % 26;
    result = String.fromCharCode(65 + remainder) + result;
    n = Math.floor((n - 1) / 26);
  }
  return result;
}

function setWidths(sheet, widths) {
  widths.forEach((width, index) => {
    sheet.getRange(`${colLetter(index)}1`).format.columnWidth = width;
  });
}

function titleBlock(sheet, title, subtitle, lastCol = "H") {
  sheet.showGridLines = false;
  sheet.getRange(`A1:${lastCol}1`).merge();
  sheet.getRange("A1").values = [[title]];
  sheet.getRange("A1").format = {
    fill: colors.ink,
    font: { bold: true, color: colors.white, size: 18 },
  };
  sheet.getRange("A1").format.rowHeight = 34;

  sheet.getRange(`A2:${lastCol}2`).merge();
  sheet.getRange("A2").values = [[subtitle]];
  sheet.getRange("A2").format = {
    fill: colors.mint,
    font: { color: colors.emeraldDark, size: 11 },
  };
  sheet.getRange("A2").format.rowHeight = 28;
}

function styleHeader(range) {
  range.format = {
    fill: colors.emerald,
    font: { bold: true, color: colors.white },
    borders: { preset: "outside", style: "thin", color: colors.emeraldDark },
  };
}

function styleSection(range) {
  range.format = {
    fill: colors.goldSoft,
    font: { bold: true, color: colors.ink },
    borders: { preset: "outside", style: "thin", color: colors.line },
  };
}

function styleTable(range) {
  range.format = {
    borders: {
      insideHorizontal: { style: "thin", color: colors.line },
      top: { style: "thin", color: colors.line },
      bottom: { style: "thin", color: colors.line },
    },
  };
}

function styleTotal(range) {
  range.format = {
    fill: colors.ink,
    font: { bold: true, color: colors.white },
    borders: { preset: "outside", style: "thin", color: colors.ink },
  };
}

function applyMoney(range) {
  range.format.numberFormat = moneyFormat;
}

const overview = workbook.worksheets.add("Tổng quan");
const project = workbook.worksheets.add("Chi phí làm dự án");
const real = workbook.worksheets.add("Chi phí vận hành");
const notes = workbook.worksheets.add("Ghi chú");

titleBlock(
  overview,
  "Tóm tắt chi phí StallLease Manager - bản tối ưu",
  "Giả định: code, giao diện web, database và tài liệu kỹ thuật do sinh viên tự xây nên không tính chi phí thuê lập trình.",
);
setWidths(overview, [32, 18, 18, 16, 52, 18, 18, 18]);

overview.getRange("A4:F4").values = [["Kịch bản", "Chi phí thấp", "Chi phí cao", "Chu kỳ", "Ghi chú", "Mức ưu tiên"]];
styleHeader(overview.getRange("A4:F4"));
overview.getRange("A5:F11").values = [
  ["Công lập trình tự làm", null, null, "Một lần", "Backend, frontend, database, UI và tài liệu kỹ thuật do bạn tự xây nên chi phí tiền mặt là 0.", "Bắt buộc"],
  ["Đồ án chạy local", null, null, "Một lần", "Dùng máy cá nhân, phần mềm miễn phí, MySQL Community, Spring Boot, React.", "Bắt buộc"],
  ["Demo online tối ưu", null, null, "Năm đầu", "Tên miền, VPS nhỏ, SSL miễn phí, MySQL cài chung VPS.", "Nên có"],
  ["Hoàn thiện báo cáo/demo", null, null, "Một lần", "In ấn, slide, kiểm thử, chỉnh giao diện, tài nguyên phụ trợ và dự phòng nhỏ.", "Nên có"],
  ["Triển khai tối ưu", null, null, "Một lần", "Cấu hình deploy, bảo mật cơ bản, backup, email và các phần cần cho demo thật.", "Khi triển khai"],
  ["Vận hành năm đầu", null, null, "12 tháng", "Server, backup, domain phân bổ, email nhỏ và bảo trì tự làm ở mức tối thiểu.", "Khi triển khai"],
  ["Tổng chi phí tối ưu năm đầu", null, null, "Năm đầu", "Tổng đã tối ưu, phù hợp khi sinh viên tự code và tự triển khai.", "Kết luận"],
];
overview.getRange("B5:C11").formulas = [
  ["=0", "=0"],
  ["='Chi phí làm dự án'!D12", "='Chi phí làm dự án'!E12"],
  ["='Chi phí làm dự án'!D22", "='Chi phí làm dự án'!E22"],
  ["='Chi phí làm dự án'!D33", "='Chi phí làm dự án'!E33"],
  ["='Chi phí vận hành'!D16", "='Chi phí vận hành'!E16"],
  ["='Chi phí vận hành'!D28*12", "='Chi phí vận hành'!E28*12"],
  ["=SUM(B6:B10)", "=SUM(C6:C10)"],
];
styleTable(overview.getRange("A5:F10"));
styleTotal(overview.getRange("A11:F11"));
applyMoney(overview.getRange("B5:C11"));

overview.getRange("A14:F14").merge();
overview.getRange("A14").values = [["Kết luận ngắn để đưa vào báo cáo"]];
styleSection(overview.getRange("A14:F14"));
overview.getRange("A15:F19").values = [
  ["1", "Do sinh viên tự xây dựng toàn bộ code và giao diện, chi phí thuê lập trình được tính là 0 VND.", null, null, null, null],
  ["2", "Chi phí làm đồ án local gần như bằng 0, chỉ dự phòng tối đa khoảng 1,5 triệu VND cho điện, mạng, tài liệu, thiết bị phụ.", null, null, null, null],
  ["3", "Nếu demo online, chi phí tối ưu khoảng 2,1 - 4,5 triệu VND/năm.", null, null, null, null],
  ["4", "Nếu triển khai bản dùng thử thực tế, nên dự trù thêm khoảng 10 - 12 triệu VND cho deploy, backup, bảo mật cơ bản và email.", null, null, null, null],
  ["5", "Tổng chi phí tối ưu cho năm đầu khoảng 40 - 50 triệu VND, phù hợp với dự án tự xây thay vì thuê ngoài.", null, null, null, null],
];
overview.getRange("B15:F19").merge(true);
overview.getRange("A15:A19").format = {
  fill: colors.emerald,
  font: { bold: true, color: colors.white },
};
overview.getRange("A15:F19").format.borders = { preset: "inside", style: "thin", color: colors.line };
overview.freezePanes.freezeRows(4);

titleBlock(
  project,
  "Chi phí làm dự án - tự xây, tối ưu tiền mặt",
  "Phần lập trình được tự thực hiện nên bảng này chỉ tính các khoản có thể phát sinh tiền mặt.",
);
setWidths(project, [26, 38, 48, 18, 18, 16, 16, 16]);

project.getRange("A4:E4").merge();
project.getRange("A4").values = [["1. Phần tự xây không tính tiền mặt"]];
styleSection(project.getRange("A4:E4"));
project.getRange("A5:E5").values = [["Nhóm", "Khoản mục", "Ghi chú", "Thấp", "Cao"]];
styleHeader(project.getRange("A5:E5"));
project.getRange("A6:E11").values = [
  ["Code", "Backend Spring Boot", "Sinh viên tự làm", 0, 0],
  ["Code", "Frontend React/Vite", "Sinh viên tự làm", 0, 0],
  ["Database", "Thiết kế MySQL + file SQL", "Sinh viên tự làm", 0, 0],
  ["Giao diện", "UI/UX, responsive, tiếng Việt", "Sinh viên tự làm", 0, 0],
  ["Công cụ", "IntelliJ Community/trial, VS Code, Git, MySQL Workbench", "Dùng miễn phí hoặc bản học tập", 0, 0],
  ["Phụ trợ local", "Điện, mạng, tài liệu, thiết bị phụ", "Dự phòng nhỏ khi làm đồ án", 0, 1500000],
];
project.getRange("A12:C12").merge();
project.getRange("A12").values = [["Tổng đồ án chạy local"]];
project.getRange("D12:E12").formulas = [["=SUM(D6:D11)", "=SUM(E6:E11)"]];
styleTable(project.getRange("A6:E11"));
styleTotal(project.getRange("A12:E12"));
applyMoney(project.getRange("D6:E12"));

project.getRange("A15:E15").merge();
project.getRange("A15").values = [["2. Demo online tối ưu năm đầu"]];
styleSection(project.getRange("A15:E15"));
project.getRange("A16:E16").values = [["Nhóm", "Khoản mục", "Ghi chú", "Thấp/năm", "Cao/năm"]];
styleHeader(project.getRange("A16:E16"));
project.getRange("A17:E21").values = [
  ["Tên miền", ".com/.site hoặc tên miền rẻ", "Không cần tên miền đắt", 300000, 500000],
  ["Server", "VPS nhỏ chạy backend + frontend", "Cài chung backend, frontend, MySQL", 1800000, 3000000],
  ["Database", "MySQL cài chung VPS", "Không dùng managed database để tiết kiệm", 0, 0],
  ["SSL", "Let's Encrypt", "Miễn phí", 0, 0],
  ["Backup/email nhỏ", "Backup cơ bản và email thông báo demo", "Chỉ dùng mức thấp", 0, 1000000],
];
project.getRange("A22:C22").merge();
project.getRange("A22").values = [["Tổng demo online tối ưu"]];
project.getRange("D22:E22").formulas = [["=SUM(D17:D21)", "=SUM(E17:E21)"]];
styleTable(project.getRange("A17:E21"));
styleTotal(project.getRange("A22:E22"));
applyMoney(project.getRange("D17:E22"));

project.getRange("A25:E25").merge();
project.getRange("A25").values = [["3. Hoàn thiện báo cáo và demo"]];
styleSection(project.getRange("A25:E25"));
project.getRange("A26:E26").values = [["Nhóm", "Khoản mục", "Ghi chú", "Thấp", "Cao"]];
styleHeader(project.getRange("A26:E26"));
project.getRange("A27:E32").values = [
  ["Báo cáo", "In ấn, đóng quyển, slide", "Phục vụ nộp và thuyết trình", 500000, 1000000],
  ["Kiểm thử", "Test luồng chức năng, sửa lỗi demo", "Tự làm, chỉ tính chi phí phụ trợ", 1000000, 1500000],
  ["Giao diện", "Ảnh, icon, tài nguyên trình bày", "Ưu tiên tài nguyên miễn phí", 0, 500000],
  ["Dữ liệu demo", "Chuẩn bị database, dữ liệu mẫu", "Tự chuẩn bị", 500000, 1000000],
  ["Dự phòng", "Chi phí phát sinh nhỏ khi hoàn thiện", "Giữ ngân sách an toàn", 2500000, 3000000],
  ["Thời gian tự làm", "Công sức phát triển của sinh viên", "Quy đổi phụ trợ rất thấp, không tính thuê ngoài", 1000000, 1000000],
];
project.getRange("A33:C33").merge();
project.getRange("A33").values = [["Tổng hoàn thiện báo cáo/demo"]];
project.getRange("D33:E33").formulas = [["=SUM(D27:D32)", "=SUM(E27:E32)"]];
styleTable(project.getRange("A27:E32"));
styleTotal(project.getRange("A33:E33"));
applyMoney(project.getRange("D27:E33"));
project.freezePanes.freezeRows(5);

titleBlock(
  real,
  "Chi phí triển khai và vận hành tối ưu",
  "Các khoản cần thiết nếu đưa dự án lên môi trường demo/thử nghiệm, vẫn giữ nguyên giả định tự code và tự quản trị.",
);
setWidths(real, [30, 40, 50, 18, 18, 16, 16, 16]);

real.getRange("A4:E4").merge();
real.getRange("A4").values = [["1. Chi phí triển khai tối ưu một lần"]];
styleSection(real.getRange("A4:E4"));
real.getRange("A5:E5").values = [["Hạng mục", "Nội dung", "Ghi chú", "Thấp", "Cao"]];
styleHeader(real.getRange("A5:E5"));
real.getRange("A6:E15").values = [
  ["Deploy", "Cấu hình server, build frontend/backend", "Tự làm, có thể cần phụ trợ nhỏ", 1500000, 1500000],
  ["Bảo mật", "HTTPS, CORS, firewall, biến môi trường", "Mức cơ bản cho demo online", 1000000, 1500000],
  ["Backup", "Script backup database/file", "Tự cấu hình lịch backup", 1000000, 1500000],
  ["Monitoring", "Log, kiểm tra server, cảnh báo cơ bản", "Dùng công cụ miễn phí trước", 500000, 1000000],
  ["Email", "Cấu hình email thông báo/OTP demo", "Dùng gói thấp", 500000, 1000000],
  ["Tài liệu triển khai", "Hướng dẫn chạy, import database, tài khoản demo", "Phục vụ báo cáo và bảo vệ", 1000000, 1000000],
  ["Kiểm thử production", "Test login, thuê gian, hợp đồng, hóa đơn", "Tự test theo checklist", 1500000, 1500000],
  ["Dự phòng kỹ thuật", "Lỗi server, cấu hình MySQL, domain", "Khoản an toàn", 3000000, 3000000],
  ["Thanh toán thật", "Tạm thời chưa tích hợp", "Để giai đoạn sau, không tính vào bản tối ưu", 0, 0],
  ["Ký hợp đồng điện tử", "Tạm thời chưa tích hợp", "Để giai đoạn sau, không tính vào bản tối ưu", 0, 0],
];
real.getRange("A16:C16").merge();
real.getRange("A16").values = [["Tổng triển khai tối ưu"]];
real.getRange("D16:E16").formulas = [["=SUM(D6:D15)", "=SUM(E6:E15)"]];
styleTable(real.getRange("A6:E15"));
styleTotal(real.getRange("A16:E16"));
applyMoney(real.getRange("D6:E16"));

real.getRange("A19:E19").merge();
real.getRange("A19").values = [["2. Chi phí vận hành hàng tháng"]];
styleSection(real.getRange("A19:E19"));
real.getRange("A20:E20").values = [["Hạng mục", "Nội dung", "Ghi chú", "Thấp/tháng", "Cao/tháng"]];
styleHeader(real.getRange("A20:E20"));
real.getRange("A21:E27").values = [
  ["Server", "VPS nhỏ", "Đủ cho demo/nhóm người dùng nhỏ", 600000, 650000],
  ["Database", "MySQL cài chung VPS", "Không thuê database riêng", 0, 0],
  ["Backup", "Dung lượng backup cơ bản", "Tăng theo file upload", 180000, 200000],
  ["Tên miền", "Phân bổ chi phí domain theo tháng", "Chi phí năm chia 12", 50000, 50000],
  ["Email/SMS", "Email thông báo mức thấp", "SMS/Zalo thật chưa tính", 150000, 180000],
  ["Monitoring", "Công cụ miễn phí + chi phí phụ trợ", "Theo dõi uptime/log", 100000, 100000],
  ["Bảo trì tự làm", "Tự sửa lỗi, cập nhật nhỏ", "Quy đổi mức tối thiểu", 820000, 820000],
];
real.getRange("A28:C28").merge();
real.getRange("A28").values = [["Tổng vận hành mỗi tháng"]];
real.getRange("D28:E28").formulas = [["=SUM(D21:D27)", "=SUM(E21:E27)"]];
styleTable(real.getRange("A21:E27"));
styleTotal(real.getRange("A28:E28"));
applyMoney(real.getRange("D21:E28"));

real.getRange("A31:C31").merge();
real.getRange("A31").values = [["Tổng vận hành năm đầu"]];
real.getRange("D31:E31").formulas = [["=D28*12", "=E28*12"]];
styleTotal(real.getRange("A31:E31"));
applyMoney(real.getRange("D31:E31"));
real.freezePanes.freezeRows(5);

titleBlock(
  notes,
  "Ghi chú và giả định",
  "Bảng này giải thích vì sao tổng chi phí được rút xuống khoảng 40-50 triệu VND.",
  "F",
);
setWidths(notes, [28, 44, 72, 36, 18, 18]);
notes.getRange("A4:D4").values = [["Nội dung", "Giả định", "Diễn giải", "Ảnh hưởng chi phí"]];
styleHeader(notes.getRange("A4:D4"));
notes.getRange("A5:D11").values = [
  ["Tự xây code", "Sinh viên tự làm backend, frontend, database", "Không thuê freelancer/team ngoài, nên không đưa chi phí nhân công lớn vào tổng.", "Giảm mạnh chi phí"],
  ["Không dùng managed database", "MySQL cài chung VPS", "Phù hợp demo/đồ án, khi chạy thật lớn mới cần tách database.", "Tiết kiệm hàng tháng"],
  ["Chưa tích hợp thanh toán thật", "Dùng thanh toán demo/mock pay", "VNPay/MoMo/Napas để giai đoạn sau nếu thương mại hóa.", "Giảm chi phí ban đầu"],
  ["Chưa dùng ký điện tử", "Hợp đồng tải dạng HTML/demo", "Chữ ký số/hợp đồng điện tử là nâng cấp sau.", "Giảm chi phí ban đầu"],
  ["Dùng SSL miễn phí", "Let's Encrypt", "Không cần mua chứng chỉ SSL thương mại.", "Tiết kiệm chi phí"],
  ["Bảo trì tự làm", "Sinh viên tự vận hành và sửa lỗi nhỏ", "Chỉ quy đổi mức tối thiểu cho năm đầu.", "Giữ tổng trong 40-50 triệu"],
  ["Tỷ giá tham khảo", "1 USD khoảng 26.300 VND", "Chỉ dùng để quy đổi VPS/cloud nếu báo cáo cần giải thích.", "Có thể thay đổi"],
];
styleTable(notes.getRange("A5:D11"));
notes.getRange("A14:F14").merge();
notes.getRange("A14").values = [["Đoạn tóm tắt có thể đưa thẳng vào báo cáo"]];
styleSection(notes.getRange("A14:F14"));
notes.getRange("A15:F18").values = [
  ["Dự án StallLease Manager được xây dựng theo hướng tối ưu chi phí vì sinh viên tự phát triển toàn bộ phần code, giao diện web và thiết kế database. Do đó, chi phí thuê lập trình được tính là 0 VND.", null, null, null, null, null],
  ["Các khoản chi phí chính chỉ còn gồm chi phí chạy local, demo online, hoàn thiện báo cáo, triển khai cơ bản và vận hành năm đầu.", null, null, null, null, null],
  ["Với phương án dùng VPS nhỏ, MySQL cài chung server, SSL miễn phí và tự bảo trì, tổng chi phí năm đầu ước tính khoảng 40 - 50 triệu VND.", null, null, null, null, null],
  ["Phương án này phù hợp với phạm vi đồ án hoặc sản phẩm demo thử nghiệm, chưa bao gồm thanh toán thật, ký điện tử, hạ tầng lớn và đội ngũ vận hành chuyên nghiệp.", null, null, null, null, null],
];
notes.getRange("A15:F18").merge(true);
notes.getRange("A15:F18").format = {
  fill: colors.white,
  font: { color: colors.ink },
  borders: { preset: "inside", style: "thin", color: colors.line },
};
notes.freezePanes.freezeRows(4);

for (const sheet of [overview, project, real, notes]) {
  const used = sheet.getUsedRange();
  used.format.wrapText = true;
  used.format.autofitRows();
}

const overviewCheck = await workbook.inspect({
  kind: "table",
  range: "Tổng quan!A1:F19",
  include: "values,formulas",
  tableMaxRows: 22,
  tableMaxCols: 8,
});
console.log(overviewCheck.ndjson);

const errors = await workbook.inspect({
  kind: "match",
  searchTerm: "#REF!|#DIV/0!|#VALUE!|#NAME\\?|#N/A",
  options: { useRegex: true, maxResults: 300 },
  summary: "final formula error scan",
});
console.log(errors.ndjson);

for (const sheetName of ["Tổng quan", "Chi phí làm dự án", "Chi phí vận hành", "Ghi chú"]) {
  const preview = await workbook.render({
    sheetName,
    autoCrop: "all",
    scale: 1,
    format: "png",
  });
  await fs.writeFile(`${outputDir}/preview_${sheetName.replace(/[\\s&]/g, "_")}.png`, new Uint8Array(await preview.arrayBuffer()));
}

await fs.mkdir(outputDir, { recursive: true });
const xlsx = await SpreadsheetFile.exportXlsx(workbook);
await xlsx.save(outputPath);
console.log(`Saved ${outputPath}`);
