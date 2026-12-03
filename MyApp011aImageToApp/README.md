# ImageToApp

Aplikace načte obrázek z galerie a zobrazí ho v `ImageView`. Výběr obstará systém přes Activity Result API (`ActivityResultContracts.GetContent()`), aplikace proto nepotřebuje žádná oprávnění.

Rozšíření:

- **Otočit**: otočí obrázek o 90 stupňů
- **Černobílý / Barevný**: přepíná černobílý filtr (`ColorMatrix` se sytostí 0)

Bez vybraného obrázku obě tlačítka jen ukážou Toast. Aplikace je v angličtině a češtině.

![Vybraný obrázek](screenshots/screenshot-image.png) ![Otočený a černobílý](screenshots/screenshot-rotate-bw.png)
