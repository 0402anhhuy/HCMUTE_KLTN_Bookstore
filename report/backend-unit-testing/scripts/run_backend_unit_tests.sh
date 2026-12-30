
#!/usr/bin/env bash
# Run Backend Unit Tests and generate Markdown/CSV reports from Surefire XML.
# Designed for Git Bash, Linux, and macOS.

set -uo pipefail

# ============================================================
# 1. PATHS AND CONFIGURATION
# ============================================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TOOL_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
REPO_ROOT="$(cd "$TOOL_ROOT/../.." && pwd)"

CONFIG_FILE="$TOOL_ROOT/config/config.sh"

if [[ ! -f "$CONFIG_FILE" ]]; then
  echo "ERROR: Khong tim thay config: $CONFIG_FILE" >&2
  exit 1
fi

# REPO_ROOT is intentionally defined before loading config.sh.
# shellcheck disable=SC1090
source "$CONFIG_FILE"

if [[ ! -d "$BACKEND_DIR" ]]; then
  echo "ERROR: Khong tim thay Backend directory: $BACKEND_DIR" >&2
  exit 1
fi

if [[ ! -f "$BACKEND_DIR/pom.xml" ]]; then
  echo "ERROR: Khong tim thay pom.xml: $BACKEND_DIR/pom.xml" >&2
  exit 1
fi

if [[ "$SKIP_TESTS" != "0" && "$SKIP_TESTS" != "1" ]]; then
  echo "ERROR: SKIP_TESTS chi nhan 0 hoac 1."
  echo "Gia tri hien tai: $SKIP_TESTS" >&2
  exit 1
fi

# ============================================================
# 2. OUTPUT PATHS
# ============================================================

LOG_ROOT="$TOOL_ROOT/$LOG_DIR"
RESULT_ROOT="$TOOL_ROOT/$RESULT_DIR"

mkdir -p "$LOG_ROOT" "$RESULT_ROOT"

RUN_TIMESTAMP="$(date '+%Y-%m-%d %H:%M:%S %z')"

MAVEN_LOG="$LOG_ROOT/maven-test.log"
REPORT_FILE="$RESULT_ROOT/backend-unit-testing-report.md"
CSV_FILE="$RESULT_ROOT/backend-unit-test-summary.csv"

REPORT_DIR="$BACKEND_DIR/$SUREFIRE_REPORT_DIR"

BRANCH="$(git -C "$REPO_ROOT" branch --show-current 2>/dev/null || echo "unknown")"
COMMIT="$(git -C "$REPO_ROOT" rev-parse HEAD 2>/dev/null || echo "unknown")"

JAVA_VERSION="unknown"

if command -v java >/dev/null 2>&1; then
  JAVA_VERSION="$(java -version 2>&1 | head -n 1 || true)"
  JAVA_VERSION="${JAVA_VERSION:-unknown}"
fi

MAVEN_STATUS=0
PARSER_STATUS=1
RUN_MODE="FRESH_EXECUTION"

# ============================================================
# 3. DISPLAY HEADER
# ============================================================

echo "=============================================="
echo " BACKEND UNIT TESTING"
echo "=============================================="
echo "Repository : $REPO_ROOT"
echo "Backend    : $BACKEND_DIR"
echo "Branch     : $BRANCH"
echo "Commit     : $COMMIT"
echo "Exclusions : $SUREFIRE_EXCLUDES"
echo

# ============================================================
# 4. RUN MAVEN TESTS
# ============================================================

if [[ "$SKIP_TESTS" == "0" ]]; then

  RUN_MODE="FRESH_EXECUTION"

  : > "$MAVEN_LOG"

  echo "Dang chay Maven clean test..."

  if (
    cd "$BACKEND_DIR" || exit 1

    if [[ -f ./mvnw ]]; then

      # bash invocation also works when executable bit is not set.
      bash ./mvnw -B clean test \
        "-Dtest=$SUREFIRE_EXCLUDES" \
        -DfailIfNoTests=true

    elif command -v mvn >/dev/null 2>&1; then

      mvn -B clean test \
        "-Dtest=$SUREFIRE_EXCLUDES" \
        -DfailIfNoTests=true

    else

      echo "ERROR: Khong tim thay Maven Wrapper hoac lenh mvn." >&2
      exit 127

    fi

  ) > "$MAVEN_LOG" 2>&1; then

    MAVEN_STATUS=0
    echo "Maven ket thuc: BUILD SUCCESS"

  else

    MAVEN_STATUS=$?

    echo "Maven ket thuc voi exit code $MAVEN_STATUS."
    echo "Van thu doc Surefire XML neu co."

  fi

