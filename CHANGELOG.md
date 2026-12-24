# Changelog

## v0.57 (2026-12-23)

- History: Select mode with a checkbox per entry, to delete only the chosen entries; Clear all still removes everything.

## v0.56 (2026-12-23)

- Each version has its own app ID (for example com.example.mymandarin.v056), so several versions can be installed side by side. Data from one version does not carry over to another.

## v0.55 (2026-12-23)

- Category words: the top bar shows the parent category (for example Category / Health), and the dropdown switches between its categories.

## v0.54 (2026-12-23)

- Fruit categories show a faded fruit photo behind the category name in the list; the name stays readable.

## v0.53 (2026-12-23)

- Category words: the category name is a dropdown that lists the other categories in the same group (for example Fruit standard, More fruit, Exotic fruit).

## v0.52 (2026-12-23)

- Fruit words show one picture to the right of the text (not above or below).

## v0.51 (2026-12-23)

- Fruit words show two pictures side by side under the text (from the internet when available, otherwise the two bundled photos).

## v0.49 (2026-12-23)

- Fruit photos appear below the text (word and translation result), not above it.

## v0.48 (2026-12-23)

- Fruit photos keep their proportions (fit in a square, no cropping or stretching).

## v0.47 (2026-12-22)

- Fruit words fetch a larger photo from the internet when opened, and show it in the translation result too. The bundled photo is the fallback.

## v0.46 (2026-12-22)

- Fruit words show the bundled picture (one per fruit, from the Fruits-360 dataset) instead of loading photos from the internet.

## v0.44 (2026-12-22)

- Fruit words: when no photo is ticked, the second of the two photos is used by default.

## v0.43 (2026-12-22)

- Fruit words (Fruit standard, More fruit, Exotic fruit): two example photos per word, each with a checkbox. Tick one to use it for that word; the choice is saved.

## v0.41 (2026-12-22)

- Word photos: the card shows "Loading photo…" or "Photo could not be loaded" instead of a blank area when the picture itself does not come through.

## v0.40 (2026-12-22)

- Word photos: shows "Loading photo…" or "No photo found" under each word, and identifies the app to Wikimedia with a descriptive user-agent.
## v0.39 (2026-12-22)

- Word photos: the search adds the category (for example "apple fruit") so fruit, vegetables and animals find the right picture.

## v0.38 (2026-12-22)

- Category buttons: a photo from Wikimedia Commons for each category (fruit, vegetables, animals and so on).

## v0.37 (2026-12-22)

- Category words: a photo from Wikimedia Commons (searched by the English word) is shown above each word. Words without a found photo show no picture.
- Turkish pronunciation: every dotless ı is shown bold red (translate result, category words, history).
- Numbers category: the digit is shown above each German number word (zehn → 10, hundertelf → 111).

## v0.34 (2026-12-22)

- Category: grouped category buttons (Everyday, Health, Shopping, Food, Drinks, Fruit, Vegetables, Animals), counts, search, All/Pinned filter, pin with ☆/★, and a tap opens the category's words.

## v0.32 (2026-12-22)

- Pronunciation help restored to the mockup: tone marks, initials and finals with explanations, the zhōngguó example with Listen, and 12 more examples with Listen.

## v0.29 (2026-12-22)

Full UI rebuild from the HTML mockup (Jetpack Compose).

- Bottom bar with five tabs: Translate, Category, Favorites, History, Menu.
- Translate: language chips on a black block (selected chip dark green), input box that grows with the text, mic, clear and Submit in one row, dashed divider, result box below.
- Menu is the start page: title, map, theme chips, Pronunciation help, translation service settings (save asks for confirmation).
- Red confirmation pop-ups with Accept and Deny for save, delete, rename, remove, clear history and create list (create and rename take a name).
- Favorites: category dropdown, Create, Rename and Delete list in one row, entries open in Translate, remove an entry, Export and Import through the clipboard and share sheet.
- History: newest first, with date and time, translations, and Turkish and German pronunciations.
- Pronunciation help screen with 12 initial and final examples, each with Listen. Reached from the Aa and lips buttons.
- Category: search the built-in word list; tap a word to load it into Translate; Import word list screen kept.
- Colour rules: selectable items and buttons mint with black text; pressed or selected items dark green with yellow text.

Builds on GitHub Actions. Not yet tested on a device: check each screen before relying on it.
