package ceb.model;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class CategoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public CategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Category> mapper = (rs, rowNum) -> {
        Category c = new Category();
        c.setCategoryId(rs.getShort("CategoryId"));
        c.setCategoryName(rs.getString("CategoryName"));
        c.setDescription(rs.getString("Description"));
        return c;
    };

    public List<Category> findAll() {
        return jdbcTemplate.query("SELECT * FROM Category", mapper);
    }

    public Category findById(int id) {
        return jdbcTemplate.queryForObject("SELECT * FROM Category WHERE CategoryId = ?", mapper, id);
    }

    public void save(Category category) {
        jdbcTemplate.update("INSERT INTO Category (CategoryName, Description) VALUES (?, ?)",
                category.getCategoryName(), category.getDescription());
    }

    public void update(int id, Category category) {
        jdbcTemplate.update("UPDATE Category SET CategoryName = ?, Description = ? WHERE CategoryId = ?",
                category.getCategoryName(), category.getDescription(), id);
    }

    public void delete(int id) {
        jdbcTemplate.update("DELETE FROM Category WHERE CategoryId = ?", id);
    }
}