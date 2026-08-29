# Loop Alarm (prototype)

On-device Android reminder loops: each active loop has only its next fixed-clock
slot scheduled with `AlarmManager.setExactAndAllowWhileIdle`. Room retains loops
and the boot receiver reschedules them after reboot.

## Build and install

Open this folder in Android Studio with Android API 35 installed, then run on
the physical Motorola Edge 50 Fusion. The app requests exact-alarm access from
Android Settings and asks for notification permission on Android 13+.

## Required device validation before relying on it

1. Create a reminder for a slot a few minutes ahead, kill the app from recents,
   lock the phone, and confirm the notification arrives.
2. Repeat while the phone is idle overnight.
3. Create two overlapping loops; reboot mid-loop and confirm both next slots.
4. Deny/revoke exact-alarm access and confirm the app shows its warning instead
   of appearing scheduled.

This is a functional scheduling spike, not a finished alarm-clock UX: notification
dismiss/snooze actions, a manual time-picker/editor, audible full-screen alarm,
and battery-optimization re-prompting remain follow-up work.
