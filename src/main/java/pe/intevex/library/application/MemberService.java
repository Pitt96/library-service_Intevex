package pe.intevex.library.application;

import org.springframework.stereotype.Service;
import pe.intevex.library.application.port.MemberRepository;
import pe.intevex.library.domain.Member;
import pe.intevex.library.domain.exception.MemberNotFoundException;

import java.util.List;

@Service
public class MemberService {
    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public List<Member> findAll(){
        return memberRepository.findAll();
    }

    public Member getById(String id){
        return memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));
    }
}
