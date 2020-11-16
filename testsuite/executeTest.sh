#!/bin/bash

# XXX add additional arguments that should be passed to the e2 compiler here
COMPILER_OPTIONS=

if [ $# -lt 3 ] ; then
  echo "USAGE: ./executeTest.sh <source program> <target file> <test number>"
  exit 1
fi

function print_error {
  local errorMessage="$1"
  local COLOR_RED="\033[0;31m"
  local COLOR_NONE="\033[0m"
  printf "${COLOR_RED}[!] ${errorMessage}${COLOR_NONE}\n"
}

rootDirectory=$(dirname "$0")
sourceProgram=$(realpath "$1")
targetFile=$(realpath "$2")
testNumber="$3"

shift 3
options="$*"

testDir="$(dirname "$sourceProgram")/$testNumber"
input="$testDir/input"
expectedOutput="$testDir/output"
actualOutput="$testDir/actual_output"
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

# check if we should use e2c to compile '.e2' files or e2as to compile '.ir' files.
if [[ "$sourceProgram" == *.e2 ]] ; then
  compileScript="e2c"
elif [[ "$sourceProgram" == *.ir ]] ; then
  compileScript="e2as"
else
  print_error "$sourceProgram: unknown file ending, only '.e2' and '.ir' are supported"
  exit 1
fi

# compile the program
"$rootDirectory/../$compileScript" "$sourceProgram" -o "$targetFile" $options $COMPILER_OPTIONS 2>&1 || \
{
  print_error "compilation failed"
  exit 1
}

expectedOutputSize=$(stat -c%s "$expectedOutput")
# run the program and only read and write the expected numbers of bytes (+ some safety margin);
# otherwise, an endless loop could producde huge files
timeout 10 "$targetFile" < "$input" 2>&1 | head -c $(($expectedOutputSize+100)) > "$actualOutput"

# check the exit code
actualExitCode="${PIPESTATUS[0]}" # get returnvalue of $targetfile execution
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
