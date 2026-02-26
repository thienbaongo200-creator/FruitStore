package ceb.model;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class MemberRepository {

    private final JdbcTemplate jdbcTemplate;

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private RowMapper<Member> mapper = new RowMapper<Member>() {
        @Override
        public Member mapRow(ResultSet rs, int rowNum) throws SQLException {
            Member m = new Member();
            m.setMemberId(rs.getString("MemberId"));
            m.setEmail(rs.getString("Email"));
            m.setPassword(rs.getBytes("Password")); 
            m.setRole(rs.getString("Role"));
            return m;
        }
    };

    public List<Member> findAll() {
        return jdbcTemplate.query("SELECT * FROM Member", mapper);
    }

    public Optional<Member> findByEmail(String email) {
        List<Member> members = jdbcTemplate.query("SELECT * FROM Member WHERE Email=?", mapper, email);
        return members.stream().findFirst();
    }
    // ✅ Thêm phương thức lưu Member mới
    public void save(Member member) {
        jdbcTemplate.update(
                "INSERT INTO Member (MemberId, Email, Password, Role) VALUES (?, ?, ?, ?)",
                member.getMemberId(),
                member.getEmail(),
                member.getPassword(),
                member.getRole()
        );
    }
    
    // Kiểm tra MemberId có tồn tại trong DB chưa
    public boolean existsById(String memberId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM Member WHERE MemberId = ?", Integer.class, memberId);
        return count != null && count > 0;
    }

}
