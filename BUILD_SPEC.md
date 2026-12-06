# AI পথ (AI Path) — Android Build Spec

> Working name: **AI পথ / AI Path**. Kotlin + Jetpack Compose. Android first.
> Version of this spec: 0.1 (Demo) · Date: 2026-12-06
> UI design (clickable): https://claude.ai/artifact/8JztXh4iy1jXhA1FS8uV15

---

## ০. বাংলা সারসংক্ষেপ (আগে এটা পড়ুন)

**এই ফাইলটা কী:** অ্যাপটা বানানোর পুরো নির্দেশনা। GitHub repo-র মূল ফোল্ডারে `BUILD_SPEC.md` নামে রাখুন। কোনো AI কোডিং এজেন্ট (Claude Code, GitHub Copilot agent ইত্যাদি) ব্যবহার করলে তাকে বলুন: *"Read BUILD_SPEC.md and implement Milestone 1."* তারপর একটা একটা করে Milestone এগোবেন।

**অ্যাপটা কী:** বাংলা ও ইংরেজিতে ছোট ছোট লেসনে শেখায় কীভাবে AI দিয়ে আয় করা যায়, নিজের পেশায় এগোনো যায়, পড়াশোনা আর দৈনন্দিন কাজ সহজ করা যায়। প্রতিটা লেসনে Free path (শুধু ফ্রি টুল) আর Paid path (পেইড টুল কখন, কেন) আলাদা থাকে।

**ডেমো (v0.1) কেমন হবে:**
- পুরো অফলাইন। কোনো সার্ভার, ডাটাবেজ, লগইন বা AI API নেই। খরচ শূন্য।
- সব লেসন অ্যাপের ভেতরে JSON ফাইলে থাকবে।
- প্রম্পট কপি করে ইউজার নিজের ফ্রি ChatGPT/Gemini-তে চালাবে।
- AI মেন্টর আর প্রিমিয়াম স্ক্রিন শুধু "শীঘ্রই আসছে" দেখাবে।
- GitHub Actions নিজেই APK বানিয়ে দেবে, সেটা ডাউনলোড করে টেস্ট ইউজারদের দেবেন।

**পরের ধাপ (ব্যাকএন্ড):** ইউজাররা পছন্দ করলে Supabase (ডাটাবেজ + লগইন), Admin Panel (নিজে লেসন যোগ করার জন্য), AI মেন্টর আর Google Play সাবস্ক্রিপশন যোগ হবে। বিস্তারিত অংশ ১৩-তে।

**এই ফাইলে যা আছে:**

| অংশ | বিষয় |
| --- | --- |
| ১ | প্রোডাক্টের মূল ধারণা |
| ২ | ডেমোতে কী থাকবে, কী থাকবে না |
| ৩ | UX: ইউজারের যাত্রা, নেভিগেশন |
| ৪ | প্রতিটা স্ক্রিনের বিস্তারিত (ডিজাইনের ১২টা + সেটিংস) |
| ৫ | ডিজাইন সিস্টেম (রং, ফন্ট, আকার) |
| ৬ | কনটেন্ট সিস্টেম ও JSON ফরম্যাট |
| ৭ | টেকনিক্যাল আর্কিটেকচার (Kotlin) |
| ৮ | ডাটা, XP, স্ট্রিক, রিমাইন্ডার |
| ৯ | ভাষা ও বাংলা টাইপোগ্রাফি |
| ১০ | অ্যাক্সেসিবিলিটি ও পারফরম্যান্স |
| ১১ | টেস্টিং, GitHub Actions, APK |
| ১২ | Milestone ও কাজের ক্রম |
| ১৩ | ব্যাকএন্ড রোডম্যাপ |
| ১৪ | ঝুঁকি ও সমাধান |
| ১৫ | সিড কনটেন্ট (নমুনা লেসন) |

---

## 1. Product

### 1.1 One-line positioning
"In Bangla, start with free tools, do real work with AI and earn real money — no hype."

### 1.2 Who it is for
1. Students (school, college, university)
2. Job seekers / unemployed youth who want to earn
3. Working professionals who want to do their job better with AI (teachers, shop owners, office staff, health workers, journalists, farmers…)
4. Anyone who wants to use AI in daily life (budget, applications, travel, online safety)

### 1.3 Content structure: 4 pillars
| Pillar id | Bangla name | Tint / ink colour |
| --- | --- | --- |
| `earn` | AI দিয়ে আয় | `#DDF1EC` / `#0F766E` |
| `study` | ছাত্রদের জন্য AI | `#E9E4FA` / `#5B45C2` |
| `pro` | পেশায় AI | `#FCE7DA` / `#B4501F` |
| `daily` | দৈনন্দিন জীবনে AI | `#DCEBFA` / `#1D5FA8` |

Pillar → Track → Lesson. Every lesson uses the same 12-part template (section 6).

### 1.4 What makes it different
1. Bangla-first, with English; built so Hindi, Malay, Indonesian and others can be added later without code changes.
2. Every earning lesson shows a **Free path** and a **Paid path** side by side.
3. Honest: no income promises. Every lesson ends with an "honesty note".
4. Outcome-based: lessons end with something the learner made (a service, a sample, an offer), not just "lesson complete".
5. Prompts are copy-ready and open in the user's own free AI app.

### 1.5 Non-goals (for now)
- No video lessons in the demo (keeps APK small and data cost low).
- No social feed or comments.
- No exam-prep / school curriculum app (others already do that well).

---

## 2. Demo v0.1 scope

### 2.1 In
| Area | Included |
| --- | --- |
| Onboarding | Welcome → goal (1 of 4 pillars) → interests (multi-select chips) + daily time (5/10/15 min) |
| Home | Greeting, weekly streak strip, daily goal, "continue" card, 4 pillar cards |
| Learning | Track path (sequential unlock), lesson player (5 parts), quiz, lesson-complete screen |
| Prompts | Prompt library with search + category chips, copy, open in AI app, bookmark |
| Progress | XP, minutes this week, lessons done, 7-day bar chart, per-pillar progress, badges |
| Settings | Language (বাংলা/English), daily goal, reminder time, feedback form link, about |
| Reminders | One daily local notification (WorkManager) |
| Content | Bundled JSON, `bn` + `en` |
| Coming soon | AI Mentor screen + Premium screen show a "শীঘ্রই আসছে" bottom sheet |

### 2.2 Out (later phases)
Login, cloud sync, admin panel, AI mentor calls, payments, certificates, leaderboard, push from server, analytics backend.

### 2.3 Demo content
- Pillar `earn`, track `earn.basics` — all 6 lessons (lesson 4 is fully written in section 15).
- 1 starter lesson in each of `study`, `pro`, `daily` so no pillar is empty.
- 8 prompts in the prompt library.
- Content authoring happens outside code: new JSON files = new lessons, no code change.

---

## 3. UX

### 3.1 Principles
1. **One clear next step on every screen.** Home always has a single "শুরু করুন" for the next lesson.
2. **Short.** 5–8 minute lessons, 3–5 quiz questions, one idea per page.
3. **Do, not just read.** Every lesson has a copy-ready prompt and a practice checklist.
4. **Honest and calm.** No fake urgency, no income claims, no dark patterns on the premium screen.
5. **Low data, low-end phones.** Works offline, small APK, smooth on 2–3 GB RAM devices.
6. **Bangla reads first.** Bangla text gets enough line height (≥1.5) and never gets clipped.

### 3.2 Navigation map
```
Welcome ──► Goal ──► Interests ──► Home
                                    │
     ┌───────────────┬──────────────┼───────────────┬──────────────┐
     ▼               ▼              ▼               ▼              ▼
   Home(tab)     Learn(tab)     Prompts(tab)   Progress(tab)   Mentor (FAB)
     │               │                                          (coming soon)
     │               ▼
     │          Track Path ──► Lesson (5 parts) ──► Quiz ──► Lesson Done
     │                                                         │
     └── avatar ──► Settings                                   └─► next lesson / Home
Premium: from Settings and from locked items (coming soon in demo)
```
- Bottom: floating pill nav with 4 tabs (হোম, শিখুন, প্রম্পট, অগ্রগতি). Active tab = filled teal pill with icon + label; others = 48dp grey circles with icon only.
- Right of the pill: 64dp black circle FAB with a sparkle icon → AI Mentor.
- Back always returns to the previous screen; lesson "X" asks to confirm only if the user is past part 1 ("লেসন ছেড়ে যাবেন? অগ্রগতি সেভ থাকবে").
- First run only: Welcome → Goal → Interests. Later launches open Home.

