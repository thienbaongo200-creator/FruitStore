package ceb.service;

import ceb.model.Member;
import ceb.model.MemberRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final MemberRepository memberRepository;

    public CustomUserDetailsService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng với email: " + email));

        // Password đang lưu VARBINARY (HASHBYTES). Bạn đang Base64 để chuyển thành chuỗi.
        // Đảm bảo Sha512PasswordEncoder biết cách decode Base64 và so khớp hash.
        String encodedPassword = java.util.Base64.getEncoder().encodeToString(member.getPassword());

        return org.springframework.security.core.userdetails.User
                .withUsername(member.getEmail())
                .password(encodedPassword)
                .authorities(Collections.singletonList(new SimpleGrantedAuthority(member.getRole()))) // <-- "Admin"
                .build();
    }
}
