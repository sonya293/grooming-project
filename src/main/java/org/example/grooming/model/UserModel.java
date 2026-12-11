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
@Table(name = "users")
public class UserModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "role_id", nullable = false)
    private Integer roleId;

    @NotBlank(message = "Логин не должен быть пустым")
    @Size(min = 3, max = 50, message = "Логин: от 3 до 50 символов")
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank(message = "Пароль не должен быть пустым")
    @Size(min = 4, max = 255, message = "Пароль: минимум 4 символа")
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @NotBlank(message = "Email не должен быть пустым")
    @Email(message = "Введите корректный email")
    @Size(max = 100, message = "Email не длиннее 100 символов")
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @NotBlank(message = "Телефон не должен быть пустым")
    @Pattern(regexp = "^[+0-9()\\- ]{5,20}$", message = "Телефон: от 5 до 20 символов (цифры, +, -, скобки)")
    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @NotBlank(message = "ФИО не должно быть пустым")
    @Size(max = 100, message = "ФИО не длиннее 100 символов")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // связанные записи (нужны, чтобы при удалении родителя удалялись дочерние)
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<AppointmentModel> appointments = new ArrayList<>();

    // связанные записи (нужны, чтобы при удалении родителя удалялись дочерние)
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<DogModel> dogs = new ArrayList<>();

    // связанные записи (нужны, чтобы при удалении родителя удалялись дочерние)
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<ReviewModel> reviews = new ArrayList<>();

    public UserModel() {
    }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getRoleId() { return roleId; }
    public void setRoleId(Integer roleId) { this.roleId = roleId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

}
