// Déclaration du package et imports nécessaires
package com.example.calculator

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import java.text.DecimalFormat

/**
 * Classe principale MainActivity qui hérite de AppCompatActivity
 * Cette classe gère l'interface utilisateur et la logique de la calculatrice
 */
class MainActivity : AppCompatActivity() {

    // Déclaration des vues avec lateinit (initialisation différée)
    private lateinit var tvOperation: TextView  // TextView pour afficher l'opération en cours
    private lateinit var tvResult: TextView     // TextView pour afficher le résultat actuel

    // Variables pour gérer l'état de la calculatrice
    private var currentInput = StringBuilder()  // Stocke la saisie actuelle de l'utilisateur
    private var currentOperation = ""           // Stocke l'opération en cours (+, -, ×, ÷)
    private var firstOperand = ""               // Stocke le premier nombre pour les opérations
    private var shouldResetInput = false        // Indique si l'entrée doit être réinitialisée
    private var parenthesesCount = 0            // Compte le nombre de parenthèses ouvertes

    /**
     * Méthode appelée lors de la création de l'activité
     * C'est le point d'entrée principal de l'application
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Charge le layout depuis le fichier XML
        setContentView(R.layout.activity_main)

        // Initialise tous les composants de l'interface
        initializeViews()
        // Configure les boutons numériques (0-9)
        setupNumberButtons()
        // Configure les boutons d'opérations (+, -, ×, ÷, =)
        setupOperationButtons()
        // Configure les boutons de fonctions (C, %, ())
        setupFunctionButtons()
    }

    /**
     * Initialise les références vers les éléments de l'interface utilisateur
     * Cette méthode relie le code Kotlin au layout XML
     */
    private fun initializeViews() {
        // Trouve la TextView d'opération par son ID
        tvOperation = findViewById(R.id.tv_operation)
        // Trouve la TextView de résultat par son ID
        tvResult = findViewById(R.id.tv_result)
    }

    /**
     * Configure les écouteurs de clic pour tous les boutons numériques
     * Gère les chiffres 0-9 et le point décimal
     */
    private fun setupNumberButtons() {
        // Liste de tous les IDs des boutons numériques
        val numberButtons = listOf(
            R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
            R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9
        )

        // Pour chaque bouton numérique, ajoute un écouteur de clic
        numberButtons.forEach { buttonId ->
            findViewById<Button>(buttonId).setOnClickListener {
                // Lorsqu'un bouton est cliqué, appelle onNumberButtonClick avec le texte du bouton
                onNumberButtonClick((it as Button).text.toString())
            }
        }

        // Configuration spécifique du bouton décimal
        findViewById<Button>(R.id.btn_decimal).setOnClickListener {
            // Vérifie si on peut ajouter un point décimal
            if (currentInput.isEmpty() || !currentInput.contains(".")) {
                // Si l'entrée est vide, ajoute "0" avant le point
                if (currentInput.isEmpty()) {
                    currentInput.append("0")
                }
                // Ajoute le point décimal
                currentInput.append(".")
                // Met à jour l'affichage
                updateDisplay()
            }
        }
    }

    /**
     * Configure les écouteurs de clic pour les boutons d'opérations mathématiques
     */
    private fun setupOperationButtons() {
        // Bouton addition - appelle onOperationButtonClick avec "+"
        findViewById<Button>(R.id.btn_add).setOnClickListener { onOperationButtonClick("+") }
        // Bouton soustraction - appelle onOperationButtonClick avec "-"
        findViewById<Button>(R.id.btn_subtract).setOnClickListener { onOperationButtonClick("-") }
        // Bouton multiplication - appelle onOperationButtonClick avec "×"
        findViewById<Button>(R.id.btn_multiply).setOnClickListener { onOperationButtonClick("×") }
        // Bouton division - appelle onOperationButtonClick avec "÷"
        findViewById<Button>(R.id.btn_divide).setOnClickListener { onOperationButtonClick("÷") }
        // Bouton égal - déclenche le calcul du résultat
        findViewById<Button>(R.id.btn_equals).setOnClickListener { calculateResult() }
    }