else

  RUN_MODE="EXISTING_REPORTS"

  {
    echo "SKIP_TESTS=1: khong chay Maven."
    echo "Bao cao duoc tao tu Surefire XML co san; co the la ket qua cu."
    echo "Thoi diem doc: $RUN_TIMESTAMP"
  } > "$MAVEN_LOG"

  echo "SKIP_TESTS=1: Bo qua Maven."
  echo "Su dung Surefire XML co san."

fi

# ============================================================
# 5. DETECT WORKING PYTHON 3
# ============================================================

echo

PYTHON_CMD=()

try_python() {
  local executable="$1"
  shift

  command -v "$executable" >/dev/null 2>&1 || return 1

  if "$@" -c 'import sys; assert sys.version_info.major == 3' \
      >/dev/null 2>&1; then

    PYTHON_CMD=("$@")
    return 0

  fi

  return 1
}

if try_python py py -3; then

  echo "Python interpreter: py -3"

elif try_python python3 python3; then

  echo "Python interpreter: python3"

elif try_python python python; then

  echo "Python interpreter: python"

else

  echo "ERROR: Khong tim thay Python 3 interpreter hoat dong."
  echo

  echo "Maven status : $(
    [[ "$MAVEN_STATUS" -eq 0 ]] && echo "SUCCESS" || echo "FAILED"
  )"

  echo "Report status: FAILED"
  echo
  echo "Maven log : $MAVEN_LOG"
  echo "Report    : $REPORT_FILE (khong cap nhat)"
  echo "CSV       : $CSV_FILE (khong cap nhat)"

  if [[ "$MAVEN_STATUS" -eq 0 ]]; then
    echo
    echo "Maven da chay thanh cong."
    echo "Tuy nhien, khong the tong hop Surefire XML do thieu Python 3."
  else
    echo
    echo "Maven va buoc tong hop bao cao deu chua thanh cong."
  fi

  exit 1

fi

# ============================================================
# 6. VALIDATE SUREFIRE DIRECTORY
# ============================================================

if [[ ! -d "$REPORT_DIR" ]]; then

  echo
  echo "ERROR: Khong tim thay Surefire report directory:"
  echo "$REPORT_DIR"

  echo
  echo "Maven log: $MAVEN_LOG"

  exit 1

fi

# ============================================================
# 7. PARSE SUREFIRE XML AND GENERATE REPORTS
# ============================================================

echo
echo "Dang tong hop Surefire XML..."

"${PYTHON_CMD[@]}" - \
  "$REPORT_DIR" \
  "$REPORT_FILE" \
  "$CSV_FILE" \
  "$RUN_TIMESTAMP" \
  "$RUN_MODE" \
  "$MAVEN_STATUS" \
  "$BRANCH" \
  "$COMMIT" \
  "$JAVA_VERSION" \
  "$MAVEN_LOG" <<'PYTHON'

import csv
import glob
import os
import sys
import tempfile
import xml.etree.ElementTree as ET

from pathlib import Path


# ============================================================
# 7.1. INPUT ARGUMENTS
# ============================================================

(
    reports_dir,
    report_path,
    csv_path,
    run_timestamp,
    run_mode,
    maven_status,
    branch,
    commit,
    java_version,
    log_path,
) = sys.argv[1:]

maven_status = int(maven_status)

report_files = sorted(
    glob.glob(os.path.join(reports_dir, "TEST-*.xml"))
)


# ============================================================
# 7.2. HELPER FUNCTIONS
# ============================================================

def local_name(tag):
    return tag.rsplit("}", 1)[-1]


def as_int(value, default=0):
    try:
        return int(value)
    except (TypeError, ValueError):
        return default


def atomic_write(path, content, encoding="utf-8"):
    """
    Write to temporary file first, then replace destination.
    Prevents incomplete report files if writing fails.
    """

    directory = os.path.dirname(os.path.abspath(path))
    os.makedirs(directory, exist_ok=True)

    fd, temporary_path = tempfile.mkstemp(
        prefix=".tmp_",
        dir=directory,
        text=True,
    )

    try:
        with os.fdopen(fd, "w", encoding=encoding, newline="") as handle:
            handle.write(content)

        os.replace(temporary_path, path)

    except Exception:
        try:
            os.unlink(temporary_path)
        except OSError:
            pass
        raise


# ============================================================
# 7.3. PARSE XML
# ============================================================

rows = []
parse_errors = []

