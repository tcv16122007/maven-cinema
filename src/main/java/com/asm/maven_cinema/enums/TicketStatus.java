package com.asm.maven_cinema.enums;

public enum TicketStatus {
    PENDING("Chờ thanh toán"),
    PAID("Đã thanh toán"),
    CHECKED_IN("Đã vào rạp"),
    CANCELLED("Chờ hoàn tiền"),
    REFUNDED("Đã hoàn tiền"),
    EXPIRED("Vé hết hạn");

    private final String display;
    TicketStatus(String display) { this.display = display; }
    public String getDisplay() { return display; }
}