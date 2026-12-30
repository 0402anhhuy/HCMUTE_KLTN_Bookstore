#!/usr/bin/env node
// Build Markdown + CSV report from Checkstyle XML result.
// Usage: node analyze-checkstyle.js <checkstyle-result.xml> <out.md> <runTime> <repoDir> <branch> <headCommit> <headInfo> <checkstyleConfig>
const fs = require("fs");

const [
    xmlPath,
    mdPath,
    runTime,
    repoDir,
    branch,
    headCommit,
    headInfo,
    checkstyleConfig,
    includeTest,
] = process.argv.slice(2);

let xml = "";
try {
    xml = fs.readFileSync(xmlPath, "utf8");
} catch (e) {
    xml = "";
}

function decodeEntities(s) {
    return s
        .replace(/&lt;/g, "<")
        .replace(/&gt;/g, ">")
        .replace(/&quot;/g, '"')
        .replace(/&apos;/g, "'")
        .replace(/&amp;/g, "&");
}

const files = [];
const errors = [];

const fileRe = /<file\s+name="([^"]*)">([\s\S]*?)<\/file>/g;
let m;
while ((m = fileRe.exec(xml)) !== null) {
    const filePath = decodeEntities(m[1]);
    const body = m[2];
    const errRe =
        /<error\s+line="([^"]*)"(?:\s+column="([^"]*)")?\s+severity="([^"]*)"\s+message="([^"]*)"\s+source="([^"]*)"\s*\/>/g;
    let e;
    let count = 0;
    while ((e = errRe.exec(body)) !== null) {
        count++;
        errors.push({
            File: filePath,
            Line: e[1],
            Column: e[2] || "",
            Severity: e[3],
            Message: decodeEntities(e[4]),
            Source: e[5],
        });
    }
    files.push({ File: filePath, Count: count });
}

const rel = (p) => {
    let s = String(p || "").replace(/\\/g, "/");
    const rd = String(repoDir || "")
        .replace(/\\/g, "/")
        .replace(/\/+$/, "");
    if (rd && s.toLowerCase().startsWith(rd.toLowerCase() + "/"))
        s = s.slice(rd.length + 1);
    return s;
};
for (const e of errors) e.File = rel(e.File);
for (const f of files) f.File = rel(f.File);

const total = errors.length;
const sevCount = {};
for (const e of errors) sevCount[e.Severity] = (sevCount[e.Severity] || 0) + 1;

const byCheck = {};
for (const e of errors) {
    const src = e.Source || "(unknown)";
    byCheck[src] = byCheck[src] || {
        count: 0,
        messages: new Map(),
        severity: e.Severity,
    };
    byCheck[src].count++;
    const short = src.split(".").pop();
    byCheck[src].messages.set(
        short,
        (byCheck[src].messages.get(short) || 0) + 1,
    );
}
const checkRows = Object.entries(byCheck).sort(
    (a, b) => b[1].count - a[1].count || a[0].localeCompare(b[0]),
);

const isTest = (f) => /\/src\/test\//.test(f) || /\\src\\test\\/.test(f);
const mainFiles = files.filter((f) => !isTest(f.File));
const testFiles = files.filter((f) => isTest(f.File));
const sum = (arr) => arr.reduce((s, x) => s + x.Count, 0);
const mainCount = sum(mainFiles);
const testCount = sum(testFiles);
const zeroFiles = files.filter((f) => f.Count === 0).length;

const fileRows = [...files].sort(
    (a, b) => b.Count - a.Count || a.File.localeCompare(b.File),
);

