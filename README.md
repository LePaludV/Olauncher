# Olauncher avec dossiers

Ce fork d’[Olauncher](https://github.com/tanujnotes/Olauncher) ajoute des dossiers aux huit emplacements de l’accueil. La version `v6.11.5-folders.1` (code 118) repose sur la version officielle v6.11.5, révision `0cc0a38`.

## Utiliser les dossiers

1. Maintenir le doigt sur un emplacement et choisir **Créer un dossier**.
2. Sélectionner les applications ou raccourcis, puis toucher **Enregistrer**.
3. Toucher le dossier pour l’ouvrir. Un appui long sur une entrée la retire du dossier.
4. Maintenir le doigt sur le dossier pour le renommer, modifier son contenu ou le supprimer.

Retirer la dernière entrée supprime le dossier. Les applications restent installées. Une entrée temporairement indisponible reste dans le dossier tant qu’elle n’est pas retirée manuellement.

## Compiler et tester

Utiliser un JDK 17 et le SDK Android 36. Le lanceur cible Android 16 et prend en charge Android 7.0 et versions ultérieures.

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```

L’APK de développement est généré dans `app/build/outputs/apk/debug/app-debug.apk` avec l’identifiant `app.olauncher.debug`. La version release conserve l’identifiant officiel `app.olauncher` et ne peut pas remplacer une installation signée avec une autre clé.

Sur un émulateur déverrouillé, exécuter les tests instrumentés avec un identifiant séparé (`app.olauncher.foldertest`).

```sh
./gradlew -PisolatedTest connectedDebugAndroidTest
```

Les rapports sont disponibles dans `app/build/reports/`. GitHub Actions exécute ces contrôles sur les push et les pull requests.

## Projet original

Les liens de distribution ci-dessous concernent la version officielle d’Olauncher. Le fork reste sous [licence GPLv3](LICENSE).

![Olauncher](https://repository-images.githubusercontent.com/278638069/db0acb80-661b-11eb-803e-926cae5dccb4)


### Olauncher | Minimal AF Launcher
AF stands for Ad-Free! :D

[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png"
    alt="Get it on Play Store"
    height="80" align="middle">](https://play.google.com/store/apps/details?id=app.olauncher)
[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png"
    alt="Get it on F-Droid"
    height="80" align="middle">](https://f-droid.org/packages/app.olauncher)
[<img src="https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroidButtonGreyBorder_nofont.png"
    alt="Get it on IzzyOnDroid"
    height="54" hspace="13" align="middle">](https://apt.izzysoft.de/packages/app.olauncher)

#### Install using [Play Store,](https://play.google.com/store/apps/details?id=app.olauncher) [F-Droid,](https://f-droid.org/packages/app.olauncher) [IzzyOnDroid](https://apt.izzysoft.de/packages/app.olauncher) or the [latest APK.](https://github.com/tanujnotes/Olauncher/releases/)

To maintain the simplicity of the launcher, a few niche features are available but hidden.

Please check out the **[About](https://tanujnotes.substack.com/p/olauncher-minimal-af-launcher?utm_source=github)** page in the Olauncher settings for a complete list of features and **FAQs**.

##

License: [GNU GPLv3](https://www.gnu.org/licenses/gpl-3.0.en.html)

Developer: [@tanujnotes](https://x.com/tanujnotes)

##

### Other apps from team Olauncher:

- [Pro Launcher](https://play.google.com/store/apps/details?id=app.prolauncher) - Pro version of Olauncher with extra features like widgets, weather, folders, etc.

- [Note to Self](https://play.google.com/store/apps/details?id=com.makenotetoself) - Free and [open source](https://github.com/jeerovan/ntsapp) notes app with chat like interface and end-to-end encryption.

- [Pentastic](https://play.google.com/store/apps/details?id=app.pentastic) - Free and [open source](https://github.com/tanujnotes/Pentastic). A minimal tasks, notes and reminders app.

- [Supernova](https://github.com/tanujnotes/Supernova) - Free and [open source](https://github.com/tanujnotes/Supernova) alternative of Nova Launcher.

##

Thank you!
