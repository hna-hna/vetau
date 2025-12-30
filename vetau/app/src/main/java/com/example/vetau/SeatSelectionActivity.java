package com.example.vetau; // Đảm bảo package này khớp với project của bạn

import android.content.Intent; // Import cho Intent
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log; // Thêm import cho Log
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vetau.model.Seat;
import com.example.vetau.my_adapter.SeatAdapter;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class SeatSelectionActivity extends AppCompatActivity implements SeatAdapter.OnSeatClickListener {

    private RecyclerView recyclerViewSeats;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private SeatAdapter seatAdapter;
    private List<Seat> allSeats;

    private List<Seat> selectedSeats;

    private List<Seat> notAvaiSeat;
    private TextView textViewSelectedSeats;
    private Button buttonConfirmSelection;
    private Button buttonBackMenu;

    private String receivedTrainId;
    private String receivedStartLocation;
    private String receivedEndLocation;
    private String receivedTrainName;
    private String receivedDate;
    private String receivedTime;
    private double receivedPricePerSeat;

    private String tripsId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seat_selection);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        selectedSeats= new ArrayList<>();
        notAvaiSeat = new ArrayList<>();



        // Ánh xạ các View từ layout
        recyclerViewSeats = findViewById(R.id.recyclerViewSeats);
        textViewSelectedSeats = findViewById(R.id.textViewSelectedSeats);
        buttonConfirmSelection = findViewById(R.id.buttonConfirmSelection);
        buttonBackMenu = findViewById(R.id.button2); //

        // Lấy dữ liệu thông tin chuyến tàu từ Intent trước đó (từ UserSearchAdapter)
        if (getIntent() != null && getIntent().getExtras() != null) {
            Bundle extras = getIntent().getExtras();
            receivedTrainId = extras.getString("train_id");
            Log.w("na - check receivedTrainId", receivedTrainId);
            receivedStartLocation = extras.getString("start_location");
            receivedEndLocation = extras.getString("end_location");
            receivedTrainName = extras.getString("train_name");
            receivedDate = extras.getString("date");
            receivedTime = extras.getString("time");
            receivedPricePerSeat = extras.getDouble("price_per_seat", 0.0);

            // Thêm Log để kiểm tra các giá trị nhận được
            Log.d("SeatSelectionActivity", "Received Train ID: " + receivedTrainId);
            Log.d("SeatSelectionActivity", "Received Price Per Seat: " + receivedPricePerSeat);


        } else {
            // Trường hợp không nhận được Intent hoặc Extras bị null
            Toast.makeText(this, "Không nhận được thông tin chuyến tàu. Vui lòng quay lại.", Toast.LENGTH_LONG).show();
            Log.e("SeatSelectionActivity", "Intent or Extras is null. Cannot proceed without train info.");
            finish(); // Tự động đóng Activity nếu không có thông tin cần thiết
            return; // Đảm bảo thoát khỏi onCreate
        }
