#!/bin/bash

# XXX add additional arguments that should be passed to the e2 compiler here
COMPILER_OPTIONS=

if [ $# -ne 3 ] ; then
  echo "USAGE: ./executeTest.sh <source program> <target file> <test number>"
  exit 1
fi

function print_error {
  local errorMessage="$1"
  local COLOR_RED="\033[0;31m"
  local COLOR_NONE="\033[0m"
  printf "${COLOR_RED}[!] ${errorMessage}${COLOR_NONE}\n"
}

sourceProgram=$(realpath "$1")
targetFile=$(realpath "$2")
testNumber="$3"

testDir="$(dirname "$sourceProgram")/$testNumber"
input="$testDir/input"
expectedOutput="$testDir/output"
actualOutput="$(dirname 0)/actual_output"
expectedExitCode="$(cat "$testDir/exitcode")"

# check that the source program exists
if [ ! -f "$sourceProgram" ] ; then
  echo "[!] source program '$sourceProgram' does not exist"
  exit 1
fi

# check that the directory containing the test files exists
if [ ! -d "$testDir" ] ; then
  echo "[!] test directory '$testDir' does not exist"
  exit 1
fi

# compile the program
$(dirname $0)/../../e2c "$sourceProgram" -o "$targetFile" $COMPILER_OPTIONS 2>&1 || \
{
  print_error "compilation failed"
  exit 1
}

# run the program
eval $targetFile < "$input" 2>&1 > "$actualOutput"
#echo "TEST" >> "$actualOutput"

# check the exit code
actualExitCode="$?"
[ "$actualExitCode" -eq "$expectedExitCode" ] || \
{
  print_error "wrong exit code (expected $expectedExitCode, but was $actualExitCode)"
  exit 1
}

# compare the output of the program with the expected output
diff --strip-trailing-cr -u "$expectedOutput" "$actualOutput" || \
{
  print_error "wrong program output"
  exit 1
}