### 3.3 Core journeys
**A. First run (target: under 60 seconds to first lesson)**
1. Welcome: tap "শুরু করি".
2. Goal: pick 1 pillar (default `earn` pre-selected).
3. Interests: pick any chips (optional), pick daily minutes (default 10), see reminder note.
4. "আমার শেখার পথ তৈরি করুন" → Home, with the first lesson of the chosen pillar in the continue card.

**B. Daily loop**
Notification → Home → continue card → Lesson → Quiz → Done (+XP, streak) → next lesson or Home.

**C. Using a prompt**
Lesson or Prompts tab → "কপি" (snackbar: "প্রম্পট কপি হয়েছে") or "ChatGPT-তে খুলুন" (copies, then opens the AI app/site) → user pastes and runs in their own account → comes back and ticks the practice checklist.

### 3.4 States every screen must handle
| State | Behaviour |
| --- | --- |
| Loading | Content loads from assets in <300 ms; show nothing (no spinner) unless it takes longer, then a skeleton |
| Empty | Prompts search with no result: "কিছু পাওয়া যায়নি। অন্য শব্দে খুঁজুন।" |
| Error | Broken/missing lesson JSON: friendly card "এই লেসনটা এখন খোলা যাচ্ছে না" + back button; log the error |
| Missing translation | Fall back to `en`, show a small "English" chip on that lesson |
| No AI app installed | "ChatGPT-তে খুলুন" opens the website in the browser instead |

---

## 4. Screens (match the design canvas)

Route names are for Navigation Compose. Size reference: 390×844 phone. All text below is the Bangla UI copy; English copy lives in `strings.xml` (values-en) with the same keys.

### 4.1 `welcome` — স্বাগতম
- Top bar: logo (teal rounded square + "AI পথ"), language segmented toggle (বাংলা | EN). Toggling changes app language immediately.
- Hero: white card with 4 concentric pastel arcs (pillar tints) and the mascot **পথিক** (teal robot, amber antenna). Draw it as a vector drawable; no photos.
- Bottom card: H1 "AI দিয়ে শিখুন,\nআয় করুন, এগিয়ে যান", body "বাংলায়, ছোট ছোট লেসনে। শুরু করতে কোনো টাকা লাগবে না।", page dots, primary pill button "শুরু করি" (teal circle with arrow + label + three chevrons), caption "দিনে মাত্র ৭ মিনিট".
- Swipe-to-start is optional; a tap must also work (accessibility).

### 4.2 `onboarding/goal` — লক্ষ্য বেছে নিন
- Back circle button, progress bar (1/2), step pill "১/২".
- H1 "আপনি AI দিয়ে কী করতে চান?", body "আপনার লক্ষ্য অনুযায়ী শেখার পথ সাজিয়ে দেব। পরে যেকোনো সময় বদলানো যাবে।"
- 4 option cards (radius 24, white): pillar icon in tinted circle, title, subtitle, check circle on the right. Single select. Selected = 2dp teal border + filled teal check.
  - AI দিয়ে আয় করা — ফ্রিল্যান্সিং, কনটেন্ট, ছোট সার্ভিস
  - ছাত্র হিসেবে পড়াশোনা — নোট, অ্যাসাইনমেন্ট, পরীক্ষার প্রস্তুতি
  - নিজের পেশায় এগোনো — শিক্ষক, ব্যবসায়ী, অফিস কর্মী ও আরও
  - দৈনন্দিন জীবনে AI — বাজেট, আবেদন, ভ্রমণ, অনলাইন নিরাপত্তা
- CTA "চালিয়ে যান →".

### 4.3 `onboarding/interests` — আগ্রহ ও সময়
- Progress 2/2. H1 "কোন বিষয়ে আগ্রহী?", caption "যতগুলো খুশি বেছে নিন".
- Wrap-row chips (44dp tall pills). Selected = `#14161A` fill, white text. Chips: ভিডিও এডিটিং, গ্রাফিক ডিজাইন, লেখালেখি, ফ্রিল্যান্সিং, ডিজিটাল মার্কেটিং, ওয়েবসাইট, ছোট ব্যবসা, পড়াশোনা, ইংরেজি, শিক্ষকতা, অফিসের কাজ, অনলাইন নিরাপত্তা.
- H2 "দিনে কতক্ষণ শিখবেন?" — 3 cards: ৫ মিনিট · হালকা / ১০ মিনিট · নিয়মিত / ১৫ মিনিট · সিরিয়াস.
- Reminder note card (bell icon, amber tint): "প্রতিদিন সন্ধ্যা ৮টায় মনে করিয়ে দেব। সেটিংসে বদলানো যাবে।" On Android 13+ request `POST_NOTIFICATIONS` when the user taps the CTA, with a one-line reason first.
- CTA "আমার শেখার পথ তৈরি করুন". Interests are saved; in the demo they only reorder recommended tracks (section 8.5).

### 4.4 `home` — হোম
- Header: avatar circle with first letter of name (or "আপনি"), "শুভ সকাল," + name, bell icon button (opens Settings → reminders). Greeting changes by time: সকাল (5–11), দুপুর (12–15), বিকেল (16–17), সন্ধ্যা (18–20), রাত (21–4).
- Streak card: flame icon + "{n} দিনের স্ট্রিক", chip "আজ {done}/{goal} লেসন", 7-day strip (শনি…শুক্র, Bangladesh week starts Saturday). Done day = mint box with check; today = teal outline + amber dot; future = grey box.
- Continue card (mint, radius 28): label "চালিয়ে যান · {pillar}", lesson title, progress bar "{i}/{n}", black pill button "শুরু করুন →", mascot on the right.
- "শেখার পিলার" + "সব দেখুন" → 2×2 grid of pillar cards (tinted icon circle, name, "{k}টি ট্র্যাক").
- Floating nav (active = হোম). Content must have bottom padding ≥ 104dp so the nav never covers it.

### 4.5 `path/{trackId}` — শেখার পথ
- Top: back circle, centred title (pillar name), overflow circle (menu: "ট্র্যাক রিসেট" — confirm dialog).
- Track card (pillar tint): "ট্র্যাক {n} · {count}টি লেসন", track title, progress bar, outcome line "শেষে হাতে থাকবে: …".
- Lesson list: done = white row with filled teal check; current = expanded white card with 2dp teal border, number badge, title, "{min} মিনিট · {outcome}", full-width "শুরু করুন"; locked = grey row with lock icon (tap → snackbar "আগের লেসনটা আগে শেষ করুন").
- Floating nav (active = শিখুন).

### 4.6 `lesson/{lessonId}` — লেসন
- Top: close circle, segmented progress (5 parts), language chip (EN/বাং) to switch this lesson's language only.
- Chips: "লেসন {n}", "{min} মিনিট", level.
- H1 lesson title.
- Parts (one per page, swipe or "পরের অংশ"):
  1. **লক্ষ্য ও কেন দরকার** — goal + why.
  2. **ধাপে ধাপে** — steps list; the step that uses the prompt shows the **dark prompt card** (label "প্রম্পট", prompt text, buttons "কপি" and "ChatGPT-তে খুলুন ↗"). `[brackets]` in prompts are highlighted so users know what to replace.
  3. **ফ্রি পথ / পেইড পথ** — segmented toggle (default ফ্রি পথ). Free: tools list with tinted icons and limits note. Paid: what paid adds + highlighted "কখন কিনবেন" + price note "দাম টুলভেদে আলাদা…".
  4. **Pro tips ও বাস্তব উদাহরণ** — amber Pro tip card; example card. If `example.isIllustrative` is true, show the italic note "এটি বোঝানোর জন্য একটি উদাহরণ চরিত্র".
  5. **প্র্যাকটিস** — checklist (saved per lesson), honesty notes.
- Link chip "আটকে গেছেন? AI মেন্টরকে জিজ্ঞেস করুন" → Mentor (coming soon sheet in demo).
- Bottom bar: back circle + primary "পরের অংশ →"; on the last part the button reads "কুইজ শুরু করুন".

### 4.7 `quiz/{lessonId}` — কুইজ
- Close circle, progress bar, "{i}/{n}" pill.
- Question card (lilac tint): "কুইজ · প্রশ্ন {i}", question, hint line.
- Options: white cards radius 24, letter badge (ক, খ, গ, ঘ). One tap = answer (no separate "check" step).
  - Correct: teal border + teal badge + mint feedback card "ঠিক উত্তর! +১০ XP" + explanation.
  - Wrong: orange `#C2410C` border/badge + peach feedback "আরেকবার ভাবুন" + explanation; correct option is then outlined teal. No XP. (Shape + icon + text carry meaning, not colour alone.)
- CTA "চালিয়ে যান →" (enabled after answering). Light haptic on answer.

