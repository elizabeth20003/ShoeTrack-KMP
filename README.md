# ShoeTrack

**A layaway ledger for small shoe stores, built with Kotlin Multiplatform.**

In many Colombian shoe stores, a *separado* (layaway) lives in a paper notebook: the customer, the shoes, the price and a line for every payment, crossed out once the pair is paid for. ShoeTrack replaces that notebook without asking the store to change how it works. Photograph a notebook page and the app fills the form for you; from then on it tracks the balance, warns you when a customer is late, and keeps every phone of the store in sync, with no server and no internet.

Built for the [KotlinConf 2027 Kotlin Multiplatform Contest](https://kotlinconf.com/contest-rules/). Android, iOS and desktop share one Kotlin codebase, including the UI.

## Demo video

A short walkthrough (about 80 seconds, English narration and music):

**[Watch the demo on YouTube](https://youtu.be/cvCU_rfEB_4)**

https://github.com/user-attachments/assets/e5ffd6a4-cb2b-4b24-9eab-5a031265f1c2



It shows the home screen, scanning a notebook page, creating a layaway, registering a payment, the WhatsApp reminder and pairing two devices. All names and numbers in it are made up.

## Problem context and data references

ShoeTrack digitizes the traditional layaway notebook (*sistema de apartados*) used by micro and small retailers across Latin America.

- **SMEs are about 99.5% of enterprises in Latin America:** [OECD, SME Policy Index: Latin America and the Caribbean 2024](https://www.oecd.org/en/publications/sme-policy-index-latin-america-and-the-caribbean-2024_ba028c1d-en/full-report/component-5.html)
- **Colombian footwear and leather goods sector:** [StyleInsumos, Cifras de la industria del calzado y marroquinería en Colombia](https://styleinsumos.com/actualidad/cifras-de-la-industria-del-calzado-y-marroquineria-en-colombia/) and [El Colombiano, Industria del calzado en Colombia](https://www.elcolombiano.com/negocios/industria-del-calzado-en-colombia-requiere-mano-de-obra-MG26571195)
- **Entrepreneurs aged 18 to 64:** [Global Entrepreneurship Monitor, Colombia country profile](https://www.gemconsortium.org/country-profile/52)

## Why I built this

I worked for more than four years in a shoe store that paid for my degree, and I watched layaways written in a paper notebook, the way many small informal businesses in Latin America still do. Their owners are often not comfortable with technology, so ShoeTrack is deliberately minimal and starts from the notebook they already have. It is my way of saying thank you to that job.

## Features

- **Layaways and payments.** Register a layaway with an initial payment, add payments, and see the balance and a progress bar per customer. A layaway is marked *paid* when the balance reaches zero.
- **Overdue tracking.** A layaway with no payment for 30 days is flagged as overdue, and the phone shows a local notification.
- **Scan the paper notebook.** Take a photo of a notebook line and the form is pre-filled: customer, shoes, price and what was already paid. The reader understands the notebook's own conventions (crossed-out lines are paid, the date at the start of a line is the last payment, `T37` is a shoe size, not a price). Text recognition runs on the device: ML Kit on Android and Apple Vision on iOS. An optional cloud reader is described [below](#optional-cloud-reading).
- **Offline sync between devices.** Phones and computers of the same store sync directly over Wi-Fi. There is no backend and no account. Changes made on two devices at the same time converge to the same result.
- **WhatsApp reminders.** From a layaway, one tap opens WhatsApp with a ready message for that customer: first name, the shoes and the remaining balance, with a firmer wording when the layaway is overdue. It uses a plain `wa.me` link, so it needs no WhatsApp API, no account and no server.
- **Search and filters** by customer or shoes, and by *active*, *overdue* or *paid*.
- **English and Spanish.**

## Shared code

| Where | Lines of code | Share |
| --- | ---: | ---: |
| Shared (`commonMain` + SQL schema) | 5,634 | **87%** |
| Android (`androidMain`, `androidApp`) | 369 | 6% |
| iOS (`iosMain`, Swift entry point) | 367 | 6% |
| Desktop (`jvmMain`, `desktopApp`) | 101 | 2% |

Counted without blank lines and without tests. The domain, the database, the sync engine, the notebook parser, the QR code generator and the whole Compose UI are shared. Platform code is limited to what only the platform can do: the camera and photo picker, text recognition, notifications, the QR scanner and the database driver, all behind `expect`/`actual`.

## Architecture

Clean Architecture with MVVM, in a single `shared` module:

```
shared/src/commonMain/kotlin/com/shoetrack
├── domain/         models, repository and service interfaces, use cases,
│                   notebook parser, sync merge rules (pure Kotlin)
├── data/           SQLDelight repositories, LAN sync engine (Ktor sockets),
│                   cloud notebook reader
├── presentation/   Compose screens and ViewModels
└── di/             Koin modules
```

Dependencies point inwards: `presentation` and `data` know `domain`, and `domain` knows neither. ViewModels expose `StateFlow` state and receive events from the screen. Long-lived objects (database, HTTP client, sync engine) are Koin singletons; use cases and ViewModels are factories.

### Built with

| Area | Tools |
| --- | --- |
| Language and UI | Kotlin 2.4 · Compose Multiplatform 1.12 · Material 3 · Compose resources (strings in English and Spanish) |
| Architecture | Clean Architecture · MVVM · `StateFlow` · Koin 4 for dependency injection |
| Data | SQLDelight 2.4 (SQLite on Android, iOS and desktop) · kotlinx.serialization · kotlinx-datetime |
| Async and networking | Coroutines and Flow · Ktor client (cloud reader) · Ktor sockets (LAN sync over UDP and TCP) |
| Platform integrations | ML Kit text recognition and Google code scanner (Android) · Apple Vision and AVFoundation (iOS) · WorkManager and local notifications |
| Quality | kotlin.test with hand-written fakes · ZXing (QR checks in tests) · ktlint |
| Build | Gradle 9.5 · Android Gradle Plugin 9.1 · Xcode for the iOS app |

## Getting started

You need a JDK 17 or newer. The Gradle wrapper downloads everything else.

### Android

Open the `ShoeTrack` folder in Android Studio and run the `androidApp` configuration on a device or emulator (Android 7.0 / API 24 or newer). From the command line:

```
cd ShoeTrack
./gradlew :androidApp:installDebug
```

### Desktop

```
cd ShoeTrack
./gradlew :desktopApp:run
```

The desktop app has no camera or text recognition, so photos are chosen from files and notebook scanning is not available. It can still sync with the phones.

### iOS

iOS needs a Mac with Xcode. The step-by-step guide, including running on a real iPhone and the limits of a free Apple ID, is in **[IOS_SETUP.md](IOS_SETUP.md)**.

## Syncing two devices

Devices must be on the same Wi-Fi network. On the home screen, tap the sync indicator (top right):

1. One device shows its **QR code**.
2. The other taps **Scan the other device's QR** and points the camera at it. On desktop, which has no camera, paste the code shown under the QR into the field instead.
3. Both devices now exchange their layaways, payments, customers and photos, and keep syncing every few seconds while the app is open.

Android and desktop can also find each other automatically with a UDP broadcast. iOS does not allow that without a restricted Apple entitlement, which is why the QR code exists: it carries the address of the device so no discovery is needed.

Sync has no authentication, so use a network you trust.

## Optional cloud reading

On-device text recognition struggles with handwriting. The scan screen can optionally send the photo to Claude to read it much more accurately. It is **off by default**: the app works fully without it.

- To enable it, paste your own Anthropic API key on the scan screen. The option is tucked behind an "AI reading" link on the scan screen. The key is stored in the app's local database, unencrypted, and is never sent anywhere except to Anthropic.
- When it is enabled, **the notebook photo leaves the device** and is sent to Anthropic. The app says so next to the key field.
- If the request fails or there is no key, the on-device reader is used.

## Tests and code style

```
cd ShoeTrack
./gradlew :shared:jvmTest      # unit tests (domain, parser, sync, view models)
./gradlew ktlintCheck          # code style
./gradlew ktlintFormat         # fixes most style problems
```

Tests use hand-written fakes for repositories and the sync engine instead of a mocking library, which keeps them working on every target. The QR generator is checked against a real decoder (ZXing) in the JVM tests.

## Known limitations

- Phone numbers follow the Colombian mobile format (ten digits starting with 3), and an empty number is allowed.
- Two devices registering a payment on the same layaway at the same moment can leave a negative balance. Both payments are kept, so nothing is lost, but the total can exceed the price.
- WhatsApp reminders open the customer's chat with the message filled in; the store owner still presses send. Numbers get the Colombian `+57` prefix.
- Notifications are local and only exist on Android and iOS.
- A free Apple ID installs the iOS app for 7 days. See [IOS_SETUP.md](IOS_SETUP.md).

## Privacy

ShoeTrack has no backend, no analytics and no account. Data stays in the device's own database and only travels to another device of the store when you pair it. The only network request to a third party is the optional cloud reading, which is off unless you add a key. The repository, screenshots and video contain no real customer data and no API keys.

## License

[MIT](LICENSE). The bundled fonts are under the SIL Open Font License; see `ShoeTrack/LICENSES`.
