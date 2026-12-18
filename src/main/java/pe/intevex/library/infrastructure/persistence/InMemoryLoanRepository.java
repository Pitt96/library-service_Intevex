package pe.intevex.library.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import pe.intevex.library.application.port.LoanRepository;
import pe.intevex.library.domain.Loan;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryLoanRepository implements LoanRepository {
    private final Map<String, Loan> loans = new ConcurrentHashMap<>();

    @Override
    public void save(Loan loan) {
        loans.put(loan.getId(), loan);
    }

    @Override
    public Optional<Loan> findById(String id) {
        return Optional.ofNullable(loans.get(id));
    }

    @Override
    public List<Loan> findAll() {
        return List.copyOf(loans.values());
    }
}
