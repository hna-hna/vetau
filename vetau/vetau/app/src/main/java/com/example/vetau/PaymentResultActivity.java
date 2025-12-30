 package com.example.vetau;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.vetau.model.Seat;
import com.example.vetau.model.Trips;
import com.example.vetau.model.TripsDetail;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;

 public class PaymentResultActivity extends AppCompatActivity {

     private ImageView ivStatusIcon;
     private TextView tvStatusTitle, tvStatusMessage;
     private Button btnGoToHome, btnViewTickets;
     private String userId;
     private FirebaseFirestore db;
     private FirebaseAuth mAuth;

     private ArrayList<Seat> selectedSeats;
     Context context;

     @Override
     protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
         setContentView(R.layout.activity_payment_result);
         db = FirebaseFirestore.getInstance();
         mAuth = FirebaseAuth.getInstance();
         selectedSeats = new ArrayList<>();
         context = PaymentResultActivity.this;

         SharedPreferences prefs = getSharedPreferences("PaymentData", MODE_PRIVATE);
         selectedSeats = new Gson().fromJson(prefs.getString("selected_seats", null), new TypeToken<ArrayList<Seat>>() {
         }.getType());
         if(selectedSeats.isEmpty()||selectedSeats==null){
             Log.d( "hna", "Không truyền seat vào được: ");}
         userId = mAuth.getUid();
         // Ánh xạ View
         ivStatusIcon = findViewById(R.id.ivStatusIcon);
         tvStatusTitle = findViewById(R.id.tvStatusTitle);
         tvStatusMessage = findViewById(R.id.tvStatusMessage);
         btnGoToHome = findViewById(R.id.btnGoToHome);
         btnViewTickets = findViewById(R.id.btnViewTickets);

         // Lấy dữ liệu từ Intent (Deep Link)
         handleVnpayReturn(getIntent());

         // Thiết lập sự kiện cho các nút
         btnGoToHome.setOnClickListener(v -> {
             // TODO: Chuyển về MainActivity hoặc màn hình chính của bạn
             Intent intent = new Intent(this, UserHomeActivity.class);
             intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
             startActivity(intent);
         });

         btnViewTickets.setOnClickListener(v -> {
             // TODO: Chuyển đến màn hình danh sách vé của người dùng (MyTicketsActivity)
             // Intent intent = new Intent(this, MyTicketsActivity.class);
             // startActivity(intent);
         });
     }

     private void handleVnpayReturn(Intent intent) {
         if (intent == null || intent.getData() == null) {
             // Nếu không có dữ liệu, hiển thị trạng thái không xác định
             displayFailure("Không nhận được kết quả thanh toán.");
             return;
         }

         Uri uri = intent.getData();
         String responseCode = uri.getQueryParameter("vnp_ResponseCode");
         String orderInfo = uri.getQueryParameter("vnp_OrderInfo");
         String transactionNo = uri.getQueryParameter("vnp_TransactionNo"); // Mã giao dịch của VNPay

         if (responseCode != null) {
             if ("00".equals(responseCode)) {
                 // Giao dịch thành công
                for (Seat seat:selectedSeats){
                    seat.setUserId(userId);
                    addSeatsToFirebase(seat);
                };
                 displaySuccess(orderInfo, transactionNo);
             } else {
                 // Giao dịch thất bại
                 String message = getVnpayMessage(responseCode);
                 displayFailure(message);
             }
         } else {
             displayFailure("Không nhận được mã phản hồi từ VNPay.");
         }
     }

     private void displaySuccess(String orderInfo, String transactionNo) {
         ivStatusIcon.setImageResource(R.drawable.baseline_check_24); // Cần có drawable ic_success
         ivStatusIcon.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_green_dark));
         tvStatusTitle.setText("Thanh toán thành công!");
         tvStatusMessage.setText("Cảm ơn bạn đã thanh toán cho đơn hàng:\n" + orderInfo + "\nMã giao dịch VNPay: " + transactionNo);
         btnViewTickets.setVisibility(Button.VISIBLE);
     }

     private void displayFailure(String message) {
         ivStatusIcon.setImageResource(R.drawable.baseline_clear_24); // Cần có drawable ic_failure
         ivStatusIcon.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_red_dark));
         tvStatusTitle.setText("Thanh toán thất bại!");
         tvStatusMessage.setText(message);
         btnViewTickets.setVisibility(Button.GONE); // Ẩn nút xem vé nếu thất bại
     }

     // Hàm tiện ích để dịch mã lỗi của VNPay ra thông điệp dễ hiểu
     private String getVnpayMessage(String responseCode) {
         switch (responseCode) {
             case "07":
                 return "Trừ tiền thành công. Giao dịch bị nghi ngờ (liên hệ TTVM)";
             case "09":
                 return "Giao dịch không thành công do: Thẻ/Tài khoản của khách hàng chưa đăng ký dịch vụ InternetBanking tại ngân hàng.";
             case "10":
                 return "Giao dịch không thành công do: Khách hàng xác thực thông tin thẻ/tài khoản không đúng quá 3 lần.";
             case "11":
                 return "Giao dịch không thành công do: Đã hết hạn chờ thanh toán.";
             case "12":
                 return "Giao dịch không thành công do: Thẻ/Tài khoản của khách hàng bị khóa.";
             case "13":
                 return "Giao dịch không thành công do Quý khách nhập sai mật khẩu xác thực giao dịch (OTP).";
             case "24":
                 return "Giao dịch không thành công do: Khách hàng hủy giao dịch.";
             case "51":
                 return "Giao dịch không thành công do: Tài khoản của quý khách không đủ số dư để thực hiện giao dịch.";
             case "65":
                 return "Giao dịch không thành công do: Tài khoản của Quý khách đã vượt quá hạn mức giao dịch trong ngày.";
             default:
                 return "Đã xảy ra lỗi không xác định. Mã lỗi: " + responseCode;
         }
     }

     private void addSeatsToFirebase(Seat seat) {

         db.collection("seats")
                 .add(seat)
                 .addOnSuccessListener(documentReference -> {

                             Log.d("hna", "DocumentSnapshot added with ID: " + documentReference.getId());
                             Toast.makeText(context, "Your seat has been successfully added", Toast.LENGTH_LONG).show();

                         }
                 )
                 .addOnFailureListener(e ->
                         Log.w("na", "Error adding document", e)
                 );

     }


 }