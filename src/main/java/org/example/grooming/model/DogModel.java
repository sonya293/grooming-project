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
@Table(name = "dogs")
public class DogModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dog_id")
    private Integer dogId;

    @NotNull(message = "Владелец обязателен")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"password"})
    private UserModel owner;

    @NotBlank(message = "Кличка не должна быть пустой")
    @Size(max = 50, message = "Кличка не длиннее 50 символов")
    @Column(name = "dog_name", nullable = false, length = 50)
    private String dogName;

    @NotBlank(message = "Порода не должна быть пустой")
    @Size(max = 50, message = "Порода не длиннее 50 символов")
    @Column(name = "breed", nullable = false, length = 50)
    private String breed;

    @NotNull(message = "Вес не должен быть пустым")
    @DecimalMin(value = "0.5", message = "Вес должен быть не меньше 0.5 кг")
    @DecimalMax(value = "120", message = "Вес должен быть не больше 120 кг")
    @Column(name = "weight", nullable = false, precision = 5, scale = 2)
    private BigDecimal weight;

    @NotNull(message = "Возраст не должен быть пустым")
    @Min(value = 0, message = "Возраст не может быть отрицательным")
    @Max(value = 30, message = "Возраст указан некорректно")
    @Column(name = "age", nullable = false)
    private Integer age;

    @Size(max = 500, message = "Заметки не длиннее 500 символов")
    @Column(name = "notes", length = 500)
    private String notes;

    // связанные записи (нужны, чтобы при удалении родителя удалялись дочерние)
    @OneToMany(mappedBy = "dog", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<AppointmentModel> appointments = new ArrayList<>();

    public DogModel() {
    }

    public Integer getDogId() { return dogId; }
    public void setDogId(Integer dogId) { this.dogId = dogId; }

    public UserModel getOwner() { return owner; }
    public void setOwner(UserModel owner) { this.owner = owner; }

    public String getDogName() { return dogName; }
    public void setDogName(String dogName) { this.dogName = dogName; }

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }

    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

}
