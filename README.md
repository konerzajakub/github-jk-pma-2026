# PMA 2026

## 1. cvičení (24. 9. 2026)

- Úkol 001: založení repozitáře
- Úkol 002: příprava Android Studia a první aplikace [MyApp001](MyApp001), hádání čísla od 1 do 100

## 2. cvičení (1. 10. 2026)

- Úkol 003: Hoď kostkou ve dvou verzích
  - Aplikace 1: [MyApp003Xml](MyApp003Xml), XML layout + `findViewById`
  - Aplikace 2: [MyApp003Compose](MyApp003Compose), Jetpack Compose
  - Vylepšení v obou verzích: počítadlo hodů a historie posledních 5 hodů
  - Porovnání: v XML kostku přepisuju přímo v kódu (`tvDice.text = ...`), v Compose měním jen stav `dice` a obrazovka se překreslí sama. Podrobněji v README obou složek.

## 3. cvičení (8. 10. 2026)

- Úkol 004: objednávka Pokémona Tatsugiri [MyApp004Objednavka](MyApp004Objednavka), XML layout + View Binding
  - Výběr formy (Curly, Droopy, Stretchy) mění obrázek, checkboxy přidávají doplňky, tlačítko Objednat vypíše souhrn
  - Lokalizace: angličtina jako výchozí jazyk, čeština a němčina
  - Vylepšení: výpočet ceny, základní cena + příplatek za formu + příplatky za doplňky, celková cena v souhrnu ([screenshot](MyApp004Objednavka/screenshots/screenshot-price-en.png))

## 4. cvičení (15. 10. 2026)

- Úkol 005: objednávka V2 se dvěma obrazovkami [MyApp005ObjednavkaV2](MyApp005ObjednavkaV2)
  - Cena se přepočítá při každé změně, tlačítko Objednat pošle výběr přes Intent na obrazovku se souhrnem a obchodními podmínkami

## 5. cvičení (22. 10. 2026)

- Úkol 007: fragmenty
  - Aplikace 1: [MyApp007aFragments](MyApp007aFragments), dvě tlačítka přepínají dva prázdné fragmenty
  - Aplikace 2: [MyApp007bFragmentsExample1](MyApp007bFragmentsExample1), průvodce Pokémonem Tatsugiri se třemi fragmenty (galerie, info, kvíz)

## 6. cvičení (5. 11. 2026)

- Úkol 008: ukládání dat, aplikace Hráčský profil ve dvou verzích
  - [MyApp008aSharedPref](MyApp008aSharedPref): ukládání přes SharedPreferences s `Thread.sleep(3000)`, aplikace se na 3 s zasekne, výsledek ukáže Toast
  - [MyApp008bDataStore](MyApp008bDataStore): ukládání přes DataStore s `delay(3000)`, aplikace dál reaguje, výsledek ukáže Snackbar s tlačítkem Zpět
  - Navíc: kostka v nastavení, která s ukládáním nesouvisí. Ve verzi B jde házet i během ukládání

## 7. cvičení (12. 11. 2026)

- Úkol 009: poznámkovník s databází Room [MyApp009aMyNoteHub](MyApp009aMyNoteHub)
  - Přidání, zobrazení, editace a mazání poznámek (CRUD), mazání se potvrzuje dialogem
  - Kategorie a datum vytvoření, přidané migrací databáze z verze 1 na 2
  - Hledání v názvu a obsahu poznámek

## 8. cvičení (26. 11. 2026)

- Úkol 010: sdílený seznam úkolů s cloudovou databází Firestore [MyApp010aSharedTaskList](MyApp010aSharedTaskList)
  - Přidání, odškrtnutí a smazání úkolu, seznam se mezi zařízeními synchronizuje v reálném čase
  - Soubor `google-services.json` v repozitáři není, pro spuštění je potřeba vlastní Firebase projekt
  - Navíc: priorita úkolu a notifikace. Při přidání se vybere nízká, střední nebo vysoká priorita, v seznamu je vidět barevně, a po dokončení úkolu přijde notifikace.

## 9. cvičení (3. 12. 2026)

- Úkol 011: načtení obrázku z galerie [MyApp011aImageToApp](MyApp011aImageToApp)
  - Tlačítko otevře systémový výběr obrázku a vybraný obrázek se zobrazí
  - Navíc: otočení obrázku o 90 stupňů a přepínání černobílého filtru
- Úkol 012: hra Uhádni číslo [MyApp012aRandomApp](MyApp012aRandomApp)
  - Náhodné číslo 1 až 10, po tipu Toast Správně nebo Vedle s nápovědou větší/menší
  - Po výhře se vygeneruje nové číslo a pokusy se vynulují
  - Navíc: počet pokusů na obrazovce a tlačítko Nová hra
- Úkol 013: navigace mezi obrazovkami [MyApp013aNavigationDemo](MyApp013aNavigationDemo)
  - Čtyři obrazovky Domů, Profil, Nastavení a O aplikaci přes Navigation Component
  - Přepínání spodní lištou i vysouvacím bočním menu, název obrazovky je v horní liště
  - Navíc: na profilu se zadá jméno a pošle se na obrazovku s pozdravem, zpět se jde šipkou
- Úkol 014: vánoční aplikace Odšupinatění kapra [MyApp014aChristmasApp](MyApp014aChristmasApp)
  - Šupiny se prstem stahují z kapra, odtažená šupina odletí a po poslední se ukáže čas
  - Šupiny jsou na kaprovi rozmístěné náhodně, každá hra je jiná, je to i vlastní aplikace s náhodností k úkolu 012
  - Menu, hra, výsledek a O aplikaci přes Navigation Component, nejlepší čas a počet kaprů se ukládají v DataStore

## 10. cvičení (10. 12. 2026)

- Úkol 015: rychlé akce s implicitními intenty a dialogy [MyApp015aIntentsDialog](MyApp015aIntentsDialog)
  - Otevření webu až po potvrzení v dialogu, výběr kontaktu ze seznamu otevře číselník s číslem
  - Sdílení napsaného textu, při prázdném poli se ukáže upozornění s tlačítkem OK
  - Navíc: tlačítko pro zobrazení místa na mapě a pro e-mail s vyplněným předmětem
- Úkol 016: generátor programátorských vtipů z REST API [MyApp016aRestApi](MyApp016aRestApi)
  - Vtip se stahuje z JokeAPI přes Retrofit a Gson v korutině na pozadí, během stahování se točí kolečko
  - Bez internetu se ukáže chybová hláška místo vtipu
  - Navíc: tlačítko pro sdílení vtipu a seznam pěti posledních vtipů

## Semestrální projekt

- [PokeWander](PokeWander): hra, ve které se hráč toulá, chytá Pokémony a sbírá Pokébally
  - Data o Pokémonech z PokéAPI, chycení Pokémoni a Pokébally v databázi Room
