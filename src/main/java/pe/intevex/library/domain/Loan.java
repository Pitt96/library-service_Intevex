package pe.intevex.library.domain;

import pe.intevex.library.domain.exception.InvalidLoanStateException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

public class Loan {
    private final String id;
    private final Member member;
    private final Book book;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LoanStatus status;
    private LocalDate returnDate;
    private BigDecimal fine;

    public Loan(Member member, Book book, LocalDate loanDate) {
        this.member = Objects.requireNonNull(member, "El socio es obligatorio");
        this.book = Objects.requireNonNull(book, "El libro es obligatorio");
        this.loanDate = Objects.requireNonNull(loanDate, "La fecha es obligatoria");
        book.lendCopy(); // si no hay copias, aquí se corta
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.dueDate = loanDate.plusDays(member.type().getLoanDays());
        this.status = LoanStatus.ACTIVE;
        this.fine = BigDecimal.ZERO.setScale(2);
    }

    public void returnBook(LocalDate today, BigDecimal finePerDay) {
        if (!status.canTransitionTo(LoanStatus.RETURNED)) {
            throw new InvalidLoanStateException("El préstamo " + id + " ya fue devuelto");
        }
        long daysLate = Math.max(0, ChronoUnit.DAYS.between(dueDate, today));
        this.fine = finePerDay.multiply(BigDecimal.valueOf(daysLate)).setScale(2,
                RoundingMode.HALF_UP);
        this.returnDate = today;
        this.status = LoanStatus.RETURNED;
        book.receiveCopy();
    }

    public boolean isOverdue(LocalDate today){
        return status == LoanStatus.ACTIVE && today.isAfter(dueDate);
    }

    public String getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public Book getBook() {
        return book;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public BigDecimal getFine() {
        return fine;
    }
}
