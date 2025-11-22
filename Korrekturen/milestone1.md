# Korrektur Milestone 1

Hallo, hier die Korrektur zum ersten Meilenstein.

## E2Compiler.java

Sieht gut aus.

## E2.g4

Sieht gut aus.

## BaseASTVisitor.java

Sieht gut aus.

## ArrayAccess.java

In `getChildren` erstellt ihr eine `ArrayList` mit initialer Größe `2`, wobei dann mindestens `2` Elemente hinzugefügt werden, gegebenenfalls auch mehr (da `addAll` verwendet wird). Die initiale Größe wollt ihr hier vermutlich geschickter wählen.

## WhileStatement.java

In `getChildren` wollt ihr vermutlich eine `ArrayList` mit initialer Größe `2` erstellen.

## DotGenerator.java

Hier habt ihr viel duplizierten Code, welchen man in eine Methode auslagern könnte. Noch besser: Die abstrakte Klasse `BaseASTVisitor` definiert die Methoden `prolog` und `afterChild`. In `prolog` könnte man den jeweiligen Knoten im Graphen erstellen, sowie in der Methode `afterChild` die entsprechenden Kanten.

## Fazit

Gute Implementierung. Den `DotGenerator` könnte man noch etwas vereinfachen.
