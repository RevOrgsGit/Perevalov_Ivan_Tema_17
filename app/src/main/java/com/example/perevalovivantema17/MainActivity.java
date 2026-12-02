package com.example.perevalovivantema17;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    public static final int REQUEST_ADD_OR_EDIT = 101;
    public static final int REQUEST_DETAIL = 102;

    private static final int CONTEXT_VIEW = 1;
    private static final int CONTEXT_EDIT = 2;
    private static final int CONTEXT_DELETE = 3;

    private DatabaseHelper dbHelper;
    private List<LibraryRecord> allRecords = new ArrayList<>();
    private final List<LibraryRecord> filteredRecords = new ArrayList<>();
    private LibraryRecordAdapter listAdapter;

    private TextView tvStatsSummary;
    private TextView tvListHint;
    private ProgressBar pbReturnRate;
    private EditText etSearch;
    private Spinner spGenreFilter;
    private Switch swOnlyActive;

    private final String[] genresFilterArray = {
            "Все жанры",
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
        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Библиотека — Учет выдачи");
        }

        dbHelper = new DatabaseHelper(this);

        tvStatsSummary = findViewById(R.id.tvStatsSummary);
        tvListHint = findViewById(R.id.tvListHint);
        pbReturnRate = findViewById(R.id.pbReturnRate);
        etSearch = findViewById(R.id.etSearch);
        spGenreFilter = findViewById(R.id.spGenreFilter);
        swOnlyActive = findViewById(R.id.swOnlyActive);
        ListView lvRecords = findViewById(R.id.lvRecords);
        TextView tvEmptyState = findViewById(R.id.tvEmptyState);
        Button btnAddRecord = findViewById(R.id.btnAddRecord);
        Button btnCalcStats = findViewById(R.id.btnCalcStats);

        // Пустое состояние для ListView
        lvRecords.setEmptyView(tvEmptyState);

        // Настройка выпадающего списка фильтра по жанру (Spinner)
        ArrayAdapter<String> genreAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                genresFilterArray
        );
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spGenreFilter.setAdapter(genreAdapter);

        // Настройка кастомного адаптера карточек (ListView)
        listAdapter = new LibraryRecordAdapter(this, filteredRecords);
        lvRecords.setAdapter(listAdapter);

        // Регистрация контекстного меню для ListView
        registerForContextMenu(lvRecords);

        // Обработка нажатия на элемент списка — переход к третьей Activity (DetailActivity)
        lvRecords.setOnItemClickListener((parent, view, position, id) -> {
            LibraryRecord selected = filteredRecords.get(position);
            openDetailActivity(selected);
        });

        // Кнопка добавления записи — переход ко второй Activity (FormActivity)
        btnAddRecord.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormActivity.class);
            intent.putExtra("mode", "add");
            startActivityForResult(intent, REQUEST_ADD_OR_EDIT);
        });

        // Кнопка вычисления показателей по предметной области
        btnCalcStats.setOnClickListener(v -> showStatisticsDialog());

        // Поиск в реальном времени (EditText)
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Фильтрация по жанру (Spinner)
        spGenreFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Фильтрация по переключателю «На руках» (Switch)
        swOnlyActive.setOnCheckedChangeListener((buttonView, isChecked) -> applyFilters());

        loadRecordsFromDatabase();
    }

    private void loadRecordsFromDatabase() {
        allRecords = dbHelper.getAllRecords();
        applyFilters();
        updateHeaderStats();
    }

    private void applyFilters() {
        filteredRecords.clear();
        String query = etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        String selectedGenre = spGenreFilter.getSelectedItem() != null
                ? spGenreFilter.getSelectedItem().toString()
                : "Все жанры";
        boolean onlyActive = swOnlyActive.isChecked();

        for (LibraryRecord record : allRecords) {
            boolean matchesSearch = query.isEmpty()
                    || record.getBookTitle().toLowerCase(Locale.ROOT).contains(query)
                    || record.getBookAuthor().toLowerCase(Locale.ROOT).contains(query)
                    || record.getReaderName().toLowerCase(Locale.ROOT).contains(query)
                    || record.getTicketNumber().toLowerCase(Locale.ROOT).contains(query);

            boolean matchesGenre = selectedGenre.equals("Все жанры")
                    || record.getGenre().equalsIgnoreCase(selectedGenre);

            boolean matchesStatus = !onlyActive || !record.isReturned();

            if (matchesSearch && matchesGenre && matchesStatus) {
                filteredRecords.add(record);
            }
        }

        tvListHint.setText("Найдено записей: " + filteredRecords.size() +
                " (нажатие — карточка, долгое — меню)");
        listAdapter.notifyDataSetChanged();
    }

    private void updateHeaderStats() {
        int total = allRecords.size();
        int returned = 0;
        int totalDays = 0;

        for (LibraryRecord r : allRecords) {
            if (r.isReturned()) {
                returned++;
            }
            totalDays += r.getLoanDays();
        }

        int onHands = total - returned;
        int returnPercent = total > 0 ? (returned * 100 / total) : 0;
        double avgDays = total > 0 ? (double) totalDays / total : 0.0;

        String summary = String.format(Locale.ROOT,
                "Выдач: %d  •  На руках: %d  •  Возврат: %d%%  •  Ср. срок: %.1f дн.",
                total, onHands, returnPercent, avgDays);
        tvStatsSummary.setText(summary);
        pbReturnRate.setProgress(returnPercent);
    }

    private void openDetailActivity(LibraryRecord record) {
        Intent intent = new Intent(MainActivity.this, DetailActivity.class);
        intent.putExtra("record_id", record.getId());
        intent.putExtra("record_obj", record);
        startActivityForResult(intent, REQUEST_DETAIL);
    }

    private void showStatisticsDialog() {
        int total = allRecords.size();
        int returned = 0;
        int onHands = 0;
        int homeCount = 0;
        int readingRoomCount = 0;
        int totalLoanDays = 0;

        for (LibraryRecord r : allRecords) {
            if (r.isReturned()) {
                returned++;
            } else {
                onHands++;
            }
            if (r.getIssueType() != null && r.getIssueType().contains("Абонемент")) {
                homeCount++;
            } else {
                readingRoomCount++;
            }
            totalLoanDays += r.getLoanDays();
        }

        double avgDays = total > 0 ? (double) totalLoanDays / total : 0;
        int returnPercent = total > 0 ? (returned * 100 / total) : 0;

        String message = "Аналитика библиотечного фонда:\n\n" +
                "• Всего операций выдачи: " + total + "\n" +
                "• Книг на руках у читателей: " + onHands + "\n" +
                "• Возвращено книг: " + returned + " (" + returnPercent + "%)\n" +
                "• Выдано на абонемент: " + homeCount + "\n" +
                "• Выдано в читальный зал: " + readingRoomCount + "\n" +
                "• Средний срок выдачи книги: " + String.format(Locale.ROOT, "%.1f", avgDays) + " дн.";

        new AlertDialog.Builder(this)
                .setTitle("Показатели библиотеки")
                .setMessage(message)
                .setPositiveButton("Понятно", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void confirmAndDeleteRecord(LibraryRecord record) {
        new AlertDialog.Builder(this)
                .setTitle("Подтверждение удаления")
                .setMessage("Вы действительно хотите удалить запись о выдаче книги «" +
                        record.getBookTitle() + "» читателю " + record.getReaderName() + "?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    dbHelper.deleteRecord(record.getId());
                    loadRecordsFromDatabase();
                    Toast.makeText(MainActivity.this, "Запись удалена", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        loadRecordsFromDatabase();
        if (resultCode == RESULT_OK && data != null) {
            String actionMessage = data.getStringExtra("result_message");
            if (actionMessage != null && !actionMessage.isEmpty()) {
                Toast.makeText(this, actionMessage, Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Меню ActionBar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_add_record) {
            Intent intent = new Intent(MainActivity.this, FormActivity.class);
            intent.putExtra("mode", "add");
            startActivityForResult(intent, REQUEST_ADD_OR_EDIT);
            return true;
        } else if (id == R.id.menu_stats) {
            showStatisticsDialog();
            return true;
        } else if (id == R.id.menu_about) {
            new AlertDialog.Builder(this)
                    .setTitle("О программе")
                    .setMessage("Индивидуальный проект по дисциплине «Разработка мобильных приложений».\n\n" +
                            "Тема №17: Библиотека — учет книг, читателей и выдачи книг.\n" +
                            "Студент: Перевалов Иван")
                    .setPositiveButton("Закрыть", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Контекстное меню при долгом нажатии на элемент списка
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.lvRecords) {
            menu.setHeaderTitle("Действия с записью");
            menu.add(0, CONTEXT_VIEW, 0, "Просмотреть карточку");
            menu.add(0, CONTEXT_EDIT, 1, "Редактировать");
            menu.add(0, CONTEXT_DELETE, 2, "Удалить запись");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null || info.position < 0 || info.position >= filteredRecords.size()) {
            return super.onContextItemSelected(item);
        }
        LibraryRecord selected = filteredRecords.get(info.position);

        switch (item.getItemId()) {
            case CONTEXT_VIEW:
                openDetailActivity(selected);
                return true;
            case CONTEXT_EDIT:
                Intent editIntent = new Intent(MainActivity.this, FormActivity.class);
                editIntent.putExtra("mode", "edit");
                editIntent.putExtra("record_id", selected.getId());
                editIntent.putExtra("record_obj", selected);
                startActivityForResult(editIntent, REQUEST_ADD_OR_EDIT);
                return true;
            case CONTEXT_DELETE:
                confirmAndDeleteRecord(selected);
                return true;
            default:
                return super.onContextItemSelected(item);
        }
    }
}
