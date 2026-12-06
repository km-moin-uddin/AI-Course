# Design source (AI পথ)

These `.dc.html` files are the exact source of the UI design canvas
(https://claude.ai/artifact/8JztXh4iy1jXhA1FS8uV15). Each file is one 390×844 phone screen
(Lesson is 390×1260, Nav is the 358×64 floating navigation bar).

Use them as the visual reference when building Compose screens: colours, font sizes,
spacing, corner radius and Bangla copy are all written inline in the `style="…"` attributes.
They are reference only — not part of the Android build.

| File | Screen | Route (BUILD_SPEC.md §4) |
| --- | --- | --- |
| Main.dc.html | 1. স্বাগতম | welcome |
| Goal.dc.html | 2. লক্ষ্য বেছে নেওয়া | onboarding/goal |
| Interests.dc.html | 3. আগ্রহ ও সময় | onboarding/interests |
| Home.dc.html | 4. হোম | home |
| Path.dc.html | 5. শেখার পথ | path/{trackId} |
| Lesson.dc.html | 6. লেসন | lesson/{lessonId} |
| Quiz.dc.html | 7. কুইজ | quiz/{lessonId} |
| Done.dc.html | 8. লেসন সম্পন্ন | lessonDone/{lessonId} |
| Prompts.dc.html | 9. প্রম্পট লাইব্রেরি | prompts |
| Mentor.dc.html | 10. AI মেন্টর (Phase 2) | mentor |
| Progress.dc.html | 11. অগ্রগতি | progress |
| Premium.dc.html | 12. প্রিমিয়াম (Phase 3) | premium |
| Nav.dc.html | Floating nav + AI FAB | component |

Screenshots (PNG) of the same screens can be added next to these files as `01-welcome.png`, `02-goal.png`, …