### 4.8 `lessonDone/{lessonId}` — লেসন সম্পন্ন
- White hero card: celebrating mascot + small confetti shapes (static vector; optional 600 ms scale-in), H1 "লেসন সম্পন্ন!", line "দারুণ! আপনি আয়ের প্রথম ভিত তৈরি করে ফেললেন।" (line comes from lesson JSON `doneMessage`).
- 3 stat tiles: "+{xp} XP" (mint), "{streak} দিন স্ট্রিক" (amber), "{correct}/{total} সঠিক উত্তর" (lilac).
- "আপনি যা তৈরি করলেন" — the lesson's `outcomes` list with checks.
- CTA "পরের লেসন: {title}"; secondary "হোমে ফিরুন" and "শেয়ার করুন" (Android share sheet with a text like "আমি AI পথ অ্যাপে আজ '{title}' শেষ করলাম।").

### 4.9 `prompts` — প্রম্পট লাইব্রেরি
- H1 + bookmark icon button (shows saved prompts).
- Search field (pill, 52dp) — searches title, text and tags in the current language.
- Category chips (single select): সব, আয়, পড়াশোনা, পেশা, দৈনন্দিন.
- Prompt cards: category pill, copy icon button (44dp), title, 2-line preview. Tap card → bottom sheet with full prompt, `[fields]` highlighted, buttons "কপি", "ChatGPT-তে খুলুন", "Gemini-তে খুলুন", bookmark toggle.
- Floating nav (active = প্রম্পট).

### 4.10 `mentor` — AI মেন্টর (Phase 2 feature)
- **Demo:** open a bottom sheet "AI মেন্টর শীঘ্রই আসছে। এখন লেসনের প্রম্পট কপি করে নিজের ChatGPT বা Gemini-তে ব্যবহার করুন।" + button "ঠিক আছে". Optional: "আমাকে জানাবেন" toggle saved locally (to measure interest).
- **Phase 2 design (already on canvas):** header with mascot avatar, "পথিক · আপনার AI মেন্টর", "প্রিমিয়াম" badge; chat bubbles (mentor white left, user teal right); quick-reply chips; quota line "আজ আরও {n}টি প্রশ্ন করতে পারবেন · AI ভুল করতে পারে, যাচাই করে নিন"; input + black send button. Mentor knows which lesson the user came from.

### 4.11 `progress` — অগ্রগতি
- H1 "আমার অগ্রগতি" + toggle সপ্তাহ/মাস.
- 3 tiles: মোট XP, এই সপ্তাহে (minutes), লেসন শেষ.
- Bar chart "প্রতিদিন শেখার সময়" (7 bars Sat→Fri, today in teal, others mint, value label on top, "–" for zero). Draw with Compose Canvas; no chart library needed.
- "পিলার অনুযায়ী" — progress bars per started pillar, in pillar colours.
- Badges row (see 8.4). Floating nav (active = অগ্রগতি).

### 4.12 `premium` — প্রিমিয়াম (Phase 3 feature)
- **Demo:** same "শীঘ্রই আসছে" sheet; record "interested" tap locally.
- **Phase 3 design (on canvas):** close circle, "আগের কেনা প্ল্যান ফেরত আনুন" (restore purchases), black sparkle tile, H1 "AI পথ প্রিমিয়াম", benefits list (more mentor questions, all tracks, AI feedback on practice, certificate, no ads), two plan cards (বাৎসরিক with "সাশ্রয়ী" badge + "৭ দিন ফ্রি"; মাসিক "যেকোনো সময় বাতিল"), CTA, footnote "Google Play-এর মাধ্যমে পেমেন্ট। ফ্রি অংশ সবসময় ফ্রি থাকবে।" Prices come from Play Billing (never hard-coded).

### 4.13 `settings` — সেটিংস (no canvas board; simple list)
Name (optional, local), language, daily goal, reminder on/off + time picker, "মতামত দিন" (opens Google Form URL from `config.json`), "AI পথ সম্পর্কে" (honesty statement: "এই অ্যাপ আয়ের নিশ্চয়তা দেয় না…"), app version.

---

## 5. Design system

### 5.1 Colour tokens
| Token | Hex | Use |
| --- | --- | --- |
| `bg` | `#F3F4F1` | Screen background |
| `surface` | `#FFFFFF` | Cards, nav, inputs |
| `surfaceMuted` | `#ECEBE6` | Locked rows, empty bars |
| `ink` | `#14161A` | Main text, selected chips, dark prompt card |
| `inkSoft` | `#45484E` | Secondary text on white |
| `muted` | `#5B5F66` | Captions (passes 4.5:1 on bg) |
| `divider` | `#E1DFD8` | Progress tracks, borders |
| `primary` | `#0F766E` | Buttons, active nav, correct |
| `primaryDark` | `#0B4F4A` | Text on mint |
| `onPrimary` | `#FFFFFF` | |
| `earnTint` / `earnInk` | `#DDF1EC` / `#0F766E` | Pillar earn |
| `studyTint` / `studyInk` | `#E9E4FA` / `#5B45C2` | Pillar study, quiz card |
| `proTint` / `proInk` | `#FCE7DA` / `#B4501F` | Pillar pro |
| `dailyTint` / `dailyInk` | `#DCEBFA` / `#1D5FA8` | Pillar daily |
| `streakTint` / `streakInk` / `flame` | `#FEF0D7` / `#B45309` / `#F59E0B` | Streak, Pro tip |
| `error` / `errorTint` | `#C2410C` / `#FCE7DA` | Wrong answer |
| `promptCard` / `onPromptCard` / `promptLabel` | `#14161A` / `#F2F1EC` / `#9FD4CD` | Prompt card |

Dark theme: not in demo. Keep all colours in `AppColors` so dark mode is a later swap.

### 5.2 Typography
| Style | Size / weight / line height | Use |
| --- | --- | --- |
| display | 28sp / ExtraBold / 1.3 | Welcome, onboarding H1 |
| h1 | 24–26sp / ExtraBold / 1.35 | Screen titles, lesson title |
| h2 | 18sp / ExtraBold / 1.4 | Section titles |
| title | 15–16sp / Bold | Card titles |
| body | 15sp / Regular / 1.6 | Lesson text |
| label | 13–14sp / SemiBold–Bold | Buttons, chips |
| caption | 12sp / Medium | Meta |
| micro | 11sp / SemiBold | Day labels, badges |

Fonts (both SIL Open Font License, bundle in `res/font`):
- **Hind Siliguri** (400/500/600/700) — used for the whole UI when app language is `bn` (it includes Latin glyphs too).
- **Plus Jakarta Sans** (400–800) — used when app language is `en`.
Pick the `FontFamily` from the current locale in `AppTheme`. Do not rely on system fallback for Bangla glyphs.

### 5.3 Shape, spacing, elevation
- Radius: pill buttons/chips/nav = full; cards 24dp; hero cards 28–32dp; icon buttons 48dp circles.
- Spacing: 4dp grid; screen padding 20dp (16 for welcome/nav); section gap 16–22dp; list gap 8–12dp.
- Elevation: flat cards (no shadow). Only the floating nav and FAB have a soft shadow (y 10dp, blur 28dp, 12–22% black).
- Touch targets ≥ 48dp. Buttons 46–58dp tall.
- Icons: outline, 1.9–2.2 stroke, 20–24dp (Material Symbols Rounded or custom vectors). No emoji in UI.

### 5.4 Components to build (`ui/components`)
`PillButton`, `CircleIconButton`, `SegmentedToggle`, `SelectableCard`, `ChoiceChip`, `ProgressBar`, `SegmentedProgress`, `StreakWeekStrip`, `ContinueCard`, `PillarCard`, `LessonRow (done/current/locked)`, `PromptCard (dark)`, `PromptListCard`, `TipCard`, `QuizOption`, `FeedbackCard`, `StatTile`, `BarChartWeek`, `Badge`, `FloatingNavBar`, `MentorFab`, `ComingSoonSheet`, `Mascot (vector)`.

### 5.5 Motion
- Screen transitions: 250 ms fade + 8% slide.
- Selected states: 150 ms colour/border.
- Quiz answer: 120 ms scale 0.98 → 1, light haptic.
- Done screen: mascot 600 ms scale-in, XP count-up 800 ms. Respect "Remove animations" system setting.

---

## 6. Content system

### 6.1 The 12-part lesson template
| # | Part | JSON field |
| --- | --- | --- |
| 1 | Goal | `goal` |
| 2 | Why it matters | `why` |
| 3 | Step-by-step guide | `steps[]` |
| 4 | Copy-ready prompt | `prompt` (+ `promptStep` index) |
| 5 | Free path | `freePath` |
| 6 | Paid path | `paidPath` |
| 7 | Pro tips | `proTips[]` |
| 8 | Real-life example | `example` |
| 9 | Practice task | `practice[]` |
| 10 | Quiz | `quiz[]` |
| 11 | Earning link / next lesson | `earningLink`, `outcomes[]`, `doneMessage` |
| 12 | Honesty note | `honesty[]` |

