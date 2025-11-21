package org.example.atm.service;

import org.example.atm.model.Account;

public interface OtpService {
    String sendOtp(Account account);
}