getSeats(receivedTrainId);


    }

    private List<Seat> generateDummySeats(int rows, int columns, List<Seat> notAvaiSeat) {

        List<Integer> indexNotAvaiSeat = new ArrayList<>();

        for (Seat seat : notAvaiSeat) {
            indexNotAvaiSeat.add(seat.getRow() * columns + seat.getColumn());
        }

        List<Seat> seats = new ArrayList<>();
        char rowChar = 'A';
        for (int r = 0; r < rows; r++) {
            for (int c = 1; c <= columns; c++) {

                int seatIndex = r * columns + c;

                String seatId = String.valueOf(rowChar) + c;
                int status = Seat.STATUS_AVAILABLE;
                // Đặt một vài ghế làm "Occupied" (đã đặt) để thử nghiệm

                for(int i : indexNotAvaiSeat) {
                    if(seatIndex == i){
                        status = Seat.STATUS_OCCUPIED;
                    }
                }
                seats.add(new Seat(receivedTrainId, seatId,"ư",r, c, status));
            }
            rowChar++;
        }
        return seats;
    }


    @Override
    public void onSeatClick(Seat seat, int position) {

    }


    @Override
    public void onSelectionChanged(Set<Seat> currentlySelectedSeats) {
        updateSelectedSeatsTextView();
    }


    private void generateView(List<Seat> notAvaiSeat) {
        allSeats = generateDummySeats(4, 10, notAvaiSeat); // 4 hàng, 10 cột

        // Thiết lập RecyclerView
        int numberOfColumns = 10; // Số cột ghế trên sơ đồ (đây là số ghế trên 1 hàng)
        recyclerViewSeats.setLayoutManager(new GridLayoutManager(this, numberOfColumns));
        // Truyền 'this' làm listener để Activity này nhận các sự kiện click ghế
        seatAdapter = new SeatAdapter(this, allSeats, this);
        recyclerViewSeats.setAdapter(seatAdapter);

        // Xử lý sự kiện khi bấm nút Xác nhận
        buttonConfirmSelection.setOnClickListener(v -> {
            Set<Seat> currentlySelectedSeats = seatAdapter.getSelectedSeats();
            if (currentlySelectedSeats.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ít nhất một ghế.", Toast.LENGTH_SHORT).show();
            } else {
                // Chuyển đổi Set thành List các ID ghế để dễ truyền đi
                ArrayList<String> selectedSeatIds = new ArrayList<>();
                for (Seat seat : currentlySelectedSeats) {
                    selectedSeatIds.add(seat.getSeatId());
                    seat.setTripsId(receivedTrainId);
                    selectedSeats.add(seat);
                }

                // Tính toán tổng tiền
                double totalAmount = selectedSeatIds.size() * receivedPricePerSeat;

                // Thêm Log để kiểm tra tổng tiền trước khi chuyển
                Log.d("SeatSelectionActivity", "Calculated Total Amount: " + totalAmount);
                Log.d("SeatSelectionActivity", "Selected Seat IDs: " + selectedSeatIds.toString());

                // Kiểm tra nếu tổng tiền là 0, hiển thị thông báo và không chuyển màn hình
                if (totalAmount <= 0) {
                    Toast.makeText(this, "Tổng số tiền là 0. Không thể thanh toán.", Toast.LENGTH_LONG).show();
                    Log.e("SeatSelectionActivity", "Total amount is zero. Payment not initiated.");
                    return; // Dừng lại không chuyển màn hình
                }


                // === BẮT ĐẦU: Logic chuyển sang PaymentActivity ===
                Intent intent = new Intent(SeatSelectionActivity.this, PaymentActivity.class);

                // Truyền các thông tin cần thiết sang màn hình thanh toán
                intent.putStringArrayListExtra("selected_seat_ids", selectedSeatIds); // Danh sách ID ghế đã chọn
                intent.putExtra("total_amount", totalAmount); // Tổng số tiền
                intent.putExtra("train_id", receivedTrainId);
                intent.putExtra("start_location", receivedStartLocation);
                intent.putExtra("end_location", receivedEndLocation);
                intent.putExtra("train_name", receivedTrainName);
                intent.putExtra("date", receivedDate);
                intent.putExtra("time", receivedTime);
                intent.putExtra("price_per_seat", receivedPricePerSeat); // Giá mỗi ghế cũng nên truyền để hiển thị chi tiết

                intent.putParcelableArrayListExtra("selectedSeats", (ArrayList<? extends Parcelable>) selectedSeats);

                Log.d("na", receivedTrainId);
                // Bắt đầu PaymentActivity

                startActivity(intent);

            }
        });

        // Xử lý sự kiện khi bấm nút Quay lại
        buttonBackMenu.setOnClickListener(v -> {
            // Quay trở lại màn hình trước đó
            finish();

        });

        // Cập nhật TextView hiển thị ghế đã chọn lần đầu
        updateSelectedSeatsTextView();
    }


    private void updateSelectedSeatsTextView() {
        Set<Seat> selected = seatAdapter.getSelectedSeats();
        if (selected.isEmpty()) {
            textViewSelectedSeats.setText("Ghế đã chọn: Không có");
        } else {
            List<String> sortedSeatIds = selected.stream()
                    .map(Seat::getSeatId)
                    .collect(Collectors.toList());
            Collections.sort(sortedSeatIds); // Sắp xếp theo thứ tự A1, A2, B1, ...

            textViewSelectedSeats.setText("Ghế đã chọn: " + String.join(", ", sortedSeatIds));
        }
    }


    private void getSeats(String tripsId) {

        db.collection("seats")
                .whereEqualTo("tripsId", tripsId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Log.d("DEBUG", document.getId() + " => " + document.getData());

                                Seat seat = document.toObject(Seat.class);

                                notAvaiSeat.add(seat);


                            }

                        } else {
                            Log.w("DEBUG", "Error getting documents. details", task.getException());
                        }
                        generateView(notAvaiSeat);
                    }

                });

    }




}
