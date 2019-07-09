```
+--------------------------------------------------------------------------------------------------+
|                                              ____                                                |
|                                         ___ |___ \   ___                                         |
|                                        / _ \  __) | / __|                                        |
|                                       |  __/ / __/ | (__                                         |
|                                        \___||_____| \___|                                        |
|                                                                                                  |
|                           Compiler for the e2 mini programming language                          |
+--------------------------------------------------------------------------------------------------+
```


Team members
============

| **Full name**                   | **E-Mail address**                     | **Matriculation No.** |
| ------------------------------- | -------------------------------------- | --------------------- |
| *TODO*                          | *TODO*                                 | *TODO*                |
| *TODO*                          | *TODO*                                 | *TODO*                |



Building the compiler
=====================

Type `./gradlew build` to build the compiler. During the first build all dependencies are fetched
automatically from the internet (including the suitable version of the Gradle build tool). All
further builds do not require an internet connection.

The `build` task only builds the main classes (excluding tests).

Make sure that the message `BUILD SUCCESSFUL` appears at the end of the build.

*Important*: After a change to an interface, make sure that all test classes still compile, for
example by executing the `compileAll` task.



Testing the compiler
====================

The e2c project contains multiple test suites, one for each compilation step. To run a specific test
suite type `./gradlew <test suite>`, where `<test suite>` is one of the following:

- `milestone1`:  test cases for milestone 1 (syntax analysis, AST construction)
- `testFolding`: test cases for the constant folding pass
- `milestone2`:  test cases for milestone 2 (name analysis)
- `milestone3`:  test cases for milestone 3 (type analysis)
- `milestone4`:  test cases for milestone 4 (translation to IR code)
- `milestone5`:  test cases for milestone 5 (translation to target code)

There are the following additional test suites for UE2:

- `testControlFlowGraph`: tests the construction of the control flow graph
- `testDominanceAnalysis`: tests the construction of the dominator tree and the computation of the
  dominance frontiers
- `testLoopAnalysis`: tests the detection of natural loops
- `testLiveVariables`: tests the live variable analysis
- `testAvailableExpressions`: tests the available expression analysis
- `testSSA`: tests the transformation to and from SSA form
- `milestone1_UE2`: test cases for milestone 1 in UE2 (CFG construction, dominance analysis, loop
  analysis)
- `milestone2_UE2`: test cases for milestone 2 in UE2 (live variable analysis, available expression
  analysis)
- `milestone3_UE2`: test cases for milestone 3 in UE2 (transformation to and from SSA form)

Additionally, you can use the following Gradle tasks to run several test programs with different
levels of optimizations:

- `testOptimizations`: executes all test cases with optimizations turned *on* (runs the e2 compiler
  with the command line option `-O`)
- `testPrograms`: executes all test cases with optimizations turned *off*; you can explicitly
  specify the list of optimization passes that should be executed (e.g.,
  `./gradlew testPrograms -Passes=remove-garbage,const-fold`)

Note that some of the test suites may take some time to finish.

Type `./gradlew testAll` to run all test suites.

If all test cases of a test suite pass, the message `SUCCESS` appears.



CheckStyle (optional, but highly recommended)
=============================================

We use CheckStyle to perform some basic style checks (correct indentation, import order, ...).
CheckStyle is disabled by default and you are not required to pass the style checks. We do, however,
highly encourage you to do so... ;)

Type `./gradlew checkMain` to check the main classes. Use `./gradlew checkAll` to check all classes
(including test classes).

The CheckStyle rules are defined in the file `checkstyle/style.xml`. Feel free to update the rules
to your liking.



Using the compiler
==================

Type `./e2c` to run the compiler. If no further arguments are provided, the list of available
command line options is printed.

There is also an "assembler" that translates human-readable IR code to code in the target language.
This may be useful to test the code generation phase for specific IR instructions. Type `./e2as` to
run the assembler. If no further arguments are provided, the list of available command line options
is printed.



Vim syntax highlighting
=======================

There are basic vim syntax highlighting files for e2 and e2 IR that should make the work slightly
more comfortable. To use them, just copy them to the appropriate folders:

```
cp misc/vim/syntax/*.vim ~/.vim/syntax
cp misc/vim/ftdetect/*.vim ~/.vim/ftdetect
```

The next time you open a *.e2 or *.ir file with vim you should see a highlighted output (if vim's
syntax highlighting option is switched on).




```
                                  |"|                                  
                                 _|_|_          ...          ,,,,,     
                                 (o o)         (- o)        /(o o)\    
-----------------------------ooO--(_)--Ooo-ooO--(_)--Ooo-ooO--(_)--Ooo------------------------------
```
