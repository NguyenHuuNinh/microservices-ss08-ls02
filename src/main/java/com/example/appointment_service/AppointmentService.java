package com.example.appointmentservice.service; // sửa theo package của bạn

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AppointmentService {

    private final RestTemplate restTemplate;

    public AppointmentService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "doctorServiceCB", fallbackMethod = "doctorFallback")
    public String addAppointment() {
        // Gọi sang doctor-service (port 8082)
        String doctorUrl = "http://localhost:8082/api/doctors/schedule";
        String schedule = restTemplate.getForObject(doctorUrl, String.class);
        return "Đặt lịch thành công! Lịch trực: " + schedule;
    }

    // Hàm dự phòng khi doctor-service sập hoặc mạch đang OPEN
    public String doctorFallback(Throwable t) {
        return "Hệ thống Doctor-Service tạm thời gián đoạn. Vui lòng thử lại sau! (Lỗi: " + t.getMessage() + ")";
    }
}