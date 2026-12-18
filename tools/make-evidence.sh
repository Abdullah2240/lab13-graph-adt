#!/bin/zsh
# Rebuilds the Lab 13 evidence: runs the final tests and the demo for real, saves each
# transcript (command line, output, exit code) and draws it as a terminal-window image.
# The red run (evidence/transcripts/red-junit.txt) was saved once, on the stub classes,
# and is only re-rendered here, never re-made.
set -u
project="$(cd "$(dirname "$0")/.." && pwd)"
kit="$project/../../mac-tools"
JAVA="${JAVA_HOME:-/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home}/bin/java"
tr="$project/evidence/transcripts"; shots="$project/evidence/screenshots"
mkdir -p "$tr" "$shots"
cd "$project"
prompt='Lab13/ps2 %'
render() { python3 "$kit/render_terminal.py" "$tr/$1.txt" "$shots/$1.png" "$2" "${3:-1}" && echo "rendered $1"; }

# split_run <transcript> <second-class-name> <out1> <out2> <command lines...>
# Splits a JUnit tree at the second test class so each half fits a page in one column.
split_run() {
  local src="$1" second="$2" out1="$3" out2="$4"; shift 4
  local tree="$(sed -n '1,/^$/p' "$src" | sed '$d' | sed -e 's/ not implemented$//' \
    -e 's/ Unexpected exception, expected<java.lang.IllegalArgumentException> but was<java.lang.RuntimeException>$/ (RuntimeException, not IAE)/')"
  { for line in "$@"; do print -r -- "$line"; done
    print -r -- "$tree" | awk -v c="$second" 'index($0, "-- " c " [") { exit } { print }'
    print; print '(continued in the next figure)'; } > "$tr/$out1.txt"
  { print '(continued from the previous figure)'
    print -r -- "$tree" | awk -v c="$second" 'index($0, "-- " c " [") { on = 1 } on { print }'
    print; sed -n '/^Test run finished/,$p' "$src"; } > "$tr/$out2.txt"
}

# C: final JUnit run of the whole graph package (compiles into build/classes)
"$kit/run-tests.sh" . graph evidence/transcripts/green-junit.txt > /dev/null; code=$?
split_run "$tr/green-junit.txt" ConcreteEdgesGraphTest C1-green C2-green \
  "$prompt ../../mac-tools/run-tests.sh . graph"
{ print "[exit code $code]"; } >> "$tr/C2-green.txt"
render C1-green 'Final JUnit run (1 of 2): GraphStaticTest and ConcreteVerticesGraphTest'
render C2-green 'Final JUnit run (2 of 2): ConcreteEdgesGraphTest and summary'

# A: demo on both implementations
out=$("$JAVA" -ea -cp build/classes graph.GraphDemo 2>&1); code=$?
{ print -r -- "$prompt java -ea -cp build/classes graph.GraphDemo"; print -r -- "$out"; print; print "[exit code $code]"; } > "$tr/A-demo.txt"
render A-demo 'GraphDemo: the same operations on both implementations'

# B: red run on the stubs: test tree and summary, stack traces left out
split_run "$tr/red-junit.txt" ConcreteVerticesGraphTest B1-red B2-red \
  "$prompt ../../mac-tools/run-tests.sh . \\" \
  "      graph.ConcreteEdgesGraphTest,graph.ConcreteVerticesGraphTest" \
  "(Edge, Vertex and both graphs still stubs that throw \"not implemented\";" \
  " failure stack traces left out)"
render B1-red 'JUnit run on the stubs (1 of 2): ConcreteEdgesGraphTest'
render B2-red 'JUnit run on the stubs (2 of 2): ConcreteVerticesGraphTest and summary'

# D: git history and the GitHub remote
{
  print -r -- "$prompt git log --oneline --reverse"; git log --oneline --reverse
  print; print -r -- "$prompt git remote -v"; git remote -v
  print; print -r -- "$prompt git ls-remote --heads origin"; git ls-remote --heads origin
} > "$tr/D-git.txt" 2>&1
render D-git 'Git history of the lab13-graph-adt repository'
