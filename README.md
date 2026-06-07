# Number Book

**Number Book** est une application Android permettant de gérer, synchroniser et rechercher des contacts via un serveur distant.

## 🚀 Fonctionnalités

- **Chargement des contacts locaux** : Récupère la liste des contacts enregistrés sur le téléphone (nécessite la permission `READ_CONTACTS`).
- **Synchronisation** : Permet d'envoyer vos contacts vers un serveur distant pour une sauvegarde ou un partage centralisé.
- **Recherche globale** : Recherchez des contacts par nom ou par numéro directement sur la base de données du serveur.
- **Interface fluide** : Utilisation d'une `RecyclerView` pour un affichage performant des listes.

## 🛠️ Technologies utilisées

- **Langage** : Kotlin
- **Architecture** : Android Jetpack (Activity, ViewBinding)
- **Réseau** : Retrofit 2 & Gson (pour les appels API REST)
- **UI** : Material Design 3 & XML Layouts (support pour Jetpack Compose également configuré)
- **Gestion d'image/données** : Intégration de services backend via API.

## 📋 Prérequis

- Android SDK 24 (Android 7.0) ou version ultérieure.
- Permissions nécessaires :
    - `android.permission.READ_CONTACTS`
    - `android.permission.INTERNET`

## 🏗️ Configuration du projet

1. Clonez le dépôt.
2. Ouvrez le projet dans **Android Studio**.
3. Assurez-vous que l'URL du serveur est correctement configurée dans la classe `RetrofitClient`.
4. Compilez et lancez l'application sur un émulateur ou un appareil physique.

## 📂 Structure du projet

- `MainActivity.kt` : Logique principale pour le chargement, la synchronisation et la recherche.
- `Contact.kt` : Modèle de données pour un contact.
- `ContactApi.kt` : Interface Retrofit définissant les points de terminaison (endpoints) de l'API.
- `RetrofitClient.kt` : Configuration du client HTTP.
- `ContactAdapter.kt` : Adaptateur pour l'affichage des contacts dans la liste.

---
Développé avec ❤️ pour la gestion simplifiée des contacts.