### 6.2 Files in the APK
```
app/src/main/assets/content/
  catalog.json                 # pillars, tracks, lesson ids, order, minutes, free flag (language-neutral)
  config.json                  # feedback form URL, AI app URLs, feature flags
  bn/
    pillars.json               # names, subtitles
    tracks.json                # titles, outcomes
    lessons/earn.basics.04.json
    prompts.json
  en/
    ... same file names and ids ...
```
Rules:
- Ids are language-neutral and never change once shipped (progress is saved by id).
- `bn` and `en` must contain the same ids. Missing file in a locale → load `en` and mark the lesson "English".
- Adding a language later (`hi`, `ms`, `id`) = add a folder + `values-xx/strings.xml`. No code change.

### 6.3 `catalog.json` (shape)
```json
{
  "version": 1,
  "pillars": [
    { "id": "earn", "order": 1, "tracks": ["earn.basics", "earn.writing", "earn.design", "earn.video"] },
    { "id": "study", "order": 2, "tracks": ["study.smart"] },
    { "id": "pro", "order": 3, "tracks": ["pro.teacher"] },
    { "id": "daily", "order": 4, "tracks": ["daily.assistant"] }
  ],
  "tracks": [
    {
      "id": "earn.basics", "pillar": "earn", "order": 1, "isFree": true,
      "interests": ["freelance", "video", "design", "writing"],
      "lessons": [
        { "id": "earn.basics.01", "minutes": 5, "level": "beginner" },
        { "id": "earn.basics.02", "minutes": 6, "level": "beginner" },
        { "id": "earn.basics.03", "minutes": 6, "level": "beginner" },
        { "id": "earn.basics.04", "minutes": 7, "level": "beginner" },
        { "id": "earn.basics.05", "minutes": 8, "level": "beginner" },
        { "id": "earn.basics.06", "minutes": 6, "level": "beginner" }
      ]
    }
  ]
}
```

### 6.4 Lesson file (shape)
```json
{
  "id": "earn.basics.04",
  "schema": 1,
  "title": "string",
  "goal": "string",
  "why": "string",
  "steps": [ { "title": "string", "body": "string" } ],
  "promptStep": 1,
  "prompt": "string with [placeholders]",
  "freePath": {
    "tools": [ { "kind": "text|design|video|other", "label": "string", "names": "string" } ],
    "limits": "string"
  },
  "paidPath": { "adds": "string", "whenToBuy": "string", "priceNote": "string" },
  "proTips": ["string"],
  "example": { "isIllustrative": true, "body": "string" },
  "practice": ["string"],
  "quiz": [
    { "q": "string", "hint": "string", "options": ["string", "string"], "answer": 1, "explain": "string", "wrongExplain": "string" }
  ],
  "outcomes": ["string"],
  "doneMessage": "string",
  "earningLink": "string",
  "nextLessonId": "earn.basics.05",
  "honesty": ["string"]
}
```
`answer` is a 0-based index. Full Bangla and English versions of `earn.basics.04` are in section 15.

### 6.5 Content validator (must run in CI)
A small Kotlin/JVM unit test (or Gradle task) that fails the build if:
- a lesson id in `catalog.json` has no `en` file;
- `bn` and `en` ids differ (warning, not failure, so English-only lessons are allowed);
- any `quiz[].answer` is out of range, any quiz has < 2 options;
- `promptStep` is out of range;
- JSON does not parse into the data classes.

---

## 7. Technical architecture (Kotlin)

### 7.1 Stack
| Concern | Choice |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 (custom theme from section 5) |
| Navigation | Navigation Compose (type-safe routes) |
| DI | Hilt |
| JSON | kotlinx.serialization |
| Local settings | DataStore (Preferences) |
| Progress data | Room |
| Async | Coroutines + Flow |
| Background | WorkManager (daily reminder) |
| Images | Vector drawables only in demo |
| Build | Gradle Kotlin DSL + version catalog (`libs.versions.toml`) |
| Min SDK | 24 (Android 7.0) to reach older phones |
| Target SDK | The level Google Play currently requires (check before release) |
| JDK | 17 |

Use the latest stable versions of AGP, Kotlin, Compose BOM and libraries when the project is created. Do not add libraries that are not listed here without a reason in the PR description.

### 7.2 Pattern
MVVM with unidirectional data flow: `Screen (Compose) ← UiState (StateFlow) ← ViewModel ← Repository ← DataSource`. ViewModels expose one `StateFlow<UiState>` and take `UiEvent`s. No business logic in Composables.

### 7.3 Package layout (single `app` module for the demo)
```
com.aipath.app
├─ AiPathApp.kt                 # @HiltAndroidApp
├─ MainActivity.kt
├─ navigation/                  # routes, NavHost, bottom nav
├─ ui/theme/                    # AppColors, AppTypography, AppShapes, AppTheme
├─ ui/components/               # section 5.4
├─ feature/
│  ├─ onboarding/               # welcome, goal, interests
│  ├─ home/
│  ├─ path/
│  ├─ lesson/
│  ├─ quiz/
│  ├─ done/
│  ├─ prompts/
│  ├─ progress/
│  ├─ mentor/                   # coming-soon sheet in demo
│  ├─ premium/                  # coming-soon sheet in demo
│  └─ settings/
├─ data/
│  ├─ content/                  # ContentRepository, AssetContentSource, models
│  ├─ progress/                 # Room db, dao, ProgressRepository
│  ├─ prefs/                    # UserPrefsRepository (DataStore)
│  └─ reminders/                # ReminderWorker, ReminderScheduler
├─ domain/                      # XpRules, StreakCalculator, UnlockRules, Recommender
└─ util/                        # BanglaNumbers, Clipboard, AiAppLauncher, TimeProvider
```

### 7.4 Repository interfaces (designed for the backend swap)
```kotlin
interface ContentRepository {
    fun catalog(): Flow<Catalog>
    suspend fun lesson(id: String, locale: AppLocale): LessonResult // Ok(lesson, isFallback) | Missing | Broken
    fun prompts(locale: AppLocale): Flow<List<PromptItem>>
}

interface ProgressRepository {
    fun progress(): Flow<ProgressSnapshot>          // xp, streak, minutes per day, lesson states, badges
    suspend fun startLesson(id: String)
    suspend fun savePart(id: String, part: Int)
    suspend fun setPractice(id: String, index: Int, done: Boolean)
    suspend fun recordAnswer(id: String, q: Int, correct: Boolean)
    suspend fun completeLesson(id: String, minutesSpent: Int): CompletionResult
}

interface UserPrefsRepository {
    val prefs: Flow<UserPrefs>  // onboardingDone, goal, interests, dailyMinutes, locale, reminderTime, name
    suspend fun update(transform: (UserPrefs) -> UserPrefs)
}
```
Demo implementations: `AssetContentRepository`, `RoomProgressRepository`, `DataStoreUserPrefsRepository`. Phase 1 adds `RemoteContentRepository` (cache-first) and a sync layer; screens do not change.

### 7.5 Room schema (demo)
```
lesson_progress(lessonId TEXT PK, status TEXT, lastPart INT, practiceMask INT, correct INT, total INT,
                xp INT, startedAt LONG, completedAt LONG?)
daily_activity(date TEXT PK /* yyyy-MM-dd local */, minutes INT, lessonsDone INT, xp INT)
bookmarks(promptId TEXT PK, createdAt LONG)
badges(badgeId TEXT PK, earnedAt LONG)
```
Add a `syncedAt LONG?` column to `lesson_progress` and `daily_activity` now, so Phase 1 sync needs no migration of meaning.

### 7.6 AI app launcher (`util/AiAppLauncher`)
1. Copy prompt to clipboard (`ClipboardManager`), show snackbar "প্রম্পট কপি হয়েছে। AI অ্যাপে পেস্ট করুন।"
2. Open the target with `Intent.ACTION_VIEW`:
   - ChatGPT: `https://chatgpt.com/`
   - Gemini: `https://gemini.google.com/app`
   If the official app is installed and handles the link, Android opens it; otherwise the browser opens.
3. URLs live in `config.json` so they can change without code. Prefilling the prompt through a URL parameter is optional: only add it after testing that it works; the clipboard path must always work.

---

## 8. Data, rules and logic

### 8.1 XP
| Action | XP |
| --- | --- |
| Lesson completed (first time) | +20 |
| Correct quiz answer (first attempt only) | +10 each |
| Replaying a lesson | 0 |
Example: lesson + 3 of 4 correct = 50 XP (matches the design).

