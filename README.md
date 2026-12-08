# Crack Clicker

Application Android simple d’automatisation de clics.

## Fonctions
- Clic répétitif à des coordonnées X/Y définies par l’utilisateur.
- Intervalle réglable (minimum 100 ms).
- Démarrage et arrêt explicites.
- Service Android Accessibility activé manuellement.
- Compilation APK via GitHub Actions.

## Installation et utilisation
1. Ouvre l’application sur Android.
2. Appuie sur **ACTIVER LE SERVICE D’ACCESSIBILITÉ**.
3. Dans les paramètres Android, active **Crack Clicker**.
4. Reviens dans l’application.
5. Renseigne les coordonnées X/Y et l’intervalle.
6. Appuie sur **DÉMARRER** puis sur **ARRÊTER** pour terminer.

L’autorisation d’accessibilité est puissante : elle permet à l’application d’effectuer les gestes à l’écran. N’active le service que si tu comprends et acceptes cette fonction. Utilise l’automatisation uniquement dans les applications où elle est autorisée.

## Build
GitHub Actions compile un APK debug à chaque push sur `main` ou à la demande. Le fichier apparaît dans les artefacts du workflow.
