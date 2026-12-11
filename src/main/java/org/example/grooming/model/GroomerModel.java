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
@Table(name = "groomers")
public class GroomerModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "groomer_id")
    private Integer groomerId;

    @NotBlank(message = "ФИО не должно быть пустым")
    @Size(max = 100, message = "ФИО не длиннее 100 символов")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @NotNull(message = "Стаж не должен быть пустым")
    @Min(value = 0, message = "Стаж не может быть отрицательным")
    @Max(value = 60, message = "Стаж указан некорректно")
    @Column(name = "experience_years", nullable = false)
    private Integer experienceYears;

    @NotBlank(message = "Телефон не должен быть пустым")
    @Size(max = 20, message = "Телефон не длиннее 20 символов")
    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Size(max = 1000, message = "Описание не длиннее 1000 символов")
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // связанные записи (нужны, чтобы при удалении родителя удалялись дочерние)
    @OneToMany(mappedBy = "groomer", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<AppointmentModel> appointments = new ArrayList<>();

    public GroomerModel() {
    }

    public Integer getGroomerId() { return groomerId; }
    public void setGroomerId(Integer groomerId) { this.groomerId = groomerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

}
