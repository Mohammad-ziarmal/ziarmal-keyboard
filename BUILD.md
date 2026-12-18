# زیارمل کیبورډ — Build 1 (v1.0.0+1)
- Repo: https://github.com/Mohammad-ziarmal/ziarmal-keyboard (public)
- Permanent link: https://github.com/Mohammad-ziarmal/ziarmal-keyboard/releases/tag/latest
- Run 49680413015 success, commit f2ae2caa
- APK ziarmal-keyboard-v1.apk 7,454,729 B md5 fab7621339b1c1a6a4f95c40ae50b571
- Package com.ziarmal.keyboard, IME service verified in manifest, NO internet permission
- 18 themes, 40 fonts (Google Fonts free license), Pashto/Dari/English, symbols, emoji x2 pages
- Permanent release keystore (alias ziarmal, to 2054) in GitHub Secrets + hidden_files/release-keystore backup — NEVER share/print
- On-phone test pending: install, enable, select, type Pashto, theme/font switch

## Build 2 (v2.0.0+2) — 2026-12-16
- Run 49694187218 success, commit 247225e9 (first push 1f3266d9 failed compile: nullable receiver in pressUp, fixed)
- APK ziarmal-keyboard-v2.apk 9,709,446 B md5 c6206ef4eed1fba2642b4843d52c9f41, downloaded from permanent link and verified:
  103 fonts in APK, versionName 2.0.0, NO INTERNET permission (VIBRATE added), BIND_INPUT_METHOD present,
  signing cert SHA256 identical to v1 (installs over v1, settings kept)
- v1 bug found: KeyboardView never re-laid-out keys when rows changed -> shift/language/symbols/emoji
  appeared broken (old layout stayed). Also commit-on-release (slow), no multi-touch, no number row,
  no clipboard/suggestions/toolbar/sound/vibration options, غ missing from Pashto row.
- v2: commit-on-down + multi-touch, toolbar (clipboard/theme/font/settings), Pashto/Dari/English
  suggestions + learned words, clipboard history (local, clearable), number row, caps lock (double-tap shift),
  long-press replace, emoji 4 pages, symbols 2 pages, sound/vibration/suggestions/clipboard/number-row toggles,
  key height + key shape options, live preview keyboard in settings, selected theme/font marked ✓,
  30 themes, 103 fonts (63 new free-license Google Fonts, subsetted)
- Reference signed.apk inspected for feature expectations only (many themes/fonts/emoji/layouts);
  no code/assets/fonts/names copied.
- On-phone test pending: install over v1, type Pashto fast, shift/lang/symbols/emoji/clipboard/suggestions,
  theme/font switch from toolbar, settings toggles.

## Build 3 (v3.0.0+3) — 2026-12-17
- Final run 49931568653 success, commit 3358c7de (first v3 push 2109aa22 superseded same night
  by points/polish push). APK ziarmal-keyboard-v3.apk 9,718,590 B md5 8e0edeb370b12a84a9723dd6affcc60c,
  downloaded from permanent link and verified: 103 fonts in APK, versionName 3.0.0,
  NO INTERNET permission (VIBRATE only), BIND_INPUT_METHOD present, same permanent keystore
  secrets as v1/v2 (installs over v2, settings kept).
