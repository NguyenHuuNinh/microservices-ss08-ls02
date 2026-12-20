package com.example.appointmentservice.service; // sửa theo package thực tế của bạn

import com.example.appointmentservice.dto.ApiResponseError;
import com.example.appointmentservice.dto.AppointmentRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Service
public class AppointmentService {

    private final RestTemplate restTemplate;

    public AppointmentService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "doctorServiceCB", fallbackMethod = "getDoctorFallback")
    public Object addAppointment(AppointmentRequest request) {
        // Gọi sang doctor-service (port 8082)
        String doctorUrl = "http://localhost:8082/api/doctors/" + request.getDoctorId();
        String doctorInfo = restTemplate.getForObject(doctorUrl, String.class);
        return "Đặt lịch thành công cho bệnh nhân " + request.getPatientName()
                + " | Bác sĩ: " + doctorInfo
                + " | Lý do: " + request.getReason();
    }

    // Lưu ý quan trọng: Kiểu trả về và tham số (trước Exception e) phải KHỚP với hàm addAppointment
    public ApiResponseError getDoctorFallback(AppointmentRequest request, Exception e) {
        return new ApiResponseError(
                "Hiện tại không thể kiểm tra thông tin bác sĩ, vui lòng thử lại sau vài giây",
                503,
                "Doctor Service Error",
                LocalDateTime.now()
        );
    }
}