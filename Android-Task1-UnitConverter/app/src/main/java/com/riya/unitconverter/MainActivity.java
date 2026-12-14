
package com.riya.unitconverter;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    // Declare UI components
    Spinner spinnerCategory, spinnerFrom, spinnerTo;
    EditText etValue;
    Button btnConvert;
    TextView tvResult;

    // Category options
    String[] categories = {
            "Length",
            "Weight",
            "Temperature"
    };

    // Unit options
    String[] lengthUnits = {
            "Metre", "Kilometre", "Centimetre",
            "Millimetre", "Mile", "Foot", "Inch"
    };

    String[] weightUnits = {
            "Kilogram", "Gram", "Milligram",
            "Pound", "Ounce"
    };

    String[] temperatureUnits = {
            "Celsius", "Fahrenheit", "Kelvin"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle screen insets
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Connect XML components with Java
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);

        etValue = findViewById(R.id.etValue);
        btnConvert = findViewById(R.id.btnConvert);
        tvResult = findViewById(R.id.tvResult);

        // Load categories into Category Spinner
        ArrayAdapter<String> categoryAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categories
                );

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerCategory.setAdapter(categoryAdapter);

        // Change units when category changes
        spinnerCategory.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        updateUnitSpinners(position);
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );

        // Convert button click
        btnConvert.setOnClickListener(v -> convertUnits());
    }

    // Update From Unit and To Unit dropdowns
    private void updateUnitSpinners(int categoryPosition) {

        String[] units;

        if (categoryPosition == 0) {
            units = lengthUnits;
        } else if (categoryPosition == 1) {
            units = weightUnits;
        } else {
            units = temperatureUnits;
        }

        ArrayAdapter<String> unitAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        units
                );

        unitAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerFrom.setAdapter(unitAdapter);
        spinnerTo.setAdapter(unitAdapter);

        // Reset result when category changes
        tvResult.setText("Your result will appear here");
    }

    // Perform unit conversion
    private void convertUnits() {

        String input = etValue.getText().toString().trim();

        // Validate empty input
        if (input.isEmpty()) {
            etValue.setError("Please enter a value");
            Toast.makeText(
                    this,
                    "Please enter a value",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        double value;

        try {
            value = Double.parseDouble(input);

            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Please enter a valid numeric value",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int categoryPosition =
                spinnerCategory.getSelectedItemPosition();

        String fromUnit =
                spinnerFrom.getSelectedItem().toString();

        String toUnit =
                spinnerTo.getSelectedItem().toString();

        double result;

        // Select conversion category
        if (categoryPosition == 0) {

            result = convertLength(value, fromUnit, toUnit);

        } else if (categoryPosition == 1) {

            result = convertWeight(value, fromUnit, toUnit);

        } else {

            result = convertTemperature(value, fromUnit, toUnit);
        }

        // Display formatted result
        DecimalFormat decimalFormat =
                new DecimalFormat("0.####");

        String formattedResult =
                decimalFormat.format(result);

        tvResult.setText(
                formattedResult + " " + toUnit
        );
    }

    // Length conversion
    private double convertLength(
            double value,
            String from,
            String to) {

        double valueInMetres;

        switch (from) {
            case "Kilometre":
                valueInMetres = value * 1000;
                break;

            case "Centimetre":
                valueInMetres = value / 100;
                break;

            case "Millimetre":
                valueInMetres = value / 1000;
                break;

            case "Mile":
                valueInMetres = value * 1609.344;
                break;

            case "Foot":
                valueInMetres = value * 0.3048;
                break;

            case "Inch":
                valueInMetres = value * 0.0254;
                break;

            default:
                valueInMetres = value;
        }

        switch (to) {
            case "Kilometre":
                return valueInMetres / 1000;

            case "Centimetre":
                return valueInMetres * 100;

            case "Millimetre":
                return valueInMetres * 1000;

            case "Mile":
                return valueInMetres / 1609.344;

            case "Foot":
                return valueInMetres / 0.3048;

            case "Inch":
                return valueInMetres / 0.0254;

            default:
                return valueInMetres;
        }
    }

    // Weight conversion
    private double convertWeight(
            double value,
            String from,
            String to) {

        double valueInGrams;

        switch (from) {
            case "Kilogram":
                valueInGrams = value * 1000;
                break;

            case "Milligram":
                valueInGrams = value / 1000;
                break;

            case "Pound":
                valueInGrams = value * 453.59237;
                break;

            case "Ounce":
                valueInGrams = value * 28.349523125;
                break;

            default:
                valueInGrams = value;
        }

        switch (to) {
            case "Kilogram":
                return valueInGrams / 1000;

            case "Milligram":
                return valueInGrams * 1000;

            case "Pound":
                return valueInGrams / 453.59237;

            case "Ounce":
                return valueInGrams / 28.349523125;

            default:
                return valueInGrams;
        }
    }

    // Temperature conversion
    private double convertTemperature(
            double value,
            String from,
            String to) {

        double celsius;

        // Convert source unit to Celsius
        switch (from) {
            case "Fahrenheit":
                celsius = (value - 32) * 5 / 9;
                break;

            case "Kelvin":
                celsius = value - 273.15;
                break;

            default:
                celsius = value;
        }

        // Convert Celsius to target unit
        switch (to) {
            case "Fahrenheit":
                return (celsius * 9 / 5) + 32;

            case "Kelvin":
                return celsius + 273.15;

            default:
                return celsius;
        }
    }
}
