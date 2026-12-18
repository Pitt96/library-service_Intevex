package pe.intevex.library.domain;

import org.junit.jupiter.api.Test;
import pe.intevex.library.domain.exception.InvalidLoanStateException;
import pe.intevex.library.domain.exception.NoCopiesAvailableException;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanTest {
    private final Member ana = new Member("M-1", "Ana Torres", MemberType.STUDENT);
    private final LocalDate firstOfDecember = LocalDate.of(2026, 12, 1);

    @Test
    void unEstudianteTiene14Dias() {
        Book book = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 3);
        Loan loan = new Loan(ana, book, firstOfDecember);
        assertThat(loan.getDueDate()).isEqualTo(LocalDate.of(2026, 12, 15));
        assertThat(book.availableCopies()).isEqualTo(2);
    }

    @Test
    void cobraMultaPorCadaDiaDeRetraso() {
        Book book = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 3);
        Loan loan = new Loan(ana, book, firstOfDecember);
        loan.returnBook(LocalDate.of(2026, 12, 18), new BigDecimal("1.50")); // 3 días tarde
        assertThat(loan.getFine()).isEqualByComparingTo("4.50");
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(book.availableCopies()).isEqualTo(3);
    }
    @Test
    void noCobraMultaSiDevuelveATiempo() {
        Book book = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 3);
        Loan loan = new Loan(ana, book, firstOfDecember);
        loan.returnBook(LocalDate.of(2026, 12, 10), new BigDecimal("1.50"));
        assertThat(loan.getFine()).isEqualByComparingTo("0.00");
    }
    @Test
    void noSePuedeDevolverDosVeces() {
        Book book = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 3);
        Loan loan = new Loan(ana, book, firstOfDecember);
        loan.returnBook(firstOfDecember, new BigDecimal("1.50"));
        assertThatThrownBy(() -> loan.returnBook(firstOfDecember, new BigDecimal("1.50")))
                .isInstanceOf(InvalidLoanStateException.class);

    }
    @Test
    void noPrestaSiNoQuedanCopias() {
        Book book = new Book("978-1617294945", "Spring in Action", "Craig Walls", 1);
        new Loan(ana, book, firstOfDecember);
        assertThatThrownBy(() -> new Loan(ana, book, firstOfDecember))
                .isInstanceOf(NoCopiesAvailableException.class);

    }
    @Test
    void estaVencidoSiPasoLaFechaLimite() {
        Book book = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 3);
        Loan loan = new Loan(ana, book, firstOfDecember);
        assertThat(loan.isOverdue(LocalDate.of(2026, 12, 15))).isFalse();
        assertThat(loan.isOverdue(LocalDate.of(2026, 12, 16))).isTrue();
    }
}