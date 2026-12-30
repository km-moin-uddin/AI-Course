"""Drives the debug APK on an emulator and saves screenshots of the main screens.

Run by .github/workflows/screenshots.yml. Finds elements by their visible text or
content description (uiautomator dump), so it needs no test libraries in the app.
Usage: python3 screenshots.py <apk> <out_dir>
"""
import base64
import io
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = "com.aipath.app"
APK, OUT = sys.argv[1], sys.argv[2]
os.makedirs(OUT, exist_ok=True)


def adb(*args, check=True):
    return subprocess.run(["adb", *args], capture_output=True, text=True, check=check).stdout


def nodes():
    for _ in range(5):
        adb("shell", "uiautomator", "dump", "/sdcard/ui.xml", check=False)
        raw = adb("shell", "cat", "/sdcard/ui.xml", check=False)
        if "<hierarchy" in raw:
            root = ET.fromstring(raw[raw.index("<hierarchy"):raw.rindex("</hierarchy>") + len("</hierarchy>")])
            return list(root.iter("node"))
        time.sleep(1)
    return []


def find(label, exact=True):
    best = None
    for n in nodes():
        for attr in ("text", "content-desc"):
            value = n.get(attr) or ""
            if (value == label) if exact else (label in value):
                m = re.findall(r"\d+", n.get("bounds", ""))
                if len(m) == 4:
                    x1, y1, x2, y2 = map(int, m)
                    if x2 > x1 and y2 > y1:
                        best = ((x1 + x2) // 2, (y1 + y2) // 2)
                        return best
    return best


def dismiss_system_dialogs():
    """Emulator hiccups ("Pixel Launcher isn't responding") cover the app; press Wait."""
    for n in nodes():
        if "isn't responding" in (n.get("text") or ""):
            pos = find("Wait")
            if pos:
                adb("shell", "input", "tap", str(pos[0]), str(pos[1]))
                time.sleep(2)
            return True
    return False


def wait(label, exact=True, timeout=20):
    end = time.time() + timeout
    while time.time() < end:
        dismiss_system_dialogs()
        pos = find(label, exact)
        if pos:
            return pos
        time.sleep(1)
    debug_dump()
    raise RuntimeError(f"not found: {label}")


def tap(label, exact=True, timeout=20):
    x, y = wait(label, exact, timeout)
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(1.2)


def shot(name):
    time.sleep(1.0)
    png = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True, check=True).stdout
    with open(os.path.join(OUT, f"{name}.png"), "wb") as f:
        f.write(png)
    print("saved", name, flush=True)
    log_image(name, png)


def log_image(name, png):
    """Small JPEG as base64 in the job log, so screenshots can be read without the artifact."""
    try:
        from PIL import Image
        img = Image.open(io.BytesIO(png)).convert("RGB")
        img.thumbnail((540, 1200))
        buf = io.BytesIO()
        img.save(buf, "JPEG", quality=78)
        data = base64.b64encode(buf.getvalue()).decode()
    except Exception as e:
        print("log_image failed", e, flush=True)
        return
    size = 4000
    parts = [data[i:i + size] for i in range(0, len(data), size)]
    for i, part in enumerate(parts):
        print(f"@@SHOT {name} {i + 1}/{len(parts)} {part}", flush=True)


def debug_dump():
    texts = [(n.get("text") or n.get("content-desc")) for n in nodes()]
    print("visible:", [t for t in texts if t][:60], flush=True)
    print(adb("shell", "dumpsys", "window", check=False).count("aipath"), "window refs", flush=True)


def scroll_down():
    adb("shell", "input", "swipe", "540", "1700", "540", "700", "400")
    time.sleep(1)


def hide_keyboard():
    if "mInputShown=true" in adb("shell", "dumpsys", "input_method", check=False):
        adb("shell", "input", "keyevent", "4")
        time.sleep(1)


def finish_lesson(answer_letter, shots=None):
    """Next part until the quiz button, answer every question, stop on the Done screen."""
    shots = shots or {}
    part = 1
    while not find("কুইজ শুরু করুন"):
        if part in shots:
            shots[part]()
        tap("পরের অংশ")
        part += 1
    if part in shots:
        shots[part]()
    tap("কুইজ শুরু করুন")
    question = 1
    while not find("লেসন সম্পন্ন!"):
        tap(answer_letter)
        if question == 1 and "quiz" in shots:
            shots["quiz"]()
        tap("চালিয়ে যান")
        question += 1
        time.sleep(1)


