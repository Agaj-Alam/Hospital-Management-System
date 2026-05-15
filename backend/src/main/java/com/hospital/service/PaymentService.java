package com.hospital.service;

import com.hospital.dto.PaymentDTO;
import com.hospital.entity.Payment;
import com.hospital.repository.PaymentRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import com.hospital.enums.PaymentStatus;
import com.hospital.enums.AppointmentStatus;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PaymentService {
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private PatientRepository patientRepository;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    @Transactional
    public String createRazorpayOrder(Long appointmentId) throws Exception {
        Payment payment = paymentRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for appointment"));

        if (payment.getAmount() == null || payment.getAmount() <= 0) {
            throw new Exception("Amount must be greater than 0 for Razorpay");
        }

        try {
            RazorpayClient client = new RazorpayClient(razorpayKeyId, razorpayKeySecret);

            JSONObject options = new JSONObject();
            // Razorpay takes amount in paise (multiply by 100)
            options.put("amount", (int) (payment.getAmount() * 100));
            options.put("currency", "INR");
            options.put("receipt", "txn_" + payment.getId());

            Order order = client.orders.create(options);

            // Save the razorpay order id in transactionId field
            payment.setTransactionId(order.get("id"));
            paymentRepository.save(payment);

            return order.toString();
        } catch (RazorpayException e) {
            System.err.println("Razorpay Error: " + e.getMessage());
            throw new Exception("Razorpay Error: " + e.getMessage());
        }
    }

    @Transactional
    public boolean verifyRazorpayPayment(Map<String, String> payload) {
        String razorpayOrderId = payload.get("razorpay_order_id");
        String razorpayPaymentId = payload.get("razorpay_payment_id");
        String razorpaySignature = payload.get("razorpay_signature");
        
        System.out.println("Verifying Razorpay Payment: OrderID=" + razorpayOrderId + ", PaymentID=" + razorpayPaymentId);

        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", razorpayOrderId);
            options.put("razorpay_payment_id", razorpayPaymentId);
            options.put("razorpay_signature", razorpaySignature);
            
            boolean isValid = Utils.verifyPaymentSignature(options, razorpayKeySecret);
            System.out.println("Signature Valid: " + isValid);
            
            if (isValid) {
                Payment payment = paymentRepository.findByTransactionId(razorpayOrderId)
                        .orElseThrow(() -> new ResourceNotFoundException("Payment not found for Order ID: " + razorpayOrderId));
                payment.setStatus(PaymentStatus.COMPLETED);
                payment.getAppointment().setStatus(AppointmentStatus.CONFIRMED);
                paymentRepository.save(payment);
                System.out.println("Payment completed successfully.");
                return true;
            }
        } catch (Exception e) {
            System.err.println("Razorpay Verification Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
        return false;
    }

    public List<PaymentDTO> getAllPayments() {
        return paymentRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<PaymentDTO> getPatientPayments(Long userId) {
        var patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return paymentRepository.findByPatientId(patient.getId()).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public Double getTotalRevenue() {
        return paymentRepository.calculateTotalRevenue();
    }

    private PaymentDTO toDTO(Payment p) {
        return PaymentDTO.builder()
                .id(p.getId()).appointmentId(p.getAppointment().getId())
                .doctorName(p.getAppointment().getDoctor().getUser().getName())
                .patientName(p.getAppointment().getPatient().getUser().getName())
                .amount(p.getAmount()).paymentMethod(p.getPaymentMethod().name())
                .status(p.getStatus().name())
                .transactionId(p.getTransactionId())
                .transactionDate(p.getTransactionDate().toString()).build();
    }
}
