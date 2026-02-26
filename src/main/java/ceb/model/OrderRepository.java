package ceb.model;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.List;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbcTemplate;
    private final CartItemRepository cartItemRepository;

    public OrderRepository(JdbcTemplate jdbcTemplate, CartItemRepository cartItemRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.cartItemRepository = cartItemRepository;
    }

    // Mapper cho bảng Order
    private final RowMapper<Order> mapper = new RowMapper<Order>() {
        @Override
        public Order mapRow(ResultSet rs, int rowNum) throws SQLException {
            Order o = new Order();
            o.setOrderId(rs.getInt("OrderId"));
            o.setMemberId(rs.getString("MemberId"));
            // dùng Timestamp -> Date, hiển thị đúng giờ hệ thống
            o.setOrderDate(rs.getTimestamp("OrderDate"));
            o.setTotalAmount(rs.getBigDecimal("TotalAmount"));
            o.setStatus(rs.getString("Status"));
            return o;
        }
    };

    // Lấy tất cả đơn hàng
    public List<Order> findAll() {
        return jdbcTemplate.query("SELECT * FROM [Order] ORDER BY OrderDate DESC", mapper);
    }

    // Lấy đơn hàng theo ID
    public Order findById(int id) {
        return jdbcTemplate.queryForObject("SELECT * FROM [Order] WHERE OrderId=?", mapper, id);
    }

    // Lấy đơn hàng mới nhất của một member
    public Order findLatestByMemberId(String memberId) {
        return jdbcTemplate.queryForObject(
            "SELECT TOP 1 * FROM [Order] WHERE MemberId=? ORDER BY OrderDate DESC",
            mapper, memberId
        );
    }

    // Lấy tất cả đơn hàng của một member
    public List<Order> findByMemberId(String memberId) {
        return jdbcTemplate.query(
            "SELECT * FROM [Order] WHERE MemberId=? ORDER BY OrderDate DESC",
            mapper, memberId
        );
    }

    // Lấy chi tiết đơn hàng theo OrderId
    public List<OrderDetail> findDetailsByOrderId(int orderId) {
        String sql = "SELECT od.OrderDetailId, od.OrderId, od.ArticleId, od.Quantity, od.UnitPrice, " +
                     "a.Title, a.ImageUrl " +
                     "FROM OrderDetail od " +
                     "JOIN Article a ON od.ArticleId = a.ArticleId " +
                     "WHERE od.OrderId=?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            OrderDetail d = new OrderDetail();
            d.setOrderDetailId(rs.getInt("OrderDetailId"));
            d.setOrderId(rs.getInt("OrderId"));
            d.setArticleId(rs.getInt("ArticleId"));
            d.setQuantity(rs.getInt("Quantity"));
            d.setUnitPrice(rs.getBigDecimal("UnitPrice"));
            d.setTitle(rs.getString("Title"));
            d.setImageUrl(rs.getString("ImageUrl"));
            return d;
        }, orderId);
    }

    /**
     * Thanh toán: tạo order, chèn order details, xóa cart.
     * Ghi chú: dùng transaction để đảm bảo atomic.
     */
    @Transactional
    public void checkout(String memberId) {
        List<CartItem> items = cartItemRepository.findByMemberId(memberId);
        if (items == null || items.isEmpty()) return;

        BigDecimal total = items.stream()
                .filter(i -> i.getArticle() != null && i.getArticle().getPrice() != null)
                .map(i -> i.getArticle().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Insert order và trả về OrderId ngay (dùng GETDATE để lưu giờ hệ thống)
        String insertOrderSql = "INSERT INTO [Order](MemberId, TotalAmount, OrderDate, Status) " +
                                "OUTPUT INSERTED.OrderId VALUES(?, ?, GETDATE(), ?)";
        Integer orderId = jdbcTemplate.queryForObject(insertOrderSql, Integer.class, memberId, total, "NEW");

        // Insert chi tiết đơn hàng
        String insertDetailSql = "INSERT INTO OrderDetail(OrderId, ArticleId, Quantity, UnitPrice) VALUES(?, ?, ?, ?)";
        for (CartItem ci : items) {
            if (ci.getArticle() == null) continue;
            jdbcTemplate.update(insertDetailSql,
                    orderId,
                    ci.getArticle().getArticleId(),
                    ci.getQuantity(),
                    ci.getArticle().getPrice());
        }

        // Xóa giỏ hàng
        cartItemRepository.clear(memberId);
    }
}
