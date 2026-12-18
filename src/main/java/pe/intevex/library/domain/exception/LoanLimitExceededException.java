package pe.intevex.library.domain.exception;

import pe.intevex.library.domain.Member;

public class LoanLimitExceededException extends RuntimeException {
    private final int maxLoans;
    public LoanLimitExceededException(Member member) {
        super(member.fullName() + " ya tiene "+member.type().getMaxLoans()
        + " prestamos activos, el maximo para "+member.type());
        this.maxLoans = member.type().getMaxLoans();
    }

    public int getMaxLoans(){
        return maxLoans;
    }
}
