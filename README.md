# todoList

Application Android de gestion de tâches avec catégories et priorités, développée en Kotlin avec Material Design 3 et l'architecture MVP.

## Description

todoList est une application mobile simple et intuitive permettant à l'utilisateur d'organiser ses tâches quotidiennes. Chaque tâche peut être classée par catégorie (Travail, École, Personnel, Autre) et par niveau de priorité (Basse, Moyenne, Haute). L'utilisateur peut filtrer ses tâches selon différents critères et marquer celles qui sont terminées.

## Fonctionnalités

- **Ajout de tâches** avec un nom, une description optionnelle, une catégorie et une priorité
- **Validation du formulaire** : le nom de la tâche est obligatoire
- **Filtrage par catégorie** : Tout, Travail, École, Personnel, Autre
- **Filtrage par statut** : Toutes, En cours, Terminées
- **Tri automatique par priorité** : les tâches Hautes apparaissent en premier, puis Moyennes, puis Basses
- **Marquer une tâche comme terminée** via une checkbox (texte barré quand complétée)
- **Supprimer une tâche** d'un clic
- **Indicateurs visuels** : barre colorée selon la priorité et badges pour la catégorie/priorité
- **Mode sombre** : thème adapté automatiquement selon les paramètres du téléphone

## Captures d'écran

*(à ajouter)*

## Architecture

L'application suit le patron **MVP (Model-View-Presenter)** :

- **Model** : les classes de données (`Task`, `Category`, `Priority`) et le `TaskRepository` qui gère le stockage en mémoire
- **View** : `MainActivity` qui implémente `TaskContract.View` et ne gère que l'affichage (RecyclerView, dialogs, filtres visuels)
- **Presenter** : `TaskPresenter` qui contient toute la logique métier (filtrage, tri, validation, CRUD). Il ne contient aucune dépendance Android et est donc testable unitairement

La communication entre la Vue et le Presenter se fait via des interfaces définies dans `TaskContract`.

## Technologies utilisées

- **Langage** : Kotlin
- **Plateforme** : Android (minSdk 24, targetSdk 36)
- **UI** : Material Design 3, ConstraintLayout, RecyclerView
- **Architecture** : MVP (Model-View-Presenter)
- **Thème** : Support du mode clair et sombre (DayNight)

## Structure du projet

```
app/src/main/
├── java/com/lawensCeide/todolist/
│   ├── MainActivity.kt                # Vue MVP : affichage et interactions UI
│   ├── adapter/
│   │   └── TaskAdapter.kt             # Adapter pour le RecyclerView
│   ├── model/
│   │   ├── Task.kt                    # Modèle d'une tâche
│   │   ├── Category.kt                # Enum des catégories
│   │   ├── Priority.kt                # Enum des priorités
│   │   └── TaskRepository.kt          # Gestion en mémoire des tâches
│   └── presenter/
│       ├── TaskContract.kt            # Interfaces View et Presenter
│       └── TaskPresenter.kt           # Logique métier (filtrage, tri, validation)
└── res/
    ├── layout/
    │   ├── activity_main.xml          # Écran principal
    │   ├── item_task.xml              # Affichage d'une tâche dans la liste
    │   └── create_task_dialog.xml     # Dialog d'ajout de tâche
    ├── drawable/
    │   └── badge_background.xml       # Style des badges de catégorie/priorité
    ├── values/
    │   ├── colors.xml                 # Palette de couleurs
    │   ├── strings.xml                # Textes de l'application
    │   └── themes.xml                 # Thème clair
    └── values-night/
        └── themes.xml                 # Thème sombre
```

## Installation

1. Cloner le projet :
   ```bash
   git clone https://git.dti.crosemont.quebec/lceide/simpletodoapp.git
   ```
2. Ouvrir le projet dans Android Studio
3. Synchroniser le projet avec Gradle
4. Lancer l'application sur un émulateur ou un appareil physique (Android 7.0+)

## Utilisation

1. Appuyer sur le bouton **+** en bas à droite pour créer une nouvelle tâche
2. Remplir le nom (obligatoire), la description (optionnelle), choisir une catégorie et une priorité
3. Cliquer sur **Ajouter** pour valider
4. Utiliser les filtres de catégorie en haut pour afficher un type de tâche spécifique
5. Utiliser les filtres de statut pour afficher les tâches en cours ou terminées
6. Cocher la checkbox pour marquer une tâche comme terminée
7. Appuyer sur l'icône poubelle pour supprimer une tâche

## Auteur

Lawens Dufrens Ceide