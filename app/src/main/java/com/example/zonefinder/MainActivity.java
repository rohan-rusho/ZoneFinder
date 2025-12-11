package com.example.zonefinder;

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
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextCurrentBPM, editTextMaxBPM;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textZoneFinderResult;
    private String resultText = "";

    DecimalFormat format = new DecimalFormat("#,##0.0");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextCurrentBPM = findViewById(R.id.editTextCurrentBPM);
        editTextMaxBPM = findViewById(R.id.editTextMaxBPM);
        btnCalc = findViewById(R.id.btnCalculateZoneFinder);
        btnCopy = findViewById(R.id.btnCopyZoneFinder);
        btnShare = findViewById(R.id.btnShareZoneFinder);
        btnReset = findViewById(R.id.btnResetZoneFinder);
        resultCard = findViewById(R.id.resultCardZoneFinder);
        textZoneFinderResult = findViewById(R.id.textZoneFinderResult);

        resultCard.setVisibility(View.VISIBLE);
        textZoneFinderResult.setText("Workout zone will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateZoneFinder();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateZoneFinder() {
        String currentStr = editTextCurrentBPM.getText().toString().trim();
        String maxStr = editTextMaxBPM.getText().toString().trim();

        if (currentStr.isEmpty() || maxStr.isEmpty()) {
            Toast.makeText(this, "Enter both current and max BPM.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double currentBPM = Double.parseDouble(currentStr);
            double maxBPM = Double.parseDouble(maxStr);

            if (currentBPM < 0 || maxBPM <= 0) {
                Toast.makeText(this, "Values must be non-negative; max > 0.", Toast.LENGTH_SHORT).show();
                return;
            }

            double percent = (currentBPM / maxBPM) * 100.0;
            String zone;
            if (percent < 50) {
                zone = "Very Light";
            } else if (percent < 60) {
                zone = "Light";
            } else if (percent < 70) {
                zone = "Moderate";
            } else if (percent < 80) {
                zone = "Hard";
            } else {
                zone = "Maximum";
            }

            resultText = "Zone: " + zone + " (" + format.format(percent) + "% of max)";
            textZoneFinderResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("ZoneFinder Result", resultText);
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
        editTextCurrentBPM.setText("");
        editTextMaxBPM.setText("");
        resultText = "";
        textZoneFinderResult.setText("Workout zone will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}