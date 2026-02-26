package ceb.model;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class WishlistItemRepository {

    @Autowired
    private JdbcTemplate jdbc;

    public List<WishlistItem> findByMemberId(String memberId) {
        String sql = """
            SELECT w.WishlistItemId, w.ArticleId, w.CreatedDate,
                   a.Title, a.Price, a.ImageUrl, a.Unit
            FROM WishlistItem w
            JOIN Article a ON w.ArticleId = a.ArticleId
            WHERE w.MemberId = ?
            ORDER BY w.CreatedDate DESC
            """;
        return jdbc.query(sql, (rs, rowNum) -> {
            WishlistItem wi = new WishlistItem();
            wi.setWishlistItemId(rs.getInt("WishlistItemId"));
            wi.setArticleId(rs.getInt("ArticleId"));
            wi.setCreatedDate(rs.getTimestamp("CreatedDate").toLocalDateTime());

            Article a = new Article();
            a.setArticleId(rs.getInt("ArticleId"));
            a.setTitle(rs.getString("Title"));
            a.setPrice(rs.getBigDecimal("Price"));
            a.setImageUrl(rs.getString("ImageUrl"));
            a.setUnit(rs.getString("Unit"));

            wi.setArticle(a);
            wi.setMemberId(memberId);
            return wi;
        }, memberId);
    }

    @Transactional
    public void add(String memberId, int articleId) {
        // tránh duplicate nhờ unique constraint; thử update trước hoặc insert nếu chưa có
        String exists = "SELECT COUNT(1) FROM WishlistItem WHERE MemberId = ? AND ArticleId = ?";
        Integer c = jdbc.queryForObject(exists, Integer.class, memberId, articleId);
        if (c == null || c == 0) {
            jdbc.update("INSERT INTO WishlistItem(MemberId, ArticleId) VALUES(?, ?)", memberId, articleId);
        }
    }

    public void delete(int wishlistItemId) {
        jdbc.update("DELETE FROM WishlistItem WHERE WishlistItemId = ?", wishlistItemId);
    }

    public void clear(String memberId) {
        jdbc.update("DELETE FROM WishlistItem WHERE MemberId = ?", memberId);
    }

    public int count(String memberId) {
        Integer total = jdbc.queryForObject("SELECT COUNT(1) FROM WishlistItem WHERE MemberId = ?", Integer.class, memberId);
        return (total == null) ? 0 : total;
    }
}
