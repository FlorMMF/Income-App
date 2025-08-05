package com.flowers.income.navigation

import kotlinx.serialization.Serializable


@Serializable // Add this annotation
sealed class Screen(
    val route: String, // The unique string path for navigation
    val label: String // A user-friendly label, e.g., for tabs
    // You could add more properties here, like an icon resource ID
) {
    @Serializable
    object Incomes : Screen(route = "incomes_screen", label = "Incomes")

    @Serializable
    object Expenses : Screen(route = "expenses_screen", label = "Expenses")

    @Serializable
    object Graphic : Screen(route = "graphic_screen", label = "Graphic")

    @Serializable
    object addIncome : Screen(route = "addIncome_screen", label = "addIncome")

    @Serializable
    object editDistribution : Screen(route = "editDistribution_screen", label = "editDistribution")

    @Serializable
    object addType : Screen(route = "addType_screen", label = "addType")

    @Serializable
    object addExpense : Screen(route = "addExpense_screen", label = "addExpense")



    companion object {
        val entries: List<Screen> = listOf(Incomes, Expenses, Graphic)

        // Optional: Helper to find a screen by its route
        fun fromRoute(route: String?): Screen? = // Make it nullable if a route might not match
            entries.find { it.route == route }
    }
}

@Serializable // This was already here and is fine
object Principal