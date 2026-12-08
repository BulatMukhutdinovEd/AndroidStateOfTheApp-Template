# Homework: make an emulator

An emulator is an Android phone that runs on your laptop, started from Android Studio. Tomorrow our code runs on it,
so make it at home today: making it downloads a large file, and that takes time.

You need: Android Studio Rabbit 2 | 2026.2.2 Patch 3, the course project open in it, as in the lecture, and the
internet.

## 1. Open the Device Manager

On the right edge of Android Studio, click **Device Manager**, the icon of a phone. If you do not see it, open
View › Tool Windows › Device Manager. The Device Manager lists the phones you have; the list may be empty.

![The Device Manager open on the right edge of Android Studio](https://raw.githubusercontent.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template/main/docs/img/01-device-manager.png)
## 2. Add a device

In the Device Manager, click **+**, then **Create Virtual Device**.

![The menu of + with Create Virtual Device](https://raw.githubusercontent.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template/main/docs/img/02-create.png)

## 3. Pick the phone

In the window Add Device, under Form Factor, pick **Phone**; in the list, pick **Medium Phone**; click **Next**.

![Phone and Medium Phone picked, then Next](https://raw.githubusercontent.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template/main/docs/img/03-medium-phone.png)

## 4. Name it and pick the version of Android

- **Name:** Android Studio writes Medium Phone; change it to **Medium Phone API 36**.
- **API:** pick **API 36.0 "Baklava"; Android 16.0**. Keep Services as **Google Play Store**.
- **System Image:** pick the one with the star. Its name depends on your laptop: ARM 64 on a Mac with an Apple chip,
  Intel x86_64 on most Windows laptops.

If the system image has a download arrow, Android Studio downloads it, about 2 GB, when you click **Finish**. Click
**Finish**.

![The name Medium Phone API 36, API 36.0, the system image with the star, then Finish](https://raw.githubusercontent.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template/main/docs/img/04-system-image.png)

## 5. Wait for the download

Android Studio downloads the system image. It takes from a few minutes to half an hour, as your internet allows. When
it ends, Medium Phone API 36 is in the list of the Device Manager.

![Medium Phone API 36 in the list, its Start arrow on the right](https://raw.githubusercontent.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template/main/docs/img/05-in-list.png)

## 6. Start the emulator

Click the **Start** arrow next to Medium Phone API 36. The phone opens inside Android Studio, in the window Running
Devices, or in a window of its own, as here. The first start takes 1 or 2 minutes.

![The emulator Medium Phone API 36 on its home screen, in a window of its own](https://raw.githubusercontent.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template/main/docs/img/06-running.png)

## 7. Check that it works

- The phone shows its home screen, with the date and the apps at the bottom.
- Swipe up from the bottom of the screen with the mouse: the list of all apps opens.
- Open **Settings**, then go back: swipe from the left edge of the screen to the right.

Done when the home screen shows and an app opens.

## 8. Stop the emulator

In the Device Manager, click **Stop**, the red square next to Medium Phone API 36, in place of the arrow. Next time, start it with the same arrow: it starts
faster.

## If something goes wrong

- **The emulator does not start, and the message names hardware acceleration or virtualization** (Windows and Linux):
  turn on virtualization in the BIOS or UEFI of the laptop (Intel VT-x, or AMD-V / SVM). On Windows, also turn on the
  Windows feature **Windows Hypervisor Platform**, then restart the laptop and try again.
- **Not enough space on the disk:** the system image and the emulator take several GB. Free some space and try again.
- **The emulator is very slow:** close the other programs, the browser above all, and start it again.
- **Still stuck:** write to the instructor, and come 15 minutes early tomorrow with your laptop.
