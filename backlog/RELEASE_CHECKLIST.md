# Release checklist

Tick each item before calling a build usable. CI passing is only the first step.

## Build
- [ ] CI run on `branchWork` is green, and the APK name matches `v0.<run number>`
- [ ] The Menu shows the same version as the APK name
- [ ] The SHA-256 file matches the APK

## Install
- [ ] APK installs on a real phone, alongside older versions (unique app ID)
- [ ] App starts with no network and no keys set

## Translation
- [ ] DE, EN, ZH (simplified and traditional) translate in each direction
- [ ] Offline model: works with the network off after download
- [ ] Each online step works with a valid key, and falls back when the key is wrong
- [ ] Long text is split and translated without a freeze

## Voice
- [ ] Text-to-speech speaks German, English and Mandarin
- [ ] Speech input works for each language

## Data
- [ ] History keeps the last 50 entries; delete and clear all work
- [ ] Favourites: create, rename, delete, export and import

## €0 rule
- [ ] No charge is possible from any enabled option (see D-3)
- [ ] No key is needed for the core experience
