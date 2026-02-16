# Korrektur Milestone 5

Hallo, hier die Korrektur zum fünften (und letzten) Meilenstein.

## startup.s

Sieht gut aus.

## library_functions.s

Die Verwendung einer Variable `buf` im bss Segment ist in Ordnung, schneller wäre allerdings zum Beispiel den Stack zu verwenden. Außerdem hat man mit globalen Variablen ein Problem bei Verwendung von Multithreading (Sollte man das implementieren wollen). Anstatt

```asm
movq $0, buf
leaq buf, %rsi
...
movq buf, %rax
```

wird entsprechend

```asm
pushq $0
movq %rsp, %rsi
...
popq %rax
```

verwendet.

## Makefile

Sieht gut aus.

## BackendX64.java

`FileUtil.exec` gibt den ExitCode als Rückgabewert zurück. Man sollte hier prüfen, ob dieser 0 ist, und sonst eine `InternalCompilerException` werfen.

## AssemblyGenerator.java

Sieht gut aus.

## Fazit

Gute Implementierung.