for filename in report_files:

    try:

        root = ET.parse(filename).getroot()

        candidates = [
            node
            for node in root.iter()
            if local_name(node.tag) == "testsuite"
        ]

        # Avoid counting parent aggregate suites twice.
        leaf_suites = []

        for node in candidates:

            has_nested_suite = any(
                local_name(child.tag) == "testsuite"
                for child in node.iter()
                if child is not node
            )

            if not has_nested_suite:
                leaf_suites.append(node)

        if not leaf_suites and local_name(root.tag) == "testsuite":
            leaf_suites = [root]

        for suite in leaf_suites:

            tests = as_int(suite.attrib.get("tests"))
            failures = as_int(suite.attrib.get("failures"))
            errors = as_int(suite.attrib.get("errors"))
            skipped = as_int(suite.attrib.get("skipped"))

            duration = suite.attrib.get("time", "0")

            try:
                duration = float(duration)
            except (TypeError, ValueError):
                duration = 0.0

            # Some report producers omit the tests attribute.
            if "tests" not in suite.attrib:

                tests = sum(
                    1
                    for child in suite.iter()
                    if local_name(child.tag) == "testcase"
                )

            name = (
                suite.attrib.get("name")
                or Path(filename).stem.replace("TEST-", "")
            )

            passed = tests - failures - errors - skipped

            # Prevent invalid negative passed count.
            passed = max(0, passed)

            rows.append({
                "TestSuite": name,
                "Tests": tests,
                "Passed": passed,
                "Failures": failures,
                "Errors": errors,
                "Skipped": skipped,
                "TimeSeconds": f"{duration:.3f}",
            })

    except (ET.ParseError, OSError) as exc:

        parse_errors.append(
            f"{os.path.basename(filename)}: {exc}"
        )


# ============================================================
# 7.4. AGGREGATE RESULTS
# ============================================================

totals = {
    "suites": len(rows),
    "tests": sum(row["Tests"] for row in rows),
    "passed": sum(row["Passed"] for row in rows),
    "failures": sum(row["Failures"] for row in rows),
    "errors": sum(row["Errors"] for row in rows),
    "skipped": sum(row["Skipped"] for row in rows),
    "duration": sum(
        float(row["TimeSeconds"])
        for row in rows
    ),
}

pass_rate = (
    totals["passed"] * 100.0 / totals["tests"]
    if totals["tests"] > 0
    else 0.0
)


# ============================================================
# 7.5. DETERMINE RESULT STATUS
# ============================================================

if parse_errors:

    result_status = "REPORT_PARSE_ERROR"

elif totals["tests"] == 0:

    result_status = "NO_TEST_RESULTS"

elif (
    maven_status != 0
    or totals["failures"] > 0
    or totals["errors"] > 0
):

    result_status = "FAILED"

else:

    result_status = "PASSED"


# ============================================================
# 7.6. GENERATE CSV
# ============================================================

csv_fields = [
    "TestSuite",
    "Tests",
    "Passed",
    "Failures",
    "Errors",
    "Skipped",
    "TimeSeconds",
]

from io import StringIO

csv_buffer = StringIO()

writer = csv.DictWriter(
    csv_buffer,
    fieldnames=csv_fields,
)

writer.writeheader()
writer.writerows(rows)

csv_content = "\ufeff" + csv_buffer.getvalue()


# ============================================================
# 7.7. GENERATE MARKDOWN REPORT
# ============================================================

mode_label = (
    "Chạy Maven mới (clean test)"
    if run_mode == "FRESH_EXECUTION"
    else "Đọc Surefire report có sẵn — không chạy lại test"
)

lines = [
    "# Backend Unit Testing Report",
    "",
    "## 1. Thông tin lần chạy",
    "",
    "| Thông tin | Giá trị |",
    "|---|---|",
    f"| Thời điểm | {run_timestamp} |",
    f"| Chế độ | {mode_label} |",
    f"| Git branch | `{branch}` |",
    f"| Git commit | `{commit}` |",
    f"| Java | `{java_version}` |",
    f"| Maven exit code | `{maven_status}` |",
    f"| Surefire reports | `{reports_dir}` |",
    f"| Maven log | `{log_path}` |",
    "",
    "## 2. Phạm vi kiểm thử",
    "",
    "Lệnh Maven tương đương:",
    "",
    "```bash",
    "bash ./mvnw -B clean test \\",
    "  '-Dtest=!BookstoreBeApplicationTests,!PerformanceSlaBenchmarkTest' \\",
    "  -DfailIfNoTests=true",
    "```",
    "",
    "Hai lớp bị loại khỏi Unit Test run:",
    "",
    "- `BookstoreBeApplicationTests`: Spring Application Context (`@SpringBootTest`).",
    "- `PerformanceSlaBenchmarkTest`: SLA benchmark.",
    "",
    "Phạm vi này đồng bộ với bước Backend Unit Tests trong `.github/workflows/ci-quality.yml`.",
    "",
    "## 3. Kết quả tổng hợp",
    "",
    "| Chỉ số | Kết quả |",
    "|---|---:|",
    f"| Test suites | {totals['suites']} |",
    f"| Tổng số test | {totals['tests']} |",
    f"| Passed | {totals['passed']} |",
    f"| Failures | {totals['failures']} |",
    f"| Errors | {totals['errors']} |",
    f"| Skipped | {totals['skipped']} |",
    f"| Pass rate | {pass_rate:.2f}% |",
    f"| Tổng thời gian theo Surefire | {totals['duration']:.3f}s |",
    f"| Trạng thái | **{result_status}** |",
    "",
    "> Pass rate được tính bằng Passed / tổng số test. Test skipped không được tính là passed.",
    "",
    "## 4. Chi tiết theo test suite",
    "",
    "| # | Test suite | Tests | Passed | Failures | Errors | Skipped | Time (s) |",
    "|---:|---|---:|---:|---:|---:|---:|---:|",
]

