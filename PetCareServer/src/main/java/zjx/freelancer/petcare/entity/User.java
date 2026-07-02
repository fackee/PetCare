package zjx.freelancer.petcare.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

/**
 * 用户实体类
 * 存储用户基本信息和苹果登录信息
 */
@Entity
@Table(name = "users")
@DynamicUpdate
@DynamicInsert
public class User extends PanacheEntity {
    
    @NotBlank(message = "苹果用户ID不能为空")
    @Column(name = "user_identity", unique = true, nullable = false)
    public String userIdentity;
    
    @Email(message = "邮箱格式不正确")
    @Column(name = "email")
    public String email;
    
    @Column(name = "full_name")
    public String fullName;
    
    @Column(name = "first_name")
    public String firstName;
    
    @Column(name = "last_name")
    public String lastName;
    
    @Column(name = "is_deleted")
    public Boolean isDeleted;
    
    @Column(name = "gmt_create")
    public LocalDateTime gmtCreate;
    
    @Column(name = "gmt_modified")
    public LocalDateTime gmtModified;
    
    // 根据苹果用户ID查找用户
    public static User findByUserIdentity(String userIdentity) {
        return find("userIdentity = ?1 and isDeleted = false", userIdentity).firstResult();
    }
}
