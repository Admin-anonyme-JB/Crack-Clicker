# Crack Clicker

Crack Clicker contient deux projets distincts :

- **Android** : application d’automatisation locale avec service d’accessibilité Android.
- **iOS** : application compagnon native SwiftUI pour régler des préférences et consulter un guide des fonctions d’accessibilité d’iPhone.

## Version Android
- Panneau flottant et commandes manuelles.
- Sélection du point par toucher.
- Intervalle réglable.
- Démarrage et arrêt explicites.
- Service Android Accessibility activé manuellement.

La permission d’accessibilité est puissante : active-la uniquement si tu comprends ce qu’elle autorise. Utilise l’automatisation uniquement dans les applications où elle est autorisée.

## Version iOS
Le projet iOS se trouve dans `ios/`. Il propose une interface native sombre/violette, des réglages d’intervalle indicatifs, des préréglages et un guide AssistiveTouch / Contrôle de sélection.

**Limite importante :** iOS ne permet pas à une application ordinaire de cliquer automatiquement dans Roblox ou dans une autre application, ni d’afficher un panneau flottant système comme Android. La version iOS est donc un compagnon de réglages et d’aide, pas un auto-clicker inter-applications.

### Compilation iOS
Le workflow GitHub Actions `Build Crack Clicker iOS Companion` génère un projet Xcode avec XcodeGen et compile une application pour le simulateur iOS. L’artefact obtenu est destiné au simulateur ; ce n’est pas un fichier IPA installable sur iPhone.

Pour installer une véritable application sur iPhone, il faut la signer avec un compte Apple Developer et passer par les outils Apple (Xcode/TestFlight).

## GitHub Actions
- Android : compilation APK debug à chaque push sur `main`.
- iOS : compilation du compagnon iOS lorsque les fichiers `ios/**` changent ou à la demande depuis l’onglet Actions.