for index, row in enumerate(rows, 1):

    lines.append(
        f"| {index} | `{row['TestSuite']}` | "
        f"{row['Tests']} | "
        f"{row['Passed']} | "
        f"{row['Failures']} | "
        f"{row['Errors']} | "
        f"{row['Skipped']} | "
        f"{row['TimeSeconds']} |"
    )

if not rows:

    lines.append(
        "| - | Không có Surefire suite hợp lệ | "
        "0 | 0 | 0 | 0 | 0 | 0.000 |"
    )

lines.extend([
    "",
    "## 5. Lỗi đọc báo cáo",
    "",
])

if parse_errors:

    lines.extend(
        f"- `{message}`"
        for message in parse_errors
    )

else:

    lines.append("Không có lỗi parse XML.")

lines.extend([
    "",
    "## 6. Ghi chú",
    "",
    "- Đây là báo cáo Unit Testing, không phải báo cáo JaCoCo Code Coverage.",
    "- Script chạy `clean test` để xóa Surefire XML cũ trước khi thực thi, tránh cộng nhầm kết quả của lần chạy trước.",
    "- Chế độ `SKIP_TESTS=1` chỉ đọc XML hiện có; kết quả có thể không phản ánh source code hiện tại.",
    "- Lần chạy mặc định loại trừ hai lớp Spring Context và SLA.",
    "- Nếu Maven thất bại, xem log đầy đủ trong `logs/maven-test.log`.",
    "",
])


# ============================================================
# 7.8. WRITE OUTPUT FILES
# ============================================================

# Do not overwrite reports when XML is invalid or no tests were found.
if result_status in ("REPORT_PARSE_ERROR", "NO_TEST_RESULTS"):

    print("ERROR: Khong tao report do Surefire XML khong hop le.")
    print(f"XML files : {len(report_files)}")
    print(f"Suites    : {totals['suites']}")
    print(f"Tests     : {totals['tests']}")

    for error in parse_errors:
        print(f"XML error : {error}")

    sys.exit(1)


try:

    atomic_write(csv_path, csv_content, encoding="utf-8")

    atomic_write(
        report_path,
        "\n".join(lines),
        encoding="utf-8",
    )

except OSError as exc:

    print(f"ERROR: Khong the ghi report: {exc}")
    sys.exit(1)


# ============================================================
# 7.9. PRINT SUMMARY
# ============================================================

print("============== BACKEND UNIT TEST SUMMARY ==============")

print(f"Status       : {result_status}")
print(f"Suites       : {totals['suites']}")
print(f"Tests        : {totals['tests']}")
print(f"Passed       : {totals['passed']}")
print(f"Failures     : {totals['failures']}")
print(f"Errors       : {totals['errors']}")
print(f"Skipped      : {totals['skipped']}")
print(f"Pass rate    : {pass_rate:.2f}%")
print(f"Report       : {report_path}")
print(f"CSV          : {csv_path}")

if parse_errors:
    print(f"XML parse errors: {len(parse_errors)}")

if result_status != "PASSED":
    sys.exit(1)

sys.exit(0)

PYTHON

PARSER_STATUS=$?

# ============================================================
# 8. FINAL RESULT
# ============================================================

echo
echo "================ FILE OUTPUT ================"
echo "Maven log : $MAVEN_LOG"
echo "Report    : $REPORT_FILE"
echo "CSV       : $CSV_FILE"

echo
echo "================ EXECUTION STATUS ================"

if [[ "$MAVEN_STATUS" -eq 0 ]]; then
  echo "Maven     : SUCCESS"
else
  echo "Maven     : FAILED (exit code $MAVEN_STATUS)"
fi

if [[ "$PARSER_STATUS" -eq 0 ]]; then
  echo "Reporting  : SUCCESS"
else
  echo "Reporting  : FAILED"
fi

if [[ "$PARSER_STATUS" -ne 0 || "$MAVEN_STATUS" -ne 0 ]]; then
  echo
  echo "KET QUA: FAILED."
  echo "Hay kiem tra Maven log va Surefire XML."
  exit 1
fi

echo
echo "KET QUA: PASSED."
exit 0
