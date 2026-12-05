package com.spendwise.category.entity;

import java.util.Objects;
import java.util.UUID;

import com.spendwise.common.entity.AuditableEntity;
import com.spendwise.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.Check;

@Entity
@Table(
        name = "categories",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_categories_user_name", columnNames = {"user_id", "name"}),
            @UniqueConstraint(name = "uk_categories_id_user", columnNames = {"id", "user_id"})
        })
@Check(constraints = "char_length(color) = 7 AND substring(color, 1, 1) = '#'")
public class Category extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_categories_user"))
    private User user;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Size(min = 1, max = 80)
    @Column(nullable = false, length = 80)
    private String name;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$")
    @Column(nullable = false, length = 7)
    private String color = "#7355ED";

    @Size(max = 40)
    @Column(length = 40)
    private String icon;

    protected Category() {
    }

    public Category(User user, String name) {
        this.user = Objects.requireNonNull(user, "user");
        this.userId = Objects.requireNonNull(user.getId(), "user must be persisted first");
        this.name = Objects.requireNonNull(name, "name").trim();
    }

    public User getUser() {
        return user;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getColor() {
        return color;
    }

    public String getIcon() {
        return icon;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "name").trim();
    }

    public void setColor(String color) {
        this.color = Objects.requireNonNull(color, "color");
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}
