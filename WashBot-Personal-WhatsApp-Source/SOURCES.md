# Upstream reference, dependencies and integration plan

The following open-source projects were reviewed for capabilities and licensing. They are **references**, not vendored or merged source code in this simulation. Direct upstream Git fetch failed certificate verification; source integration is deferred. No live API request is made to them. Linking or merging selected components later requires an explicit source/license review and implementation stage. Each gateway is separate, and no fallback rotation is used to evade carrier or provider restrictions.

| Upstream project | Reported license | Relevant capability | Status here |
|---|---|---|---|
| [SMS Gateway for Android (SMS Gate)](https://github.com/capcom6/android-sms-gateway) | Apache-2.0 | Android-hosted/local REST API, message events, private and cloud modes | Primary gateway concept; selector only |
| [textbee](https://github.com/textbee/textbee) | AGPL-3.0 | Android SMS device, REST API, receiving/delivery webhooks, dashboard | Optional gateway concept; selector only |
| [httpSMS](https://github.com/NdoleStudio/httpsms) | AGPL-3.0 | Android send/receive HTTP API, message webhooks, optional end-to-end encryption | Optional gateway concept; selector only |
| [MsgGo](https://github.com/yztz/MsgGo) | GPL-3.0-or-later | Offline Android user interface, XLS/XLSX import, template variables, message history and progress | Local workflow reference; selector only; no live API assumption |

Official documentation and reference pages:

- SMS Gate: https://docs.sms-gate.app/
- TextBee: https://textbee.dev/docs/ and https://textbee.dev/blog/open-source-sms-gateway-self-hosted
- httpSMS: https://docs.httpsms.com/ and https://docs.httpsms.com/webhooks/introduction
- MsgGo: https://f-droid.org/packages/top.yztz.msggo/
- CTIA marketing-consent guidance: https://api.ctia.org/wp-content/uploads/2023/05/230523-CTIA-Messaging-Principles-and-Best-Practices-FINAL.pdf

## Licensing boundary

The simulator's application code is original to this delivery apart from the separately identified, licensed parser dependency below. It contains no copied SMS Gate, TextBee, httpSMS or MsgGo code, builds, or credentials. The listed project licenses apply to their respective upstream software, not automatically to this independent simulation. Apache-2.0 reuse must respect its license and applicable notices/modification requirements. GPL and AGPL reuse can carry corresponding-source obligations when covered software is distributed; AGPL also addresses modified network-accessible software. Merely reusing general concepts or interacting with an API does not establish that the code has been merged. Review the exact upstream revision, license text and dependency licenses before incorporating implementation code; do not claim a single combined license at this stage.

## Included dependency: sax XML parser

- Package: `sax` v1.6.1, from the installed package's metadata.
- Upstream: https://github.com/isaacs/sax-js
- License: **Blue Oak Model License 1.0.0** (SPDX: `BlueOak-1.0.0`), as declared in the installed `package.json` and copied license text. It is not the MIT license.
- Vendored file: `app/src/main/assets/sax.js`.
- Full license: [licenses/sax-LICENSE.md](licenses/sax-LICENSE.md), also available at https://blueoakcouncil.org/license/1.0.0.
- Purpose: local XML parsing for workbook metadata and worksheets; dependency is included for offline use. It is not a messaging engine, sending adapter, or integration with the four messaging projects.

The Blue Oak license requires a copy of its text or a link to the license for anyone who receives any part of that software. Retain the notice when redistributing the ZIP, standalone HTML or compiled Android app.

## Future implementation gates

1. Verify the exact SIM and service terms for permitted business messaging and confirm legal requirements for the relevant jurisdictions.
2. Select one on-device SMS sending engine with demonstrable support for receive events and immediate suppression checks; do not send through two engines at once.
3. Review the chosen source revisions, permissions, build dependencies, associated licenses, and data handling. Keep separate adapter boundaries where appropriate.
4. Implement secure, allowlisted live use, actual consent/phone ownership and STOP processing, durable state, and verified delivery/booking events.
5. Test only against the owner's authorized test number before any actual opt-in launch.

The current simulation is a testing foundation and does not satisfy those live-use gates. Its minimized state/city directory records a marketing-consent flag, source and exact wording, but ignores original consent dates; keep original dated proof outside the app for any independent future verification. Internal local recording and operational timestamps do not independently authenticate consent. The spreadsheet parser leaves original files unchanged. The v0.4 change removes only the simulator's fixed frequency cap for distinct fictional campaigns; existing recorded consent wording is unchanged. Any future live sender must independently respect actual consent terms (including frequency promises), applicable law and carrier requirements. No live SMS is enabled.
