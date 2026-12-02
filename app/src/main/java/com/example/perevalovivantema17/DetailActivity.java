package com.example.perevalovivantema17;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class DetailActivity extends AppCompatActivity {

    private static final int REQUEST_EDIT_FROM_DETAIL = 201;

    private DatabaseHelper dbHelper;
    private LibraryRecord currentRecord;

    private TextView tvDetailTitle;
    private TextView tvDetailAuthor;
    private TextView tvDetailStatusPill;
    private TextView tvDetailInfo;
    private EditText etActualDays;
    private TextView tvPenaltyResult;
    private Button btnToggleReturn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Карточка выдачи книги");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);

        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailAuthor = findViewById(R.id.tvDetailAuthor);
        tvDetailStatusPill = findViewById(R.id.tvDetailStatusPill);
        tvDetailInfo = findViewById(R.id.tvDetailInfo);
        etActualDays = findViewById(R.id.etActualDays);
        tvPenaltyResult = findViewById(R.id.tvPenaltyResult);
        btnToggleReturn = findViewById(R.id.btnToggleReturn);

        Button btnCalculatePenalty = findViewById(R.id.btnCalculatePenalty);
        Button btnEditRecord = findViewById(R.id.btnEditRecord);
        Button btnDeleteRecord = findViewById(R.id.btnDeleteRecord);
        Button btnBackToMain = findViewById(R.id.btnBackToMain);

        // Получение данных, переданных через Intent
        Intent intent = getIntent();
        long recordId = intent.getLongExtra("record_id", -1);
        currentRecord = (LibraryRecord) intent.getSerializableExtra("record_obj");
        if (recordId != -1) {
            LibraryRecord fromDb = dbHelper.getRecordById(recordId);
            if (fromDb != null) {
                currentRecord = fromDb;
            }
        }

        if (currentRecord == null) {
            Toast.makeText(this, "Ошибка загрузки записи", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        displayRecordDetails();

        // Вычисление показателя по предметной области: проверка просрочки и расчет пени
        btnCalculatePenalty.setOnClickListener(v -> calculateOverduePenalty());

        // Быстрая смена статуса возврата книги
        btnToggleReturn.setOnClickListener(v -> {
            currentRecord.setReturned(!currentRecord.isReturned());
            dbHelper.updateRecord(currentRecord);
            displayRecordDetails();

            Intent res = new Intent();
            res.putExtra("result_message", currentRecord.isReturned()
                    ? "Книга отмечена как возвращенная"
                    : "Статус книги изменен: На руках");
            setResult(RESULT_OK, res);
        });

        // Переход к редактированию в FormActivity
        btnEditRecord.setOnClickListener(v -> {
            Intent editIntent = new Intent(DetailActivity.this, FormActivity.class);
            editIntent.putExtra("mode", "edit");
            editIntent.putExtra("record_id", currentRecord.getId());
            editIntent.putExtra("record_obj", currentRecord);
            startActivityForResult(editIntent, REQUEST_EDIT_FROM_DETAIL);
        });

        // Удаление записи с подтверждением через AlertDialog
        btnDeleteRecord.setOnClickListener(v -> new AlertDialog.Builder(DetailActivity.this)
                .setTitle("Удаление записи")
                .setMessage("Удалить запись о выдаче книги «" + currentRecord.getBookTitle() + "»?")
                .setPositiveButton("Да, удалить", (dialog, which) -> {
                    dbHelper.deleteRecord(currentRecord.getId());
                    Intent res = new Intent();
                    res.putExtra("result_message", "Запись удалена из базы данных");
                    setResult(RESULT_OK, res);
                    finish();
                })
                .setNegativeButton("Отмена", null)
                .show());

        // Корректная навигация назад
        btnBackToMain.setOnClickListener(v -> finish());
    }

    private void displayRecordDetails() {
        tvDetailTitle.setText("«" + currentRecord.getBookTitle() + "»");
        tvDetailAuthor.setText("Автор: " + currentRecord.getBookAuthor());

        String statusText = currentRecord.isReturned()
                ? "Возвращена в библиотечный фонд"
                : "На руках у читателя (" + currentRecord.getLoanDays() + " дн.)";

        if (currentRecord.isReturned()) {
            tvDetailStatusPill.setText("✓ Возвращена в библиотеку");
            tvDetailStatusPill.setBackgroundResource(R.drawable.bg_badge_returned);
            tvDetailStatusPill.setTextColor(ContextCompat.getColor(this, R.color.status_returned_text));
            btnToggleReturn.setText("Вернуть статус «На руках»");
        } else {
            tvDetailStatusPill.setText("● На руках у читателя");
            tvDetailStatusPill.setBackgroundResource(R.drawable.bg_badge_active);
            tvDetailStatusPill.setTextColor(ContextCompat.getColor(this, R.color.status_active_text));
            btnToggleReturn.setText("Отметить как возвращенную");
        }

        String details = "Номер формуляра в БД:  #" + currentRecord.getId() + "\n" +
                "Жанр / раздел:  " + currentRecord.getGenre() + "\n\n" +
                "Читатель:  " + currentRecord.getReaderName() + "\n" +
                "Читательский билет:  №" + currentRecord.getTicketNumber() + "\n\n" +
                "Режим выдачи:  " + currentRecord.getIssueType() + "\n" +
                "Экземпляр:  " + currentRecord.getOptions() + "\n" +
                "Дата выдачи:  " + currentRecord.getIssueDate() + "\n" +
                "Разрешенный срок:  " + currentRecord.getLoanDays() + " дн.\n" +
                "Статус:  " + statusText;

        tvDetailInfo.setText(details);
    }

    private void calculateOverduePenalty() {
        String actualDaysStr = etActualDays.getText().toString().trim();
        if (actualDaysStr.isEmpty()) {
            etActualDays.setError("Введите количество дней пользования книгой!");
            etActualDays.requestFocus();
            return;
        }

        int actualDays;
        try {
            actualDays = Integer.parseInt(actualDaysStr);
        } catch (NumberFormatException e) {
            etActualDays.setError("Введите корректное целое число!");
            return;
        }

        if (actualDays < 0 || actualDays > 365) {
            etActualDays.setError("Число дней должно быть в диапазоне от 0 до 365!");
            return;
        }

        int allowedDays = currentRecord.getLoanDays();
        int overdueDays = Math.max(0, actualDays - allowedDays);

        // Базовая ставка пени: 15 руб./день (для ценных изданий — 30 руб./день)
        int ratePerDay = (currentRecord.getOptions() != null && currentRecord.getOptions().contains("Ценное издание"))
                ? 30 : 15;
        int totalPenalty = overdueDays * ratePerDay;

        if (overdueDays == 0) {
            tvPenaltyResult.setText("Просрочки нет! Книга укладывается в разрешенный срок (" +
                    allowedDays + " дн.). Штраф: 0 руб.");
        } else {
            tvPenaltyResult.setText("Выявлена просрочка: " + overdueDays + " дн. (сверх нормы " +
                    allowedDays + " дн.).\nТариф: " + ratePerDay + " руб./день.\n" +
                    "Итоговый штраф к оплате: " + totalPenalty + " руб.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDIT_FROM_DETAIL && resultCode == RESULT_OK) {
            LibraryRecord updated = dbHelper.getRecordById(currentRecord.getId());
            if (updated != null) {
                currentRecord = updated;
                displayRecordDetails();
            }
            Intent res = new Intent();
            res.putExtra("result_message", "Данные карточки обновлены");
            setResult(RESULT_OK, res);
            Toast.makeText(this, "Изменения сохранены", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
