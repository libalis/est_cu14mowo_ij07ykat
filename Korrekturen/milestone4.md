# Korrektur Milestone 4

Hallo, hier die Korrektur zum vierten Meilenstein.

## E2Compiler.java

Sieht gut aus.

## Symbol.java

Sieht gut aus.

## IRGenerator.java

Die vielen Aufrufe von `prolog` und `epilog` kann man sich sparen, da dort nichts passiert.

### visit(IfStatement...)

Die Variablen `True` und `False` sollte man besser umbenennen, da man sie leicht mit `true` und `false` verwechseln kann.

### visit(BinaryExpression...)

Zur Verbesserung der Übersicht könnte man diese Funktion in mehrere Unterfunktionen aufteilen, z.B.: für logische, arithmetische und Vergleichsoperatoren.

### visit(ArrayAccess...)

Sollte man die Aufrufe zu `prolog` und `epilog` beibehalten, will man zumindest den `epilog` immer am Ende aufrufen. Das ist in dieser Methode nicht der Fall.

## Fazit

Bis auf ein paar Kleinigkeiten ist die Abgabe gut. Weiter so.
