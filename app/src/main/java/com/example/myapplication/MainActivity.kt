package com.example.myapplication

import android.app.DatePickerDialog
import android.graphics.Typeface
import android.os.Bundle
import android.util.Patterns
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.RatingBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import android.widget.ToggleButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var scrollView: ScrollView
    private lateinit var completionProgress: ProgressBar
    private lateinit var completionStatus: TextView
    private lateinit var fullNameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var phoneInput: EditText
    private lateinit var studentIdInput: EditText
    private lateinit var dobInput: EditText
    private lateinit var addressInput: EditText
    private lateinit var cityInput: AutoCompleteTextView
    private lateinit var departmentSpinner: Spinner
    private lateinit var yearSpinner: Spinner
    private lateinit var genderGroup: RadioGroup
    private lateinit var codingCheckBox: CheckBox
    private lateinit var sportsCheckBox: CheckBox
    private lateinit var musicCheckBox: CheckBox
    private lateinit var readingCheckBox: CheckBox
    private lateinit var hostelSwitch: Switch
    private lateinit var busToggle: ToggleButton
    private lateinit var facilityStatus: TextView
    private lateinit var studyHoursSeekBar: SeekBar
    private lateinit var studyHoursValue: TextView
    private lateinit var confidenceRatingBar: RatingBar
    private lateinit var confidenceValue: TextView
    private lateinit var registerButton: Button
    private lateinit var resetButton: ImageButton
    private lateinit var selectionError: TextView
    private lateinit var summaryLayout: android.widget.LinearLayout
    private lateinit var summaryTable: TableLayout

    private val dateCalendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupAdapters()
        setupListeners()
        resetForm(showToast = false)
    }

    private fun bindViews() {
        scrollView = findViewById(R.id.scrollView)
        completionProgress = findViewById(R.id.progressCompletion)
        completionStatus = findViewById(R.id.tvCompletionStatus)
        fullNameInput = findViewById(R.id.etFullName)
        emailInput = findViewById(R.id.etEmail)
        phoneInput = findViewById(R.id.etPhone)
        studentIdInput = findViewById(R.id.etStudentId)
        dobInput = findViewById(R.id.etDob)
        addressInput = findViewById(R.id.etAddress)
        cityInput = findViewById(R.id.actCity)
        departmentSpinner = findViewById(R.id.spDepartment)
        yearSpinner = findViewById(R.id.spYear)
        genderGroup = findViewById(R.id.rgGender)
        codingCheckBox = findViewById(R.id.cbCoding)
        sportsCheckBox = findViewById(R.id.cbSports)
        musicCheckBox = findViewById(R.id.cbMusic)
        readingCheckBox = findViewById(R.id.cbReading)
        hostelSwitch = findViewById(R.id.swHostel)
        busToggle = findViewById(R.id.tbBus)
        facilityStatus = findViewById(R.id.tvFacilityStatus)
        studyHoursSeekBar = findViewById(R.id.sbStudyHours)
        studyHoursValue = findViewById(R.id.tvStudyHoursValue)
        confidenceRatingBar = findViewById(R.id.rbConfidence)
        confidenceValue = findViewById(R.id.tvConfidenceValue)
        registerButton = findViewById(R.id.btnRegister)
        resetButton = findViewById(R.id.btnReset)
        selectionError = findViewById(R.id.tvSelectionError)
        summaryLayout = findViewById(R.id.layoutSummary)
        summaryTable = findViewById(R.id.tableSummary)
    }

    private fun setupAdapters() {
        departmentSpinner.adapter = buildSpinnerAdapter(R.array.department_entries)
        yearSpinner.adapter = buildSpinnerAdapter(R.array.year_entries)

        val cityAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            resources.getStringArray(R.array.city_entries).toList()
        )
        cityInput.setAdapter(cityAdapter)
    }

    private fun buildSpinnerAdapter(arrayResId: Int): ArrayAdapter<String> {
        return ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            resources.getStringArray(arrayResId).toList()
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }

    private fun setupListeners() {
        listOf(
            fullNameInput,
            emailInput,
            phoneInput,
            studentIdInput,
            dobInput,
            cityInput,
            addressInput
        ).forEach { field ->
            field.doAfterTextChanged {
                field.error = null
                updateCompletion()
            }
        }

        dobInput.setOnClickListener { showDatePicker() }
        cityInput.setOnClickListener { cityInput.showDropDown() }
        cityInput.setOnItemClickListener { _, _, _, _ -> updateCompletion() }

        val spinnerListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                updateSelectionErrorVisibility()
                updateCompletion()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        departmentSpinner.onItemSelectedListener = spinnerListener
        yearSpinner.onItemSelectedListener = spinnerListener

        genderGroup.setOnCheckedChangeListener { _, _ ->
            updateSelectionErrorVisibility()
            updateCompletion()
        }

        val hobbyListener = CompoundButton.OnCheckedChangeListener { _, _ ->
            updateSelectionErrorVisibility()
            updateCompletion()
        }
        listOf(codingCheckBox, sportsCheckBox, musicCheckBox, readingCheckBox).forEach {
            it.setOnCheckedChangeListener(hobbyListener)
        }

        hostelSwitch.setOnCheckedChangeListener { _, _ ->
            updateFacilityStatus()
            updateCompletion()
        }
        busToggle.setOnCheckedChangeListener { _, _ ->
            updateFacilityStatus()
            updateCompletion()
        }

        studyHoursSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateStudyHoursValue(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                updateCompletion()
            }
        })

        confidenceRatingBar.setOnRatingBarChangeListener { _, rating, _ ->
            updateConfidenceValue(rating)
            updateCompletion()
        }

        registerButton.setOnClickListener { submitRegistration() }
        resetButton.setOnClickListener { resetForm(showToast = true) }
    }

    private fun showDatePicker() {
        val year = if (dobInput.text.isNullOrBlank()) 2005 else dateCalendar.get(Calendar.YEAR)
        val month = if (dobInput.text.isNullOrBlank()) 0 else dateCalendar.get(Calendar.MONTH)
        val day = if (dobInput.text.isNullOrBlank()) 1 else dateCalendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            dateCalendar.set(selectedYear, selectedMonth, selectedDay)
            dobInput.setText(SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(dateCalendar.time))
            dobInput.error = null
            updateCompletion()
        }, year, month, day).show()
    }

    private fun updateStudyHoursValue(progress: Int) {
        studyHoursValue.text = getString(R.string.study_hours_value, progress)
    }

    private fun updateConfidenceValue(rating: Float) {
        confidenceValue.text = getString(R.string.confidence_value, rating)
    }

    private fun updateFacilityStatus() {
        val hostelValue = if (hostelSwitch.isChecked) getString(R.string.hostel_yes) else getString(R.string.hostel_no)
        val transportValue = if (busToggle.isChecked) getString(R.string.transport_on) else getString(R.string.transport_off)
        facilityStatus.text = getString(R.string.facility_status, hostelValue, transportValue)
    }

    private fun updateCompletion() {
        val completionChecks = listOf(
            fullNameInput.text.toString().trim().isNotEmpty(),
            emailInput.text.toString().trim().isNotEmpty(),
            phoneInput.text.toString().trim().isNotEmpty(),
            studentIdInput.text.toString().trim().isNotEmpty(),
            dobInput.text.toString().trim().isNotEmpty(),
            addressInput.text.toString().trim().isNotEmpty(),
            cityInput.text.toString().trim().isNotEmpty(),
            departmentSpinner.selectedItemPosition > 0,
            yearSpinner.selectedItemPosition > 0,
            genderGroup.checkedRadioButtonId != -1,
            selectedHobbies().isNotEmpty()
        )
        val percent = completionChecks.count { it } * 100 / completionChecks.size
        completionProgress.progress = percent
        completionStatus.text = getString(R.string.completion_status, percent)
    }

    private fun updateSelectionErrorVisibility() {
        val hasSelectionError = departmentSpinner.selectedItemPosition == 0 ||
            yearSpinner.selectedItemPosition == 0 ||
            genderGroup.checkedRadioButtonId == -1 ||
            selectedHobbies().isEmpty()
        if (!selectionError.isVisible) {
            return
        }
        selectionError.isVisible = hasSelectionError
    }

    private fun submitRegistration() {
        val textFieldsValid = validateTextFields()
        val selectionValid = validateSelectionFields()
        if (!textFieldsValid || !selectionValid) {
            Toast.makeText(this, R.string.error_fix_form, Toast.LENGTH_SHORT).show()
            return
        }

        populateSummaryTable()
        summaryLayout.isVisible = true
        Toast.makeText(this, R.string.registration_success, Toast.LENGTH_SHORT).show()
        scrollView.post { scrollView.smoothScrollTo(0, summaryLayout.top) }
    }

    private fun validateTextFields(): Boolean {
        var isValid = true

        val name = fullNameInput.text.toString().trim()
        if (name.length < 3) {
            fullNameInput.error = getString(R.string.error_name)
            isValid = false
        }

        val email = emailInput.text.toString().trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.error = getString(R.string.error_email)
            isValid = false
        }

        val phone = phoneInput.text.toString().trim()
        if (!phone.matches(Regex("^\\d{10}$"))) {
            phoneInput.error = getString(R.string.error_phone)
            isValid = false
        }

        val studentId = studentIdInput.text.toString().trim()
        if (studentId.length < 5) {
            studentIdInput.error = getString(R.string.error_student_id)
            isValid = false
        }

        if (dobInput.text.toString().trim().isEmpty()) {
            dobInput.error = getString(R.string.error_dob)
            isValid = false
        }

        if (cityInput.text.toString().trim().isEmpty()) {
            cityInput.error = getString(R.string.error_city)
            isValid = false
        }

        if (addressInput.text.toString().trim().isEmpty()) {
            addressInput.error = getString(R.string.error_address)
            isValid = false
        }

        return isValid
    }

    private fun validateSelectionFields(): Boolean {
        val isValid = departmentSpinner.selectedItemPosition > 0 &&
            yearSpinner.selectedItemPosition > 0 &&
            genderGroup.checkedRadioButtonId != -1 &&
            selectedHobbies().isNotEmpty()
        selectionError.isVisible = !isValid
        return isValid
    }

    private fun populateSummaryTable() {
        summaryTable.removeAllViews()
        addSummaryRow(getString(R.string.summary_field), getString(R.string.summary_value), isHeader = true)
        addSummaryRow(getString(R.string.summary_name), fullNameInput.text.toString().trim())
        addSummaryRow(getString(R.string.summary_email), emailInput.text.toString().trim())
        addSummaryRow(getString(R.string.summary_phone), phoneInput.text.toString().trim())
        addSummaryRow(getString(R.string.summary_student_id), studentIdInput.text.toString().trim())
        addSummaryRow(getString(R.string.summary_dob), dobInput.text.toString().trim())
        addSummaryRow(getString(R.string.summary_department), departmentSpinner.selectedItem.toString())
        addSummaryRow(getString(R.string.summary_year), yearSpinner.selectedItem.toString())
        addSummaryRow(getString(R.string.summary_city), cityInput.text.toString().trim())
        addSummaryRow(getString(R.string.summary_gender), selectedGender())
        addSummaryRow(getString(R.string.summary_hobbies), selectedHobbies().joinToString())
        addSummaryRow(getString(R.string.summary_hostel), if (hostelSwitch.isChecked) getString(R.string.hostel_yes) else getString(R.string.hostel_no))
        addSummaryRow(getString(R.string.summary_transport), if (busToggle.isChecked) getString(R.string.transport_on) else getString(R.string.transport_off))
        addSummaryRow(getString(R.string.summary_study_hours), studyHoursSeekBar.progress.toString())
        addSummaryRow(getString(R.string.summary_confidence), String.format(Locale.getDefault(), "%.1f / 5", confidenceRatingBar.rating))
        addSummaryRow(getString(R.string.summary_address), addressInput.text.toString().trim())
    }

    private fun addSummaryRow(label: String, value: String, isHeader: Boolean = false) {
        val row = TableRow(this)
        val keyText = buildSummaryCell(label, isHeader)
        val valueText = buildSummaryCell(value, isHeader)
        row.addView(keyText)
        row.addView(valueText)
        summaryTable.addView(row)
    }

    private fun buildSummaryCell(content: String, isHeader: Boolean): TextView {
        return TextView(this).apply {
            text = content
            setPadding(24, 18, 24, 18)
            setTextColor(
                ContextCompat.getColor(
                    this@MainActivity,
                    if (isHeader) R.color.white else R.color.text_primary
                )
            )
            if (isHeader) {
                setTypeface(typeface, Typeface.BOLD)
                setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.summary_header))
            } else {
                setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.summary_even))
            }
            layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f)
        }
    }

    private fun selectedGender(): String {
        val selectedId = genderGroup.checkedRadioButtonId
        if (selectedId == -1) {
            return ""
        }
        return findViewById<RadioButton>(selectedId).text.toString()
    }

    private fun selectedHobbies(): List<String> {
        val selected = mutableListOf<String>()
        if (codingCheckBox.isChecked) selected.add(codingCheckBox.text.toString())
        if (sportsCheckBox.isChecked) selected.add(sportsCheckBox.text.toString())
        if (musicCheckBox.isChecked) selected.add(musicCheckBox.text.toString())
        if (readingCheckBox.isChecked) selected.add(readingCheckBox.text.toString())
        return selected
    }

    private fun resetForm(showToast: Boolean) {
        fullNameInput.text?.clear()
        emailInput.text?.clear()
        phoneInput.text?.clear()
        studentIdInput.text?.clear()
        dobInput.text?.clear()
        cityInput.text?.clear()
        addressInput.text?.clear()

        listOf(fullNameInput, emailInput, phoneInput, studentIdInput, dobInput, cityInput, addressInput).forEach {
            it.error = null
        }

        departmentSpinner.setSelection(0)
        yearSpinner.setSelection(0)
        genderGroup.clearCheck()
        codingCheckBox.isChecked = false
        sportsCheckBox.isChecked = false
        musicCheckBox.isChecked = false
        readingCheckBox.isChecked = false
        hostelSwitch.isChecked = false
        busToggle.isChecked = false
        studyHoursSeekBar.progress = 4
        confidenceRatingBar.rating = 3f
        selectionError.isVisible = false
        summaryLayout.isVisible = false
        summaryTable.removeAllViews()

        updateStudyHoursValue(studyHoursSeekBar.progress)
        updateConfidenceValue(confidenceRatingBar.rating)
        updateFacilityStatus()
        updateCompletion()

        if (showToast) {
            Toast.makeText(this, R.string.form_reset_message, Toast.LENGTH_SHORT).show()
        }
    }
}