### 8.2 Streak
- A day counts when at least 1 lesson is completed that local calendar day (device time zone).
- `current` = consecutive counted days ending today or yesterday; if the last counted day is older than yesterday, `current = 0`.
- Keep `longest`. Week strip shows Saturday → Friday of the current week.
- `StreakCalculator` is pure Kotlin with an injected `TimeProvider` and is unit-tested (month/year boundaries, time zone change, first day).

### 8.3 Daily goal
`dailyMinutes` 5 → 1 lesson, 10 → 2 lessons, 15 → 3 lessons. Home chip shows "আজ {done}/{goal} লেসন". Minutes = time on lesson + quiz screens, capped at 20 per lesson.

### 8.4 Badges (demo)
| Id | Bangla name | Rule |
| --- | --- | --- |
| `first_lesson` | প্রথম লেসন | 1 lesson completed |
| `streak_3` / `streak_5` / `streak_7` | ৩/৫/৭ দিনের স্ট্রিক | streak reached |
| `first_prompt` | প্রথম প্রম্পট | first copy/open of a prompt |
| `first_offer` | প্রথম অফার লেখা | `earn.basics.04` practice fully ticked |
| `track_done` | ট্র্যাক সম্পন্ন | all lessons in any track |

### 8.5 Unlock and recommendation
- Inside a track, lesson n+1 unlocks when lesson n is completed. Lesson 1 of every track is open.
- Continue card = first not-completed lesson of the last track the user opened; if none, first lesson of the goal pillar.
- Interests reorder tracks: tracks whose `interests` overlap the user's interests come first in the pillar list.

### 8.6 Reminders
- `ReminderWorker` (WorkManager periodic, daily, near the chosen time, default 20:00).
- Skip if today's goal is already met.
- Copy rotates, e.g. "আজকের ৭ মিনিট বাকি। স্ট্রিক ধরে রাখুন!" / "পরের লেসন: {title}". Never guilt-tripping.
- Tap opens Home. Respect notification permission; if denied, Settings shows how to enable.

### 8.7 Privacy (demo)
No account, no network calls, nothing leaves the phone. Play Console "Data safety": no data collected. The only external links are the AI app URLs, the feedback Google Form and the share sheet. Add a short privacy policy page (required for Play) stating this.

---

## 9. Language and Bangla typography

- App language toggle (বাংলা/English) uses per-app locale (`AppCompatDelegate.setApplicationLocales`). Content locale follows app locale; the lesson screen can switch one lesson's language.
- UI strings in `res/values/strings.xml` (bn as default, since the main audience is Bangla) and `res/values-en/strings.xml`.
- Numbers: show Bangla digits (০–৯) in `bn` for counts, XP, minutes, dates. Use a `BanglaNumbers.format(Int)` helper that maps digits explicitly (do not depend on device locale data).
- Bangla line height ≥ 1.5× font size; never set fixed heights on text containers; allow 2+ lines for every title.
- Test with the system font size at 130% and 200%.
- Plurals/ordinals: Bangla UI uses "{n}টি", "{n} দিন", "{n} মিনিট" patterns; keep them in string resources with placeholders.

---

## 10. Accessibility and performance

- Every icon-only button has a `contentDescription` in the current language.
- Text contrast ≥ 4.5:1 (tokens above pass on their backgrounds).
- Colour is never the only signal (quiz uses icon + text; locked rows use a lock icon).
- TalkBack order follows visual order; the floating nav is announced as "নেভিগেশন".
- Performance targets on a 2 GB RAM phone: cold start < 2.5 s, lesson open < 300 ms, 60 fps scroll.
- APK size target < 15 MB (vectors, 2 font families, no video).
- Enable R8/minify for release builds.

---

## 11. Testing, CI and getting the APK

### 11.1 Tests
- Unit: `StreakCalculator`, `XpRules`, `UnlockRules`, `Recommender`, `BanglaNumbers`, content parsing + validator (6.5).
- UI (Compose test): onboarding happy path; lesson → quiz → done awards correct XP; locked lesson shows snackbar; language toggle switches strings.
- Manual checklist before sending to testers: every demo screen in bn and en, font scale 200%, airplane mode, notification permission denied, small screen (360×640).

### 11.2 GitHub Actions — build APK on every push
Create `.github/workflows/android.yml`:
```yaml
name: Android CI
on:
  push:
    branches: [ main ]
  pull_request:
  workflow_dispatch:
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
      - uses: gradle/actions/setup-gradle@v4
      - name: Unit tests + content validator
        run: ./gradlew testDebugUnitTest
      - name: Build debug APK
        run: ./gradlew assembleDebug
      - uses: actions/upload-artifact@v4
        with:
          name: ai-path-debug-apk
          path: app/build/outputs/apk/debug/*.apk
```
How to download: GitHub repo → **Actions** tab → latest run → **Artifacts** → `ai-path-debug-apk` (zip with the APK). Share that APK with testers (Google Drive / Telegram). Testers must allow "Install unknown apps".

For a release build later: create a keystore locally, store it and its passwords as GitHub **Secrets**, never commit them. Add a separate `release.yml` that runs `bundleRelease` for Play.

### 11.3 Demo testing plan
| Round | Who | What to show | What to watch |
| --- | --- | --- | --- |
| 1 | 2–3 people | The clickable design canvas | Do they understand the app in 1 minute? Which pillar do they pick? |
| 2 | 4–5 people | APK, you sit beside them | Where they get stuck; do not explain unless asked |
| 3 | 10–15 people | APK for one week | Lessons finished, came back next day, practice ticked, "শীঘ্রই আসছে" taps on Mentor/Premium |

Questions for the feedback form: easy to understand? lesson length right? was Free/Paid useful? did you actually run the prompt? what topic next? would you pay monthly, how much?

Go to Play Store when most round-3 testers finish 3+ lessons and come back on at least 3 days.

### 11.4 Publishing to Google Play (when ready)
- One-time developer registration fee (US$25 at the time of writing).
- New personal developer accounts must run a closed test with a minimum number of testers for a minimum number of days before production; check the current rule in Play Console.
- Needed: app icon, feature graphic, screenshots (use the design), short + full description in bn and en, privacy policy URL, Data safety form, content rating.

---

## 12. Milestones (build order for the coding agent)

Work one milestone per branch/PR. Each PR: builds in CI, tests pass, screenshots in the PR description.

**M1 — Project skeleton**
Gradle Kotlin DSL + version catalog, Hilt, Compose, Navigation, `AppTheme` with tokens (5.1–5.3), both font families, bn/en string files, empty screens for every route, floating nav + FAB, GitHub Actions workflow (11.2). ✅ Done when the debug APK downloads from Actions and you can tap through all tabs.

**M2 — Content layer**
Assets structure (6.2), data classes, `AssetContentRepository`, locale fallback, content validator test, seed files from section 15 (lesson 04 complete; other lessons with titles + minimal valid content until written).

**M3 — Onboarding + prefs**
Welcome, Goal, Interests, DataStore prefs, first-run routing, language toggle, notification permission request.

**M4 — Learning loop**
Path screen with unlock rules, Lesson player (5 parts, prompt card, free/paid toggle, practice checklist), Quiz, Done screen, Room progress, XP and streak logic + unit tests.

**M5 — Home + Progress**
Home (greeting, streak strip, continue card, pillars), Progress (tiles, Canvas bar chart, pillar bars, badges).

**M6 — Prompts + launcher**
Prompt library (search, chips, bookmarks, detail sheet), `AiAppLauncher`, first-prompt badge.

**M7 — Reminders, settings, coming-soon**
WorkManager reminder, Settings screen, Mentor/Premium coming-soon sheets with "interested" flag, feedback form link, share.

**M8 — Polish + test build**
Motion (5.5), accessibility pass (10), font-scale + small-screen fixes, R8 on release, manual checklist (11.1). Tag `v0.1.0-demo`.

---

## 13. Backend roadmap (after the demo is validated)

Order matters: each phase only starts when the previous one shows users want more.

### Phase 1 — Accounts, sync and Admin Panel
**Goal:** add lessons without releasing a new APK; keep progress across phones.

| Piece | Choice | Why |
| --- | --- | --- |
| Backend | Supabase (Postgres + Auth + Storage + Edge Functions) | Has a free tier; one service for DB, login and files |
| Login | Google sign-in + email OTP; **optional** (app still works without login) | Low friction |
| Admin Panel | Next.js web app on a free hosting tier, Supabase auth with `admin`/`editor` roles | You add and edit lessons from a browser |
| App | `RemoteContentRepository` (cache-first, falls back to bundled assets), `SyncWorker` for progress | Offline still works |

