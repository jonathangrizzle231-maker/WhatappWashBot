# WashBot Personal 0.5 — WhatsApp Edition

## Use on your Samsung Galaxy A15
1. Save `WashBot-Personal-WhatsApp.html` to the phone's Downloads folder.
2. Open the file using Chrome, as with v0.4. No installation or server is required.
3. Tap Home > Load sample contacts, then Send > Preview campaign. Choose FL and Orlando for the two eligible sample contacts. Check the approval box and run the simulation. It is local only.
4. People > Import Excel or CSV contacts. Pick a worksheet and map its columns. Do not use bought, scraped, or generated real numbers.
5. For testing the real-chat workflow, use only your own number (not a fictional number) as an imported contact. Confirm ownership and WhatsApp-specific promotional consent, and include your state and city.
6. Send > Prepare one WhatsApp chat: choose the state, city, individual customer and draft. Preview, check the opt-out status in WhatsApp itself, then open the chat. You must explicitly press Send in WhatsApp. The app cannot verify actual sending/delivery.
7. If a customer says STOP or otherwise opts out, immediately go to People, find that number, tap Mark unsubscribed. Do not wait for a future import or campaign. The suppression list remains after the normal reset; use your existing suppression records before importing contacts in this new HTML file.

## Excel format
Use row 1 as headers. Suggested headers:
`Name,Phone,State,City,Verified,Consent,ConsentSource,ConsentWording`.
Use a two-letter US state code; store telephone numbers as Excel Text. A yes/no verification flag is distinct from consent. Include original, exact WhatsApp promotional consent wording and evidence source, with a separate YES consent field; the import checkbox is an owner's attestation. Old SMS consent alone does not authorize WhatsApp messaging. Retain original consent evidence separately. The old spreadsheet reader supports XLSX/CSV, not XLS or macros. Each import is limited to 5,000 rows. A previously imported number is not overwritten or silently upgraded; to start over use normal reset, which preserves suppression, and reimport with documented consent.

## Important limitations
- No automatic real campaign sending: normal WhatsApp does not provide an official automation API. See https://faq.whatsapp.com/5957850900902049/
- Live chat links open one manually selected conversation; messages leave this device only through WhatsApp/its click-to-chat link. Check actual consent terms, state requirements and applicable rules before contacting real customers.
- Automatic campaigns remain fictional-only. Booking, reply and delivery status for actual customers are manually recorded. No automatic STOP monitoring or booking form hosting.
- The browser file uses localStorage, which is not encrypted by this app; browser/file-specific storage can differ and clearing storage removes contacts and opt-outs. Keep a separate secure, current suppression/consent record. Existing v0.4 contact storage may not transfer automatically; reconcile prior opt-outs before real use. Avoid concurrent edits in separate tabs.
- No budget, ZIP, neighborhood, customer-provided timestamps, or fixed two-per-month frequency cap. Internal consent/event timestamps remain for audit and ranking. Respect individuals' stated consent frequency. Manual chat previews check actual daytime (9 AM–6 PM in all inferred zones for the chosen state).
- No APK compiled or phone tested for v0.5.

## Android source (optional)
Open the directory containing settings.gradle in Android Studio with Java 17, Gradle 8.11.1, Android SDK 35 and build tools 35.0.0. Build using `gradle :app:assembleDebug`. The source WebView blocks network loads, but permits a user-initiated, validated wa.me link to open regular WhatsApp via Android intent. This Android wrapper is not compiled or verified on a device. The standalone HTML is the recommended initial test. No Internet/SMS permissions are requested by the wrapper.

## Regression testing
Run `node --test tests/*.test.cjs` from project root. 27 tests passed in development, including the previous 23 and four manual WhatsApp path tests. No external chat opened in those tests. Browser smoke test was attempted but the installed Chromium binary was unavailable. Do the phone test above, using only your number.