    /**
     * Configure les écouteurs de clic pour les boutons de fonctions spéciales
     */
    private fun setupFunctionButtons() {
        // Bouton Clear (C) - réinitialise complètement la calculatrice
        findViewById<Button>(R.id.btn_clear).setOnClickListener {
            clearAll()
        }

        // Bouton Pourcentage (%) - convertit le nombre actuel en pourcentage
        findViewById<Button>(R.id.btn_percent).setOnClickListener {
            calculatePercentage()
        }

        // Bouton Parenthèses - alterne entre l'ouverture et la fermeture de parenthèses
        findViewById<Button>(R.id.btn_parentheses).setOnClickListener {
            toggleParentheses()
        }
    }

    /**
     * Gère le clic sur un bouton numérique
     * @param number Le chiffre cliqué sous forme de String
     */
    private fun onNumberButtonClick(number: String) {
        // Si un reset est demandé (après une opération), vide l'entrée actuelle
        if (shouldResetInput) {
            currentInput.clear()
            shouldResetInput = false
        }

        // Empêche d'avoir plusieurs zéros au début (ex: "00")
        if (number == "0" && currentInput.toString() == "0") {
            return  // Sort de la fonction sans rien faire
        }

        // Si l'entrée actuelle est "0", la vide avant d'ajouter le nouveau chiffre
        if (currentInput.toString() == "0") {
            currentInput.clear()
        }

        // Ajoute le chiffre à l'entrée actuelle
        currentInput.append(number)
        // Met à jour l'affichage
        updateDisplay()
    }

    /**
     * Gère le clic sur un bouton d'opération
     * @param operation L'opération sélectionnée (+, -, ×, ÷)
     */
    private fun onOperationButtonClick(operation: String) {
        // Vérifie qu'il y a une entrée actuelle
        if (currentInput.isNotEmpty()) {
            // Si une opération est déjà en cours, calcule d'abord le résultat
            if (firstOperand.isNotEmpty() && currentOperation.isNotEmpty() && !shouldResetInput) {
                calculateResult()
            }

            // Sauvegarde le premier opérande et l'opération
            firstOperand = currentInput.toString()
            currentOperation = operation
            // Indique que la prochaine entrée resettera l'affichage
            shouldResetInput = true

            // Met à jour l'affichage de l'opération
            updateOperationDisplay()
        } else if (firstOperand.isNotEmpty() && currentOperation.isEmpty()) {
            // Permet de changer l'opération si le premier opérande est déjà saisi
            currentOperation = operation
            updateOperationDisplay()
        }
    }

    /**
     * Calcule le résultat de l'opération en cours
     */
    private fun calculateResult() {
        // Vérifie que tous les éléments nécessaires sont présents
        if (firstOperand.isNotEmpty() && currentOperation.isNotEmpty() && currentInput.isNotEmpty()) {
            val secondOperand = currentInput.toString()
            // Effectue le calcul
            val result = performCalculation(firstOperand, secondOperand, currentOperation)

            // Affiche l'opération complète dans la zone d'opération
            tvOperation.text = "$firstOperand $currentOperation $secondOperand ="

            // Affiche le résultat dans la zone de résultat
            currentInput.clear()
            currentInput.append(result)
            updateResultDisplay()

            // Réinitialise pour la prochaine opération
            firstOperand = result
            shouldResetInput = true
            currentOperation = ""
        }
    }

    /**
     * Effectue le calcul mathématique entre deux nombres
     * @param first Le premier opérande
     * @param second Le deuxième opérande
     * @param operation L'opération à effectuer
     * @return Le résultat sous forme de String
     */
    private fun performCalculation(first: String, second: String, operation: String): String {
        return try {
            // Convertit les strings en nombres décimaux
            val firstNum = first.toDouble()
            val secondNum = second.toDouble()

            // Effectue l'opération correspondante
            when (operation) {
                "+" -> firstNum + secondNum
                "-" -> firstNum - secondNum
                "×" -> firstNum * secondNum
                "÷" -> {
                    // Vérifie la division par zéro
                    if (secondNum == 0.0) {
                        "Erreur"
                    } else {
                        firstNum / secondNum
                    }
                }
                else -> firstNum  // Par défaut, retourne le premier nombre
            }.let { result ->
                // Traite le résultat selon son type
                if (result is Double) {
                    formatResult(result)  // Formate le nombre
                } else {
                    result.toString()     // Retourne "Erreur" comme String
                }
            }
        } catch (e: NumberFormatException) {
            // Gestion d'erreur si la conversion échoue
            "Erreur"
        }
    }

