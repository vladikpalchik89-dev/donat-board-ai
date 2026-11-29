package com.donatboardai;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class DonorDetailActivity extends AppCompatActivity {

    private DonorDao dao;
    private long donorId;
    private String nickname;
    private TextView tvNick;
    private TextView tvTotal;
    private TextView tvCount;
    private TextView tvEmpty;
    private DonationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_detail);

        donorId = getIntent().getLongExtra("donorId", -1L);
        nickname = getIntent().getStringExtra("nickname");
        if (nickname == null) {
            nickname = "";
        }
        if (donorId < 0) {
            finish();
            return;
        }

        dao = AppDatabase.getInstance(this).donorDao();

        tvNick = findViewById(R.id.tvNick);
        tvTotal = findViewById(R.id.tvTotal);
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvNick.setText(nickname);

        RecyclerView rvDonations = findViewById(R.id.rvDonations);
        rvDonations.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DonationAdapter(this::deleteDonation, false);
        rvDonations.setAdapter(adapter);

        dao.observeDonations(donorId).observe(this, donations -> {
            adapter.submit(donations);
            long total = 0L;
            if (donations != null) {
                for (DonationRow row : donations) {
                    total += row.amountKopecks;
                }
            }
            tvTotal.setText(FormatUtils.formatRubles(total));
            tvCount.setText(getString(R.string.donations_count,
                    donations == null ? 0 : donations.size()));
            tvEmpty.setVisibility(donations == null || donations.isEmpty()
                    ? View.VISIBLE : View.GONE);
        });

        MaterialButton btnBack = findViewById(R.id.btnBack);
        MaterialButton btnRename = findViewById(R.id.btnRename);
        MaterialButton btnDeleteDonor = findViewById(R.id.btnDeleteDonor);

        btnBack.setOnClickListener(v -> finish());
        btnRename.setOnClickListener(v -> showRenameDialog());
        btnDeleteDonor.setOnClickListener(v -> showDeleteDonorDialog());
    }

    private void showRenameDialog() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(nickname);
        input.setSelection(input.getText().length());
        input.setBackgroundResource(R.drawable.bg_input);
        input.setTextColor(getResources().getColor(R.color.white));
        input.setHintTextColor(getResources().getColor(R.color.muted));
        input.setPadding(24, 20, 24, 20);

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rename_title)
                .setView(input)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.rename, (dialog, which) -> {
                    String newNick = FormatUtils.normalizeNickname(input.getText().toString());
                    if (newNick.isEmpty() || newNick.length() > 40) {
                        Toast.makeText(this, "Введите ник от 1 до 40 символов",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (newNick.equalsIgnoreCase(nickname)) {
                        return;
                    }
                    Tasks.run(() -> {
                        if (dao.countOtherDonorsWithNickname(newNick, donorId) > 0) {
                            runOnUiThread(() -> Toast.makeText(this,
                                    "Такой ник уже есть в списке", Toast.LENGTH_SHORT).show());
                            return;
                        }
                        Donor donor = dao.findDonorById(donorId);
                        if (donor != null) {
                            donor.nickname = newNick;
                            dao.updateDonor(donor);
                        }
                        runOnUiThread(() -> {
                            nickname = newNick;
                            tvNick.setText(newNick);
                            Toast.makeText(this, R.string.toast_renamed, Toast.LENGTH_SHORT).show();
                        });
                    });
                })
                .show();
    }

    private void showDeleteDonorDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_donor_title)
                .setMessage(R.string.confirm_donor_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.confirm_donor_yes, (dialog, which) ->
                        Tasks.run(() -> {
                            dao.deleteDonorWithDonations(donorId);
                            runOnUiThread(() -> {
                                Toast.makeText(this, R.string.toast_donor_deleted,
                                        Toast.LENGTH_SHORT).show();
                                finish();
                            });
                        }))
                .show();
    }

    private void deleteDonation(DonationRow row) {
        Tasks.run(() -> {
            dao.deleteDonationAndCleanup(row.id, row.donorId);
            int remaining = dao.countDonations(donorId);
            if (remaining == 0) {
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.toast_donation_deleted,
                            Toast.LENGTH_SHORT).show();
                    finish();
                });
            } else {
                runOnUiThread(() -> Toast.makeText(this,
                        R.string.toast_donation_deleted, Toast.LENGTH_SHORT).show());
            }
        });
    }
}
