package com.example.search.domain.school.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "schools")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_code", unique = true, nullable = false, length = 20)
    private String schoolCode;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String chosung;

    @Column(nullable = false, length = 30)
    private String kind;

    @Column(nullable = false, length = 255)
    private String address;

    @Builder
    public School(String schoolCode, String name, String chosung, String kind, String address){
        this.schoolCode = schoolCode;
        this.name = name;
        this.chosung = chosung;
        this.kind = kind;
        this.address = address;
    }
}
