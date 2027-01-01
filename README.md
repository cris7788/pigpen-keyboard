# Pigpen Keyboard (Android)

A real system keyboard (input method) for Android. Keys are drawn as pigpen
cipher symbols using a custom font, and pressing a key inserts that symbol's
actual Unicode character (Private Use Area code points U+E000–U+E019, one per
letter A–Z) into whatever app you're typing in.

## Build it
1. Install **Android Studio** (free, from developer.android.com).
2. Open this folder (`PigpenKeyboard/`) as a project — "Open" not "Import".
3. Let Gradle sync (Android Studio will offer to generate the Gradle wrapper
   if it's missing — accept that).
4. Connect your phone (USB debugging on) or use Build > Build Bundle/APK >
   Build APK(s), then install the resulting APK on your phone.

## Enable it on your phone
1. Settings → System → Languages & input → On-screen keyboard →
   Manage keyboards → turn on **Pigpen Keyboard**.
2. In any text field, tap the keyboard-switch icon (or long-press the
   spacebar on your current keyboard) and pick **Pigpen Keyboard**.
3. The "⊕" key on the keyboard also opens the keyboard picker directly.

## How it works
- Each letter key commits one character from a custom Private-Use-Area
  range (U+E000 = A, U+E001 = B, … U+E019 = Z), rendered with a bundled
  font (`app/src/main/assets/pigpen.ttf`) that draws the classic pigpen
  cipher shapes for those code points.
- The "ABC / PIG" key toggles the whole keyboard between pigpen mode and a
  normal lowercase-letter mode, so you can still type normally when you
  need to.

## The catch, honestly
Those Private-Use-Area code points have no meaning outside this font.
**Anyone you text will need the same font to see the symbols** — otherwise
their phone shows empty boxes ("tofu"). The underlying Unicode characters
usually survive being copy-pasted through SMS/RCS/WhatsApp/etc. even when
they display as boxes, so the easiest fix is: the recipient copies the
boxes they received and pastes them into the companion web page you also
got, which decodes and displays them as pigpen glyphs without needing to
install anything.

## Regenerating the font
`build_font.py` (included) builds `pigpen.ttf` from scratch with
[fontTools](https://github.com/fonttools/fonttools):
```
pip install fonttools
python3 build_font.py
```
