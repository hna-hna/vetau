package com.example.vetau; // Đảm bảo package này khớp với project của bạn

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri; // Để mở trình duyệt hoặc ứng dụng thanh toán
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.vetau.model.Seat;
import com.google.gson.Gson;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale; // Để định dạng tiền tệ
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

// === Cấu hình Retrofit cho HTTP Request (Cần thêm vào build.gradle nếu chưa có) ===
// Để gọi API đến Backend của bạn (ví dụ: tạo giao dịch VNPay)
// implementation 'com.squareup.retrofit2:retrofit:2.9.0'
// implementation 'com.squareup.retrofit2:converter-gson:2.9.0'

// === Các lớp mô hình dữ liệu cho việc gọi API backend (BẠN CẦN TẠO CÁC LỚP NÀY) ===
// Ví dụ về lớp gửi đi (Request)
// public class CreateVNPayPaymentRequest {
//     String trainId;
//     ArrayList<String> selectedSeatIds;
//     double amount; // Tổng số tiền
//     String userId; // ID người dùng (nếu có trong hệ thống của bạn)
//     // Các thông tin khác mà backend cần để xử lý đơn hàng và tạo request VNPay
//     String returnUrl; // URL mà VNPay sẽ chuyển hướng về sau khi thanh toán
//     String ipAddress; // IP của client (có thể lấy từ thiết bị hoặc để backend tự lấy)
// }

// Ví dụ về lớp nhận về (Response)
// public class CreateVNPayPaymentResponse {
//     String vnpayUrl; // URL của VNPay để mở lên trình duyệt/ứng dụng
//     String orderReferenceId; // ID giao dịch nội bộ của bạn (từ backend)
//     String message; // Thông báo từ backend (ví dụ: "Success", "Failed")
// }

// Interface API cho Retrofit
// public interface MyBackendService {
//     @POST("api/vnpay/createPayment") // Endpoint API của backend bạn để tạo yêu cầu VNPay
//     Call<CreateVNPayPaymentResponse> createVNPayPayment(@Body CreateVNPayPaymentRequest request);
// }

public class PaymentActivity extends AppCompatActivity {
    public static String hmacSHA512(final String key, final String data) {
        try {
            if (key == null || data == null) {
                throw new NullPointerException();
            }
            final Mac hmac512 = Mac.getInstance("HmacSHA512");
            byte[] hmacKeyBytes = key.getBytes();
            final SecretKeySpec secretKey = new SecretKeySpec(hmacKeyBytes, "HmacSHA512");
            hmac512.init(secretKey);
            byte[] dataBytes = data.getBytes(StandardCharsets.UTF_8);
            byte[] result = hmac512.doFinal(dataBytes);
            StringBuilder sb = new StringBuilder(2 * result.length);
            for (byte b : result) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            return "";
        }
    }

    private TextView tvTrainRoute, tvDateTime, tvSelectedSeats, tvTotalAmount;
    private RadioGroup radioGroupPaymentMethods;
    private Button btnConfirmPayment, btnBack;

    // Biến để lưu thông tin đơn hàng nhận được từ Intent
    private String trainId;
    private String startLocation;
    private String endLocation;
    private String trainName;
    private String date;
    private String time;
    private double pricePerSeat;
    private ArrayList<String> selectedSeatIds;

    private List<Seat> selectedSeats;
    private double totalAmount;

    // Biến để lưu phương thức thanh toán đã chọn (chúng ta sẽ chỉ tập trung vào VNPay)
    private String selectedPaymentMethod = "VNPay"; // Luôn mặc định là VNPay trong ví dụ này

