package com.kutuphane.model.circulation;

import java.time.LocalDateTime;
import java.time.LocalDate;

/** WAITING sırasında copyId ve readyDate boş kalabilir. */
public class Reservation {
    private int id;
    private int bookId;
    private int memberId;
    private Integer copyId;
    private LocalDateTime requestDate;
    private LocalDate readyDate;
    private ReservationStatus status;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public Integer getCopyId() { return copyId; }
    public void setCopyId(Integer copyId) { this.copyId = copyId; }

    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }

    public LocalDate getReadyDate() { return readyDate; }
    public void setReadyDate(LocalDate readyDate) { this.readyDate = readyDate; }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
}
