package pe.intevex.library.infrastructure.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.intevex.library.application.LoanService;
import pe.intevex.library.application.MemberService;
import pe.intevex.library.infrastructure.web.dto.LoanResponse;
import pe.intevex.library.infrastructure.web.dto.MemberResponse;

import java.util.List;

@RestController
@RequestMapping("/members")
public class MemberController {
    private final MemberService memberService;
    private final LoanService loanService;

    public MemberController(MemberService memberService, LoanService loanService) {
        this.memberService = memberService;
        this.loanService = loanService;
    }

    @GetMapping
    public List<MemberResponse> findAll() {
        return memberService.findAll().stream().map(MemberResponse::from).toList();
    }

    @GetMapping("/{id}")
    public MemberResponse findById(@PathVariable String id) {
        return MemberResponse.from(memberService.getById(id));
    }

    @GetMapping("/{id}/loans")
    public List<LoanResponse> loans(@PathVariable String id) {
        return loanService.findByMember(id).stream().map(LoanResponse::from).toList();
    }
}