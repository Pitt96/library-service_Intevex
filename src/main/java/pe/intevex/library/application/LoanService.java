package pe.intevex.library.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.intevex.library.application.port.BookRepository;
import pe.intevex.library.application.port.LoanRepository;
import pe.intevex.library.application.port.MemberRepository;
import pe.intevex.library.domain.Book;
import pe.intevex.library.domain.Loan;
import pe.intevex.library.domain.LoanStatus;
import pe.intevex.library.domain.Member;
import pe.intevex.library.domain.exception.BookNotFoundException;
import pe.intevex.library.domain.exception.LoanLimitExceededException;
import pe.intevex.library.domain.exception.LoanNotFoundException;
import pe.intevex.library.domain.exception.MemberNotFoundException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class LoanService {
    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    private final BookRepository bookRepository;
    private final Clock clock;
    private final BigDecimal finePerDay;

    public LoanService(LoanRepository loanRepository,
                       MemberRepository memberRepository,
                       BookRepository bookRepository,
                       Clock clock,
                       @Value("${library.fine-per-day}") BigDecimal finePerDay) {

        this.loanRepository = loanRepository;
        this.memberRepository = memberRepository;
        this.bookRepository = bookRepository;
        this.clock = clock;
        this.finePerDay = finePerDay;
    }

    public Loan create(String memberId, String isbn) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
        long activeLoans = loanRepository.findAll().stream()
                .filter(loan -> loan.getMember().id().equals(memberId))
                .filter(loan -> loan.getStatus() == LoanStatus.ACTIVE)
                .count();
        if (activeLoans >= member.type().getMaxLoans()) {
            throw new LoanLimitExceededException(member);
        }
        Loan loan = new Loan(member, book, LocalDate.now(clock));
        loanRepository.save(loan);
        bookRepository.save(book);
        return loan;
    }

    public Loan getById(String id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException(id));

    }

    public Loan returnLoan(String id) {
        Loan loan = getById(id);
        loan.returnBook(LocalDate.now(clock), finePerDay);
        loanRepository.save(loan);
        bookRepository.save(loan.getBook());
        return loan;
    }

    public List<Loan> findByMember(String memberId) {
        memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        return loanRepository.findAll().stream()
                .filter(loan -> loan.getMember().id().equals(memberId))
                .sorted(Comparator.comparing(Loan::getLoanDate))
                .toList();
    }

}
