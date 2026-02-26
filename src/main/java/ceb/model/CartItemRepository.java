package ceb.model;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;

@Repository
public class CartItemRepository {

    @Autowired
    private JdbcTemplate jdbc;

    public List<CartItem> findByMemberId(String memberId) {
        String sql = """
            SELECT ci.CartItemId, ci.ArticleId, ci.Quantity, ci.CreatedDate,
                   a.Title, a.Price, a.ImageUrl, a.Unit
            FROM CartItem ci
            JOIN Article a ON ci.ArticleId = a.ArticleId
            WHERE ci.MemberId = ?
            ORDER BY ci.CreatedDate DESC
            """;

        return jdbc.query(sql, (rs, rowNum) -> {
            CartItem item = new CartItem();
            item.setCartItemId(rs.getInt("CartItemId"));
            item.setMemberId(memberId);

            int aid = rs.getInt("ArticleId");
            item.setArticleId(aid);
            item.setQuantity(rs.getInt("Quantity"));

            Timestamp ts = rs.getTimestamp("CreatedDate");
            if (ts != null) item.setCreatedDate(ts.toLocalDateTime());

            Article article = new Article();
            article.setArticleId(aid);                     // nếu Article dùng setId(...), đổi cho phù hợp
            article.setTitle(rs.getString("Title"));
            article.setPrice(rs.getBigDecimal("Price"));
            article.setImageUrl(rs.getString("ImageUrl"));
            article.setUnit(rs.getString("Unit"));

            item.setArticle(article);
            return item;
        }, memberId);
    }

    @Transactional
    public void addOrUpdate(String memberId, int articleId, int quantity) {
        String findSql = "SELECT CartItemId FROM CartItem WHERE MemberId = ? AND ArticleId = ?";
        List<Integer> ids = jdbc.query(findSql, (rs, rowNum) -> rs.getInt(1), memberId, articleId);

        if (ids.isEmpty()) {
            jdbc.update("INSERT INTO CartItem(MemberId, ArticleId, Quantity) VALUES(?,?,?)",
                        memberId, articleId, quantity);
        } else {
            jdbc.update("UPDATE CartItem SET Quantity = Quantity + ? WHERE CartItemId = ?",
                        quantity, ids.get(0));
        }
    }

    public void delete(int cartItemId) {
        jdbc.update("DELETE FROM CartItem WHERE CartItemId = ?", cartItemId);
    }

    public void clear(String memberId) {
        jdbc.update("DELETE FROM CartItem WHERE MemberId = ?", memberId);
    }

    public int count(String memberId) {
        Integer total = jdbc.queryForObject(
            "SELECT SUM(Quantity) FROM CartItem WHERE MemberId = ?",
            Integer.class,
            memberId
        );
        return (total == null) ? 0 : total;
    }
}
