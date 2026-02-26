package ceb.model;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

@Repository
public class ArticleRepository {

    private final JdbcTemplate jdbcTemplate;

    public ArticleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Article> mapper = (rs, rowNum) -> {
        Article a = new Article();
        a.setArticleId(rs.getInt("ArticleId"));
        a.setCategoryId(rs.getShort("CategoryId"));
        a.setTitle(rs.getString("Title"));
        a.setSlug(rs.getString("Slug"));
        a.setDescription(rs.getString("Description"));
        a.setContent(rs.getString("Content"));
        a.setPrice(rs.getBigDecimal("Price"));
        a.setUnit(rs.getString("Unit"));
        a.setImageUrl(rs.getString("ImageUrl"));
        a.setStockQuantity(rs.getInt("StockQuantity"));
        a.setCreatedDate(rs.getTimestamp("CreatedDate"));
        return a;
    };

    public List<Article> findAll() {
        return jdbcTemplate.query("SELECT * FROM Article ORDER BY CreatedDate DESC", mapper);
    }

    public Article findById(int id) {
        try {
            return jdbcTemplate.queryForObject("SELECT * FROM Article WHERE ArticleId = ?", mapper, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Article> findByCategoryId(short categoryId) {
        return jdbcTemplate.query("SELECT * FROM Article WHERE CategoryId = ?", mapper, categoryId);
    }

    public List<Article> getArticleRelation(short categoryId, int articleId) {
        return jdbcTemplate.query("SELECT * FROM Article WHERE CategoryId = ? AND ArticleId <> ?", mapper, categoryId, articleId);
    }

    public List<Article> searchArticles(String keyword) {
        String sql = "SELECT * FROM Article WHERE Title LIKE ?";
        String like = "%" + keyword + "%";
        return jdbcTemplate.query(sql, mapper, like);
    }

    public List<Article> findByIds(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));
        String sql = "SELECT * FROM Article WHERE ArticleId IN (" + placeholders + ")";
        return jdbcTemplate.query(sql, mapper, ids.toArray());
    }

    public void save(Article article) {
        jdbcTemplate.update("""
            INSERT INTO Article (CategoryId, Title, Slug, Description, Content, Price, Unit, ImageUrl, StockQuantity, CreatedDate)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE())
        """,
            article.getCategoryId(),
            article.getTitle(),
            article.getSlug(),
            article.getDescription(),
            article.getContent(),
            article.getPrice(),
            article.getUnit(),
            article.getImageUrl(),
            article.getStockQuantity()
        );
    }

    public void update(int id, Article article) {
        jdbcTemplate.update("""
            UPDATE Article SET CategoryId = ?, Title = ?, Slug = ?, Description = ?, Content = ?, Price = ?, Unit = ?, ImageUrl = ?, StockQuantity = ?
            WHERE ArticleId = ?
        """,
            article.getCategoryId(),
            article.getTitle(),
            article.getSlug(),
            article.getDescription(),
            article.getContent(),
            article.getPrice(),
            article.getUnit(),
            article.getImageUrl(),
            article.getStockQuantity(),
            id
        );
    }

    public void delete(int id) {
        jdbcTemplate.update("DELETE FROM Article WHERE ArticleId = ?", id);
    }
}