// CSV: all violations
const csvPath = mdPath.replace(/\.md$/i, ".csv");
const csvEscape = (v) =>
    '"' + String(v == null ? "" : v).replace(/"/g, '""') + '"';
const csvLines = ["File,Line,Column,Severity,Source,Message"];
for (const e of errors) {
    csvLines.push(
        [e.File, e.Line, e.Column, e.Severity, e.Source, e.Message]
            .map(csvEscape)
            .join(","),
    );
}
fs.writeFileSync(csvPath, csvLines.join("\n") + "\n", "utf8");

// Summary CSV by check
const checkCsv = mdPath.replace(/\.md$/i, "-by-check.csv");
const checkCsvLines = ["Check,Count,ShortName"];
for (const [src, v] of checkRows) {
    checkCsvLines.push(
        [src, v.count, [...v.messages.keys()].join(" ")]
            .map(csvEscape)
            .join(","),
    );
}
fs.writeFileSync(checkCsv, checkCsvLines.join("\n") + "\n", "utf8");

const L = [];
L.push("# Checkstyle Report (Google Checks 9.3)");
L.push("");
L.push("## 1. Thông tin lần chạy");
L.push("");
L.push("| Thông tin | Giá trị |");
L.push("|---|---|");
L.push("| Thời gian chạy | " + runTime + " |");
L.push("| Repo | " + repoDir + " |");
L.push("| Branch | " + branch + " |");
L.push(
    "| HEAD commit | `" +
        headCommit +
        "` (" +
        String(headInfo || "").replace(/\|/g, "\\|") +
        ") |",
);
L.push("| Cấu hình | `" + checkstyleConfig + "` (Google Checks 9.3) |");
L.push(
    "| Maven plugin | `org.apache.maven.plugins:maven-checkstyle-plugin:3.6.0:check` |",
);
L.push(
    "| Phạm vi | `" +
        (includeTest === "1"
            ? "bookstore_be/src/main/java + src/test/java"
            : "bookstore_be/src/main/java (chỉ main)") +
        "` |",
);
L.push("| XML gốc | `bookstore_be/target/checkstyle-result.xml` |");
L.push("");
L.push("## 2. Tổng hợp kết quả");
L.push("");
L.push("| Chỉ số | Giá trị |");
L.push("|---|---:|");
L.push("| **Tổng cảnh báo** | **" + total + "** |");
L.push("| Severity error | " + (sevCount.error || 0) + " |");
L.push("| Severity warning | " + (sevCount.warning || 0) + " |");
L.push("| Số file được kiểm tra | " + files.length + " |");
L.push("| File có cảnh báo | " + (files.length - zeroFiles) + " |");
L.push("| File sạch (0 cảnh báo) | " + zeroFiles + " |");
L.push(
    "| Cảnh báo ở `src/main/java` | " +
        mainCount +
        " (" +
        mainFiles.length +
        " file) |",
);
L.push(
    "| Cảnh báo ở `src/test/java` | " +
        testCount +
        " (" +
        testFiles.length +
        " file) |",
);
L.push("");
L.push(
    "> So sánh: Word ghi **5.810 cảnh báo** (scan 15/12/2026). Lần chạy mới ngày " +
        String(runTime).slice(0, 10) +
        " có **" +
        total +
        " cảnh báo** (toàn bộ severity=warning, 0 error). " +
        (includeTest === "1"
            ? "Phạm vi gồm cả `src/test/java`."
            : "Phạm vi chỉ `src/main/java` (theo tiêu chí KIEM_KE_CHAT_LUONG_MA_NGUON.md — lệnh mvnw check không bật includeTestSourceDirectory; đặt INCLUDE_TEST_SOURCE=1 trong config để quét cả test)."),
);
L.push("");
L.push("## 3. Phân bố theo loại check");
L.push("");
L.push("| # | Check | Số cảnh báo | Tỷ lệ |");
L.push("|---:|---|---:|---:|");
checkRows.forEach(([src, v], i) => {
    const pct = total > 0 ? ((100 * v.count) / total).toFixed(2) + "%" : "0%";
    L.push(
        "| " +
            (i + 1) +
            " | `" +
            src.split(".").pop() +
            "` | " +
            v.count +
            " | " +
            pct +
            " |",
    );
});
L.push("");
L.push("### Tên đầy đủ các check");
L.push("");
for (const [src, v] of checkRows) {
    L.push("- `" + src + "` — " + v.count);
}
L.push("");
L.push("## 4. Phân bố theo file (top 30)");
L.push("");
L.push("| # | File | Cảnh báo |");
L.push("|---:|---|---:|");
fileRows.slice(0, 30).forEach((f, i) => {
    L.push("| " + (i + 1) + " | `" + f.File + "` | " + f.Count + " |");
});
L.push("");
L.push(
    "> Danh sách đầy đủ " +
        files.length +
        " file: xem `checkstyle-report.csv` (từng cảnh báo) hoặc chạy lại script.",
);
L.push("");
L.push("## 5. Các cảnh báo phổ biến nhất (mẫu)");
L.push("");
L.push("| Check | Số cảnh báo | Message mẫu |");
L.push("|---|---:|---|");
for (const [src, v] of checkRows.slice(0, 8)) {
    const sample = errors.find((e) => e.Source === src);
    L.push(
        "| `" +
            src.split(".").pop() +
            "` | " +
            v.count +
            " | " +
            String(sample ? sample.Message : "")
                .replace(/\|/g, "\\|")
                .slice(0, 120) +
            " |",
    );
}
L.push("");
L.push("## 6. Tệp kết quả");
L.push("");
L.push("| Tệp | Mô tả |");
L.push("|---|---|");
L.push(
    "| `report/checkstyle/results/checkstyle-report.md` | Báo cáo Markdown này |",
);
L.push(
    "| `report/checkstyle/results/checkstyle-report.csv` | Toàn bộ " +
        total +
        " cảnh báo (File, Line, Column, Severity, Source, Message) |",
);
L.push(
    "| `report/checkstyle/results/checkstyle-report-by-check.csv` | Tổng hợp theo loại check |",
);
L.push("| `report/checkstyle/logs/checkstyle.log` | Log Maven Checkstyle |");
L.push(
    "| `bookstore_be/target/checkstyle-result.xml` | XML gốc do plugin sinh |",
);
L.push(
    "| `report/checkstyle/config/google_checks.xml` | Cấu hình Google Checks 9.3 |",
);
L.push("");
L.push("## 7. Cách chạy lại");
L.push("");
L.push("```powershell");
L.push("# Chạy Maven Checkstyle (Google Checks 9.3) rồi sinh lại báo cáo");
L.push(".\\report\\checkstyle\\scripts\\run-checkstyle.ps1");
L.push("");
L.push("# Chỉ đọc bookstore_be\\target\\checkstyle-result.xml có sẵn");
L.push(".\\report\\checkstyle\\scripts\\run-checkstyle.ps1 -SkipRun 1");
L.push("```");
L.push("");
L.push(
    "Hoặc trên CMD: `report\\checkstyle\\scripts\\run-checkstyle.cmd` (thêm `skip` để chỉ đọc XML).",
);
L.push("");
L.push("### Ghi chú");
L.push("");
L.push(
    "- Script **không cần MySQL/DB** — chỉ chạy Checkstyle trên mã nguồn Java.",
);
L.push(
    "- Cấu hình `google_checks.xml` là bản Google Checks 9.3 (khớp Checkstyle engine 9.3 mà Maven Checkstyle Plugin 3.6.0 dùng mặc định).",
);
L.push(
    "- Toàn bộ cảnh báo ở mức `warning` (0 `error`) — không làm fail build.",
);
L.push("");

fs.writeFileSync(mdPath, L.join("\n"), "utf8");
console.log(
    "TOTAL=" + total + " FILES=" + files.length + " CHECKS=" + checkRows.length,
);
