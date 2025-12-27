package bgc.appnow.ratioinsight;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextA, editTextB;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textRatioResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextA = findViewById(R.id.editTextA);
        editTextB = findViewById(R.id.editTextB);
        btnCalculate = findViewById(R.id.btnCalculateRatio);
        btnCopy = findViewById(R.id.btnCopyRatio);
        btnShare = findViewById(R.id.btnShareRatio);
        btnReset = findViewById(R.id.btnResetRatio);
        resultCard = findViewById(R.id.resultCardRatioInsight);
        textRatioResult = findViewById(R.id.textRatioInsightResult);

        resultCard.setVisibility(View.VISIBLE);
        textRatioResult.setText("Results will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateInsight();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateInsight() {
        String aStr = editTextA.getText().toString().trim();
        String bStr = editTextB.getText().toString().trim();

        if (aStr.isEmpty() || bStr.isEmpty()) {
            Toast.makeText(this, "Enter values for A and B.", Toast.LENGTH_SHORT).show();
            return;
        }

        int a, b;
        try {
            a = Integer.parseInt(aStr.replaceAll("[^0-9\\-]", ""));
            b = Integer.parseInt(bStr.replaceAll("[^0-9\\-]", ""));
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid whole numbers for A and B.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Ratio A:B
        String ratio = a + ":" + b;

        // 2. Simplified Ratio
        int gcd = gcd(Math.abs(a), Math.abs(b));
        String simpleRatio = (a / gcd) + ":" + (b / gcd);

        // 3. Percentage share of A
        double sum = a + b;
        double percentA = (sum == 0) ? 0 : (a * 100.0 / sum);
        DecimalFormat df = new DecimalFormat("#.######");

        resultText = "Ratio A:B = " + ratio
                + "\nSimplified = " + simpleRatio
                + "\nA share % = " + df.format(percentA);

        textRatioResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private int gcd(int a, int b) {
        while (b != 0) { int t = b; b = a % b; a = t; }
        return a == 0 ? 1 : a;
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("RatioInsight Result", resultText);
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
        editTextA.setText("");
        editTextB.setText("");
        resultText = "";
        textRatioResult.setText("Results will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}