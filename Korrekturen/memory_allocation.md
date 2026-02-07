# Korrektur Projektübung 6 

Hallo, hier ist die Korrektur zur Projektübung 6.
 
Eure Array's liegen warscheinlich "falschrum" auf dem Stack,
wenn ihr das überall beachtet (was ihr anscheinend macht)
sollte das zu keinen Problemen führen,
es könnte euch aber ggf. später verwirren wenn ihr es mit anderen
Assembly Programmen vergleicht.

Eure Parameter sind auf dem Stack der aufgerufenen Funktion,
falls ihr näher an die System V ABI wollt könnt ihr (optional) versuchen sie auf den
Stack der aufrufenden Funktion zu legen.

## Fazit

Sieht alles gut aus.

## Alles auf dem Stack Disclaimer

Wie ihr warscheinlich selbst wisst,
wird eure Stack basierte Lösung sehr langsam sein.

Falls ihr versuchen wollt etwas schnelleren Code zu produzieren könnt ihr
(rein optional) versuchen die Parameter wie in der System V ABI
zu übergeben.
Und wenn ihr sehr über motiviert seid könnt natürlich versuchen auch für Variablen Register zu nutzen ^^

Macht dies aber am besten erst nachdem alles andere funktioniert
(vorallem die Code Generierung)
da diese mit nicht Stack basierten Lösungen etwas nochmal mehr Probleme geben kann
und schwerer debugbar sein kann.
