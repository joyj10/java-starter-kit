package com.example.starterkit.sample;

import com.example.starterkit.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 스타터킷 동작 확인용 엔티티. 새 프로젝트에서는 sample 패키지째 삭제한다.
 * 기본 생성자를 protected로 막아 JPA 외의 무분별한 생성을 방지한다.
 */
@Getter
@Entity
@Table(name = "sample")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Sample extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    public Sample(String name, BigDecimal amount) {
        this.name = name;
        this.amount = normalize(amount);
    }

    public void update(String name, BigDecimal amount) {
        this.name = name;
        this.amount = normalize(amount);
    }

    /**
     * 컬럼 scale(2)에 맞춰 진입 시점에 고정한다.
     * 안 맞추면 방금 생성한 응답은 1000.5, DB에서 다시 읽은 응답은 1000.50으로 달라진다.
     */
    private static BigDecimal normalize(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
