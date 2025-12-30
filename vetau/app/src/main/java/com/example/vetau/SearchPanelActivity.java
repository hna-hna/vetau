package com.example.vetau;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast; // Import Toast để hiển thị thông báo

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.vetau.DAO.BPanelUSearch;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException; // Import ParseException
import java.text.SimpleDateFormat; // Import SimpleDateFormat
import java.util.Calendar;
import java.util.Date; // Import Date
import java.util.Locale; // Import Locale

public class SearchPanelActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    String[] station = {"Hà Nội", "Đà Nẵng", "Hồ Chí Minh"};

    ArrayAdapter<String> adapterItems;

    private DatePickerDialog datePickerDialog;
    private Button btDatePicker;

    Context context;

    String selectedStation = "";
    String selectedStation1 = "";

    private Spinner startSpinner, endSpinner;

    Button searchTrip, btBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_panel);

        context = SearchPanelActivity.this;

        db = FirebaseFirestore.getInstance();


        startSpinner = findViewById(R.id.sp_start_search);
        endSpinner = findViewById(R.id.sp_end_search);


        searchTrip = findViewById(R.id.bt_search_sP);
        btBack = findViewById(R.id.bt_back_sP);


        adapterItems = new ArrayAdapter<String>(this, R.layout.spinner_items, station);

        startSpinner.setAdapter(adapterItems);
        startSpinner.setSelection(0);

        endSpinner.setAdapter(adapterItems);
        endSpinner.setSelection(0);


        btDatePicker = findViewById(R.id.bt_date_search_sP);

        initDatePicker();

        btDatePicker.setText(getTodayDate());

        btDatePicker.setOnClickListener(view -> {
            datePickerDialog.show();
        });

        searchTrip.setOnClickListener(v -> {
            searchForTrip();
        });

        btBack.setOnClickListener(v -> finish());

    }

    private void searchForTrip() {
        String dateString = btDatePicker.getText().toString();
        String startStation = startSpinner.getSelectedItem().toString();
        String endStation = endSpinner.getSelectedItem().toString();

        if (!isDateValid(dateString)) {
            Toast.makeText(context, "Ngày khởi hành phải lớn hơn hoặc bằng ngày hiện tại!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (startStation.equals(endStation)) {
            Toast.makeText(context, "Ga đi và ga đến không được trùng nhau!", Toast.LENGTH_SHORT).show();
            return;
        }

        BPanelUSearch items = new BPanelUSearch(startStation, endStation, dateString);

        Intent intent = new Intent(context, UserSearchActivity.class);
        Bundle bundle = new Bundle();
        bundle.putSerializable("values", items);
        intent.putExtra("myBundle", bundle);
        startActivity(intent);
    }

    private boolean isDateValid(String dateString) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        sdf.setLenient(false);
        try {
            Date selectedDate = sdf.parse(dateString);
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            return !selectedDate.before(today.getTime());
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }

    private String getTodayDate() {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        month = month + 1; // Tháng trong Calendar bắt đầu từ 0
        int day = cal.get(Calendar.DAY_OF_MONTH);

        return makeDateString(day, month, year);
    }

    private void initDatePicker() {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, day) -> {
            month = month + 1; // Tháng trong Calendar bắt đầu từ 0
            String date = makeDateString(day, month, year);
            btDatePicker.setText(date);
        };

        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        datePickerDialog = new DatePickerDialog(this, dateSetListener, year, month, day);

        datePickerDialog.getDatePicker().setMinDate(cal.getTimeInMillis());
    }

    private String makeDateString(int day, int month, int year) {
        return String.format(Locale.getDefault(), "%02d/%02d/%d", day, month, year); // Định dạng ngày tháng năm
    }
}