**Database (main tables)**
```sql
-- content
pillars(id text pk, sort int, tint text, ink text)
tracks(id text pk, pillar_id text ref pillars, sort int, is_free bool, interests text[])
lessons(id text pk, track_id text ref tracks, sort int, minutes int, level text,
        is_free bool, status text check (status in ('draft','review','published')),
        version int, updated_at timestamptz)
lesson_translations(lesson_id text ref lessons, locale text, content jsonb, version int,
        updated_at timestamptz, primary key (lesson_id, locale))
prompts(id text pk, category text, sort int, status text)
prompt_translations(prompt_id text, locale text, title text, body text, tags text[],
        primary key (prompt_id, locale))
content_releases(id bigserial pk, locale text, version int, published_at timestamptz)

-- users
profiles(id uuid pk ref auth.users, display_name text, locale text, goal text,
         interests text[], daily_minutes int, reminder_time text, created_at timestamptz)
lesson_progress(user_id uuid, lesson_id text, status text, last_part int, practice_mask int,
         correct int, total int, xp int, completed_at timestamptz, updated_at timestamptz,
         primary key (user_id, lesson_id))
daily_activity(user_id uuid, day date, minutes int, lessons_done int, xp int,
         primary key (user_id, day))
bookmarks(user_id uuid, prompt_id text, created_at timestamptz, primary key (user_id, prompt_id))
badges(user_id uuid, badge_id text, earned_at timestamptz, primary key (user_id, badge_id))
feedback(id bigserial pk, user_id uuid null, lesson_id text null, rating int, text text, created_at timestamptz)
```
**Security rules (Row Level Security)**
- Content tables: anyone can `select` rows with `status = 'published'`; only `admin`/`editor` can write.
- User tables: a user can read/write only rows where `user_id = auth.uid()`.
- Never put a service key in the app. The app uses the public anon key + RLS only.

**Content sync**
1. App calls `GET content manifest?locale=bn` → list of `{lessonId, version}`.
2. Downloads only changed lesson JSON, stores in a local cache table, validates with the same data classes.
3. On parse failure keep the old version (never break a lesson).

**Admin Panel features**
- Lesson editor with the 12-part template, `bn` and `en` side by side, live phone preview.
- "AI দিয়ে ড্রাফট" button: server-side call to an LLM with the lesson template; result is always saved as `draft` for human review.
- Status flow Draft → Review → Published; publishing bumps `version`.
- Prompt library editor, track ordering, simple stats (lesson completions, drop-off part).

**Phase 1 exit criteria:** you publish a new lesson from the browser and it appears in the app without an update.

### Phase 2 — AI Mentor
**Goal:** answer learners' questions in context of their lesson, at a controlled cost.

- Edge Function `mentor-chat` (auth required): receives `{lessonId, locale, messages[]}`; adds a system prompt with the lesson content, the honesty rules and the app's tone; calls the LLM provider; streams the reply.
- **API keys only on the server** (function secrets).
- Quotas: free users N questions/day (e.g. 3), premium higher; enforced server-side in `mentor_usage(user_id, day, count)`.
- Cost guards: max input/output tokens per request, short conversation window (last ~6 turns), cheaper model by default, remote kill switch in `config`, daily spend alert.
- Safety: refuse harmful requests, no promises of income, remind "AI ভুল করতে পারে, যাচাই করে নিন", report button on each answer.
- Privacy: store usage counts, not chat text, unless the user opts in to "help improve".
- Phase 2 also enables **AI feedback on practice tasks** (premium): user pastes their offer/sample text → structured feedback against the lesson checklist.

### Phase 3 — Premium (Google Play Billing)
- Products: monthly and yearly auto-renewing subscriptions; yearly with a free trial; local pricing per country set in Play Console.
- App: Google Play Billing Library (or RevenueCat as a wrapper). Show prices from the store, never hard-coded.
- Server: Edge Function `billing-verify` checks the purchase token with the Google Play Developer API and writes `entitlements(user_id, product_id, status, expires_at, token_hash)`; Real-time Developer Notifications (Pub/Sub → webhook) keep status current.
- App reads entitlement from the server (cached), never trusts only the client.
- Free stays free: every pillar keeps its first track free.
- Google's service fee on subscriptions applies; check the current rate for Bangladesh in Play Console before setting prices.

### Phase 4 — Growth
- New languages: `hi`, then `ms`, `id`, other Asia-Pacific markets (content folders + translations + localized Play listing).
- Certificates (verifiable link per completed track).
- Rewarded ads for free users (optional, never mid-lesson).
- B2B: institution dashboard (colleges, training centres) with group progress.
- Community (moderated) and a job/gig board — only after strong retention.
- Dark theme, iOS (consider Kotlin Multiplatform for shared logic at that point).

### Rough timeline (estimate, part-time solo developer with an AI coding agent)
| Phase | Estimate |
| --- | --- |
| Demo v0.1 (M1–M8) | 3–5 weeks |
| Tester rounds 1–3 | 2–3 weeks |
| Phase 1 | 3–4 weeks |
| Phase 2 | 2–3 weeks |
| Phase 3 | 2–3 weeks |

---

## 14. Risks and mitigations

| Risk | Mitigation |
| --- | --- |
| "Earn with AI" sounds like a scam | Honesty notes in every lesson, no income numbers, real user stories only after consent |
| Content goes stale (tools, prices change) | Prices never in content; `updated_at` per lesson; quarterly review list |
| Low retention after first week | Short lessons, daily goal, streak, outcome-based lessons; measure in round 3 before backend work |
| AI mentor costs explode | Server-side quotas, token caps, kill switch, cheaper model |
| Bangla rendering issues on old phones | Bundled Hind Siliguri, line-height rules, font-scale tests |
| Play policy (misleading claims, billing) | No guaranteed-income language in listing or app; Play Billing for digital subscriptions |
| Translation quality for new languages | Native reviewer per language before release |

---

## 15. Seed content

