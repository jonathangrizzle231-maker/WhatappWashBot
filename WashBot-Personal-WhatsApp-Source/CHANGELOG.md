# Change register — 0.4.0-simulation

## New in 0.4.0

| ID | Decision / improvement | Reason and trade-off |
|---|---|---|
| AC-032 | Remove the hardcoded two-per-30-day simulation limit | Third and later distinct fictional campaigns are permitted when otherwise eligible. Duplicate campaign-ID prevention, STOP suppression, consent/verification and existing simulation gates remain. No real SMS or live connector is enabled. |
| AC-033 | Update demo copy and preserve recorded consent | New fictional form wording no longer claims a fixed frequency. Existing stored consent wording is unchanged; any future authorized live implementation must honor actual consent terms, including frequency promises, carrier requirements and applicable law. Internal timestamps are retained for audit and recency/ranking; no new date/time fields are introduced. |
| AC-034 | Verify revised simulation behavior | All 23 tests passed (16 core and 7 parser); four distinct campaigns, repeated-ID rejection and STOP regression passed. A direct engine test also passed with five distinct fictional campaigns. |

## Previous changes in 0.3.0

| ID | Decision / improvement | Reason and trade-off |
|---|---|---|
| AC-027 | Simplify location and remove date/time fields | State and city are the only geographic contact/campaign fields. Neighborhood, ZIP, time-zone and date/time inputs/displays are removed; matching ignores these spreadsheet columns without modifying source files. |
| AC-028 | Minimize loaded records | Migration purges legacy area/ZIP/time-zone, consent date, creation/suppression date fields and booking date/time from app records upon loading. Operational message/event timestamps were retained internally for ranking, auditing, and the former rolling cap (removed by AC-032); a local consent-recording timestamp is also retained. Original dated evidence should remain outside the app. Old saved file copies and source spreadsheets are not modified. |
| AC-029 | Automatic fictional daytime point | Simulator chooses a daytime point internally; a conservative intersection of the state's possible time zones preserves daytime checks without collecting a customer's time zone. No operator date/time input is required. This is not a live scheduling or permission check. |
| AC-030 | Consent declaration without imported consent date | Requires separate affirmative flag, source and exact wording. Local recording time does not substitute for original dated evidence, and declarations are not independently verified or eligible for live sending. |
| AC-031 | Regression testing | All 23 v0.3 tests passed (16 core and 7 parser fixtures), including privacy migration, Florida time-zone overlap and rejection of a verification-only consent flag. Native device testing remains unavailable. |

## Previous changes in 0.2.0

| ID | Decision / improvement | Reason and trade-off |
|---|---|---|
| AC-020 | Remove budgeting and pricing estimates completely | Matches the revised user request; application settings and campaign/message records from the prior version have obsolete fields stripped during load/save. SMS segment estimates remain descriptive, not monetary. |
| AC-021 | Local XLSX and CSV import picker | Supports normal Excel spreadsheets without server upload. Sheet selection, column mapping and five-row preview make mismatches visible. Format/size limits and ignored formulas keep import bounded. Older XLS files require conversion. |
| AC-022 | Real US/NANP directory records, strict simulation isolation | Allows legitimate records to be organized offline. Only reserved fictional numbers may be simulated campaign recipients or engagement-event contacts; STOP/opt-out remains available on real records. |
| AC-023 | Separate verification attestation and marketing consent evidence | A verified-phone list never implies advertising consent. A row formerly needed a separate affirmative flag, valid date, source and exact wording. AC-030 supersedes the date requirement for local import; declarations remain independently unverified. |
| AC-024 | Native Android document-picker source | Provides a route for spreadsheet selection inside the WebView without network or SMS permissions. Actual APK compilation, installation and physical picker behavior are not yet verified. |
| AC-025 | Vendored sax XML parser with license | Supports bounded local workbook processing without fetching a dependency at runtime. Version 1.6.1 is supplied under Blue Oak Model License 1.0.0, not MIT. |
| AC-026 | Additional regression and fixture testing | 21 automated tests passed (14 core and 7 parser fixtures); XLSX/CSV checks covered multiple sheets, shared and inline strings, numeric/Boolean and sparse cells, invalid formats and skipped formulas. A DOM-stub check confirmed file-input event, multi-sheet mapping preview and duplicate action. Real browser/phone checks remain unavailable. |

## Retained from the first simulation

- Android-only operation, local portable HTML, optional native Android build source with no INTERNET/SEND_SMS/RECEIVE_SMS permissions.
- Four gateway concepts (SMS Gate, TextBee, httpSMS, MsgGo); no merged upstream messaging code or live connector.
- Nationwide selection (50 states plus DC), consent and state/city checks, local daytime sending window, duplicate detection, suppression, campaign previews and simulated engagement tiers.
- No money-moving, no real SMS, no public registration/QR or real bookings.

## Release scope

All 23 v0.4 automated tests passed; no real SMS was sent. This release is an offline directory and UI/logic prototype for the approved simulation stage. Files are read locally and stored in local browser/WebView storage where supported, not encrypted by the app. No cloud sync/backup, independently validated customer consent/phone ownership, production messaging gateway, carrier/SIM selection, public website or actual APK is included. Upstream Git fetch failed certificate verification; messaging-project source integration is deferred. The optional build workflow and physical Galaxy A15 behavior remain unverified.

## 0.5 — WhatsApp Edition
- Replaced old simulated gateway selector with WhatsApp simulation; removed SMS-segment display.
- Added an independent explicit WhatsApp consent attestation for spreadsheet imports, separate from phone ownership and generic opt-in.
- Added one-customer manual chat preview with personalization and real-time daytime, state/city, suppression, and consent checks at open.
- Added explicitly owner-recorded delivery, reply, and booking statuses; opening a chat does not change them.
- Normal reset preserves suppression records; browser storage deletion does not.
- Kept the old spreadsheet parser, fictional simulations, budget/location minimization, and no hardcoded frequency cap. Old SMS consent never becomes WhatsApp consent automatically.
- 27 unit tests pass. Native wrapper modified but not compiled; browser test unavailable because Chromium executable is missing. No actual messages sent.
