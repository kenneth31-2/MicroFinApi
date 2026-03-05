package com.example.microFin.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@RequiredArgsConstructor
public enum Role {
    ADMIN(Set.of(Permission.values())),

    MANAGER(Set.of(
            Permission.CLIENT_READ, Permission.CLIENT_CREATE, Permission.CLIENT_UPDATE,
            Permission.ACCOUNT_READ, Permission.ACCOUNT_CREATE, Permission.ACCOUNT_UPDATE,
            Permission.ACCOUNT_DEPOSIT, Permission.ACCOUNT_WITHDRAW,
            Permission.LOAN_READ, Permission.LOAN_CREATE, Permission.LOAN_UPDATE,
            Permission.LOAN_APPROVE, Permission.LOAN_REJECT, Permission.LOAN_DISBURSE,
            Permission.REPAYMENT_READ, Permission.REPAYMENT_CREATE,
            Permission.REPORT_READ, Permission.REPORT_EXPORT,
            Permission.USER_READ
    )),

    LOAN_OFFICER(Set.of(
            Permission.CLIENT_READ, Permission.CLIENT_CREATE, Permission.CLIENT_UPDATE,
            Permission.ACCOUNT_READ,
            Permission.LOAN_READ, Permission.LOAN_CREATE, Permission.LOAN_UPDATE,
            Permission.REPAYMENT_READ, Permission.REPAYMENT_CREATE,
            Permission.REPORT_READ
    )),

    CASHIER(Set.of(
            Permission.CLIENT_READ,
            Permission.ACCOUNT_READ, Permission.ACCOUNT_DEPOSIT, Permission.ACCOUNT_WITHDRAW,
            Permission.LOAN_READ,
            Permission.REPAYMENT_READ, Permission.REPAYMENT_CREATE,
            Permission.REPORT_READ
    )),

    ACCOUNTANT(Set.of(
            Permission.CLIENT_READ,
            Permission.ACCOUNT_READ,
            Permission.LOAN_READ,
            Permission.REPAYMENT_READ,
            Permission.REPORT_READ, Permission.REPORT_EXPORT
    ));

    private final Set<Permission> permissions;

    public List<SimpleGrantedAuthority> getAuthorities() {
        return Stream.concat(
                permissions.stream().map(p -> new SimpleGrantedAuthority(p.name())),
                Stream.of(new SimpleGrantedAuthority("ROLE_" + name()))
        ).collect(Collectors.toList());
    }
}
