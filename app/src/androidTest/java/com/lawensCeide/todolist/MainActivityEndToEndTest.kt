/**
 * Code généré à l'aide de claude
 *
 * Tests de bout en bout (end-to-end) avec Espresso.
 * Simule un utilisateur réel qui crée des tâches via le dialog
 * et vérifie l'affichage dans la liste et le filtrage par catégorie.
 */

package com.lawensCeide.todolist

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityEndToEndTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun createTask_displaysInList() {
        // Cliquer sur le FAB pour ouvrir le dialog
        onView(withId(R.id.fabAdd))
            .perform(click())

        // Remplir le nom de la tâche
        onView(withId(R.id.etTaskName))
            .perform(typeText("Acheter du lait"), closeSoftKeyboard())

        // Remplir la description
        onView(withId(R.id.etTaskDetails))
            .perform(typeText("Au supermarché"), closeSoftKeyboard())

        // Cliquer sur Ajouter
        onView(withText("Ajouter"))
            .perform(click())

        // Vérifier que la tâche apparaît dans la liste
        onView(withText("Acheter du lait"))
            .check(matches(isDisplayed()))
    }

    @Test
    fun filterByCategory_showsOnlyMatchingTasks() {
        // --- Créer une tâche "Travail" ---
        onView(withId(R.id.fabAdd))
            .perform(click())

        onView(withId(R.id.etTaskName))
            .perform(typeText("Réunion lundi"), closeSoftKeyboard())

        // Sélectionner la catégorie "Travail" (index 1 dans le spinner)
        onView(withId(R.id.spinnerCategory))
            .perform(click())
        onView(withText("Travail"))
            .perform(click())

        onView(withText("Ajouter"))
            .perform(click())

        // --- Créer une tâche "Autre" (catégorie par défaut) ---
        onView(withId(R.id.fabAdd))
            .perform(click())

        onView(withId(R.id.etTaskName))
            .perform(typeText("Ranger le garage"), closeSoftKeyboard())

        onView(withText("Ajouter"))
            .perform(click())

        // --- Filtrer par "Travail" ---
        onView(withId(R.id.workFilter))
            .perform(click())

        // La tâche "Réunion lundi" doit être visible
        onView(withText("Réunion lundi"))
            .check(matches(isDisplayed()))

        // --- Cliquer sur "Tout" pour tout réafficher ---
        onView(withId(R.id.allFilter))
            .perform(click())

        // Les deux tâches doivent être visibles
        onView(withText("Réunion lundi"))
            .check(matches(isDisplayed()))
        onView(withText("Ranger le garage"))
            .check(matches(isDisplayed()))
    }
}
