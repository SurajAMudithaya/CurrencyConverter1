# CurrencyX – Android Currency Converter

A Kotlin + Jetpack Compose starter app using Room, Retrofit, Frankfurter API, WorkManager and conversion history.

## Open in Android Studio
1. Extract the ZIP.
2. Android Studio → Open → select the `CurrencyConverter` folder.
3. Use JDK 17 when prompted and allow Gradle sync.
4. Run on an emulator/device with internet access for the first currency/rate download.

## Included
- Room database: currencies, exchange rates, conversion history.
- Frankfurter API: currency list and latest reference rates.
- Manual refresh and 12-hour WorkManager refresh.
- Cached rates remain on-device and can be used offline.
- Searchable currency picker, conversion, swap and history screen.
- Jetpack Compose dark UI.

## Important API behavior
Frankfurter is a free reference-rate API and does not require an API key. It is not a real-time tick feed; its published rates update according to the upstream data source. The app refreshes on demand and periodically, but cannot force the upstream source to publish a new rate.

## Current chart scope
The Rates tab is a placeholder for chart integration. Conversion history stores rate snapshots, but this starter ZIP does not yet render a plotted chart or fetch a date-range series. Add MPAndroidChart or a Compose Canvas chart and call the `historical()` endpoint in `FrankfurterApi.kt` to complete that screen.

## Notes
- The starter project uses package `com.example.currencyconverter`.
- For a production app, add robust connectivity detection, retry/backoff, tests, currency symbols/flags, localization, and schema migrations.
- WorkManager periodic jobs are inexact and Android enforces a minimum periodic interval; this project schedules refreshes every 12 hours.