def step(name, fn):
    try:
        fn()
    except Exception as e:  # keep going so earlier screenshots still upload
        print(f"step {name} failed: {e}", flush=True)
        shot(f"zz-error-{name}")
        raise


def main():
    # Let the freshly booted emulator settle before driving it.
    time.sleep(30)
    adb("shell", "input", "keyevent", "82", check=False)
    dismiss_system_dialogs()
    adb("install", "-r", APK)
    adb("shell", "cmd", "locale", "set-app-locales", PKG, "--locales", "bn", check=False)
    adb("shell", "pm", "grant", PKG, "android.permission.POST_NOTIFICATIONS", check=False)
    adb("shell", "am", "start", "-W", "-n", f"{PKG}/.MainActivity")
    time.sleep(5)

    def onboarding():
        # The emulator is in English; switch with the app's own toggle (also tests it).
        wait("Let's start", timeout=60)
        shot("00-welcome-english")
        tap("বাংলা")
        wait("শুরু করি", timeout=30)
        shot("01-welcome")
        tap("শুরু করি")
        wait("আপনি AI দিয়ে কী করতে চান?")
        shot("02-goal")
        tap("চালিয়ে যান")
        wait("কোন বিষয়ে আগ্রহী?")
        tap("ফ্রিল্যান্সিং")
        tap("গ্রাফিক ডিজাইন")
        tap("অন্যান্য")
        hide_keyboard()
        shot("03-interests")
        tap("আমার শেখার পথ তৈরি করুন")
        wait("শেখার পিলার")
        shot("04-home-first-day")

    def first_lessons():
        tap("শুরু করুন")
        wait("লক্ষ্য")
        shot("05-lesson-draft")
        finish_lesson("ক", {"quiz": lambda: shot("06-quiz-feedback")})
        shot("07-done")
        for _ in range(2):
            tap("পরের লেসন", exact=False)
            finish_lesson("খ")

    def lesson_four():
        tap("পরের লেসন", exact=False)
        wait("লক্ষ্য")

        def steps():
            shot("09-lesson4-steps")
            scroll_down()
            scroll_down()
            shot("10-lesson4-prompt-card")

        def paths():
            shot("11-lesson4-free-path")
            tap("পেইড পথ")
            shot("12-lesson4-paid-path")

        def practice():
            tap("প্রম্পট দিয়ে ৫টি সার্ভিস আইডিয়া বের করেছি")
            shot("14-lesson4-practice")

        finish_lesson("খ", {
            1: lambda: shot("08-lesson4-goal"),
            2: steps,
            3: paths,
            4: lambda: shot("13-lesson4-tips"),
            5: practice,
            "quiz": lambda: shot("15-lesson4-quiz-correct"),
        })
        shot("16-lesson4-done")

    def tabs():
        tap("হোমে ফিরুন")
        wait("শেখার পিলার")
        shot("17-home-after-lessons")
        tap("শিখুন")
        wait("শুরুর ভিত্তি")
        shot("18-path")
        tap("অগ্রগতি")
        wait("পিলার অনুযায়ী")
        shot("19-progress")
        tap("মাস")
        shot("20-progress-month")
        tap("প্রম্পট")
        wait("সার্ভিস আইডিয়া খুঁজুন")
        shot("21-prompts")
        tap("সার্ভিস আইডিয়া খুঁজুন")
        wait("Gemini-তে খুলুন")
        shot("22-prompt-sheet")
        adb("shell", "input", "keyevent", "4")
        time.sleep(1)
        tap("AI মেন্টর")
        wait("ঠিক আছে")
        shot("23-mentor-coming-soon")
        tap("ঠিক আছে")
        tap("হোম")
        tap("রিমাইন্ডার সেটিংস")
        wait("প্রোফাইল")
        shot("24-settings")
        scroll_down()
        shot("25-settings-more")
        tap("প্রিমিয়াম")
        wait("ঠিক আছে")
        shot("26-premium-coming-soon")
        tap("ঠিক আছে")
        adb("shell", "input", "keyevent", "4")

    def english():
        tap("রিমাইন্ডার সেটিংস")
        tap("EN")
        wait("Settings", timeout=30)
        adb("shell", "input", "keyevent", "4")
        wait("Learning pillars", timeout=30)
        shot("27-home-english")

    for name, fn in [("onboarding", onboarding), ("first_lessons", first_lessons),
                     ("lesson_four", lesson_four), ("tabs", tabs), ("english", english)]:
        try:
            step(name, fn)
        except Exception:
            if name in ("onboarding", "first_lessons", "lesson_four"):
                break


main()
