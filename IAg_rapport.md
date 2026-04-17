# Rapport d'utilisation de l'IAg

**Projet :** todoList — Application de gestion de tâches  
**Auteur :** Lawens Dufrens Ceide
 
---

## 1. Outils d'IAg utilisés

Deux outils d'intelligence artificielle générative ont été utilisés au cours du développement de ce projet :

- **Google Gemini** — utilisé pour la génération des fichiers de layout XML et du thème visuel
- **Claude (Anthropic)** — utilisé pour la logique métier Kotlin, l'architecture MVP, l'adapter et les tests
---

## 2. Requêtes formulées pour obtenir de l'aide

### 2.1 Requêtes à Gemini

- Créer le layout principal (activity_main.xml) avec un titre, des filtres par catégorie sous forme de boutons arrondis, un RecyclerView et un FloatingActionButton
- Générer le layout d'un item de tâche (item_task.xml) avec une MaterialCard contenant une checkbox, le nom, la description, une barre de priorité et des badges
- Créer le dialog d'ajout de tâche (create_task_dialog.xml) avec des champs TextInput, un Spinner pour la catégorie et des RadioButtons pour la priorité
- Définir le thème sombre (values-night/themes.xml) avec une palette cohérente basée sur Material 3 DayNight
### 2.2 Requêtes à Claude

- Créer le TaskAdapter pour le RecyclerView avec gestion des badges colorés, du texte barré pour les tâches complétées et des callbacks de clic
- Générer des tests unitaires pour le Repository et le Presenter avec une FakeView
- Générer des tests de bout en bout (Espresso) simulant la création de tâches et le filtrage par catégorie
---

## 3. Ajustements et itérations nécessaires

Plusieurs ajustements ont été nécessaires après la génération initiale du code :

- **Correction de setStyle() :** La première version utilisait des ressources Material 3 internes (m3_button_tonal_container_color) qui n'étaient pas accessibles. Remplacé par des couleurs en dur (#E8DEF8, #6200EE).
- **Positionnement de viewPriority :** La barre de priorité était placée en dehors de la ConstraintLayout (comme enfant direct de MaterialCardView). Déplacée à l'intérieur pour que les contraintes fonctionnent.
- **RecyclerView non connecté :** Il manquait les lignes recyclerTasks.layoutManager et recyclerTasks.adapter dans onCreate. Les tâches étaient ajoutées au repository mais jamais affichées.
- **FAB non branché :** Le setOnClickListener du FloatingActionButton n'était pas appelé dans onCreate. Le bouton + ne faisait rien au clic.
- **refreshTasks() non utilisé :** Après ajout d'une tâche, le code appelait directement adapter.updateTasks(repository.fetchAllTasks()) au lieu de refreshTasks(), ce qui ignorait les filtres actifs et le tri par priorité.
---

## 4. Démarches pour comprendre le code généré

- **Architecture MVP :** Prise de temps pour comprendre la séparation View/Presenter/Contract. Le contrat définit les interfaces, le Presenter contient la logique, et la Vue (MainActivity) implémente TaskContract.View. L'avantage clé est que le Presenter n'a aucune dépendance Android, ce qui le rend testable unitairement.
- **ConstraintLayout :** Compréhension du système de contraintes où chaque vue référence une autre (constraintStart_toEndOf, constraintTop_toBottomOf). L'erreur viewPriority a permis de comprendre que les références doivent rester dans le même parent.
- **FakeView dans les tests :** Analyse de la classe FakeView qui implémente TaskContract.View pour enregistrer les appels du Presenter (displayedTasks, lastError, taskAddedCount). Cela permet de vérifier le comportement du Presenter sans émulateur.
- **Tests Espresso :** Compréhension de la syntaxe onView(withId(...)).perform(click()) et check(matches(isDisplayed())) pour simuler des interactions utilisateur réelles sur l'émulateur.

## 5. Modifications apportées au code généré et les raisons

- **Déplacement de viewPriority dans la ConstraintLayout :** la vue était enfant de MaterialCardView au lieu de ConstraintLayout, ce qui rendait mes contraintes invalides.
- **Réfactorisation vers l'architecture MVP :** Création d'un contrat (TaskContract), d'un Presenter (TaskPresenter) et transformation de MainActivity en Vue MVP pour séparer la logique métier de l'affichage.
- **Remplacement des couleurs Material 3 internes par des valeurs hex :** les ressources m3_button_tonal_container_color n'étaient pas accessibles et causaient une erreur de compilation.
- **Remplacement de adapter.updateTasks() par refreshTasks() :** pour que les filtres actifs et le tri par priorité soient appliqués après chaque action.

## 6. Réflexion critique sur l'apport de l'IAg

### Points positifs

- **Structure de tests :** l'IAg a proposé une approche FakeView pour les tests unitaires du Presenter, ce qui est une bonne pratique que je n'aurais pas nécessairement connue.
- **Accélération du développement :** la génération des layouts XML et du boilerplate Kotlin a permis de gagner un temps considérable sur les tâches répétitives.
- **Apprentissage de l'architecture MVP :** la refactorisation guidée a permis de comprendre concrètement la séparation des responsabilités, ce qui aurait été plus difficile à apprendre seul en partant de zéro.

### Points négatifs
- **Code parfois trop complexe pour le besoin :** l'IAg avait tendance à proposer des solutions plus élaborées que nécessaire. Par exemple, au début il m'avait proposé *sortedWith(compareBy<Task> { it.isCompleted }.thenByDescending { ... })* qui combinait tri par statut et par priorité, alors que j'avais seulement besoin d'un simple *sortedBy* pour trier par priorité.
- **Code non fonctionnel du premier coup :** plusieurs erreurs de compilation et de runtime ont nécessité du débogage (couleurs internes, vues mal placées, adapter non connecté). L'IAg ne teste pas le code qu'elle génère.
- **Manque de contexte du projet :** l'IAg ne connaissait pas l'ensemble de mon code à chaque réponse. Elle me générait parfois du code qui entrait en conflit avec ce que j'avais déjà écrit, et je devais moi-même m'assurer que tout restait cohérent.


### Conclusion

L'IAg s'est révélée un outil précieux pour accélérer mon développement et apprendre de nouvelles architectures, mais elle ne remplace pas ma compréhension en tant que développeur. Chaque morceau de code généré a nécessité de ma part une relecture attentive, des corrections et une adaptation au contexte de mon projet. L'IAg est un accélérateur, pas un substitut à la compétence technique.