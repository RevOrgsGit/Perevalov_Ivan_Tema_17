package com.example.perevalovivantema17;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class FormActivity extends AppCompatActivity {

    private EditText etBookTitle;
    private EditText etBookAuthor;
    private Spinner spGenre;
    private EditText etReaderName;
    private EditText etTicketNumber;
    private RadioGroup rgIssueType;
    private RadioButton rbHome;
    private RadioButton rbReadingRoom;
    private CheckBox cbHardcover;
    private CheckBox cbNewEdition;
    private CheckBox cbValuableDeposit;
    private TextView tvLoanDaysLabel;
    private SeekBar sbLoanDays;
    private DatePicker dpIssueDate;
    private Switch swIsReturned;

    private DatabaseHelper dbHelper;
    private String mode = "add";
    private long recordId = -1;

    private final String[] genresArray = {
            "Художественная литература",
            "Научная и учебная",
            "Фантастика и фэнтези",
            "История и биографии",
            "Детская литература",
            "Справочники и периодика"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);

        TextView tvFormHeader = findViewById(R.id.tvFormHeader);
        etBookTitle = findViewById(R.id.etBookTitle);
        etBookAuthor = findViewById(R.id.etBookAuthor);
        spGenre = findViewById(R.id.spGenre);
        etReaderName = findViewById(R.id.etReaderName);
        etTicketNumber = findViewById(R.id.etTicketNumber);
        rgIssueType = findViewById(R.id.rgIssueType);
        rbHome = findViewById(R.id.rbHome);
        rbReadingRoom = findViewById(R.id.rbReadingRoom);
        cbHardcover = findViewById(R.id.cbHardcover);
        cbNewEdition = findViewById(R.id.cbNewEdition);
        cbValuableDeposit = findViewById(R.id.cbValuableDeposit);
        tvLoanDaysLabel = findViewById(R.id.tvLoanDaysLabel);
        sbLoanDays = findViewById(R.id.sbLoanDays);
        dpIssueDate = findViewById(R.id.dpIssueDate);
        swIsReturned = findViewById(R.id.swIsReturned);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);

        ArrayAdapter<String> genreAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                genresArray
        );
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spGenre.setAdapter(genreAdapter);

        // Динамическое обновление TextView при изменении SeekBar
        sbLoanDays.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int days = Math.max(1, progress);
                tvLoanDaysLabel.setText("Разрешенный срок выдачи: " + days + " дн.");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Получение данных из Intent
        Intent intent = getIntent();
        if (intent != null && "edit".equals(intent.getStringExtra("mode"))) {
            mode = "edit";
            recordId = intent.getLongExtra("record_id", -1);
            LibraryRecord existing = (LibraryRecord) intent.getSerializableExtra("record_obj");
            if (existing == null && recordId != -1) {
                existing = dbHelper.getRecordById(recordId);
            }

            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Редактирование записи");
            }
            tvFormHeader.setText("Редактирование выдачи книги");

            if (existing != null) {
                populateForm(existing);
            }
        } else {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Новая выдача книги");
            }
        }

        btnSave.setOnClickListener(v -> validateAndSave());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void populateForm(LibraryRecord record) {
        etBookTitle.setText(record.getBookTitle());
        etBookAuthor.setText(record.getBookAuthor());
        etReaderName.setText(record.getReaderName());
        etTicketNumber.setText(record.getTicketNumber());

        // Установка жанра в Spinner
        for (int i = 0; i < genresArray.length; i++) {
            if (genresArray[i].equalsIgnoreCase(record.getGenre())) {
                spGenre.setSelection(i);
                break;
            }
        }

        // Установка типа выдачи в RadioGroup
        if (record.getIssueType() != null && record.getIssueType().contains("Читальный зал")) {
            rbReadingRoom.setChecked(true);
        } else {
            rbHome.setChecked(true);
        }

        // Установка CheckBox
        String options = record.getOptions() != null ? record.getOptions() : "";
        cbHardcover.setChecked(options.contains("Твердый переплет"));
        cbNewEdition.setChecked(options.contains("Новое издание"));
        cbValuableDeposit.setChecked(options.contains("Ценное издание"));

        // Установка SeekBar
        int days = Math.max(1, record.getLoanDays());
        sbLoanDays.setProgress(days);
        tvLoanDaysLabel.setText("Разрешенный срок выдачи: " + days + " дн.");

        // Установка даты в DatePicker (формат ДД.ММ.ГГГГ)
        if (record.getIssueDate() != null && record.getIssueDate().contains(".")) {
            String[] parts = record.getIssueDate().split("\\.");
            if (parts.length == 3) {
                try {
                    int day = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]) - 1;
                    int year = Integer.parseInt(parts[2]);
                    dpIssueDate.updateDate(year, month, day);
                } catch (NumberFormatException ignored) {
                }
            }
        }

        // Установка Switch
        swIsReturned.setChecked(record.isReturned());
    }

    private void validateAndSave() {
        String bookTitle = etBookTitle.getText().toString().trim();
        String bookAuthor = etBookAuthor.getText().toString().trim();
        String readerName = etReaderName.getText().toString().trim();
        String ticketStr = etTicketNumber.getText().toString().trim();

        // 1. Проверка обязательных полей
        if (bookTitle.isEmpty()) {
            etBookTitle.setError("Введите название книги!");
            etBookTitle.requestFocus();
            return;
        }
        if (bookAuthor.isEmpty()) {
            etBookAuthor.setError("Укажите автора книги!");
            etBookAuthor.requestFocus();
            return;
        }
        if (readerName.isEmpty()) {
            etReaderName.setError("Введите ФИО читателя!");
            etReaderName.requestFocus();
            return;
        }
        if (ticketStr.isEmpty()) {
            etTicketNumber.setError("Введите номер читательского билета!");
            etTicketNumber.requestFocus();
            return;
        }

        // 2. Проверка формата и диапазона данных
        if (readerName.length() < 3) {
            etReaderName.setError("ФИО читателя должно содержать не менее 3 символов!");
            etReaderName.requestFocus();
            return;
        }

        int ticketNumberInt;
        try {
            ticketNumberInt = Integer.parseInt(ticketStr);
        } catch (NumberFormatException e) {
            etTicketNumber.setError("Номер билета должен состоять только из цифр!");
            etTicketNumber.requestFocus();
            return;
        }

        if (ticketNumberInt < 100 || ticketNumberInt > 99999) {
            etTicketNumber.setError("Номер билета должен быть в диапазоне от 100 до 99999!");
            etTicketNumber.requestFocus();
            return;
        }

        int loanDays = Math.max(1, sbLoanDays.getProgress());
        int selectedRadioId = rgIssueType.getCheckedRadioButtonId();
        String issueType = (selectedRadioId == R.id.rbReadingRoom)
                ? "Читальный зал"
                : "Абонемент (на дом)";

        if (selectedRadioId == R.id.rbReadingRoom && loanDays > 14) {
            Toast.makeText(this,
                    "Внимание: для читального зала срок выдачи не может превышать 14 дней!",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String genre = spGenre.getSelectedItem().toString();

        List<String> selectedOptions = new ArrayList<>();
        if (cbHardcover.isChecked()) {
            selectedOptions.add("Твердый переплет");
        }
        if (cbNewEdition.isChecked()) {
            selectedOptions.add("Новое издание");
        }
        if (cbValuableDeposit.isChecked()) {
            selectedOptions.add("Ценное издание (залог)");
        }
        String optionsStr = selectedOptions.isEmpty()
                ? "Обычный экземпляр"
                : String.join(", ", selectedOptions);

        int day = dpIssueDate.getDayOfMonth();
        int month = dpIssueDate.getMonth() + 1;
        int year = dpIssueDate.getYear();
        String issueDate = String.format(Locale.ROOT, "%02d.%02d.%04d", day, month, year);

        boolean isReturned = swIsReturned.isChecked();

        LibraryRecord record = new LibraryRecord(
                recordId,
                bookTitle,
                bookAuthor,
                genre,
                readerName,
                ticketStr,
                issueType,
                optionsStr,
                loanDays,
                issueDate,
                isReturned
        );

        Intent resultIntent = new Intent();
        if ("edit".equals(mode) && recordId != -1) {
            dbHelper.updateRecord(record);
            resultIntent.putExtra("result_message", "Запись успешно обновлена!");
            resultIntent.putExtra("updated_record", record);
        } else {
            long newId = dbHelper.addRecord(record);
            record.setId(newId);
            resultIntent.putExtra("result_message", "Новая выдача книги добавлена!");
            resultIntent.putExtra("updated_record", record);
        }

        setResult(RESULT_OK, resultIntent);
        finish();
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
