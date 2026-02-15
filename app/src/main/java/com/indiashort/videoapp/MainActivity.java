package com.indiashort.videoapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextUsedSpace, editTextTotalSpace;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textFridgeSpaceLeftResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextUsedSpace = findViewById(R.id.editTextUsedSpace);
        editTextTotalSpace = findViewById(R.id.editTextTotalSpace);
        btnCalculate = findViewById(R.id.btnCalculateFridgeSpaceLeft);
        btnCopy = findViewById(R.id.btnCopyFridgeSpaceLeft);
        btnShare = findViewById(R.id.btnShareFridgeSpaceLeft);
        btnReset = findViewById(R.id.btnResetFridgeSpaceLeft);
        resultCard = findViewById(R.id.resultCardFridgeSpaceLeft);
        textFridgeSpaceLeftResult = findViewById(R.id.textFridgeSpaceLeftResult);

        resultCard.setVisibility(View.VISIBLE);
        textFridgeSpaceLeftResult.setText("Free space % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateFridgeSpaceLeft();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateFridgeSpaceLeft() {
        String usedStr = editTextUsedSpace.getText().toString().trim();
        String totalStr = editTextTotalSpace.getText().toString().trim();

        if (usedStr.isEmpty() || totalStr.isEmpty()) {
            Toast.makeText(this, "Enter used and total space.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double used = Double.parseDouble(usedStr);
            double total = Double.parseDouble(totalStr);

            if (used < 0 || total <= 0) {
                resultText = "Used space must be ≥ 0 and total space > 0.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double free = total - used;
                double percent = (free / total) * 100.0;
                if (percent < 0) percent = 0;
                resultText = "Free Space: " + String.format("%.2f", percent) + "%";
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textFridgeSpaceLeftResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textFridgeSpaceLeftResult.setText("Free space % will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FridgeSpaceLeft Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextUsedSpace.setText("");
        editTextTotalSpace.setText("");
        resultText = "";
        textFridgeSpaceLeftResult.setText("Free space % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}