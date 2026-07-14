import fs from "node:fs/promises";
import { SpreadsheetFile, Workbook } from "@oai/artifact-tool";

const outputDir = "C:/Java/Project_StallLease_Manager/StallLease Manager/outputs/stalllease_cost_report_20260710";
const outputPath = `${outputDir}/bao_cao_chi_phi_stalllease_manager_toi_uu_duoi_10tr.xlsx`;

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

function titleBlock(sheet, title, subtitle, lastCol = "G") {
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
const selfBuild = workbook.worksheets.add("Chi phí tự xây");
const deploy = workbook.worksheets.add("Triển khai tối ưu");
const notes = workbook.worksheets.add("Ghi chú");

titleBlock(
  overview,
  "Tóm tắt chi phí tối ưu dưới 10 triệu",
  "Áp dụng cho dự án StallLease Manager khi sinh viên tự code, tự thiết kế web và chỉ cần demo/triển khai cơ bản.",
);
setWidths(overview, [30, 18, 18, 16, 46, 22, 16]);

overview.getRange("A4:F4").values = [["Nhóm chi phí", "Thấp", "Cao", "Chu kỳ", "Ghi chú", "Cách tối ưu"]];
styleHeader(overview.getRange("A4:F4"));
overview.getRange("A5:F9").values = [
  ["Làm dự án trên máy cá nhân", null, null, "Một lần", "Không tính công lập trình vì tự xây.", "Dùng công cụ miễn phí"],
  ["Demo online trong 1 năm", null, null, "Năm", "VPS nhỏ, domain thường, SSL miễn phí.", "Không dùng managed database"],
  ["Dự phòng phát sinh", null, null, "Một lần", "Dự trù khi cần mua thêm dung lượng, backup, tên miền khác.", "Giữ mức nhỏ"],
  ["Tổng ngân sách đề xuất", null, null, "Năm đầu", "Mức này đủ hợp lý cho đồ án có demo online cơ bản.", "Dưới 10 triệu"],
  ["Vận hành trung bình mỗi tháng", null, null, "Tháng", "Chi phí duy trì nếu đã có domain/VPS.", "Khoảng 200k-650k/tháng"],
];
overview.getRange("B5:C9").formulas = [
  ["='Chi phí tự xây'!D13", "='Chi phí tự xây'!E13"],
  ["='Triển khai tối ưu'!D14", "='Triển khai tối ưu'!E14"],
  ["='Triển khai tối ưu'!D17", "='Triển khai tối ưu'!E17"],
  ["=SUM(B5:B7)", "=SUM(C5:C7)"],
  ["='Triển khai tối ưu'!D25", "='Triển khai tối ưu'!E25"],
];
styleTable(overview.getRange("A5:F9"));
overview.getRange("A8:F8").format = {
  fill: colors.mint,
  font: { bold: true, color: colors.ink },
  borders: { preset: "outside", style: "thin", color: colors.emerald },
};
applyMoney(overview.getRange("B5:C9"));

overview.getRange("A12:F12").merge();
overview.getRange("A12").values = [["Câu tóm tắt đưa vào báo cáo"]];
styleSection(overview.getRange("A12:F12"));
overview.getRange("A13:F17").values = [
  ["1", "Do sinh viên tự xây dựng code, giao diện và database nên chi phí nhân công lập trình được tính là 0 VND.", null, null, null, null],
  ["2", "Dự án sử dụng công nghệ mã nguồn mở: Spring Boot, React, MySQL Community, Vite nên không phát sinh chi phí bản quyền.", null, null, null, null],
  ["3", "Nếu cần demo online, chỉ cần thuê VPS nhỏ, mua domain cơ bản và dùng SSL miễn phí.", null, null, null, null],
  ["4", "Tổng chi phí tối ưu cho năm đầu ước tính khoảng 4,3 - 9,4 triệu VND.", null, null, null, null],
  ["5", "Phương án này phù hợp với đồ án tốt nghiệp hoặc demo sản phẩm nhỏ, chưa tính thanh toán thật và hợp đồng điện tử.", null, null, null, null],
];
overview.getRange("B13:F17").merge(true);
overview.getRange("A13:A17").format = {
  fill: colors.emerald,
  font: { bold: true, color: colors.white },
};
styleTable(overview.getRange("A13:F17"));
overview.freezePanes.freezeRows(4);

titleBlock(
  selfBuild,
  "Chi phí làm dự án khi tự xây",
  "Không tính công lập trình, thiết kế giao diện và cấu hình database vì sinh viên tự thực hiện.",
  "F",
);
setWidths(selfBuild, [26, 34, 42, 18, 18, 20]);
selfBuild.getRange("A4:F4").values = [["Nhóm", "Khoản mục", "Ghi chú", "Thấp", "Cao", "Lý do tối ưu"]];
styleHeader(selfBuild.getRange("A4:F4"));
selfBuild.getRange("A5:F12").values = [
  ["Lập trình", "Backend Spring Boot", "Tự code", 0, 0, "Không thuê dev"],
  ["Lập trình", "Frontend React + Vite", "Tự code và tự chỉnh UI", 0, 0, "Không thuê designer"],
  ["Database", "MySQL Community", "Dùng bản miễn phí", 0, 0, "Không mua license"],
  ["Công cụ", "IntelliJ Community / VS Code / Git", "Dùng công cụ miễn phí hoặc trial", 0, 0, "Không mua IDE"],
  ["Thiết kế", "Icon, CSS, hình ảnh demo", "Dùng thư viện miễn phí và ảnh public", 200000, 300000, "Không mua template"],
  ["Học tập", "Tài liệu, in ấn, báo cáo", "Có thể in báo cáo, chuẩn bị slide", 200000, 500000, "Chỉ tính phần cần nộp"],
  ["Thiết bị", "Điện, mạng, hao phí máy cá nhân", "Ước tính nhỏ trong quá trình làm", 300000, 600000, "Dùng máy sẵn có"],
  ["Kiểm thử", "Dữ liệu demo, chạy local", "Không thuê tester", 0, 0, "Tự kiểm tra"],
];
selfBuild.getRange("A13:C13").merge();
selfBuild.getRange("A13").values = [["Tổng chi phí tự xây"]];
selfBuild.getRange("D13:E13").formulas = [["=SUM(D5:D12)", "=SUM(E5:E12)"]];
selfBuild.getRange("F13").values = [["Không tính công sức cá nhân"]];
styleTable(selfBuild.getRange("A5:F12"));
styleTotal(selfBuild.getRange("A13:F13"));
applyMoney(selfBuild.getRange("D5:E13"));
selfBuild.freezePanes.freezeRows(4);

titleBlock(
  deploy,
  "Chi phí triển khai tối ưu dưới 10 triệu",
  "Phương án triển khai cơ bản: VPS nhỏ, MySQL cài chung server, SSL miễn phí, backup thủ công/giá rẻ.",
  "F",
);
setWidths(deploy, [27, 36, 44, 18, 18, 24]);
deploy.getRange("A4:F4").merge();
deploy.getRange("A4").values = [["1. Chi phí demo online/triển khai năm đầu"]];
styleSection(deploy.getRange("A4:F4"));
deploy.getRange("A5:F5").values = [["Nhóm", "Khoản mục", "Ghi chú", "Thấp/năm", "Cao/năm", "Cách tối ưu"]];
styleHeader(deploy.getRange("A5:F5"));
deploy.getRange("A6:F13").values = [
  ["Domain", ".com / .site / .online cơ bản", "Tên miền thường, không chọn tên premium", 300000, 500000, "Mua tên miền phổ thông"],
  ["Server", "VPS nhỏ chạy backend + frontend", "Khoảng 150k-300k/tháng hoặc gói cloud nhỏ", 1800000, 3600000, "Chọn gói nhỏ, đủ demo"],
  ["Database", "MySQL cài chung VPS", "Không dùng managed database riêng", 0, 0, "Tự quản lý MySQL"],
  ["SSL", "HTTPS Let's Encrypt", "Chứng chỉ SSL miễn phí", 0, 0, "Tự cấu hình auto-renew"],
  ["Backup", "Sao lưu database/file cơ bản", "Backup định kỳ ra máy cá nhân/cloud rẻ", 500000, 700000, "Không thuê backup lớn"],
  ["Email", "Email thông báo mức demo", "Dùng SMTP/free tier hoặc bỏ qua nếu không cần", 0, 200000, "Chỉ dùng khi cần"],
  ["Monitoring", "Log/giám sát cơ bản", "Dùng log server, UptimeRobot/free tier", 0, 200000, "Dùng free tier"],
  ["Deploy", "Cấu hình Nginx, build, deploy", "Tự làm theo hướng dẫn", 0, 400000, "Không thuê DevOps"],
];
deploy.getRange("A14:C14").merge();
deploy.getRange("A14").values = [["Tổng demo online/triển khai năm đầu"]];
deploy.getRange("D14:E14").formulas = [["=SUM(D6:D13)", "=SUM(E6:E13)"]];
deploy.getRange("F14").values = [["Vẫn đủ thực tế cho đồ án"]];
styleTable(deploy.getRange("A6:F13"));
styleTotal(deploy.getRange("A14:F14"));
applyMoney(deploy.getRange("D6:E14"));

deploy.getRange("A16:F16").merge();
deploy.getRange("A16").values = [["2. Dự phòng phát sinh"]];
styleSection(deploy.getRange("A16:F16"));
deploy.getRange("A17:C17").merge();
deploy.getRange("A17").values = [["Dự phòng nhỏ cho phát sinh khi demo, gia hạn hoặc mua thêm tài nguyên"]];
deploy.getRange("D17:E17").values = [[1000000, 2400000]];
deploy.getRange("F17").values = [["Giữ tổng dưới 10 triệu"]];
styleTotal(deploy.getRange("A17:F17"));
applyMoney(deploy.getRange("D17:E17"));

deploy.getRange("A20:F20").merge();
deploy.getRange("A20").values = [["3. Chi phí vận hành trung bình mỗi tháng"]];
styleSection(deploy.getRange("A20:F20"));
deploy.getRange("A21:F21").values = [["Nhóm", "Khoản mục", "Ghi chú", "Thấp/tháng", "Cao/tháng", "Cách tối ưu"]];
styleHeader(deploy.getRange("A21:F21"));
deploy.getRange("A22:F24").values = [
  ["Server", "VPS nhỏ", "Chi phí chính khi chạy online", 150000, 300000, "Không scale sớm"],
  ["Backup/email", "Backup + email mức demo", "Có thể dùng miễn phí nếu dữ liệu ít", 0, 100000, "Dùng free tier"],
  ["Bảo trì", "Tự bảo trì", "Sinh viên tự cập nhật/sửa lỗi", 50000, 250000, "Không thuê ngoài"],
];
deploy.getRange("A25:C25").merge();
deploy.getRange("A25").values = [["Tổng vận hành trung bình mỗi tháng"]];
deploy.getRange("D25:E25").formulas = [["=SUM(D22:D24)", "=SUM(E22:E24)"]];
deploy.getRange("F25").values = [["Khoảng 200k-650k/tháng"]];
styleTable(deploy.getRange("A22:F24"));
styleTotal(deploy.getRange("A25:F25"));
applyMoney(deploy.getRange("D22:E25"));
deploy.freezePanes.freezeRows(5);

titleBlock(
  notes,
  "Ghi chú và nguồn tham khảo",
  "Các số liệu là ước tính tối ưu chi phí để phục vụ báo cáo đồ án, không phải báo giá cố định.",
  "F",
);
setWidths(notes, [28, 42, 74, 42, 18, 18]);
notes.getRange("A4:D4").values = [["Nguồn/giả định", "Dùng để tham khảo", "URL", "Ghi chú"]];
styleHeader(notes.getRange("A4:D4"));
notes.getRange("A5:D10").values = [
  ["DigitalOcean Droplets", "VPS/cloud server có gói bắt đầu khoảng 4 USD/tháng", "https://www.digitalocean.com/pricing/droplets", "Dùng để chứng minh có thể chạy demo bằng server nhỏ."],
  ["DigitalOcean Managed Databases", "Managed database riêng đắt hơn, khoảng từ 15 USD/tháng", "https://www.digitalocean.com/pricing/managed-databases", "Phương án tối ưu sẽ không dùng managed database."],
  ["Let's Encrypt", "SSL/TLS miễn phí", "https://letsencrypt.org/", "Giúp giảm chi phí HTTPS xuống 0 VND."],
  ["Cloudflare Registrar", "Tên miền mua/renew theo giá gốc, không markup", "https://www.cloudflare.com/products/registrar/", "Tên miền phổ thông thường rẻ hơn domain premium."],
  ["Giả định tự xây", "Sinh viên tự code backend, frontend, database, deploy", "Local project source code", "Không tính chi phí nhân công lập trình."],
  ["Phạm vi tối ưu", "Chỉ demo/triển khai cơ bản", "N/A", "Chưa tính VNPay/MoMo thật, chữ ký số, SLA, nhân sự vận hành chuyên nghiệp."],
];
styleTable(notes.getRange("A5:D10"));

notes.getRange("A13:F13").merge();
notes.getRange("A13").values = [["Đoạn tóm tắt có thể đưa vào báo cáo"]];
styleSection(notes.getRange("A13:F13"));
notes.getRange("A14:F18").values = [
  ["Dự án StallLease Manager được xây dựng bởi sinh viên nên không phát sinh chi phí thuê lập trình viên hoặc thiết kế giao diện.", null, null, null, null, null],
  ["Hệ thống sử dụng các công nghệ mã nguồn mở như Spring Boot, React, Vite và MySQL Community, do đó không cần mua bản quyền phần mềm.", null, null, null, null, null],
  ["Để demo online, dự án chỉ cần một VPS nhỏ, một tên miền cơ bản, SSL miễn phí và MySQL cài chung trên server.", null, null, null, null, null],
  ["Tổng ngân sách tối ưu cho năm đầu ước tính khoảng 4,3 - 9,4 triệu VND, phù hợp với phạm vi đồ án và vẫn có tính thực tế.", null, null, null, null, null],
  ["Nếu triển khai thương mại thật, chi phí có thể tăng thêm do thanh toán thật, hợp đồng điện tử, bảo mật nâng cao, backup và đội vận hành.", null, null, null, null, null],
];
notes.getRange("A14:F18").merge(true);
styleTable(notes.getRange("A14:F18"));
notes.freezePanes.freezeRows(4);

for (const sheet of [overview, selfBuild, deploy, notes]) {
  const used = sheet.getUsedRange();
  used.format.wrapText = true;
  used.format.autofitRows();
}

const overviewCheck = await workbook.inspect({
  kind: "table",
  range: "Tổng quan!A1:F17",
  include: "values,formulas",
  tableMaxRows: 20,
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

for (const sheetName of ["Tổng quan", "Chi phí tự xây", "Triển khai tối ưu", "Ghi chú"]) {
  const preview = await workbook.render({
    sheetName,
    autoCrop: "all",
    scale: 1,
    format: "png",
  });
  await fs.writeFile(
    `${outputDir}/preview_under10_${sheetName.replace(/[\\s&]/g, "_")}.png`,
    new Uint8Array(await preview.arrayBuffer()),
  );
}

await fs.mkdir(outputDir, { recursive: true });
const xlsx = await SpreadsheetFile.exportXlsx(workbook);
await xlsx.save(outputPath);
console.log(`Saved ${outputPath}`);
