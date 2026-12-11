# Your own colors and fonts with Material Theme Builder

Material Theme Builder makes a whole color scheme, light and dark, from one color that you pick, lets you pick 2 fonts,
and gives it all to you as files for Compose. Here you make your own theme and put it into TripSplit (TODO(step 1) of
lecture 5).

You need: a browser, the course project open in Android Studio, and the internet.

## 1. Open Material Theme Builder

Open https://material-foundation.github.io/material-theme-builder/ in your browser. On the left are the colors; on the
right, 2 sample apps show how they look.

![Material Theme Builder as it opens: Core colors at the bottom left, 2 sample apps on the right](https://raw.githubusercontent.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template/main/docs/img/07-mtb-start.png)

## 2. Pick your primary color

On the left, under **Core colors**, click the circle of **Primary**. The color picker opens: type a color in
**Hex Color** (such as `#00695C`) or move the slider **Hue**, then click **Apply**. The sample apps take the new colors
at once. Secondary, tertiary and the rest follow from your primary color.

![The color picker of Primary: Hex Color, the slider Hue and Apply boxed](https://raw.githubusercontent.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template/main/docs/img/08-mtb-picker.png)

## 3. Look at the scheme

Scroll the right part down: **Light Scheme** and **Dark Scheme** show every color role of your scheme.

![Light Scheme: every color role of the scheme](https://raw.githubusercontent.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template/main/docs/img/09-mtb-scheme.png)

## 4. Pick your fonts

Click **Pick your fonts** at the bottom right. There are 2 lists:

- **Display, headlines, & titles**: the font of the big, short texts, such as the name of the trip and the titles.
- **Body & Labels**: the font of the longer texts and the small ones; pick one that is easy to read.

Click a list, type the name of a font in the field at its top (such as `Outfit` or `Roboto`), and click the font. The
sample apps take it at once. Every font in the lists is a free font of Google Fonts (https://fonts.google.com).

![The page Pick your fonts: the 2 lists boxed, Outfit and Roboto picked](https://raw.githubusercontent.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template/main/docs/img/10-mtb-fonts.png)

## 5. Export it for Compose

Click **Export theme** at the bottom right. In the panel that opens, click **Export** at its bottom and pick
**Jetpack Compose (Theme.kt)**. Your browser downloads `material-theme.zip`.

![The menu Export with Jetpack Compose (Theme.kt) boxed](https://raw.githubusercontent.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template/main/docs/img/11-mtb-export.png)

## 6. Unpack it

Unpack `material-theme.zip`. In its folder `ui/theme` are 3 files: `Color.kt` (your colors), `Theme.kt` (the color
roles and the composable `AppTheme`) and `Type.kt` (the text styles with your 2 fonts). Its folder `res/values-v23`
holds `font_certs.xml`: the certificates with which the phone checks that the fonts come from Google.

## 7. Put the 3 files into the app

In Android Studio, in the view **Project**, open `week1 › app › src › main › kotlin`, where `MainActivity.kt` is. Drag
the 3 files from the folder `ui/theme` onto the folder `kotlin` and click **OK**.

<screenshot: 12-theme-files.png — the 3 files next to MainActivity.kt in the folder kotlin of week1/app>

## 8. Put font_certs.xml into the app

In the same view, open `week1 › app › src › main › res`. Drag `font_certs.xml` from the folder `res/values-v23`
onto the folder `values` (where `strings.xml` is) and click **OK**.

## 9. Change the package of the 3 files

Each of the 3 files starts with a line `package com.example…`. In each file, change it to the package of our app:

```kotlin
package com.stateoftheapp.tripsplit
```

Now the 3 files are a part of the app, and `MainActivity.kt` can call `AppTheme`. Go on with TODO(step 1).

## If something goes wrong

- **Red names in `Theme.kt`, such as `AppTypography` or `primaryLight`.** One of the 3 files still has its old
  package line. Check the 1st line of each file.
- **A red `R.array.com_google_android_gms_fonts_certs` in `Type.kt`.** `font_certs.xml` is not in `res/values`
  yet (step 8).
- **The titles show the usual font for a moment, then yours.** The phone downloads a font of Google Fonts the 1st time
  an app asks for it, so it needs the internet once; after that it keeps the font.
- **The app shows other colors than yours.** `AppTheme` uses dynamic color by default: on Android 12 and later it
  takes the colors of the wallpaper. TODO(step 1) turns it off.
- **Your colors and fonts after a jump.** A jump to a step (L5: Step N) keeps your `Color.kt`, `Theme.kt`, `Type.kt`
  and `font_certs.xml`: the steps of the course do not change them. To take the theme of the course instead, delete
  these 4 files and jump again. L5: Start goes back to the start of the lecture, before step 1, so your theme leaves
  with the rest of your work, into the branch that the jump makes.
