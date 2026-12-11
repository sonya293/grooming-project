package org.example.grooming.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "appointments")
public class AppointmentModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "appointment_id")
    private Integer appointmentId;

    @NotNull(message = "Клиент обязателен")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"password"})
    private UserModel user;

    @NotNull(message = "Собака обязательна")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "dog_id", nullable = false)
    private DogModel dog;

    @NotNull(message = "Грумер обязателен")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "groomer_id", nullable = false)
    private GroomerModel groomer;

    @NotNull(message = "Процедура обязательна")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "procedure_id", nullable = false)
    private ProcedureModel procedure;

    @NotNull(message = "Время начала не должно быть пустым")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Column(name = "start_datetime", nullable = false)
    private LocalDateTime startDatetime;

    @NotNull(message = "Время окончания не должно быть пустым")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Column(name = "end_datetime", nullable = false)
    private LocalDateTime endDatetime;

    @NotBlank(message = "Статус не должен быть пустым")
    @Size(max = 30, message = "Статус не длиннее 30 символов")
    @Column(name = "status", nullable = false, length = 30)
    private String status = "new";

    @NotNull(message = "Сумма не должна быть пустой")
    @DecimalMin(value = "0.01", message = "Сумма должна быть больше 0")
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Size(max = 500, message = "Комментарий не длиннее 500 символов")
    @Column(name = "customer_comment", length = 500)
    private String customerComment;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public AppointmentModel() {
    }

    public Integer getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Integer appointmentId) { this.appointmentId = appointmentId; }

    public UserModel getUser() { return user; }
    public void setUser(UserModel user) { this.user = user; }

    public DogModel getDog() { return dog; }
    public void setDog(DogModel dog) { this.dog = dog; }

    public GroomerModel getGroomer() { return groomer; }
    public void setGroomer(GroomerModel groomer) { this.groomer = groomer; }

    public ProcedureModel getProcedure() { return procedure; }
    public void setProcedure(ProcedureModel procedure) { this.procedure = procedure; }

    public LocalDateTime getStartDatetime() { return startDatetime; }
    public void setStartDatetime(LocalDateTime startDatetime) { this.startDatetime = startDatetime; }

    public LocalDateTime getEndDatetime() { return endDatetime; }
    public void setEndDatetime(LocalDateTime endDatetime) { this.endDatetime = endDatetime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public String getCustomerComment() { return customerComment; }
    public void setCustomerComment(String customerComment) { this.customerComment = customerComment; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

}
