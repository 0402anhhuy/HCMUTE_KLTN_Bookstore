#!/usr/bin/env node
// Build Markdown report (and normalised CSV) from a gitleaks JSON report.
// Usage: node analyze-gitleaks.js <gitleaks.json> <out.md> <mode> <runTime> <repoDir> <branch> <headCommit> <headInfo> <gitleaksVersion>
const fs = require("fs");

const args = process.argv.slice(2);
const [
    jsonPath,
    mdPath,
    mode,
    runTime,
    repoDir,
    branch,
    headCommit,
    headInfo,
    gitleaksVersion,
] = args;

let raw = "[]";
try {
    raw = fs.readFileSync(jsonPath, "utf8");
} catch (e) {
    raw = "[]";
}
let findings = [];
try {
    const parsed = JSON.parse(raw || "[]");
    if (Array.isArray(parsed)) findings = parsed;
} catch (e) {
    findings = [];
}

const total = findings.length;

// Mode head quet snapshot extract ra temp dir -> chuan hoa File ve duong dan tuong doi
function relFile(f) {
    let s = String(f || "").replace(/\\/g, "/");
    const rd = String(repoDir || "")
        .replace(/\\/g, "/")
        .replace(/\/+$/, "");
    if (rd && s.toLowerCase().startsWith(rd.toLowerCase() + "/"))
        s = s.slice(rd.length + 1);
    const snap = s.match(/gitleaks-head-snap-[^/]+\/(.*)$/i);
    if (snap) s = snap[1];
    return s;
}
for (const f of findings) f.File = relFile(f.File);
// Ghi lai JSON da chuan hoa duong dan (giu nguyen Secret - file local, khong commit)
try {
    fs.writeFileSync(jsonPath, JSON.stringify(findings, null, 2), "utf8");
} catch (e) {}

function mask(s) {
    if (!s) return "";
    s = String(s).replace(/\s+/g, " ");
    if (s.length <= 8) return "****";
    return s.slice(0, 4) + "..." + s.slice(-4);
}
function shortCommit(c) {
    return c ? String(c).slice(0, 8) : "";
}
function shortDate(d) {
    return d ? String(d).slice(0, 10) : "";
}
function safe(s) {
    return String(s == null ? "" : s).replace(/\|/g, "\\|");
}

findings.sort((a, b) =>
    String(a.Date || "").localeCompare(String(b.Date || "")),
);

const byRule = {};
const byFile = {};
for (const f of findings) {
    const r = f.RuleID || "(unknown)";
    const fn = f.File || "(unknown)";
    byRule[r] = byRule[r] || { count: 0, files: new Set(), commits: new Set() };
    byRule[r].count++;
    byRule[r].files.add(fn);
    if (f.Commit) byRule[r].commits.add(f.Commit);
    byFile[fn] = byFile[fn] || {
        count: 0,
        rules: new Set(),
        commits: new Set(),
    };
    byFile[fn].count++;
    byFile[fn].rules.add(r);
    if (f.Commit) byFile[fn].commits.add(f.Commit);
}
const ruleRows = Object.entries(byRule).sort(
    (a, b) => b[1].count - a[1].count || a[0].localeCompare(b[0]),
);
const fileRows = Object.entries(byFile).sort(
    (a, b) => b[1].count - a[1].count || a[0].localeCompare(b[0]),
);
const commits = new Set(findings.map((f) => f.Commit).filter(Boolean));
const oldest = findings.length ? shortDate(findings[0].Date) : "";
const newest = findings.length
    ? shortDate(findings[findings.length - 1].Date)
    : "";

