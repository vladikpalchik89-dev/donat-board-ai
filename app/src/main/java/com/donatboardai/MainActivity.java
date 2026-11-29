package com.donatboardai;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    private DonorDao dao;
    private TextInputLayout tilNick;
    private TextInputLayout tilAmount;
    private TextInputEditText etNick;
    private TextInputEditText etAmount;
    private TextView tvTotal;
    private TextView tvCount;
    private TextView tvEmpty;
    private DonorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dao = AppDatabase.getInstance(this).donorDao();

        tilNick = findViewById(R.id.tilNick);
        tilAmount = findViewById(R.id.tilAmount);
        etNick = findViewById(R.id.etNick);
        etAmount = findViewById(R.id.etAmount);
        tvTotal = findViewById(R.id.tvTotal);
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView rvDonors = findViewById(R.id.rvDonors);
        rvDonors.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DonorAdapter(this::openDonor);
        rvDonors.setAdapter(adapter);

        dao.observeDonors().observe(this, donors -> {
            adapter.submit(donors);
            tvEmpty.setVisibility(donors == null || donors.isEmpty()
                    ? android.view.View.VISIBLE : android.view.View.GONE);
        });
        dao.observeTotal().observe(this, total ->
                tvTotal.setText(FormatUtils.formatRubles(total == null ? 0L : total)));
        dao.observeDonorCount().observe(this, count ->
                tvCount.setText(String.valueOf(count == null ? 0 : count)));

        MaterialButton btnAdd = findViewById(R.id.btnAdd);
        MaterialButton btnHistory = findViewById(R.id.btnHistory);
        MaterialButton btnBoard = findViewById(R.id.btnBoard);
        MaterialButton btnClear = findViewById(R.id.btnClear);

        btnAdd.setOnClickListener(v -> addDonation());

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        btnBoard.setOnClickListener(v -> {
            startActivity(new Intent(this, BoardActivity.class));
            Toast.makeText(this, R.string.toast_board_hint, Toast.LENGTH_SHORT).show();
        });

        btnClear.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_clear_title)
                .setMessage(R.string.confirm_clear_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.confirm_clear_yes, (dialog, which) ->
                        Tasks.run(() -> {
                            dao.clearAll();
                            runOnUiThread(() -> Toast.makeText(this,
                                    R.string.toast_cleared, Toast.LENGTH_SHORT).show());
                        }))
                .show());
    }

    private void addDonation() {
        tilNick.setError(null);
        tilAmount.setError(null);

        String nickname = FormatUtils.normalizeNickname(
                etNick.getText() == null ? "" : etNick.getText().toString());
        if (nickname.isEmpty()) {
            tilNick.setError("Введите ник донатера");
            return;
        }
        if (nickname.length() > 40) {
            tilNick.setError("Ник слишком длинный (максимум 40 символов)");
            return;
        }

        String amountText = etAmount.getText() == null ? "" : etAmount.getText().toString();
        final long kopecks;
        try {
            kopecks = FormatUtils.parseRublesToKopecks(amountText);
        } catch (IllegalArgumentException e) {
            tilAmount.setError("Введите сумму больше 0, например 250 или 250.50");
            return;
        }

        final String finalNickname = nickname;
        Tasks.run(() -> {
            Donor donor = dao.findDonorByNickname(finalNickname);
            long donorId;
            if (donor == null) {
                donorId = dao.insertDonor(new Donor(finalNickname, System.currentTimeMillis()));
            } else {
                donorId = donor.id;
            }
            dao.insertDonation(new Donation(donorId, kopecks, System.currentTimeMillis()));

            runOnUiThread(() -> {
                etNick.setText("");
                etAmount.setText("");
                tilNick.setError(null);
                tilAmount.setError(null);
                Toast.makeText(this, getString(R.string.toast_added,
                        finalNickname, FormatUtils.formatRubles(kopecks)),
                        Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void openDonor(DonorSummary donor) {
        Intent intent = new Intent(this, DonorDetailActivity.class);
        intent.putExtra("donorId", donor.id);
        intent.putExtra("nickname", donor.nickname);
        startActivity(intent);
    }
}
