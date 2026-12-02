package com.example.perevalovivantema17;

import java.io.Serializable;

public class LibraryRecord implements Serializable {
    private long id;
    private String bookTitle;
    private String bookAuthor;
    private String genre;
    private String readerName;
    private String ticketNumber;
    private String issueType;      // На дом / В читальный зал
    private String options;        // С залогом, Ветхий экземпляр и т.д.
    private int loanDays;          // Срок выдачи (дней)
    private String issueDate;      // Дата выдачи ДД.ММ.ГГГГ
    private boolean isReturned;    // Статус возврата

    public LibraryRecord() {
    }

    public LibraryRecord(long id, String bookTitle, String bookAuthor, String genre,
                         String readerName, String ticketNumber, String issueType,
                         String options, int loanDays, String issueDate, boolean isReturned) {
        this.id = id;
        this.bookTitle = bookTitle;
        this.bookAuthor = bookAuthor;
        this.genre = genre;
        this.readerName = readerName;
        this.ticketNumber = ticketNumber;
        this.issueType = issueType;
        this.options = options;
        this.loanDays = loanDays;
        this.issueDate = issueDate;
        this.isReturned = isReturned;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getBookAuthor() {
        return bookAuthor;
    }

    public void setBookAuthor(String bookAuthor) {
        this.bookAuthor = bookAuthor;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getReaderName() {
        return readerName;
    }

    public void setReaderName(String readerName) {
        this.readerName = readerName;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public String getIssueType() {
        return issueType;
    }

    public void setIssueType(String issueType) {
        this.issueType = issueType;
    }

    public String getOptions() {
        return options;
    }

    public void setOptions(String options) {
        this.options = options;
    }

    public int getLoanDays() {
        return loanDays;
    }

    public void setLoanDays(int loanDays) {
        this.loanDays = loanDays;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(String issueDate) {
        this.issueDate = issueDate;
    }

    public boolean isReturned() {
        return isReturned;
    }

    public void setReturned(boolean returned) {
        isReturned = returned;
    }

    @Override
    public String toString() {
        String status = isReturned ? "[Возвращена]" : "[На руках: " + loanDays + " дн.]";
        return "«" + bookTitle + "» — " + bookAuthor + " (" + genre + ")\n" +
                "Читатель: " + readerName + " (билет №" + ticketNumber + ")\n" +
                "Дата: " + issueDate + " | " + issueType + " | " + status;
    }
}