    /**
     * Formate un nombre décimal pour l'affichage
     * @param result Le nombre à formater
     * @return Le nombre formaté sous forme de String
     */
    private fun formatResult(result: Double): String {
        return if (result % 1 == 0.0) {
            // Si c'est un entier, affiche sans décimales
            result.toLong().toString()
        } else {
            // Sinon, formate avec maximum 4 décimales
            val df = DecimalFormat("#.####")
            df.format(result)
        }
    }

    /**
     * Calcule le pourcentage du nombre actuel
     */
    private fun calculatePercentage() {
        if (currentInput.isNotEmpty()) {
            // Convertit l'entrée en nombre
            val number = currentInput.toString().toDoubleOrNull()
            if (number != null) {
                // Calcule le pourcentage (division par 100)
                val percentage = number / 100
                // Remplace l'entrée actuelle par le pourcentage
                currentInput.clear()
                currentInput.append(formatResult(percentage))
                updateDisplay()
            }
        }
    }

    /**
     * Alterne entre l'ouverture et la fermeture de parenthèses
     */
    private fun toggleParentheses() {
        if (parenthesesCount % 2 == 0) {
            // Ouvrir une parenthèse
            if (currentInput.isEmpty() || shouldResetInput) {
                currentInput.clear()
                currentInput.append("(")
                shouldResetInput = false
            } else {
                currentInput.append("(")
            }
            parenthesesCount++
        } else {
            // Fermer une parenthèse
            currentInput.append(")")
            parenthesesCount++
        }
        updateDisplay()
    }

    /**
     * Réinitialise complètement la calculatrice
     */
    private fun clearAll() {
        currentInput.clear()
        currentInput.append("0")  // Remet à zéro
        firstOperand = ""         // Réinitialise le premier opérande
        currentOperation = ""     // Réinitialise l'opération
        shouldResetInput = false  // Réinitialise le flag de reset
        parenthesesCount = 0      // Réinitialise le compteur de parenthèses
        tvOperation.text = ""     // Vide l'affichage d'opération
        tvResult.text = "0"       // Remet l'affichage de résultat à zéro
    }

    /**
     * Met à jour l'affichage complet
     */
    private fun updateDisplay() {
        updateResultDisplay()
        updateOperationDisplay()
    }

    /**
     * Met à jour l'affichage du résultat
     */
    private fun updateResultDisplay() {
        // Affiche "0" si l'entrée est vide, sinon affiche l'entrée actuelle
        tvResult.text = if (currentInput.isEmpty()) "0" else currentInput.toString()
    }

    /**
     * Met à jour l'affichage de l'opération en cours
     */
    private fun updateOperationDisplay() {
        val operationText = if (firstOperand.isNotEmpty() && currentOperation.isNotEmpty()) {
            // Affiche "premierNombre opération"
            "$firstOperand $currentOperation"
        } else {
            // Affiche rien si aucune opération en cours
            ""
        }
        tvOperation.text = operationText
    }

    // ============================================================
    // GESTION DU CYCLE DE VIE - PERSISTANCE DES DONNÉES
    // ============================================================

    /**
     * Sauvegarde l'état actuel de la calculatrice lors d'un changement de configuration
     * (comme la rotation de l'écran)
     * @param outState Bundle pour sauvegarder l'état
     */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Sauvegarde toutes les variables importantes
        outState.putString("currentInput", currentInput.toString())
        outState.putString("firstOperand", firstOperand)
        outState.putString("currentOperation", currentOperation)
        outState.putBoolean("shouldResetInput", shouldResetInput)
        outState.putInt("parenthesesCount", parenthesesCount)
    }

    /**
     * Restaure l'état sauvegardé après un changement de configuration
     * @param savedInstanceState Bundle contenant l'état sauvegardé
     */
    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        // Restaure toutes les variables depuis le Bundle
        currentInput = StringBuilder(savedInstanceState.getString("currentInput", "0"))
        firstOperand = savedInstanceState.getString("firstOperand", "")
        currentOperation = savedInstanceState.getString("currentOperation", "")
        shouldResetInput = savedInstanceState.getBoolean("shouldResetInput", false)
        parenthesesCount = savedInstanceState.getInt("parenthesesCount", 0)
        // Met à jour l'affichage avec les données restaurées
        updateDisplay()
    }
}