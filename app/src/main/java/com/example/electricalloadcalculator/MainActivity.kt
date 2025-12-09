package com.student.electricalloadcalculator

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.pow
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {

    // Константи
    private val efficiency = 0.92
    private val powerFactor = 0.9
    private val loadVoltage = 0.38

    private val shopPower = 2330.0
    private val shopUtilizationPower = 752.0
    private val shopReactivePower = 657.0
    private val shopTotalPower = 96388.0
    private val shopPowerCoefficient = 0.7

    // Поля вводу
    private lateinit var etPowerEP1: EditText
    private lateinit var etUtilizationEP6: EditText
    private lateinit var etReactiveFactorEP4: EditText
    private lateinit var btnCalculate: Button

    // Результати для ШР
    private lateinit var tvGroupUtilization: TextView
    private lateinit var tvEffectiveNumEP: TextView
    private lateinit var tvPowerCoefficient: TextView
    private lateinit var tvActiveLoad: TextView
    private lateinit var tvReactiveLoad: TextView
    private lateinit var tvTotalPowerResult: TextView
    private lateinit var tvGroupCurrent: TextView

    // Результати для цеху
    private lateinit var tvGroupUtilizationShop: TextView
    private lateinit var tvEffectiveNumEPShop: TextView
    private lateinit var tvPowerCoefficientShop: TextView
    private lateinit var tvActiveLoadShop: TextView
    private lateinit var tvReactiveLoadShop: TextView
    private lateinit var tvTotalPowerShop: TextView
    private lateinit var tvGroupCurrentShop: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupListeners()
        setupResultLabels()
    }

    private fun initViews() {
        // Поля вводу
        etPowerEP1 = findViewById(R.id.etPowerEP1)
        etUtilizationEP6 = findViewById(R.id.etUtilizationEP6)
        etReactiveFactorEP4 = findViewById(R.id.etReactiveFactorEP4)
        btnCalculate = findViewById(R.id.btnCalculate)

        // Результати для ШР
        tvGroupUtilization = findViewById<View>(R.id.rowGroupUtilization).findViewById(R.id.tvValue)
        tvEffectiveNumEP = findViewById<View>(R.id.rowEffectiveNumEP).findViewById(R.id.tvValue)
        tvPowerCoefficient = findViewById<View>(R.id.rowPowerCoefficient).findViewById(R.id.tvValue)
        tvActiveLoad = findViewById<View>(R.id.rowActiveLoad).findViewById(R.id.tvValue)
        tvReactiveLoad = findViewById<View>(R.id.rowReactiveLoad).findViewById(R.id.tvValue)
        tvTotalPowerResult = findViewById<View>(R.id.rowTotalPowerResult).findViewById(R.id.tvValue)
        tvGroupCurrent = findViewById<View>(R.id.rowGroupCurrent).findViewById(R.id.tvValue)

        // Результати для цеху
        tvGroupUtilizationShop = findViewById<View>(R.id.rowGroupUtilizationShop).findViewById(R.id.tvValue)
        tvEffectiveNumEPShop = findViewById<View>(R.id.rowEffectiveNumEPShop).findViewById(R.id.tvValue)
        tvPowerCoefficientShop = findViewById<View>(R.id.rowPowerCoefficientShop).findViewById(R.id.tvValue)
        tvActiveLoadShop = findViewById<View>(R.id.rowActiveLoadShop).findViewById(R.id.tvValue)
        tvReactiveLoadShop = findViewById<View>(R.id.rowReactiveLoadShop).findViewById(R.id.tvValue)
        tvTotalPowerShop = findViewById<View>(R.id.rowTotalPowerShop).findViewById(R.id.tvValue)
        tvGroupCurrentShop = findViewById<View>(R.id.rowGroupCurrentShop).findViewById(R.id.tvValue)
    }

    private fun setupResultLabels() {
        // Встановлюємо підписи для ШР
        findViewById<View>(R.id.rowGroupUtilization).findViewById<TextView>(R.id.tvLabel).text =
            "Груповий коефіцієнт використання:"
        findViewById<View>(R.id.rowEffectiveNumEP).findViewById<TextView>(R.id.tvLabel).text =
            "Ефективна кількість ЕП:"
        findViewById<View>(R.id.rowPowerCoefficient).findViewById<TextView>(R.id.tvLabel).text =
            "Розрахунковий коефіцієнт активної потужності:"
        findViewById<View>(R.id.rowActiveLoad).findViewById<TextView>(R.id.tvLabel).text =
            "Розрахункове активне навантаження (кВт):"
        findViewById<View>(R.id.rowReactiveLoad).findViewById<TextView>(R.id.tvLabel).text =
            "Розрахункове реактивне навантаження (кВар):"
        findViewById<View>(R.id.rowTotalPowerResult).findViewById<TextView>(R.id.tvLabel).text =
            "Повна потужність (кВт):"
        findViewById<View>(R.id.rowGroupCurrent).findViewById<TextView>(R.id.tvLabel).text =
            "Розрахунковий груповий струм (А):"

        // Встановлюємо підписи для цеху
        findViewById<View>(R.id.rowGroupUtilizationShop).findViewById<TextView>(R.id.tvLabel).text =
            "Коефіцієнт використання цеху:"
        findViewById<View>(R.id.rowEffectiveNumEPShop).findViewById<TextView>(R.id.tvLabel).text =
            "Ефективна кількість ЕП цеху:"
        findViewById<View>(R.id.rowPowerCoefficientShop).findViewById<TextView>(R.id.tvLabel).text =
            "Розрахунковий коефіцієнт цеху:"
        findViewById<View>(R.id.rowActiveLoadShop).findViewById<TextView>(R.id.tvLabel).text =
            "Активне навантаження на шинах 0,38 кВ ТП (кВт):"
        findViewById<View>(R.id.rowReactiveLoadShop).findViewById<TextView>(R.id.tvLabel).text =
            "Реактивне навантаження на шинах 0,38 кВ ТП (кВар):"
        findViewById<View>(R.id.rowTotalPowerShop).findViewById<TextView>(R.id.tvLabel).text =
            "Повна потужність на шинах 0,38 кВ ТП (кВА):"
        findViewById<View>(R.id.rowGroupCurrentShop).findViewById<TextView>(R.id.tvLabel).text =
            "Груповий струм на шинах 0,38 кВ ТП (А):"
    }

    private fun setupListeners() {
        btnCalculate.setOnClickListener {
            if (validateInputs()) {
                performCalculations()
            }
        }
    }

    private fun validateInputs(): Boolean {
        val powerText = etPowerEP1.text.toString()
        val utilizationText = etUtilizationEP6.text.toString()
        val reactiveFactorText = etReactiveFactorEP4.text.toString()

        if (powerText.isEmpty() || utilizationText.isEmpty() || reactiveFactorText.isEmpty()) {
            Toast.makeText(this, "Будь ласка, заповніть всі поля", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun performCalculations() {
        // Отримуємо введені значення
        val inputPowerEP1 = etPowerEP1.text.toString().toDouble()
        val inputUtilizationEP6 = etUtilizationEP6.text.toString().toDouble()
        val inputReactiveFactorEP4 = etReactiveFactorEP4.text.toString().toDouble()

        // Масиви даних для ЕП
        val numEP = doubleArrayOf(4.0, 2.0, 4.0, 1.0, 1.0, 1.0, 2.0, 1.0)
        val powerEP = doubleArrayOf(inputPowerEP1, 14.0, 42.0, 36.0, 20.0, 40.0, 32.0, 20.0)
        val utilizationEP = doubleArrayOf(0.15, 0.12, 0.15, 0.3, 0.5, inputUtilizationEP6, 0.2, 0.65)
        val reactiveFactorEP = doubleArrayOf(1.33, 1.0, 1.33, inputReactiveFactorEP4, 0.75, 1.0, 1.0, 0.75)

        // Розрахунок загальних потужностей
        val totalPower = DoubleArray(8)
        val sumPower = DoubleArray(8)
        var totalPowerSum = 0.0
        var sumPowerSum = 0.0

        for (i in numEP.indices) {
            totalPower[i] = numEP[i] * powerEP[i]
            sumPower[i] = numEP[i] * powerEP[i].pow(2)
            totalPowerSum += totalPower[i]
            sumPowerSum += sumPower[i]
        }

        // Розрахунок для ШР
        var utilizationSum = 0.0
        for (i in totalPower.indices) {
            utilizationSum += totalPower[i] * utilizationEP[i]
        }
        val groupUtilization = utilizationSum / totalPowerSum

        val effectiveNumEP = totalPowerSum.pow(2) / sumPowerSum

        val powerCoefficient = 1.25

        val activeLoad = powerCoefficient * utilizationSum

        var reactivePowerSum = 0.0
        for (i in totalPower.indices) {
            reactivePowerSum += totalPower[i] * utilizationEP[i] * reactiveFactorEP[i]
        }
        val reactiveLoad = reactivePowerSum

        val totalPowerResult = sqrt(activeLoad.pow(2) + reactiveLoad.pow(2))
        val groupCurrent = activeLoad / loadVoltage

        // Розрахунок для цеху
        val activeLoadShop = shopPowerCoefficient * shopUtilizationPower
        val reactiveLoadShop = shopPowerCoefficient * shopReactivePower
        val groupUtilizationShop = shopUtilizationPower / shopPower
        val effectiveNumEPShop = shopPower.pow(2) / shopTotalPower
        val totalPowerShop = sqrt(activeLoadShop.pow(2) + reactiveLoadShop.pow(2))
        val groupCurrentShop = activeLoadShop / loadVoltage

        // Відображення результатів для ШР
        tvGroupUtilization.text = String.format("%.2f", groupUtilization)
        tvEffectiveNumEP.text = String.format("%.2f", effectiveNumEP)
        tvPowerCoefficient.text = String.format("%.2f", powerCoefficient)
        tvActiveLoad.text = String.format("%.2f", activeLoad)
        tvReactiveLoad.text = String.format("%.2f", reactiveLoad)
        tvTotalPowerResult.text = String.format("%.2f", totalPowerResult)
        tvGroupCurrent.text = String.format("%.2f", groupCurrent)

        // Відображення результатів для цеху
        tvGroupUtilizationShop.text = String.format("%.2f", groupUtilizationShop)
        tvEffectiveNumEPShop.text = String.format("%.2f", effectiveNumEPShop)
        tvPowerCoefficientShop.text = String.format("%.2f", shopPowerCoefficient)
        tvActiveLoadShop.text = String.format("%.2f", activeLoadShop)
        tvReactiveLoadShop.text = String.format("%.2f", reactiveLoadShop)
        tvTotalPowerShop.text = String.format("%.2f", totalPowerShop)
        tvGroupCurrentShop.text = String.format("%.2f", groupCurrentShop)

        Toast.makeText(this, "Розрахунок виконано успішно!", Toast.LENGTH_SHORT).show()
    }
}