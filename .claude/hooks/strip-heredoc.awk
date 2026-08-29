BEGIN { in_heredoc = 0; delim = "" }
{
  line = $0
  if (in_heredoc) {
    test = line
    gsub(/^\t+/, "", test)
    if (test == delim) {
      in_heredoc = 0
      delim = ""
    }
    next
  }
  if (match(line, /<<-?[ \t]*["']?[A-Za-z_][A-Za-z0-9_]*["']?/)) {
    seg = substr(line, RSTART, RLENGTH)
    gsub(/<<-?[ \t]*/, "", seg)
    gsub(/["']/, "", seg)
    delim = seg
    in_heredoc = 1
  }
  print line
}