- Complete letters (Mohammad's screenshots): Pashto main rows
  ق و ع ر ټ ت ي پ ه خ غ ف / ا س ډ ږ ښ ګ ڼ ځ څ چ ج / ز ړ د ب ن م ک ل ش;
  shift ث ح ذ ژ ص ض ط ظ ې ۍ / آ أ إ ؤ ئ ة ی ى ۀ ء / vowel marks َ ُ ِ ّ ْ ً ٌ ٍ.
  Coverage verified by script: ا ب پ ت ټ ث ج چ ح خ ځ څ د ډ ذ ر ړ ز ژ ږ س ش ښ ص ض ط ظ
  ع غ ف ق ک ګ ل م ن ڼ و ه ی ې ۍ ئ ة ؤ أ آ إ ى ي ۀ ء — all VISIBLE (main or shift), none missing.
  Dari main ض ص ث ق ف غ ع ه خ ح ج / ش س ی ب ل ا ت ن م ک چ / گ ژ پ د ذ ر ز و ط ظ;
  shift آ أ إ ؤ ئ ة ء ۀ ى ي / marks / « » ؛ ؟ ! : ٪ ٬ — all visible, none missing.
- Symbols 2 pages like screenshots: 1/2: 1-0, + × ÷ = % _ € £ ¥ ₩, ! @ # $ / ^ & * ( ),
  - ' " : ; ، ؟ ¿; 2/2: ` ~ \ | < > { } [ ], ° • ○ ● □ ■ ♠ ♥ ♦ ♣, ☆ ★ ¤ « » ¡ ✓ ؛.
  Real < & " characters insert (no broken HTML entities anywhere in source).
- Toolbar: 😀 emoji | 👕 theme | ✦ points | centre language pill پښتو/دري/Eng (tap switches)
  | 📋 clipboard | ⚙ settings; suggestion strip (کلمات) under toolbar.
  Bottom row: SYM | font | پښتو/دري/EN language key | space | . | کلمات toggle | ⏎.
- پواینټونه panel (✦ toolbar): tabs پواینټونه/شکلونه/حرکتونه/سټایلونه, paged <<<< پاڼه n/3 >>>>,
  18 own point designs as ACTIVE FRAMES: tap design -> opening divider inserted, type inside,
  Enter adds side decoration, tap ✦ again (or ■ بند کړه in panel) -> closing divider.
  Shapes page (▲▼★☆✦❄☠ etc 50), harakat page (ًٌٍَُِّْـٰ + letter forms + ﷲ ﷺ),
  fancy styles (8: عادي ډبل کوږ ډبل کوږ ټایپ رایټر ګرد پراخ ښکلی) transform typed Latin.
  Panel bottom: پښتو | دري | EN direct language keys.
- Professional polish: feature card in settings, points help in enable steps, README v3.
- QA (pre_delivery_app_surface_check): script-verified every KeyType (23) and toolbar tool (5+lang)
  handled in BOTH IME and in-app preview; letter/symbol coverage NONE missing; preview
  symbols/emoji paging bug fixed; backspace codepoint-safe in preview. No emulator available:
  on-phone test still required before sharing — install over v2, type Pashto, ⇧ page,
  SYM pages (< & "), ✦ points frame open/type/close, shapes, harakat, styles, کلمات, font, theme.
- Promo video v3: video/ziarmal-keyboard-promo-v3.mp4 1080x1920 32.5s silent 3.0MB
  md5 b9b003258592aca544a8c9d1452c62db, logo start+end, true counts (complete letters,
  points, shapes, 30 designs, 103 fonts); script + caption v3 beside it.
  Per skill: post only after on-phone v3 test passes.

## Build 4 (v4.0.0+4) — 2026-12-17
- Commit f807c3e6. First run 49935475439 failed at Gradle wrapper step:
  Maven Central 429 (rate limit) resolving AGP deps — not a code error.
  Re-dispatched: run 49936140872 success.
- APK ziarmal-keyboard-v4.apk 9,726,742 B md5 9ba13baefadd85615be5ab050de65b3c,
  downloaded from permanent link and verified: versionName 4.0.0 in manifest,
  103 fonts in APK, NO INTERNET permission (VIBRATE only), BIND_INPUT_METHOD
  present, TextStyles in dex, same permanent keystore secrets as v1-v3
  (installs over v3, settings kept, do not uninstall first).
- Mohammad's complaints fixed:
  1. Font styles now transform the TYPED TEXT itself (46 styles in
     TextStyles.kt): underline, double underline, strikethrough, overline,
     dots, enclosing circle/square/diamond, tilde/solidus overlays, asterisk,
     superscript alef, maddah, hamza, Quranic small marks, tatweel,
     double tatweel, spaced letters, harakat cycle, shadda+fatha, tanween,
     presentation forms (+underline), combos, 7 fancy English styles.
     font key opens the style picker (paged <<<< n/8 >>>>, preview
     «محمد زیارمل» in each style); selection persisted (text_style);
     suggestions commit styled, dictionary/learned words stay plain
     (strip()), one backspace deletes whole decorated letter,
     long-press alternate replaces styled base in same style.
     Key-label fonts (103) still selectable in settings.
  2. Organised layout exactly like his screenshot (034249), visual L->R:
     ض ص ث ق ف غ ع ه خ ح ج چ / ش س ی ب ل ا ت ن م ک ګ /
     ⇧ ظ ط ز ر ذ د ړ و ډ ⌫ / ?123 font _ space . کلمات ⏎.
     Small alternate letter in key corner = long-press:
     ه→ة ۀ, خ→ځ, ح→څ, ش→ښ, ی→ۍ ې ي ئ, ب→پ, ا→آ أ إ, ت→ټ, ن→ڼ,
     ګ→گ, ز→ژ, ر→ږ, و→ؤ, .→؟. Shift page: ږ ې ۍ ئ ة ؤ أ آ إ ى ي ۀ,
     harakat, ٱ ٲ ٳ ٵ ٶ ٷ ٸ ٹ. Coverage script-verified: no Pashto or
     Dari letter missing. Dari same positions (گ main, پ/ژ long-press).
     Number row now OFF by default (number_row_v4) like the screenshot;
     numbers via ?123. Language switches from toolbar pill.
- QA (pre_delivery_app_surface_check): script-verified all 24 KeyTypes and
  all toolbar tools handled in BOTH IME and in-app preview; exact main-row
  order; letter coverage none missing; styles=46. No emulator: on-phone
  test still required before sharing/posting — install over v3 (WiFi),
  tap font, pick a style, type محمد, check text is decorated; check letter
  positions; long-press ب for پ; points frame; send screenshot.
- Promo video v5 (9:16 1080x1920, practical: styles transforming text,
  organised layout, points, types+sends «سلام حسیب الله څنګه یې جوړ یې»):
  see video/ziarmal-keyboard-promo-v5.mp4 + script/caption v5.
  Post only after on-phone v4 test passes.

## Build 5 (v5.0.0+5) — code ready 2026-12-18, NOT yet built/published
- Mohammad screenshots 051147/051202/045713: add Islamic phrases; letters plain/normal.
- Code: 🕌 toolbar tool + panel tab 4 «اسلامي کلمات», 21 phrases tap-to-insert
  (ماشاء الله، جزاک الله، سبحان الله، الحمد لله، ان شاء الله، استغفر الله،
  بسم الله الرحمن الرحیم ﷽، الله اکبر، جل جلاله ﷻ، محمد ﷺ، صلی الله علیه وسلم ﷺ,
  السلام علیکم…، وعلیکم السلام…، ❤️ اللهم صل علی محمد وعلی آل محمد ❤️, + 7 more duas).
  Phrases insert plain, never decorated by text style; handled in IME + preview.
- Plain look: «سپین عادي» clean white theme moved to first/default, plain
  «عادي — Noto Sans Arabic» font first/default, one-time ensurePlainV5 reset
  (theme/font/text_style -> plain) so his current fancy look becomes normal;
  fancy themes/fonts/styles remain optional in settings. Counts unchanged:
  30 themes, 103 fonts.
- QA script: all 25 KeyTypes + all 6 toolbar tools handled in IME and preview;
  all requested phrases present; versionCode 5 / 5.0.0.
- BLOCKED: GitHub push failed 401 Bad credentials (custom.github token
  rejected on read and write, 2026-12-18). No local Java/Android SDK on VM.
  Staged source at /tmp/zkb-v5 (132 files, no APK/keystore). After GitHub
  reconnect: push staging, Actions builds, verify APK on permanent link,
  then tell Mohammad install over v4 (do not uninstall).
