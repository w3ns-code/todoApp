package com.lawensCeide.todolist.model

import java.util.UUID

data class Task(

    // Date de creation de la tache
    val createdAt: Long = System.currentTimeMillis(),

    // Indique si la tache est terminee
    val isCompleted: Boolean = false,

    // Niveau de priorite
    val taskLevel: Priority = Priority.MOYENNE,

    // Categorie de la tache
    val taskType: Category = Category.OTHER,

    // Description detaillee
    val taskDetails: String = "",

    // Titre de la tache
    val taskName: String,

    // Identifiant unique de la tache
    val taskId: String = UUID.randomUUID().toString()

) {

}