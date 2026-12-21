package com.intrip.expense.entity;

import com.intrip.common.entity.BaseEntity;
import com.intrip.trip.entity.Trip;
import com.intrip.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "expenses")
public class Expense extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paid_by_id", nullable = false)
    private User paidBy;

    @Column(name = "title",length = 100)
    private String title;

    @Column(name = "description",length = 100)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "expense_category",nullable = false, length = 30)
    private ExpenseCategory expenseCategory;

    @Column(nullable = false,precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "expense_date", nullable = false)
    private LocalDateTime expenseDate;
}
