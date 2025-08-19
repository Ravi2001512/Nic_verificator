package com.s22009892.nicvalidator;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class VerificationActivity extends AppCompatActivity {

    private EditText etIDNumber;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verifivation); // Ensure this is the correct layout name

        etIDNumber = findViewById(R.id.etIDNumber);
        tvResult = findViewById(R.id.tvResult); // Ensure tvResult is in your layout
        Button btnValidate = findViewById(R.id.dashboard); // Ensure this matches your XML ID

        btnValidate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String idNumber = etIDNumber.getText().toString().trim();
                if (idNumber.length() == 12) {
                    tvResult.setText(validateID(idNumber));
                } else if (idNumber.length() == 10) {
                    NICValidator validator = new NICValidator();
                    if (validator.validateNIC(idNumber)) {
                        tvResult.setText("NIC is valid.\nGender: " + validator.getGender(idNumber));
                    } else {
                        tvResult.setText("NIC is invalid.");
                    }
                } else {
                    tvResult.setText("Invalid ID number. It should have either 10 or 12 characters.");
                }
            }
        });
    }

    private String validateID(String idNumber) {
        StringBuilder message = new StringBuilder();

        // Check the first two digits
        String firstTwoDigits = idNumber.substring(0, 2);
        char firstDigit = idNumber.charAt(0);

        // Display error message for invalid first two digits
        if (firstTwoDigits.equals("00")) {
            return "Error: ID number cannot start with '00'.";
        }

        if (firstDigit == '0') {
            return "Error: ID number cannot start with '0'.";
        }

        // Check if the ID number contains letters
        for (char c : idNumber.toCharArray()) {
            if (Character.isLetter(c)) {
                return "Error: ID number cannot contain letters.";
            }
        }

        // Extract the first 11 digits
        String firstEleven = idNumber.substring(0, 11);
        int[] weights = {8, 4, 3, 2, 7, 6, 5, 8, 4, 3, 2};

        int sum = 0;
        for (int i = 0; i < 11; i++) {
            int digit = Character.getNumericValue(firstEleven.charAt(i));
            sum += digit * weights[i];
        }

        int modValue = sum % 11;
        int result = (modValue <= 1) ? 0 : 11 - modValue;

        int lastDigit = Character.getNumericValue(idNumber.charAt(11));

        if (result == lastDigit) {
            message.append("This ID is verified.\n");
            int day = Integer.parseInt(idNumber.substring(4, 7));

            if (day >= 1 && day <= 366) {
                message.append("Gender: Male\n");
            } else if (day >= 501 && day <= 866) {
                message.append("Gender: Female\n");
            } else if (day > 366 && day < 501) {
                message.append("ID Number is not valid: Day number falls between 366 and 501.\n");
            } else {
                message.append("ID Number is not valid.\n");
            }
        } else {
            message.append("This ID is not verified.\n");
        }

        return message.toString();
    }
}

// NICValidator class for validating 10-character NIC numbers
class NICValidator {
    public boolean validateNIC(String nic) {
        if (nic == null || nic.length() != 10) {
            return false;
        }

        String firstTwoDigits = nic.substring(0, 2);
        char firstDigit = nic.charAt(0);

        if (firstTwoDigits.equals("00") || firstDigit == '0') {
            return false;
        }

        for (int i = 0; i < 9; i++) {
            if (!Character.isDigit(nic.charAt(i))) {
                return false;
            }
        }

        char lastChar = nic.charAt(9);
        if (lastChar != 'X' && lastChar != 'x' && lastChar != 'V' && lastChar != 'v') {
            return false;
        }

        int day = Integer.parseInt(nic.substring(2, 5));
        return !(day > 366 && day < 501);
    }

    public String getGender(String nic) {
        int day = Integer.parseInt(nic.substring(2, 5));
        if (day >= 1 && day <= 366) {
            return "Male";
        } else if (day >= 501 && day <= 866) {
            return "Female";
        } else {
            return "ID Number is not valid";
        }
    }
}
