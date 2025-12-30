# Korrektur Milestone 3

Hallo, hier ist die Korrektur zum dritten Meilenstein (Projektübung 4).
 
## b) TypeAnalyse

Ihr müsst bei der main Funktion noch prüfen ob sie einen `int` und nicht einen `real` zurück gibt (Aktuell klappen die Testfälle weil ihr noch ein anderes Problem habt :D).

Eure `visit(Block)` Methode gibt den Typ von Return Anweisungen nach oben zurück und in `visit(FunctionDeclaration)` prüft ihr dann ob der richtige Typ vorliegt. Das ist leider falsch, da ihr ggf. bei return Statements einen cast einfügen müsst (was ihr nicht immer richtig macht). Wenn ihr die gesammte Typ Prüfung der Return Statements in `visit(ReturnStatement)` macht, könnt ihr euch sogar die gesamte `visit(Block)` Methode sparen. Ich hab bei milestone3 noch einen extra Test bei euch hinzugefügt der das Problem zeigt ^^

## c) TypeAnalyse aufrufen

Sieht gut aus.
   
## d) Dot Ausgabe

Sieht gut aus.
  
## Fazit

Ihr habt bei der Typprüfung von `return` Statements noch Probleme, bitte behebt diese noch. Ansonsten sieht alles gut aus!
