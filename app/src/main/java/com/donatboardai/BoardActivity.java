package com.donatboardai;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

public class BoardActivity extends AppCompatActivity {

    private DonorDao dao;
    private BoardAdapter adapter;
    private TextView tvBoardTotal;
    private TextView tvBoardCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_board);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        dao = AppDatabase.getInstance(this).donorDao();

        tvBoardTotal = findViewById(R.id.tvBoardTotal);
        tvBoardCount = findViewById(R.id.tvBoardCount);

        RecyclerView rvBoard = findViewById(R.id.rvBoard);
        rvBoard.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BoardAdapter();
        rvBoard.setAdapter(adapter);

        dao.observeDonors().observe(this, donors -> adapter.submit(donors));
        dao.observeTotal().observe(this, total ->
                tvBoardTotal.setText(FormatUtils.formatRubles(total == null ? 0L : total)));
        dao.observeDonorCount().observe(this, count ->
                tvBoardCount.setText(getString(R.string.label_count)
                        + ": " + (count == null ? 0 : count)));

        MaterialButton btnExit = findViewById(R.id.btnExit);
        btnExit.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUi();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUi();
        }
    }

    private void hideSystemUi() {
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );
    }
}
