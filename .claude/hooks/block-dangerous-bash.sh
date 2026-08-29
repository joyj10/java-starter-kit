#!/usr/bin/env bash
# PreToolUse 훅: Bash 명령이 위험 패턴(Git 파괴적 명령 / DB 파괴적 쿼리 / rm -rf)에 매치되면
# exit code 2로 도구 실행 자체를 차단한다.
# 사용자가 직접 실행해야 하는 경우 프롬프트에서 `! <command>`로 셸을 직접 호출하면 이 훅을 거치지 않는다.

input="$(cat)"
tool_name="$(jq -r '.tool_name // empty' <<<"$input")"

if [[ "$tool_name" != "Bash" ]]; then
  exit 0
fi

command="$(jq -r '.tool_input.command // empty' <<<"$input")"

if [[ -z "$command" ]]; then
  exit 0
fi

block() {
  echo "🚫 위험한 명령어로 판단되어 차단되었습니다: [$1]" >&2
  echo "차단된 명령: $command" >&2
  echo "정말 실행이 필요하면 프롬프트에서 '! $command' 형태로 직접 실행하세요 (Claude 도구 호출이 아닌 사용자 직접 실행은 이 훅을 거치지 않습니다)." >&2
  exit 2
}

script_dir="$(dirname "$0")"

# heredoc 본문(예: git commit -m "$(cat <<'EOF' ... EOF)")은 실제로 실행되는 명령이 아니라
# 텍스트 데이터이므로 패턴 검사 대상에서 제외한다 (안 그러면 커밋 메시지에 "rm -rf" 같은
# 단어가 들어가는 순간 오탐 차단된다).
scan_command="$command"
if [[ -f "$script_dir/strip-heredoc.awk" ]]; then
  scan_command="$(awk -f "$script_dir/strip-heredoc.awk" <<<"$command")"
fi

lc="$(tr '[:upper:]' '[:lower:]' <<<"$scan_command")"

# 1. Git 파괴적 명령
if grep -qE '(^|;|&&|\|)\s*git\s+reset\s+.*--hard' <<<"$lc"; then
  block "git reset --hard"
fi

if grep -qE '(^|;|&&|\|)\s*git\s+push\b' <<<"$lc" && grep -qE -- '--force(-with-lease)?(\s|=|$)|(^|\s)-f(\s|$)' <<<"$lc"; then
  block "git push --force"
fi

if grep -qE '(^|;|&&|\|)\s*git\s+(checkout|restore)\s+(--\s+)?\.(\s|$)' <<<"$lc"; then
  block "git checkout/restore . (미커밋 변경 삭제)"
fi

if grep -qE '(^|;|&&|\|)\s*git\s+clean\b' <<<"$lc" \
  && grep -qE -- '-[a-z]*f[a-z]*d[a-z]*|-[a-z]*d[a-z]*f[a-z]*' <<<"$lc"; then
  block "git clean -fd (추적되지 않은 파일 강제 삭제)"
fi

# 대문자 -D(강제 삭제)만 차단, 소문자 -d(병합된 브랜치만 삭제)는 안전하므로 허용 -> 원본 대소문자로 검사
if grep -qE '(^|;|&&|\|)\s*git\s+branch\b' <<<"$lc" \
  && grep -qE -- '(^|\s)-[a-zA-Z]*D[a-zA-Z]*(\s|$)|--delete\s+.*--force|--force\s+.*--delete' <<<"$scan_command"; then
  block "git branch -D (강제 브랜치 삭제)"
fi

# 2. DB 파괴적 쿼리
if grep -qE '\bdrop\s+(table|database)\b' <<<"$lc"; then
  block "DROP TABLE/DATABASE"
fi

if grep -qE '\btruncate\b' <<<"$lc"; then
  block "TRUNCATE"
fi

if grep -qE '\bdelete\s+from\b' <<<"$lc" && ! grep -qE '\bwhere\b' <<<"$lc"; then
  block "WHERE 절 없는 DELETE FROM"
fi

# 3. 파일시스템 삭제 (rm -rf 계열)
if grep -qE '(^|;|&&|\|)\s*rm\s+' <<<"$lc" \
  && grep -qE -- '-[a-z]*r[a-z]*f[a-z]*\b|-[a-z]*f[a-z]*r[a-z]*\b' <<<"$lc"; then
  block "rm -rf (재귀 강제 삭제)"
fi
if grep -qE '(^|;|&&|\|)\s*rm\s+' <<<"$lc" \
  && grep -qE -- '(^|\s)--recursive(\s|$)' <<<"$lc" \
  && grep -qE -- '(^|\s)(-f|--force)(\s|$)' <<<"$lc"; then
  block "rm --recursive --force"
fi

exit 0
