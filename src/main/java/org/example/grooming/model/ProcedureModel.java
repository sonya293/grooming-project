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
@Table(name = "procedures")
public class ProcedureModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "procedure_id")
    private Integer procedureId;

    @NotBlank(message = "Название процедуры не должно быть пустым")
    @Size(max = 100, message = "Название не длиннее 100 символов")
    @Column(name = "procedure_name", nullable = false, length = 100)
    private String procedureName;

    @NotBlank(message = "Категория не должна быть пустой")
    @Size(max = 50, message = "Категория не длиннее 50 символов")
    @Column(name = "category", nullable = false, length = 50)
    private String category;

    @Size(max = 1000, message = "Описание не длиннее 1000 символов")
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Цена не должна быть пустой")
    @DecimalMin(value = "0.01", message = "Цена должна быть больше 0")
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @NotNull(message = "Длительность не должна быть пустой")
    @Min(value = 15, message = "Минимум 15 минут")
    @Max(value = 480, message = "Максимум 480 минут")
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    // связанные записи (нужны, чтобы при удалении родителя удалялись дочерние)
    @OneToMany(mappedBy = "procedure", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<AppointmentModel> appointments = new ArrayList<>();

    public ProcedureModel() {
    }

    public Integer getProcedureId() { return procedureId; }
    public void setProcedureId(Integer procedureId) { this.procedureId = procedureId; }

    public String getProcedureName() { return procedureName; }
    public void setProcedureName(String procedureName) { this.procedureName = procedureName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

}
