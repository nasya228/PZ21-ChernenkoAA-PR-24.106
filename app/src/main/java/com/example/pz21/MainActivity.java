package com.example.pz21;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;

public class MainActivity extends AppCompatActivity {

    private ListView userList;
    private DatabaseHelper databaseHelper;
    private SQLiteDatabase db;
    private Cursor userCursor;
    private SimpleCursorAdapter userAdapter;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userList = findViewById(R.id.list);

        // Слушатель кликов по элементам списка для редактирования или удаления
        userList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(getApplicationContext(), UserActivity.class);
                intent.putExtra("id", id); // Передаем id выбранного пользователя в UserActivity
                startActivity(intent);
            }
        });

        // Инициализируем хелпер базы данных
        databaseHelper = new DatabaseHelper(getApplicationContext());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Открываем базу данных для чтения
        db = databaseHelper.getReadableDatabase();

        // Получаем все записи из таблицы пользователей
        userCursor = db.rawQuery("select * from " + DatabaseHelper.TABLE, null);

        // Массив названий столбцов, которые берем из БД
        String[] headers = new String[]{DatabaseHelper.COLUMN_NAME, DatabaseHelper.COLUMN_YEAR};

        // Создаем адаптер, сопоставляя данные из столбцов БД с разметкой simple_list_item_2
        // simple_list_item_2 содержит два текстовых поля: text1 и text2
        userAdapter = new SimpleCursorAdapter(this, android.R.layout.simple_list_item_2,
                userCursor, headers, new int[]{android.R.id.text1, android.R.id.text2}, 0);

        userList.setAdapter(userAdapter);
    }

    // Обработчик нажатия на кнопку "Добавить" (указан в XML свойством android:onClick="add")
    public void add(View view) {
        Intent intent = new Intent(this, UserActivity.class);
        startActivity(intent); // Переходим на экран добавления (id передавать не нужно)
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Обязательно освобождаем ресурсы при закрытии приложения
        if (db != null && db.isOpen()) {
            db.close();
        }
        if (userCursor != null && !userCursor.isClosed()) {
            userCursor.close();
        }
    }
}