CustomItems — Paper 1.21.11

To jest projekt źródłowy pluginu, a nie gotowy plik .jar.

Funkcje:
- /crafting otwiera GUI.
- Pała denisa: miecz netherytowy, Ostrość VI, Regeneracja I podczas trzymania,
  oślepienie trafionego celu na 5 sekund, cooldown 30 sekund na gracza.
- Receptura Pały: 1 blok netherytu + 8 bloków złota.
- Ukraiński karabin: łuk, Moc VI, Płomień I, Nieskończoność I.
- Receptura łuku: łuk z Mocą V + 4 bloki diamentu + 4 pałki Blaze.
- Po craftingu wszyscy online widzą tytuł przez około 5 sekund.

Budowanie JAR:
1. Utwórz repozytorium na GitHub.
2. Wypakuj folder CustomItems z tego ZIP-a i wgraj jego zawartość do repozytorium.
3. Otwórz zakładkę Actions w repozytorium.
4. Uruchom workflow „Build CustomItems” (Run workflow), albo zrób commit na branch main.
5. Po zakończeniu otwórz wykonany workflow i pobierz artifact „CustomItems-1.0.0”.
6. W ZIP-ie artifactu będzie CustomItems-1.0.0.jar.
7. Zatrzymaj serwer, wgraj JAR do folderu /plugins i uruchom serwer.

Wymagania: Paper 1.21.11 i Java 21.

Uwaga:
- W tym środowisku nie mam dostępu do repozytorium Maven Paper, więc nie mogę dołączyć zweryfikowanego, skompilowanego JAR-a.
- Projekt używa standardowych tekstur Minecraft. Dekoracje miecza i flaga na łuku wymagają osobnego resource packa.
- Nie testowano na żywym serwerze. Po uruchomieniu sprawdź Console pod kątem błędów.
