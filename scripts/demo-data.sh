#!/usr/bin/env bash
# 通过现有 HTTP 接口批量写入演示学生与成绩（不新增后门/批量导入接口）。
# 依赖：curl、python3 或 python（仅用于解析 JSON）。需要可访问的演示系统与种子班级/课程。
# 默认写入 3 名学生及成绩；每次运行使用时间戳后缀，避免与前次数据冲突。
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080/sms}"
ADMIN_USER="${DEMO_ADMIN_USER:-admin}"
ADMIN_PASSWORD="${DEMO_ADMIN_PASSWORD:-123456}"
NEW_PASSWORD="${DEMO_NEW_PASSWORD:-123456}"
SUFFIX="${DEMO_SUFFIX:-$(date +%Y%m%d%H%M%S)}"

if command -v python3 >/dev/null 2>&1; then
    PYTHON_BIN="${PYTHON_BIN:-python3}"
elif command -v python >/dev/null 2>&1; then
    PYTHON_BIN="${PYTHON_BIN:-python}"
else
    echo "需要 python3 或 python 解析 JSON" >&2
    exit 1
fi
command -v curl >/dev/null 2>&1 || { echo "需要 curl" >&2; exit 1; }

COOKIE_JAR="$(mktemp "${TMPDIR:-/tmp}/sms-demo-cookie.XXXXXX")"
trap 'rm -f "$COOKIE_JAR"' EXIT

api() {
    local path="$1"
    shift
    curl --silent --show-error --cookie "$COOKIE_JAR" --cookie-jar "$COOKIE_JAR" \
        --request POST "$BASE_URL$path" "$@"
}

check_ok() {
    local label="$1"
    local payload="$2"
    if ! printf '%s' "$payload" | "$PYTHON_BIN" -c '
import json, sys
try:
    r = json.load(sys.stdin)
except Exception as exc:
    print("响应不是合法 JSON:", exc, file=sys.stderr); sys.exit(1)
if r.get("code") != 0:
    print("业务失败:", r.get("msg"), file=sys.stderr); sys.exit(1)
'; then
        echo "[失败] $label" >&2
        exit 1
    fi
    echo "[通过] $label"
}

echo "目标系统: $BASE_URL"
login_resp="$(api /user --data-urlencode method=login --data-urlencode "username=$ADMIN_USER" --data-urlencode "password=$ADMIN_PASSWORD")"
check_ok "管理员登录" "$login_resp"

classes_resp="$(api /clazz --data-urlencode method=list)"
class_id="$(printf '%s' "$classes_resp" | "$PYTHON_BIN" -c '
import json, sys
r = json.load(sys.stdin); data = r.get("data") or []
if not data:
    print("没有班级，请先运行 db/student_management.sql 初始化演示库", file=sys.stderr); sys.exit(2)
print(data[0]["id"])
')"
courses_resp="$(api /course --data-urlencode method=list)"
course_id="$(printf '%s' "$courses_resp" | "$PYTHON_BIN" -c '
import json, sys
r = json.load(sys.stdin); data = r.get("data") or []
if not data:
    print("没有课程，请先运行 db/student_management.sql 初始化演示库", file=sys.stderr); sys.exit(2)
print(data[0]["id"])
')"
echo "使用班级 ID=$class_id，课程 ID=$course_id"

names=("演示学生甲" "演示学生乙" "演示学生丙")
genders=("男" "女" "男")
scores=("88.5" "92.0" "76.0")

for index in 0 1 2; do
    username="demo_student_${SUFFIX}_${index}"
    student_no="D${SUFFIX}${index}"
    add_resp="$(api /student \
        --data-urlencode method=add \
        --data-urlencode "username=$username" \
        --data-urlencode "password=$NEW_PASSWORD" \
        --data-urlencode "studentNo=$student_no" \
        --data-urlencode "name=${names[$index]}" \
        --data-urlencode "gender=${genders[$index]}" \
        --data-urlencode "classId=$class_id" \
        --data-urlencode "enrollmentYear=2026")"
    check_ok "新增演示学生 $student_no (${names[$index]})" "$add_resp"

    students_resp="$(api /student --data-urlencode method=list)"
    student_id="$(printf '%s' "$students_resp" | STUDENT_NO="$student_no" "$PYTHON_BIN" -c '
import json, os, sys
target = os.environ["STUDENT_NO"]; r = json.load(sys.stdin)
rows = [x for x in (r.get("data") or []) if x.get("studentNo") == target]
if not rows:
    print("未找到刚新增的学生 " + target, file=sys.stderr); sys.exit(3)
print(rows[0]["id"])
')"
    save_resp="$(api /score \
        --data-urlencode method=save \
        --data-urlencode "studentId=$student_id" \
        --data-urlencode "courseId=$course_id" \
        --data-urlencode "score=${scores[$index]}")"
    check_ok "保存 $student_no 的演示成绩 ${scores[$index]}" "$save_resp"
    echo "  -> username=$username studentNo=$student_no score=${scores[$index]}"
done

echo "演示数据写入完成。仅用于个人演示库；脚本不删除已有数据，重复运行会新增一批带新后缀的账号。"
