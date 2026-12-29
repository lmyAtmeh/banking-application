package com.bankapp.springbank.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "banks")
@Getter
@Setter
@NoArgsConstructor
public class Bank {

    // TODO: add a total balance , and add transfer feature between banks
    /*
    // TODO: try to find a case and add it , where you need @Trancaction

    try {
     createBank
     createBalance
     persist
     } catch (error) {
        rollBack
     }
        Create Bank
        Create Balance

        Bank1
        Balance (failure)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // 1, 2, 3 // TODO: why do I need a database 1, 2, 3 ....

    @Column(nullable = false)
    private String name;

    @Column(name = "bank_code", nullable = false, unique = true)
    private String bankCode;


    public Bank(String name, String bankCode) {
        this.name = name;
        this.bankCode = bankCode;
    }

}