package com.donatboardai;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

public class HistoryActivity extends AppCompatActivity {

    private DonorDao dao;
    private DonationAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dao = AppDatabase.getInstance(this).donorDao();

        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rvHistory = findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DonationAdapter(this::deleteDonation, true);
        rvHistory.setAdapter(adapter);

        dao.observeAllDonations().observe(this, donations -> {
            adapter.submit(donations);
            tvEmpty.setVisibility(donations == null || donations.isEmpty()
                    ? View.VISIBLE : View.GONE);
        });

        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    private void deleteDonation(DonationRow row) {
        Tasks.run(() -> {
            dao.deleteDonationAndCleanup(row.id, row.donorId);
            runOnUiThread(() -> Toast.makeText(this,
                    R.string.toast_donation_deleted, Toast.LENGTH_SHORT).show());
        });
    }
}