### 15.1 `bn/lessons/earn.basics.04.json`
```json
{
  "id": "earn.basics.04",
  "schema": 1,
  "title": "ফ্রি AI দিয়ে আপনার প্রথম ফ্রিল্যান্স সার্ভিস",
  "goal": "এই লেসন শেষে আপনি বিক্রি করা যায় এমন একটা ছোট সার্ভিস বেছে নেবেন, AI দিয়ে তার একটা নমুনা কাজ বানাবেন, আর প্রথম অফারটি লিখে ফেলবেন।",
  "why": "অনেকে মাসের পর মাস AI টুল শেখেন, কিন্তু একটা টাকাও আয় করেন না। কারণ ক্লায়েন্ট টুল কেনে না, কেনে ফলাফল। \"আমি ChatGPT পারি\" বললে কেউ টাকা দেয় না। \"আমি আপনার পেজের জন্য প্রতি সপ্তাহে ৭টি পোস্ট বানিয়ে দেব\" বললে দেয়।",
  "steps": [
    { "title": "নিজের পুঁজি লিখুন", "body": "আপনার দক্ষতা, কোন ভাষা জানেন, কোন বিষয়ে আগ্রহ, আর দিনে কত ঘণ্টা দিতে পারবেন।" },
    { "title": "AI দিয়ে ৫টি আইডিয়া বের করুন", "body": "নিচের প্রম্পটটি কপি করে যেকোনো ফ্রি AI চ্যাটবটে দিন। বন্ধনীর জায়গায় নিজের তথ্য বসান।" },
    { "title": "একটা বাছাই করুন", "body": "তিনটা প্রশ্নে যাচাই করুন: কেউ কি এটা কিনবে? আমি কি এটা ভালোভাবে পারব? তিন দিনের মধ্যে ডেলিভারি দিতে পারব?" },
    { "title": "৩টি নমুনা কাজ বানান", "body": "কাল্পনিক কোনো ব্যবসার জন্য বানালেও চলবে। এগুলোই আপনার প্রথম পোর্টফোলিও।" },
    { "title": "অফার লিখুন", "body": "কী দেবেন, কত দিনে দেবেন, কত দাম, তিন লাইনে।" },
    { "title": "প্রথম ৫ জনের কাছে যান", "body": "পরিচিত দোকান, এলাকার Facebook পেজ, বা মার্কেটপ্লেসে।" }
  ],
  "promptStep": 1,
  "prompt": "আমি বাংলাদেশে থাকি। আমার দক্ষতা: [আপনার দক্ষতা]। আমি দিনে [২] ঘণ্টা সময় দিতে পারি। AI টুল ব্যবহার করে আমি বিক্রি করতে পারি এমন ৫টি ছোট অনলাইন সার্ভিসের আইডিয়া দাও। প্রতিটির জন্য বলো: কে কিনবে, একটা কাজ শেষ করতে কত সময় লাগবে, আর কোন ফ্রি টুল লাগবে।",
  "freePath": {
    "tools": [
      { "kind": "text", "label": "লেখা", "names": "ChatGPT, Gemini বা Claude-এর ফ্রি ভার্সন" },
      { "kind": "design", "label": "ডিজাইন", "names": "Canva-র ফ্রি ভার্সন" },
      { "kind": "video", "label": "ভিডিও", "names": "CapCut-এর ফ্রি ভার্সন" }
    ],
    "limits": "দিনে মেসেজের সংখ্যা সীমিত, কিছু উন্নত ফিচার বন্ধ। তাই কাজ ছোট রাখুন আর প্রম্পট গুছিয়ে লিখুন।"
  },
  "paidPath": {
    "adds": "লম্বা কাজ, বেশি মেসেজ, ভালো মানের ছবি ও ভিডিও, দ্রুত উত্তর।",
    "whenToBuy": "প্রথম ২–৩টি পেইড অর্ডার পাওয়ার পর, যখন আয় দিয়েই টুলের খরচ ওঠে। তার আগে নয়।",
    "priceNote": "দাম টুলভেদে আলাদা, আর প্রায়ই বদলায়। কেনার আগে টুলের ওয়েবসাইটে দেখে নিন।"
  },
  "proTips": [
    "সার্ভিস যত নির্দিষ্ট, বিক্রি তত সহজ। \"সোশ্যাল মিডিয়া ম্যানেজমেন্ট\" নয়, বলুন \"কাপড়ের দোকানের জন্য সপ্তাহে ৭টি পোস্ট\"।",
    "AI-এর লেখা কখনো হুবহু দেবেন না। নিজে পড়ে, ঠিক করে, নিজের ছোঁয়া দিন।",
    "কাজে লাগা প্রম্পটগুলো একটা খাতায় জমিয়ে রাখুন। পরের কাজ অর্ধেক সময়ে হবে।",
    "সময়ের আগে ডেলিভারি দিন, আর কাজ শেষে ক্লায়েন্টের কাছে রিভিউ চান।"
  ],
  "example": {
    "isIllustrative": true,
    "body": "রাকিব চট্টগ্রামের একজন কলেজছাত্র। আগে তিনি শুধু ফোনে Canva চালাতে পারতেন। প্রম্পট দিয়ে আইডিয়া বের করে তিনি বেছে নিলেন \"ছোট দোকানের Facebook পোস্ট\"। এলাকার একটা কাপড়ের দোকানের জন্য তিনটা নমুনা পোস্ট বানিয়ে দোকানদারকে দেখালেন। দোকানদার প্রতি সপ্তাহে ৭টি পোস্টের জন্য মাসিক চুক্তিতে রাজি হলেন। রাকিব পুরো কাজ করেছেন শুধু ফ্রি টুল দিয়ে।"
  },
  "practice": [
    "প্রম্পট দিয়ে ৫টি সার্ভিস আইডিয়া বের করেছি",
    "তিন প্রশ্নে যাচাই করে একটি বেছে নিয়েছি",
    "অন্তত ১টি নমুনা কাজ বানিয়েছি",
    "তিন লাইনের অফার লিখেছি"
  ],
  "quiz": [
    { "q": "ক্লায়েন্ট আসলে কী কেনে?", "hint": "টাকা দেওয়ার আগে ক্লায়েন্ট কী দেখতে চায়, ভাবুন।", "options": ["AI টুল", "ফলাফল", "সার্টিফিকেট"], "answer": 1, "explain": "ক্লায়েন্ট তার সমস্যার সমাধান চায়। কোন টুলে হলো, সেটা তার কাছে গৌণ।", "wrongExplain": "টুল বা সার্টিফিকেট নয়, ক্লায়েন্ট দেখে কাজটা তার সমস্যা মেটাল কিনা।" },
    { "q": "কোনটা ভালো সার্ভিসের নাম?", "hint": "যেটা দেখে ক্লায়েন্ট সহজে বুঝবে আপনি কী দেবেন।", "options": ["\"আমি সব ধরনের ডিজাইন করি\"", "\"রেস্টুরেন্টের জন্য মাসে ১২টি মেনু পোস্ট\""], "answer": 1, "explain": "নির্দিষ্ট সার্ভিস ক্লায়েন্ট সহজে বোঝে আর বিশ্বাস করে। কাকে, কী, কতটুকু দেবেন, সবই নামে বলা আছে।", "wrongExplain": "\"সব ধরনের\" বললে ক্লায়েন্ট বুঝতে পারে না আপনি ঠিক কী দেবেন। নির্দিষ্ট করে বলুন।" },
    { "q": "পেইড AI টুল কখন কেনা উচিত?", "hint": "খরচটা কোথা থেকে আসবে?", "options": ["শেখা শুরুর দিনেই", "প্রথম কয়েকটা পেইড অর্ডারের পর"], "answer": 1, "explain": "আগে ফ্রি টুলে আয় শুরু করুন, তারপর আয় দিয়ে আপগ্রেড করুন।", "wrongExplain": "শুরুতেই টাকা খরচ করলে ঝুঁকি বাড়ে। ফ্রি টুলেই প্রথম কাজ করা যায়।" },
    { "q": "AI-এর লেখা ক্লায়েন্টকে দেওয়ার আগে কী করবেন?", "hint": "AI কি সবসময় ঠিক লেখে?", "options": ["হুবহু পাঠিয়ে দেব", "পড়ে, ভুল ঠিক করে, নিজের মতো করে নেব"], "answer": 1, "explain": "AI ভুল করতে পারে, আর আপনার নিজের ছোঁয়াই কাজের মান বাড়ায়।", "wrongExplain": "হুবহু পাঠালে ভুল থেকে যেতে পারে, আর কাজটা আপনার নিজের মনে হবে না।" }
  ],
  "outcomes": ["১টি সার্ভিস বাছাই", "১টি নমুনা কাজ", "৩ লাইনের প্রথম অফার"],
  "doneMessage": "দারুণ! আপনি আয়ের প্রথম ভিত তৈরি করে ফেললেন।",
  "earningLink": "এই লেসনে আপনি আয়ের প্রথম ভিত তৈরি করলেন: একটা সার্ভিস, একটা নমুনা, একটা অফার। পরের লেসনে শিখবেন প্রোফাইল ও পোর্টফোলিও সাজানো, তার পরেরটায় দাম ঠিক করা।",
  "nextLessonId": "earn.basics.05",
  "honesty": [
    "আয় নিশ্চিত নয়। এটা নির্ভর করে আপনার চেষ্টা, কাজের মান আর ধৈর্যের ওপর।",
    "ক্লায়েন্টের ব্যক্তিগত বা ব্যবসার গোপন তথ্য অনুমতি ছাড়া AI-তে দেবেন না।",
    "অন্যের কপিরাইট করা ছবি, লোগো বা লেখা ব্যবহার করবেন না।"
  ]
}
```

