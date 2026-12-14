<img src="logo.png" width="128" alt="Logo de Torche">

# Torche

Transformez votre écran Android en lampe de poche. Un appui sur le bouton central affiche un fond blanc à luminosité maximale et empêche la mise en veille. Le bouton disparaît pour laisser une surface blanche uniforme, pratique pour examiner un négatif. Touchez ensuite n’importe où sur le fond blanc pour éteindre la torche.

[Télécharger l’APK signé](https://github.com/gringo1er-rgb/torche-android/releases/latest/download/Torche.apk) · Android 8 ou supérieur

## Widget d’écran d’accueil

Depuis la version 1.3, Torche fournit un widget 1×1 : appui long sur l’écran
d’accueil → **Widgets** → Torche → glisser sur l’accueil. Un appui sur le widget
allume la torche d’écran immédiatement, sans passer par l’écran d’accueil de
l’application. Un second appui sur le fond blanc éteint la torche (et verrouille
l’écran si l’option est activée).

## Extinction de l’écran

Pour éteindre immédiatement l’écran et verrouiller le téléphone, touchez **Activer le verrouillage à l’extinction** sur l’écran d’accueil et confirmez la demande Android. La seule fonction d’administration demandée est le verrouillage. Vous pouvez la désactiver depuis le même écran avant de désinstaller l’application.

Sans cette autorisation, le second appui affiche un fond noir à luminosité minimale. La mise en veille automatique reprend et le bouton reste accessible.

Le réglage de luminosité s’applique uniquement à la fenêtre de Torche. L’application n’utilise ni la caméra ni Internet.

## Compilation

Ouvrez le dossier du dépôt dans Android Studio avec le SDK Android 36 et un JDK 17. Avec Gradle 8.11.1 installé, lancez `gradle assembleDebug`. L’APK de test se trouve dans `build/outputs/apk/debug/`.
