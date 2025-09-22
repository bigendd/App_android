package com.example.myapplication

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import model.NoteFrais

class MainActivity : AppCompatActivity() {

    private lateinit var note: NoteFrais

    private lateinit var etNom: EditText
    private lateinit var etNumero: EditText
    private lateinit var rgDepartement: RadioGroup
    private lateinit var spinnerTypeFrais: Spinner
    private lateinit var seekBarMontant: SeekBar
    private lateinit var tvMontant: TextView
    private lateinit var switchTVA: Switch
    private lateinit var cbRecurrent: CheckBox
    private lateinit var rgUrgence: RadioGroup
    private lateinit var cbJustificatif: CheckBox
    private lateinit var cbValidation: CheckBox
    private lateinit var tvPreview: TextView
    private lateinit var progressBudget: ProgressBar
    private val budgetMax = 1000.0
    private var budgetUtilise = 200.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        note = NoteFrais()

        etNom = findViewById(R.id.etNomEmploye)
        etNumero = findViewById(R.id.etNumeroEmploye)
        rgDepartement = findViewById(R.id.rgDepartement)
        spinnerTypeFrais = findViewById(R.id.spinnerTypeFrais)
        seekBarMontant = findViewById(R.id.seekBarMontant)
        tvMontant = findViewById(R.id.tvMontant)
        switchTVA = findViewById(R.id.switchTVA)
        cbRecurrent = findViewById(R.id.cbRecurrent)
        rgUrgence = findViewById(R.id.rgUrgence)
        cbJustificatif = findViewById(R.id.cbJustificatif)
        cbValidation = findViewById(R.id.cbValidationManager)
        tvPreview = findViewById(R.id.tvPreview)
        progressBudget = findViewById(R.id.progressBudget)

        seekBarMontant.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                note.montant = progress + 10.0
                tvMontant.text = "Montant : ${note.montant.toInt()}€"
                updatePreview()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        switchTVA.setOnCheckedChangeListener { _, checked ->
            note.avecTVA = checked
            updatePreview()
        }

        findViewById<Button>(R.id.btnCalculer).setOnClickListener { updatePreview() }

        findViewById<Button>(R.id.btnReset).setOnClickListener { resetForm() }

        findViewById<Button>(R.id.btnSoumettre).setOnClickListener {
            note.nomEmploye = etNom.text.toString()
            note.numeroEmploye = etNumero.text.toString()
            note.departement = when(rgDepartement.checkedRadioButtonId){
                R.id.rbCommercial -> "Commercial"
                R.id.rbMarketing -> "Marketing"
                R.id.rbIT -> "IT"
                R.id.rbRH -> "RH"
                else -> ""
            }
            note.typeFrais = spinnerTypeFrais.selectedItem.toString()
            note.fraisRecurrent = cbRecurrent.isChecked
            note.urgence = when(rgUrgence.checkedRadioButtonId){
                R.id.rbNormal -> "Normal"
                R.id.rbUrgent -> "Urgent"
                R.id.rbTresUrgent -> "Très urgent"
                else -> "Normal"
            }
            note.justificatifFourni = cbJustificatif.isChecked
            note.validationManagerRequise = cbValidation.isChecked

            if(!note.isNomValide()) {
                Toast.makeText(this, "Nom invalide", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if(!note.isNumeroValide()) {
                Toast.makeText(this, "Numéro employé invalide", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Toast.makeText(this, "Note soumise ! Montant TTC : %.2f €".format(note.calculerMontantTTC()), Toast.LENGTH_LONG).show()
        }
    }

    private fun updatePreview(){
        val montantTTC = note.calculerMontantTTC()
        tvPreview.text = "Montant TTC : %.2f €".format(montantTTC)
        val pourcentage = ((budgetUtilise + montantTTC) / budgetMax * 100).toInt()
        progressBudget.progress = pourcentage
    }

    private fun resetForm(){
        etNom.text.clear()
        etNumero.text.clear()
        rgDepartement.clearCheck()
        spinnerTypeFrais.setSelection(0)
        seekBarMontant.progress = 0
        tvMontant.text = "Montant : 10€"
        switchTVA.isChecked = false
        cbRecurrent.isChecked = false
        rgUrgence.clearCheck()
        cbJustificatif.isChecked = false
        cbValidation.isChecked = false
        tvPreview.text = "Prévisualisation du ticket"
        progressBudget.progress = 0
    }
}
