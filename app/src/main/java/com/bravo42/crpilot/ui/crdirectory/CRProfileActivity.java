package com.bravo42.crpilot.ui.crdirectory;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bravo42.crpilot.R;
import java.net.URLEncoder;

public class CRProfileActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvCrNameLarge, tvCrIdLarge, tvCrDeptLarge, tvCrLevelTermLarge, tvCrPhoneFull, tvCrEmailFull;
    private LinearLayout btnCrCall, btnCrWhatsApp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cr_profile);

        initViews();
        setupListeners();
        displayData();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvCrNameLarge = findViewById(R.id.tvCrNameLarge);
        tvCrIdLarge = findViewById(R.id.tvCrIdLarge);
        tvCrDeptLarge = findViewById(R.id.tvCrDeptLarge);
        tvCrLevelTermLarge = findViewById(R.id.tvCrLevelTermLarge);
        tvCrPhoneFull = findViewById(R.id.tvCrPhoneFull);
        tvCrEmailFull = findViewById(R.id.tvCrEmailFull);
        btnCrCall = findViewById(R.id.btnCrCall);
        btnCrWhatsApp = findViewById(R.id.btnCrWhatsApp);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnCrCall.setOnClickListener(v -> {
            String phone = getIntent().getStringExtra("cr_phone");
            if (phone != null && !phone.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });

        btnCrWhatsApp.setOnClickListener(v -> {
            String phone = getIntent().getStringExtra("cr_phone");
            String name = getIntent().getStringExtra("cr_name");
            if (phone != null && !phone.isEmpty()) {
                openWhatsApp(phone, name);
            } else {
                Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayData() {
        Intent intent = getIntent();
        if (intent != null) {
            tvCrNameLarge.setText(intent.getStringExtra("cr_name"));
            tvCrIdLarge.setText("ID: " + intent.getStringExtra("cr_id"));
            tvCrDeptLarge.setText("Dept: " + intent.getStringExtra("cr_dept"));
            
            String level = intent.getStringExtra("cr_level");
            String term = intent.getStringExtra("cr_term");
            tvCrLevelTermLarge.setText("Level " + level + " Term " + term);
            
            tvCrPhoneFull.setText("+88 " + intent.getStringExtra("cr_phone"));
            tvCrEmailFull.setText(intent.getStringExtra("cr_email"));
        }
    }

    private void openWhatsApp(String phone, String name) {
        try {
            String message = "Assalamu Alaikum " + name + ",\nI'm contacting you from the CRPilot App.";
            // Adding +88 prefix if not already there
            String formattedPhone = phone.startsWith("+") ? phone : "+88" + phone;
            String url = "https://api.whatsapp.com/send?phone=" + formattedPhone + "&text=" + URLEncoder.encode(message, "UTF-8");
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
        }
    }
}