    // === Tùy chọn: Để kiểm tra trạng thái sau khi quay lại từ cổng thanh toán ===
    private String currentOrderReferenceId; // Lưu trữ ID giao dịch nội bộ từ backend

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment); // Sử dụng layout activity_payment.xml

        // Ánh xạ các View
        tvTrainRoute = findViewById(R.id.tvTrainRoute);
        tvDateTime = findViewById(R.id.tvDateTime);
        tvSelectedSeats = findViewById(R.id.tvSelectedSeats);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        radioGroupPaymentMethods = findViewById(R.id.radioGroupPaymentMethods);
        btnConfirmPayment = findViewById(R.id.btnConfirmPayment);
        btnBack = findViewById(R.id.btnBack);

        selectedSeats = new ArrayList<>();

        // Lấy dữ liệu từ Intent được truyền từ SeatSelectionActivity
        if (getIntent() != null && getIntent().getExtras() != null) {
            Bundle extras = getIntent().getExtras();
            trainId = extras.getString("train_id");
            startLocation = extras.getString("start_location");
            endLocation = extras.getString("end_location");
            trainName = extras.getString("train_name");
            date = extras.getString("date");
            time = extras.getString("time");
            pricePerSeat = extras.getDouble("price_per_seat", 0.0);
            selectedSeatIds = extras.getStringArrayList("selected_seat_ids");
            totalAmount = extras.getDouble("total_amount", 0.0);
            selectedSeats = extras.getParcelableArrayList("selectedSeats");

            Log.d("na", Integer.toString(selectedSeats.size()));
            Log.d("na - seat before save", selectedSeats.get(0).getTripsId());



            // Truyền List<Seat> qua Intent


            // Cập nhật thông tin lên TextViews
            updateOrderSummaryUI();
        } else {
            Toast.makeText(this, "Không nhận được thông tin đơn hàng.", Toast.LENGTH_LONG).show();
            finish(); // Quay lại nếu không có thông tin
            return;
        }



        // Vô hiệu hóa các RadioButton Momo và ZaloPay nếu bạn chỉ tập trung vào VNPay
        // Để người dùng chỉ có thể chọn VNPay
        RadioButton rbMomo = findViewById(R.id.rbMomo);
        if (rbMomo != null) {
            rbMomo.setEnabled(false);
            rbMomo.setAlpha(0.5f); // Làm mờ đi
        }

        RadioButton rbZaloPay = findViewById(R.id.rbZaloPay);
        if (rbZaloPay != null) {
            rbZaloPay.setEnabled(false);
            rbZaloPay.setAlpha(0.5f); // Làm mờ đi
        }
        // Đảm bảo rbVNPay được chọn

        RadioButton rbVNPay = findViewById(R.id.rbVNPay);
        if (rbVNPay != null) {
            rbVNPay.setChecked(true);
        }

        // Xử lý sự kiện chọn phương thức thanh toán (vẫn giữ lại nếu muốn mở rộng sau)
        radioGroupPaymentMethods.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton checkedRadioButton = findViewById(checkedId);
            if (checkedRadioButton != null) {
                selectedPaymentMethod = checkedRadioButton.getText().toString().replace("Thanh toán qua ", "");
                // Chỉ cho phép chọn VNPay trong ví dụ này
                if (!"VNPay".equals(selectedPaymentMethod)) {
                    Toast.makeText(PaymentActivity.this, "Hiện tại chỉ hỗ trợ thanh toán VNPay.", Toast.LENGTH_SHORT).show();
                    rbVNPay.setChecked(true); // Luôn đưa về VNPay
                    selectedPaymentMethod = "VNPay";
                }
            }
        });

        // Xử lý sự kiện nút Xác nhận thanh toán
        btnConfirmPayment.setOnClickListener(v -> {
            if (totalAmount <= 0 || selectedSeatIds == null || selectedSeatIds.isEmpty()) {
                Toast.makeText(this, "Không có đơn hàng để thanh toán.", Toast.LENGTH_SHORT).show();
                return;
            }
            initiatePayment();
        });

        // Xử lý sự kiện nút Quay lại
        btnBack.setOnClickListener(v -> {
            finish(); // Quay lại màn hình trước đó
        });
    }

    // Cập nhật giao diện tóm tắt đơn hàng
    private void updateOrderSummaryUI() {
        tvTrainRoute.setText(String.format("Tàu: %s (%s - %s)", trainName, startLocation, endLocation));
        tvDateTime.setText(String.format("Ngày giờ: %s - %s", date, time));
        tvSelectedSeats.setText("Ghế đã chọn: " + (selectedSeatIds != null ? String.join(", ", selectedSeatIds) : "Không có"));
        tvTotalAmount.setText(String.format(Locale.getDefault(), "Tổng số tiền: %,.0f đ", totalAmount));
    }

    // Phương thức bắt đầu quá trình thanh toán VNPay
    private void initiatePayment() {
        Toast.makeText(this, "Đang chuẩn bị thanh toán qua VNPay...", Toast.LENGTH_LONG).show();

        SharedPreferences prefs = getSharedPreferences("PaymentData", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("selected_seats", new Gson().toJson(selectedSeats)); // Lưu List<Seat>
        editor.apply();

        String dummyVNPAYUrl = generateDummyVNPAYUrl(totalAmount, selectedSeatIds.get(0)); // Dùng ID ghế đầu tiên làm ví dụ order ID

        openPaymentGateway(dummyVNPAYUrl);
    }

    // Phương thức giả lập tạo URL VNPay.
    // LƯU Ý QUAN TRỌNG: Phần `vnp_SecureHash` BẮT BUỘT PHẢI ĐƯỢC TẠO TRÊN BACKEND CỦA BẠN.
    // Đây chỉ là một URL demo để bạn hình dung cấu trúc.
    private String generateDummyVNPAYUrl(double amount, String orderId) {
        String vnp_Version = "2.1.0";
        String vnp_Command = "pay";
        String vnp_TmnCode = "M89FQZPR"; // Lấy từ tài khoản test VNPay của bạn
        String vnp_Amount = String.valueOf((long) (amount * 100));
        String vnp_CurrCode = "VND";
        String vnp_TxnRef = System.currentTimeMillis() + "_" + orderId;
        String vnp_OrderInfo = "ThanhToanVeTau_" + vnp_TxnRef;
        String vnp_OrderType = "billpayment";
        String vnp_Locale = "vn";
        String vnp_ReturnUrl = "vetau://payment-result"; // Deep link để quay lại app (nếu bạn có cấu hình)
        String vnp_IpAddr = "127.0.0.1"; // IP giả lập

        java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
        String vnp_CreateDate = formatter.format(new java.util.Date());

        Map<String, String> vnp_Params = new HashMap<>();
        vnp_Params.put("vnp_Version", vnp_Version);
        vnp_Params.put("vnp_Command", vnp_Command);
        vnp_Params.put("vnp_TmnCode", vnp_TmnCode);
        vnp_Params.put("vnp_Amount", vnp_Amount);
        vnp_Params.put("vnp_CurrCode", vnp_CurrCode);
        vnp_Params.put("vnp_TxnRef", vnp_TxnRef);
        vnp_Params.put("vnp_OrderInfo", vnp_OrderInfo);
        vnp_Params.put("vnp_OrderType", vnp_OrderType);
        vnp_Params.put("vnp_Locale", vnp_Locale);
        vnp_Params.put("vnp_ReturnUrl", vnp_ReturnUrl);
        vnp_Params.put("vnp_IpAddr", vnp_IpAddr);
        vnp_Params.put("vnp_CreateDate", vnp_CreateDate);

        List<String> fieldNames = new ArrayList<>(vnp_Params.keySet());
        Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        Iterator<String> itr = fieldNames.iterator();
        while (itr.hasNext()) {
            String fieldName = itr.next();
            String fieldValue = vnp_Params.get(fieldName);
            if ((fieldValue != null) && (fieldValue.length() > 0)) {
                try {
                    hashData.append(fieldName);
                    hashData.append('=');
                    hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                    query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII.toString()));
                    query.append('=');
                    query.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                    if (itr.hasNext()) {
                        query.append('&');
                        hashData.append('&');
                    }
                } catch(Exception e) {
                    // Handle exception
                }
            }
        }
        String queryUrl = query.toString();
        // **KHÓA BÍ MẬT CỦA BẠN ĐẶT Ở ĐÂY - RẤT NGUY HIỂM**
        String vnp_HashSecret = "7NQWLVN43N3IZWZQHDCNG7M1G7V5OKH3"; // Thay bằng khóa thật từ tài khoản test của bạn
        String vnp_SecureHash = hmacSHA512(vnp_HashSecret, hashData.toString());

        queryUrl += "&vnp_SecureHash=" + vnp_SecureHash;
        return "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html" + "?" + queryUrl;
    }



    // Mở cổng thanh toán (trình duyệt hoặc ứng dụng cổng thanh toán)
    private void openPaymentGateway(String url) {
        if (url != null && !url.isEmpty()) {
            try {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(browserIntent);
            } catch (Exception e) {
                Toast.makeText(this, "Không thể mở cổng thanh toán. Vui lòng kiểm tra lại URL hoặc cài đặt ứng dụng.", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "URL thanh toán trống. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
        }
    }

    // Phương thức này được gọi khi Activity trở lại foreground
    @Override
    protected void onResume() {
        super.onResume();
        // === BƯỚC QUAN TRỌNG: KIỂM TRA TRẠNG THÁI THANH TOÁN SAU KHI QUAY LẠI ===
        // KHÔNG NÊN DỰA HOÀN TOÀN VÀO ONRESUME ĐỂ XÁC NHẬN KẾT QUẢ CHÍNH XÁC.
        // KẾT QUẢ CHÍNH XÁC NHẤT ĐẾN TỪ IPN (Instant Payment Notification) GỬI VỀ BACKEND CỦA BẠN.
        // Tuy nhiên, bạn có thể sử dụng onResume để kích hoạt một lời gọi API đến backend
        // để hỏi trạng thái của giao dịch `currentOrderReferenceId` (nếu có).

        if (currentOrderReferenceId != null && !currentOrderReferenceId.isEmpty()) {
            Toast.makeText(this, "Đang kiểm tra trạng thái thanh toán cho đơn hàng: " + currentOrderReferenceId + "...", Toast.LENGTH_LONG).show();
            // TODO: GỌI API BACKEND ĐỂ KIỂM TRA TRẠNG THÁI CỦA currentOrderReferenceId
            // Ví dụ: MyBackendService.checkPaymentStatus(currentOrderReferenceId)
            // Trong callback của API đó, bạn sẽ quyết định hiển thị màn hình thành công hay thất bại.
        }
    }
}