### 15.2 `en/lessons/earn.basics.04.json`
```json
{
  "id": "earn.basics.04",
  "schema": 1,
  "title": "Build Your First Freelance Service with Free AI",
  "goal": "By the end of this lesson you will pick one small service you can sell, make a sample of it with AI, and write your first offer.",
  "why": "Many people spend months learning AI tools and never earn anything. Clients don't buy tools; they buy results. Nobody pays for \"I can use ChatGPT\". People do pay for \"I'll make 7 posts a week for your page\".",
  "steps": [
    { "title": "List what you already have", "body": "Your skills, the languages you speak, topics you like, and how many hours a day you can give." },
    { "title": "Get 5 ideas from AI", "body": "Copy the prompt below into any free AI chatbot. Replace the brackets with your own details." },
    { "title": "Pick one", "body": "Test it with three questions: Will someone pay for this? Can I do it well? Can I deliver within three days?" },
    { "title": "Make 3 samples", "body": "They can be for an imaginary business. These become your first portfolio." },
    { "title": "Write your offer", "body": "What you deliver, how fast, and at what price, in three lines." },
    { "title": "Reach your first 5 people", "body": "Local shops you know, Facebook pages in your area, or a marketplace." }
  ],
  "promptStep": 1,
  "prompt": "I live in [your country]. My skills: [your skills]. I can work [2] hours a day. Suggest 5 small online services I could sell using AI tools. For each one, tell me who would buy it, how long one order would take, and which free tools I would need.",
  "freePath": {
    "tools": [
      { "kind": "text", "label": "Writing", "names": "Free versions of ChatGPT, Gemini or Claude" },
      { "kind": "design", "label": "Design", "names": "Canva free" },
      { "kind": "video", "label": "Video", "names": "CapCut free" }
    ],
    "limits": "Daily message caps and some advanced features are locked. Keep tasks small and write clear prompts."
  },
  "paidPath": {
    "adds": "Longer tasks, more messages, better images and video, faster replies.",
    "whenToBuy": "After your first 2–3 paid orders, when your income already covers the tool. Not before.",
    "priceNote": "Prices differ by tool and change often. Check the tool's own website before you buy."
  },
  "proTips": [
    "The more specific the service, the easier it sells. Not \"social media management\", but \"7 posts a week for a clothing shop\".",
    "Never deliver AI text as-is. Read it, fix it, and add your own touch.",
    "Save prompts that work in one notebook. Your next order will take half the time.",
    "Deliver before the deadline, then ask the client for a review."
  ],
  "example": {
    "isIllustrative": true,
    "body": "Rakib is a college student in Chittagong. He could only use Canva on his phone. Using the prompt, he chose \"Facebook posts for small shops\". He made three sample posts for a local clothing shop and showed them to the owner. The owner agreed to a monthly deal for 7 posts a week. Rakib did all of it with free tools."
  },
  "practice": [
    "I generated 5 service ideas with the prompt",
    "I tested them with the three questions and picked one",
    "I made at least 1 sample",
    "I wrote a three-line offer"
  ],
  "quiz": [
    { "q": "What does a client actually buy?", "hint": "Think about what a client wants to see before paying.", "options": ["AI tools", "Results", "Certificates"], "answer": 1, "explain": "Clients want their problem solved; which tool you use matters little to them.", "wrongExplain": "Not tools or certificates: clients look at whether the work solves their problem." },
    { "q": "Which is the better service name?", "hint": "The one a client understands at a glance.", "options": ["\"I do all kinds of design\"", "\"12 menu posts a month for restaurants\""], "answer": 1, "explain": "A specific service is easy for clients to understand and trust: who, what and how much are all in the name.", "wrongExplain": "\"All kinds\" doesn't tell the client what they will get. Be specific." },
    { "q": "When should you buy a paid AI tool?", "hint": "Where will the money for it come from?", "options": ["On the first day of learning", "After a few paid orders"], "answer": 1, "explain": "Start earning with free tools, then upgrade from that income.", "wrongExplain": "Spending at the start adds risk. Your first work can be done with free tools." },
    { "q": "What do you do with AI text before sending it to a client?", "hint": "Is AI always right?", "options": ["Send it as-is", "Read it, fix errors, make it my own"], "answer": 1, "explain": "AI can be wrong, and your own touch raises the quality of the work.", "wrongExplain": "Sending it as-is can leave mistakes, and the work won't feel like yours." }
  ],
  "outcomes": ["1 service chosen", "1 sample made", "A three-line first offer"],
  "doneMessage": "Great! You've laid the first foundation for earning.",
  "earningLink": "You now have one service, one sample and one offer. Next lesson: setting up your profile and portfolio. After that: how to price your work.",
  "nextLessonId": "earn.basics.05",
  "honesty": [
    "Income is not guaranteed. It depends on your effort, the quality of your work and your patience.",
    "Never put a client's private or business data into AI without permission.",
    "Do not use copyrighted images, logos or text that belong to others."
  ]
}
```

### 15.3 Other demo lessons (titles; full content to be written next)
| Id | বাংলা | English |
| --- | --- | --- |
| `earn.basics.01` | AI দিয়ে আয়: হাইপ বনাম বাস্তবতা | Earning with AI: hype vs reality |
| `earn.basics.02` | ভালো প্রম্পট লেখার ৫টি নিয়ম | 5 rules for writing good prompts |
| `earn.basics.03` | ফ্রি AI টুলকিট | The free AI toolkit |
| `earn.basics.05` | প্রোফাইল ও পোর্টফোলিও তৈরি | Building your profile and portfolio |
| `earn.basics.06` | সার্ভিসের দাম ঠিক করা | Pricing your service |
| `study.smart.01` | কঠিন টপিক সহজ ভাষায় বুঝে নেওয়া | Understanding hard topics in simple words |
| `pro.teacher.01` | AI দিয়ে ১০ মিনিটে লেসন প্ল্যান | A lesson plan in 10 minutes with AI |
| `daily.assistant.01` | AI দিয়ে মাসের বাজেট | A monthly budget with AI |

Until these are written, ship them with valid minimal content (title, goal, one step, one quiz question) and a "শীঘ্রই সম্পূর্ণ হবে" note, so the validator passes and navigation works.

### 15.4 `bn/prompts.json` (seed)
```json
[
  { "id": "p.earn.ideas", "category": "earn", "title": "সার্ভিস আইডিয়া খুঁজুন", "body": "আমার দক্ষতা [দক্ষতা]। আমি দিনে [২] ঘণ্টা দিতে পারি। AI দিয়ে বিক্রি করা যায় এমন ৫টি ছোট সার্ভিসের আইডিয়া দাও। প্রতিটির জন্য বলো কে কিনবে আর কোন ফ্রি টুল লাগবে।", "tags": ["ফ্রিল্যান্সিং", "শুরু"] },
  { "id": "p.earn.proposal", "category": "earn", "title": "ক্লায়েন্টকে প্রস্তাব লিখুন", "body": "এই কাজের বিবরণ পড়ে ছোট, ভদ্র একটা প্রস্তাব লেখো, যেখানে আমার নমুনা কাজের কথা থাকবে আর ডেলিভারির সময় বলা থাকবে: [কাজের বিবরণ]", "tags": ["প্রস্তাব", "ক্লায়েন্ট"] },
  { "id": "p.earn.gig", "category": "earn", "title": "গিগের বিবরণ লিখুন", "body": "[সার্ভিস]-এর জন্য একটা মার্কেটপ্লেস গিগের শিরোনাম আর ৫ লাইনের বিবরণ লেখো। কী পাবে, কত দিনে পাবে, কয়বার সংশোধন, সব পরিষ্কার করে বলো।", "tags": ["Fiverr", "গিগ"] },
  { "id": "p.study.explain", "category": "study", "title": "কঠিন টপিক সহজে বুঝুন", "body": "[টপিক] আমাকে সহজ বাংলায় একটা বাস্তব উদাহরণসহ বুঝিয়ে দাও। শেষে আমাকে যাচাই করার জন্য ৩টি প্রশ্ন করো।", "tags": ["পড়াশোনা"] },
  { "id": "p.study.notes", "category": "study", "title": "নোট থেকে সারাংশ", "body": "নিচের লেখার মূল ৫টি পয়েন্ট সহজ ভাষায় লেখো, আর পরীক্ষায় আসতে পারে এমন ৩টি প্রশ্ন বানাও: [লেখা]", "tags": ["নোট", "পরীক্ষা"] },
  { "id": "p.pro.teacher", "category": "pro", "title": "৪০ মিনিটের লেসন প্ল্যান", "body": "[শ্রেণি]-র ছাত্রদের জন্য [বিষয়]-এর ৪০ মিনিটের লেসন প্ল্যান বানাও: শুরুর প্রশ্ন, ব্যাখ্যা, একটা দলগত কাজ, আর শেষে ৫টি প্রশ্ন।", "tags": ["শিক্ষক"] },
  { "id": "p.pro.shop", "category": "pro", "title": "পণ্যের বিবরণ লিখুন", "body": "আমার দোকানের [পণ্য]-এর জন্য Facebook-এ দেওয়ার মতো ছোট, আকর্ষণীয় বিবরণ লেখো। দাম [দাম], ডেলিভারি [এলাকা]।", "tags": ["ব্যবসা", "F-commerce"] },
  { "id": "p.daily.budget", "category": "daily", "title": "মাসের বাজেট বানান", "body": "আমার মাসিক আয় [আয়], নিয়মিত খরচ [তালিকা]। একটা সহজ বাজেট বানিয়ে দাও, আর কোথায় খরচ কমানো যায় ৩টি পরামর্শ দাও।", "tags": ["বাজেট"] }
]
```
Create `en/prompts.json` with the same ids and English text.

### 15.5 `config.json` (seed)
```json
{
  "feedbackFormUrl": "[YOUR GOOGLE FORM URL]",
  "aiApps": {
    "chatgpt": "https://chatgpt.com/",
    "gemini": "https://gemini.google.com/app"
  },
  "features": { "mentor": false, "premium": false },
  "privacyPolicyUrl": "[YOUR PRIVACY POLICY URL]"
}
```

---

## Definition of done for Demo v0.1
- [ ] Screens 1–9 and 11 plus Settings match the design canvas in bn and en; Mentor (10) and Premium (12) open the "শীঘ্রই আসছে" sheet
- [ ] Onboarding → first lesson in under 60 seconds
- [ ] Lesson → quiz → done awards correct XP; streak updates; next lesson unlocks
- [ ] Prompt copy + open in ChatGPT/Gemini works with and without the apps installed
- [ ] Daily reminder fires at the chosen time and skips when the goal is met
- [ ] Works fully offline; no network permission needed except for opening links
- [ ] Unit tests + content validator pass in GitHub Actions; debug APK downloadable from Actions
- [ ] Tested at 200% font size and on a 360dp-wide screen
