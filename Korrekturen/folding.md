# Korrektur Konstantenfaltung

Hallo, hier die Korrektur zur Konstantenfaltung.

## E2Compiler.java

Sieht gut aus.

## ConstantVisitor.java

In `visit(final ArrayTypeName...)` muss man nicht für den `ArrayTypeName` `visitChild` aufrufen, da dort keine binären Ausdrücke auftreten können.

In den Zeilen 149, 153, 157 und 164 liegt duplizierter Code. Wenn man das ausserhalb des switch-Statements erledigt, fällt dieser weg.

## Fazit

Ich finde die Implementierung mit der `ConstantFoldingReturn` Klasse etwas komisch, da ich keinen wirklichen Mehrwert sehe. Es reicht in meinen Augen, wenn man immer lediglich `Expression` (oder Unterklassen) zurückgibt.

Unabhängig davon ist eure Implementierung gut.
