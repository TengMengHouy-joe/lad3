
package com.example.lab3.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.lab3.data.Expense
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

private val expenseCategories = listOf(
    "Food",
    "Transport",
    "Shopping",
    "Bills",
    "Other"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormScreen(
    initialExpense: Expense?,
    onSave: (Expense) -> Unit,
    onBack: () -> Unit
) {
    val isEditing = initialExpense != null

    var amountText by rememberSaveable(initialExpense?.id) {
        mutableStateOf(initialExpense?.amount?.toString() ?: "")
    }

    var currency by rememberSaveable(initialExpense?.id) {
        mutableStateOf(initialExpense?.currency ?: "KHR")
    }

    var category by rememberSaveable(initialExpense?.id) {
        mutableStateOf(initialExpense?.category ?: "")
    }

    var selectedDateText by rememberSaveable(initialExpense?.id) {
        mutableStateOf(
            (initialExpense?.date ?: LocalDate.now()).toString()
        )
    }

    val selectedDate = LocalDate.parse(selectedDateText)

    var remark by rememberSaveable(initialExpense?.id) {
        mutableStateOf(initialExpense?.remark ?: "")
    }

    var amountTouched by rememberSaveable {
        mutableStateOf(false)
    }

    var categoryTouched by rememberSaveable {
        mutableStateOf(false)
    }

    var remarkTouched by rememberSaveable {
        mutableStateOf(false)
    }

    var showCategoryDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showDatePicker by rememberSaveable {
        mutableStateOf(false)
    }

    var showDiscardDialog by rememberSaveable {
        mutableStateOf(false)
    }

    val amount = amountText.toDoubleOrNull()

    // KHR must be at least 100 and a whole number.
    // USD can be any positive decimal amount.
    val amountValid = amount != null &&
            amount.isFinite() &&
            when (currency) {
                "KHR" -> amount >= 100.0 && amount % 1.0 == 0.0
                "USD" -> amount > 0.0
                else -> false
            }

    val categoryValid = category.isNotBlank()
    val remarkValid = remark.length <= 60

    val formValid = amountValid && categoryValid && remarkValid

    val isDirty =
        amountText != (initialExpense?.amount?.toString() ?: "") ||
                currency != (initialExpense?.currency ?: "KHR") ||
                category != (initialExpense?.category ?: "") ||
                selectedDate != (initialExpense?.date ?: LocalDate.now()) ||
                remark != (initialExpense?.remark ?: "")

    fun handleBack() {
        if (isDirty) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    BackHandler {
        handleBack()
    }

    // Main form
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = if (isEditing) "Edit Expense" else "Add Expense",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Amount
        Text(
            text = "Amount",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        OutlinedTextField(
            value = amountText,
            onValueChange = { newValue ->
                val validCharacters = if (currency == "KHR") {
                    newValue.all { it in '0'..'9' }
                } else {
                    newValue.count { it == '.' } <= 1 &&
                            newValue.all {
                                it in '0'..'9' || it == '.'
                            }
                }

                if (validCharacters) {
                    amountText = newValue
                    amountTouched = true
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Enter amount") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (currency == "KHR") {
                    KeyboardType.Number
                } else {
                    KeyboardType.Decimal
                }
            ),
            isError = amountTouched && !amountValid,
            supportingText = {
                AnimatedVisibility(
                    visible = amountTouched && !amountValid
                ) {
                    Text(
                        text = if (currency == "KHR") {
                            "Enter a whole KHR amount of at least 100"
                        } else {
                            "Enter an amount more than 0"
                        },
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Currency
        Text(
            text = "Currency",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("KHR", "USD").forEach { option ->
                if (currency == option) {
                    Button(
                        onClick = {
                            currency = option
                            amountTouched = amountText.isNotBlank()
                        }
                    ) {
                        Text(option)
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            currency = option
                            amountTouched = amountText.isNotBlank()
                        }
                    ) {
                        Text(option)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Category
        Text(
            text = "Category",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        OutlinedButton(
            onClick = {
                showCategoryDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = category.ifBlank {
                    "Choose a category"
                }
            )
        }

        AnimatedVisibility(
            visible = categoryTouched && !categoryValid
        ) {
            Text(
                text = "Choose a category",
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Date
        Text(
            text = "Date",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        OutlinedButton(
            onClick = {
                showDatePicker = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(selectedDate.toString())
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Remark
        Text(
            text = "Remark",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        OutlinedTextField(
            value = remark,
            onValueChange = {
                if (it.length <= 60) {
                    remark = it
                }
                remarkTouched = true
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Optional remark") },
            singleLine = true,
            isError = remarkTouched && !remarkValid,
            supportingText = {
                AnimatedVisibility(
                    visible = remarkTouched && !remarkValid
                ) {
                    Text(
                        text = "Use 60 characters or fewer",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Save
        Button(
            onClick = {
                if (formValid) {
                    val savedExpense = Expense(
                        id = initialExpense?.id
                            ?: UUID.randomUUID().toString(),
                        amount = amount!!,
                        currency = currency,
                        category = category,
                        date = selectedDate,
                        remark = remark.takeIf { it.isNotBlank() }
                    )

                    onSave(savedExpense)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = formValid
        ) {
            Text(
                if (isEditing) "Update Expense"
                else "Save Expense"
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                handleBack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }

    // Category dialog
    if (showCategoryDialog) {
        AlertDialog(
            onDismissRequest = {
                showCategoryDialog = false
            },
            title = {
                Text("Choose Category")
            },
            text = {
                Column {
                    expenseCategories.forEach { option ->
                        TextButton(
                            onClick = {
                                category = option
                                categoryTouched = true
                                showCategoryDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(option)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = {
                        showCategoryDialog = false
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }

    // Date picker dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
                .atStartOfDay(ZoneId.of("UTC"))
                .toInstant()
                .toEpochMilli()
        )

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDateText = Instant
                                .ofEpochMilli(millis)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                                .toString()
                        }

                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Discard confirmation
    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = {
                showDiscardDialog = false
            },
            title = {
                Text("Discard changes?")
            },
            text = {
                Text("Your changes will not be saved.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    }
                ) {
                    Text("Discard")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                    }
                ) {
                    Text("Keep Editing")
                }
            }
        )
    }
}
