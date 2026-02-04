package com.example.JURA.dto; // 패키지명이 JURA 대문자인지 확인하세요!

public class LoginRequest {
    private String loginId;
    private String password;

    public String getLoginId() { return loginId; }
    public void setLoginId(String loginId) { this.loginId = loginId; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}