// Normalised CSV
const csvPath = mdPath.replace(/\.md$/i, ".csv");
const csvLines = [
    "RuleID,Description,File,StartLine,EndLine,Commit,Author,Email,Date,Entropy,Fingerprint,Match(preview)",
];
for (const f of findings) {
    const row = [
        f.RuleID,
        f.Description,
        f.File,
        f.StartLine,
        f.EndLine,
        f.Commit,
        f.Author,
        f.Email,
        f.Date,
        f.Entropy,
        f.Fingerprint,
        mask(f.Match),
    ]
        .map((v) => '"' + String(v == null ? "" : v).replace(/"/g, '""') + '"')
        .join(",");
    csvLines.push(row);
}
fs.writeFileSync(csvPath, csvLines.join("\n") + "\n", "utf8");

const L = [];
L.push("# Gitleaks Secret Scan Report");
L.push("");
L.push("## 1. Thông tin lần chạy");
L.push("");
L.push("| Thông tin | Giá trị |");
L.push("|---|---|");
L.push("| Thời gian chạy | " + runTime + " |");
L.push(
    "| Mode | " +
        mode +
        " (" +
        (mode === "head"
            ? "scan snapshot code tại commit HEAD (git archive HEAD -> gitleaks dir)"
            : mode === "history"
              ? "scan toàn bộ lịch sử git (gitleaks git --log-opts=--all)"
              : "scan working tree hiện tại (gitleaks dir .) — gồm cả file chưa commit") +
        ") |",
);
L.push("| Repo | " + repoDir + " |");
L.push("| Branch | " + branch + " |");
L.push("| HEAD commit | `" + headCommit + "` (" + safe(headInfo) + ") |");
L.push("| Gitleaks | " + gitleaksVersion + " |");
L.push(
    "| Lệnh | `gitleaks " +
        (mode === "history"
            ? 'git . --log-opts="--all"'
            : mode === "head"
              ? "dir <snapshot HEAD>"
              : "dir .") +
        " --report-format json --report-path <json>` |",
);
L.push("| Log | `report/gitleaks/logs/gitleaks.log` |");
L.push("");
L.push(
    "> **Lưu ý quan trọng:** đây là kết quả scan thực tế lúc chạy script (ngày " +
        shortDate(runTime.replace(" +07:00", "T")) +
        ").",
);
L.push(
    '> Word cũ ghi "0 secret (scan ngày 21/12/2026)" — cần cập nhật lại số liệu sau lần scan này.',
);
L.push("");
L.push("## 2. Tổng hợp kết quả");
L.push("");
L.push("| Chỉ số | Giá trị |");
L.push("|---|---:|");
if (total === 0) {
    L.push("| **Secret phát hiện (mode " + mode + ")** | **0** |");
    L.push("| Số rule match | 0 |");
    L.push("| Số file có secret | 0 |");
    L.push("| Kết quả | **CLEAN — 0 secret** |");
} else {
    L.push("| **Secret phát hiện (mode " + mode + ")** | **" + total + "** |");
    L.push("| Số rule match | " + ruleRows.length + " |");
    L.push("| Số file có secret | " + fileRows.length + " |");
    if (commits.size > 0) {
        L.push("| Số commit liên quan | " + commits.size + " |");
        L.push(
            "| Khoảng thời gian commit chứa secret | " +
                oldest +
                " → " +
                newest +
                " |",
        );
    } else {
        L.push("| Số commit liên quan | — (quét snapshot code, không gắn commit) |");
    }
    L.push("| Kết quả | **NOT CLEAN — " + total + " secret cần xử lý** |");
}
L.push("");
L.push("## 3. Danh sách phát hiện");
L.push("");
if (total === 0) {
    L.push("*Không có secret nào được phát hiện.*");
} else {
    if (mode !== "history") {
        L.push(
            "*Mode `" +
                mode +
                "` quét code hiện tại nên không có `Commit/Date/Author` (chỉ có ở mode `history`).*",
        );
        L.push("");
    }
    L.push(
        "| # | RuleID | File | Line | Commit | Date (UTC) | Author | Entropy | Match (đã che) |",
    );
    L.push("|---:|---|---|---:|---|---|---|---:|---|");
    findings.forEach((f, i) => {
        const ent = f.Entropy == null ? "" : Number(f.Entropy).toFixed(2);
        L.push(
            "| " +
                (i + 1) +
                " | `" +
                f.RuleID +
                "` | `" +
                f.File +
                "` | " +
                f.StartLine +
                " | `" +
                shortCommit(f.Commit) +
                "` | " +
                shortDate(f.Date) +
                " | " +
                safe(f.Author) +
                " | " +
                ent +
                " | `" +
                mask(f.Match) +
                "` |",
        );
    });
}
L.push("");
L.push("## 4. Theo rule");
L.push("");
if (total === 0) {
    L.push("*Không có.*");
} else {
    L.push("| # | RuleID | Số phát hiện | File bị ảnh hưởng |");
    L.push("|---:|---|---:|---|");
    ruleRows.forEach(([rule, v], i) => {
        L.push(
            "| " +
                (i + 1) +
                " | `" +
                rule +
                "` | " +
                v.count +
                " | " +
                [...v.files].map((x) => "`" + x + "`").join(", ") +
                " |",
        );
    });
}
L.push("");
L.push("## 5. Theo file");
L.push("");
if (total === 0) {
    L.push("*Không có.*");
} else {
    L.push("| # | File | Số phát hiện | Rule | Commit |");
    L.push("|---:|---|---:|---|---|");
    fileRows.forEach(([file, v], i) => {
        L.push(
            "| " +
                (i + 1) +
                " | `" +
                file +
                "` | " +
                v.count +
                " | " +
                [...v.rules].map((x) => "`" + x + "`").join(", ") +
                " | " +
                [...v.commits]
                    .map((x) => "`" + shortCommit(x) + "`")
                    .join(", ") +
                " |",
        );
    });
}
L.push("");
L.push("## 6. Tệp kết quả");
L.push("");
L.push("| Tệp | Mô tả |");
L.push("|---|---|");
L.push(
    "| `report/gitleaks/results/gitleaks-report.md` | Báo cáo Markdown này |",
);
L.push(
    "| `report/gitleaks/results/gitleaks-report.csv` | Bảng tóm tắt (Match đã che) |",
);
L.push(
    "| `report/gitleaks/results/gitleaks-report.json` | Output JSON gốc của gitleaks (bao gồm Secret đầy đủ — **không commit**) |",
);
L.push("| `report/gitleaks/logs/gitleaks.log` | Log gitleaks |");
L.push(
    "| `report/gitleaks/config/gitleaks.config` | Config (GITLEAKS_BIN, MODE, REPORT_NAME) |",
);
L.push("");
L.push("## 7. Cách chạy lại");
L.push("");
L.push("```powershell");
L.push('# Scan snapshot code tại commit HEAD (giống mục 54 Word: "Secret phát hiện tại HEAD")');
L.push(".\\report\\gitleaks\\scripts\\run-gitleaks.ps1");
L.push("");
L.push("# Scan toàn bộ lịch sử git (gồm cả secret đã từng commit rồi bị xoá)");
L.push(".\\report\\gitleaks\\scripts\\run-gitleaks.ps1 -Mode history");
L.push("");
L.push("# Scan working tree hiện tại (gồm cả file chưa commit)");
L.push(".\\report\\gitleaks\\scripts\\run-gitleaks.ps1 -Mode worktree");
L.push("```");
L.push("");
L.push(
    "Hoặc trên CMD: `report\\gitleaks\\scripts\\run-gitleaks.cmd` (thêm `history`/`worktree` để đổi mode).",
);
L.push("");
L.push("### Ghi chú");
L.push("");
L.push(
    '- **Mode `head`** (`gitleaks dir` trên snapshot `git archive HEAD`): đo đúng nghĩa *secret phát hiện tại HEAD* — code hiện tại trên HEAD có chứa secret hay không.',
);
L.push(
    '- **Mode `history`** (`gitleaks git . --log-opts=--all`): quét toàn bộ lịch sử git — sẽ thấy cả secret đã từng commit rồi bị xoá ở commit sau.',
);
L.push(
    '- **Mode `worktree`** (`gitleaks dir .`): quét working tree hiện tại — gồm cả file chưa commit (`.env`, `scripts_cloudinary/`, `report/...`).',
);
L.push("- `gitleaks` exit code 1 nghĩa là **có finding** (không phải crash).");
L.push(
    "- Secret trong báo cáo được **che** (4 ký tự đầu ... 4 ký tự cuối); chi tiết đầy đủ chỉ nằm trong file JSON local (không push git).",
);
L.push("");

fs.writeFileSync(mdPath, L.join("\n"), "utf8");
console.log(
    "TOTAL=" +
        total +
        " RULES=" +
        ruleRows.length +
        " FILES=" +
        fileRows.length +
        " COMMITS=" +
        commits.size,
);
