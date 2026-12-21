# NovelFever 1.4.4 — feature teardown for Tủ sách

Source: the split APKs in `NovelFever-1.4.4/` (git-ignored). Read-only inspection
of the Flutter asset bundle, the UI string tables
(`assets/translations/vi-VN.json`) and the string pool of `libapp.so`. No code
or assets were copied. NovelFever is the MTC (Mê Truyện Chữ) client
(`app_name = MTC`, support mail at lonoapp.net).

## What the app is

A Flutter (Dart AOT) client for an online web-novel store. The reader is
one feature among many; most of the app is commerce and community:

- **Store**: explore with filters (male/female lead, translated/original,
  on-going/complete, curated, high quality), rankings (views, votes, unlocks,
  gifts, comments), search by title/author/uploader.
- **Money**: three currencies (Khoai, Chìa khoá, Kẹo), locked VIP chapters with
  single and bulk unlock, auto-unlock, a 49.000đ/month premium tier, card
  redeem, transaction history, rewarded video ads and offerwalls
  (`google_mobile_ads`, `adfly.dart`).
- **Community**: reviews scored on character/world/plot, chapter comments and
  reactions, gifts, votes, fans, levels/EXP, daily missions, DMs, support
  tickets.
- **Library**: "Tủ Truyện" with history and bookmarks, sorted by new chapter /
  recently read / title / recently added; new-chapter push notifications
  (Firebase Messaging).

None of this fits Tủ sách: per CLAUDE.md the server owns content and the app
only owns reading progress.

## Reader features, compared

| NovelFever | Tủ sách web | Tủ sách Android |
| --- | --- | --- |
| Scroll / page-flip modes | yes | yes |
| Font size, font family (Bookerly, Merriweather, Palatino, Century, Karla, Nunito Sans, Avenir Next…), line spacing | yes (4 font choices) | yes |
| Separate day and night reading backgrounds, night mode on/off/auto | one background choice + theme | one background choice + theme |
| In-reader brightness slider, "follow system brightness" (`screen` plugin) | no | no |
| Keep screen on while reading (`keepOn`) | no | no |
| Chapter list sheet, tap-centre-to-show-controls coach marks (`reader_coach`) | chapter sheet; no coach | chapter sheet; no coach |
| Bookmark books and chapters | chapter marks | chapter marks |
| Download range "từ chương … đến chương …", one download at a time, progress indicator on the home screen | whole book (just added) | bundled in APK |
| "Reload content" for a chapter | no | no |
| Read-aloud with voice, speed, pitch, reset to default | device voice only, no controls | device voice only, no controls |
| Read-aloud sleep timer (minutes) | no | no |
| Read-aloud continues into the next chapter ("Hết chương, chuẩn bị qua chương mới") | stops at chapter end | stops at chapter end |
| Read-aloud in the background with lock-screen controls (`audio_service`, `just_audio`) | no (browser limit) | no |
| Online neural voices: Edge read-aloud websocket and Google Translate TTS | no | no |
| End-of-book suggestion page ("Đề Cử Đọc") | no | no |

## Worth bringing over (in order)

1. **Read-aloud controls**: speed and pitch, a sleep timer, and continuing into
   the next chapter. Small, entirely local, and the most noticeable gap for
   listening to the khí công / Đạo books.
2. **Keep screen on while reading** (Android `FLAG_KEEP_SCREEN_ON`, web
   `navigator.wakeLock`) and an **in-reader brightness slider** (Android only;
   browsers cannot set brightness).
3. **Separate day/night backgrounds** that follow the theme switch, instead of
   one background for both.
4. **First-open coach mark** explaining tap zones.
5. **Range download** is not needed: books here are small and the new button
   fetches a whole book.

Do not copy the online TTS approach. Both endpoints are undocumented consumer
services (the Edge one ships a hard-coded `TrustedClientToken`). They can
break or be blocked at any time, and they send book text to Microsoft and
Google, which would also break offline reading.

## Side note: fonts

`kotlin/app/build.gradle` (`art` task) already pulls the Avenir Next `.ttf`
files out of this APK for the Android build. Avenir Next is a commercial
Linotype font. NovelFever's licence does not extend to Tủ sách, so a release
build that ships them may need a licensed copy or a free substitute
(Nunito Sans, also bundled here, is OFL).
