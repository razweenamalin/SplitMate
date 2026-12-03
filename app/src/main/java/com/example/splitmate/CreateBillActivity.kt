package com.example.splitmate

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

class CreateBillActivity : AppCompatActivity() {

    private var lastShareText = ""
    private var billAlreadySaved = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_bill)

        // Connect XML components
        val etBillTitle = findViewById<EditText>(R.id.etBillTitle)
        val etBillAmount = findViewById<EditText>(R.id.etBillAmount)
        val etParticipants = findViewById<EditText>(R.id.etParticipants)

        val rgSplitMethod = findViewById<RadioGroup>(R.id.rgSplitMethod)
        val rbEqualSplit = findViewById<RadioButton>(R.id.rbEqualSplit)
        val rbCustomSplit = findViewById<RadioButton>(R.id.rbCustomSplit)

        val tvCustomAmountLabel =
            findViewById<TextView>(R.id.tvCustomAmountLabel)

        val tvCustomInstruction =
            findViewById<TextView>(R.id.tvCustomInstruction)

        val etCustomAmounts =
            findViewById<EditText>(R.id.etCustomAmounts)

        val tvCalculationResult =
            findViewById<TextView>(R.id.tvCalculationResult)

        val btnSaveBill = findViewById<Button>(R.id.btnSaveBill)
        val btnShareBill = findViewById<Button>(R.id.btnShareBill)
        val btnCancel = findViewById<Button>(R.id.btnCancel)

        // Show or hide Custom Split instructions
        rgSplitMethod.setOnCheckedChangeListener { _, checkedId ->

            val isCustom = checkedId == R.id.rbCustomSplit

            tvCustomAmountLabel.visibility =
                if (isCustom) View.VISIBLE else View.GONE

            tvCustomInstruction.visibility =
                if (isCustom) View.VISIBLE else View.GONE

            etCustomAmounts.visibility =
                if (isCustom) View.VISIBLE else View.GONE

            tvCalculationResult.visibility = View.GONE

            lastShareText = ""
            billAlreadySaved = false
        }

        // Reset saved state whenever the user changes bill details
        val inputFields = listOf(
            etBillTitle,
            etBillAmount,
            etParticipants,
            etCustomAmounts
        )

        inputFields.forEach { field ->

            field.addTextChangedListener(object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    billAlreadySaved = false
                    lastShareText = ""
                    tvCalculationResult.visibility = View.GONE
                }

                override fun afterTextChanged(s: Editable?) {
                }
            })
        }

        // Calculate and Save Bill
        btnSaveBill.setOnClickListener {

            if (billAlreadySaved) {
                Toast.makeText(
                    this,
                    "This bill has already been saved. Change the details to save another bill.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            val title = etBillTitle.text.toString().trim()
            val amountText = etBillAmount.text.toString().trim()
            val participantsText =
                etParticipants.text.toString().trim()

            // Validate bill title
            if (title.isEmpty()) {
                etBillTitle.error = "Please enter a bill title"
                etBillTitle.requestFocus()
                return@setOnClickListener
            }

            if (title.contains("|") ||
                title.contains("\n") ||
                title.contains("\r")
            ) {
                etBillTitle.error =
                    "Please enter a title without special line separators"
                etBillTitle.requestFocus()
                return@setOnClickListener
            }

            // Validate total amount
            if (amountText.isEmpty()) {
                etBillAmount.error = "Please enter the total amount"
                etBillAmount.requestFocus()
                return@setOnClickListener
            }

            val totalCents = convertToCents(amountText)

            if (totalCents == null || totalCents <= 0L) {
                etBillAmount.error =
                    "Enter a valid amount greater than RM0.00 (maximum 2 decimal places)"
                etBillAmount.requestFocus()
                return@setOnClickListener
            }

            // Validate number of participants
            if (participantsText.isEmpty()) {
                etParticipants.error =
                    "Please enter the number of people"
                etParticipants.requestFocus()
                return@setOnClickListener
            }

            val numberOfPeople = participantsText.toIntOrNull()

            if (numberOfPeople == null ||
                numberOfPeople < 1 ||
                numberOfPeople > 100
            ) {
                etParticipants.error =
                    "Enter a number between 1 and 100"
                etParticipants.requestFocus()
                return@setOnClickListener
            }

            val amounts = mutableListOf<Long>()
            var resultText: String

            // Equal Split
            if (rbEqualSplit.isChecked) {

                val baseAmount = totalCents / numberOfPeople
                val remainder = totalCents % numberOfPeople

                for (i in 0 until numberOfPeople) {

                    val personAmount =
                        if (i < remainder) baseAmount + 1
                        else baseAmount

                    amounts.add(personAmount)
                }

                resultText = "EQUAL SPLIT RESULT\n\n"

                for (i in amounts.indices) {
                    resultText +=
                        "Person ${i + 1}: ${formatRM(amounts[i])}\n"
                }

                resultText +=
                    "\nTotal: ${formatRM(totalCents)}"

            } else {

                // Custom Split
                val customText =
                    etCustomAmounts.text.toString().trim()

                if (customText.isEmpty()) {
                    etCustomAmounts.error =
                        "Please enter individual amounts"
                    etCustomAmounts.requestFocus()
                    return@setOnClickListener
                }

                val customAmounts = customText.split(",")

                if (customAmounts.size != numberOfPeople) {

                    etCustomAmounts.error =
                        "Enter exactly $numberOfPeople amounts"

                    etCustomAmounts.requestFocus()

                    Toast.makeText(
                        this,
                        "You entered ${customAmounts.size} amounts, but $numberOfPeople are required.",
                        Toast.LENGTH_LONG
                    ).show()

                    return@setOnClickListener
                }

                for (i in customAmounts.indices) {

                    val value = customAmounts[i].trim()
                    val individualCents = convertToCents(value)

                    if (individualCents == null ||
                        individualCents < 0L
                    ) {
                        etCustomAmounts.error =
                            "Enter valid amounts with up to 2 decimal places"

                        etCustomAmounts.requestFocus()
                        return@setOnClickListener
                    }

                    amounts.add(individualCents)
                }

                val customTotalCents = amounts.sum()

                // Check custom amounts match total bill
                if (customTotalCents != totalCents) {

                    Toast.makeText(
                        this,
                        "Your individual amounts total ${formatRM(customTotalCents)}, but the bill total is ${formatRM(totalCents)}.",
                        Toast.LENGTH_LONG
                    ).show()

                    return@setOnClickListener
                }

                resultText = "CUSTOM SPLIT RESULT\n\n"

                for (i in amounts.indices) {
                    resultText +=
                        "Person ${i + 1}: ${formatRM(amounts[i])}\n"
                }

                resultText +=
                    "\nTotal: ${formatRM(customTotalCents)}"
            }

            // Display calculation result
            tvCalculationResult.text = resultText
            tvCalculationResult.visibility = View.VISIBLE

            // Prepare text for sharing
            lastShareText =
                "SplitMate - $title\n\n" +
                        "Total Bill: ${formatRM(totalCents)}\n" +
                        "Participants: $numberOfPeople\n\n" +
                        resultText +
                        "\n\nShared using SplitMate"

            // Save bill to SharedPreferences
            val sharedPreferences = getSharedPreferences(
                "SplitMateBills",
                MODE_PRIVATE
            )

            val existingBills =
                sharedPreferences.getString("bills", "")

            val formattedAmount =
                formatRM(totalCents).removePrefix("RM ")

            val newBill = "$title|$formattedAmount"

            val updatedBills =
                if (existingBills.isNullOrEmpty()) {
                    newBill
                } else {
                    "$existingBills\n$newBill"
                }

            sharedPreferences.edit()
                .putString("bills", updatedBills)
                .apply()

            billAlreadySaved = true

            Toast.makeText(
                this,
                "Bill calculated and saved successfully!",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Share Bill using Android Share Intent
        btnShareBill.setOnClickListener {

            if (lastShareText.isEmpty()) {

                Toast.makeText(
                    this,
                    "Please calculate the bill first",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        "SplitMate Bill"
                    )
                    putExtra(
                        Intent.EXTRA_TEXT,
                        lastShareText
                    )
                }

                val chooser = Intent.createChooser(
                    shareIntent,
                    "Share Bill Using"
                )

                startActivity(chooser)
            }
        }

        // Cancel Button
        btnCancel.setOnClickListener {
            finish()
        }
    }

    // Convert monetary value into cents accurately
    private fun convertToCents(value: String): Long? {

        return try {
            val amount = BigDecimal(value)

            if (amount.scale() > 2) {
                return null
            }

            amount.movePointRight(2)
                .setScale(0, RoundingMode.UNNECESSARY)
                .longValueExact()

        } catch (e: Exception) {
            null
        }
    }

    // Format cents into RM currency
    private fun formatRM(cents: Long): String {

        return String.format(
            Locale.US,
            "RM %.2f",
            cents / 100.0
        )
    }
}
