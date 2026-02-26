package ceb.model;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class OrderDetailRepository {

    private final JdbcTemplate jdbcTemplate;

    public OrderDetailRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private RowMapper<OrderDetail> mapper = new RowMapper<OrderDetail>() {
        @Override
        public OrderDetail mapRow(ResultSet rs, int rowNum) throws SQLException {
            OrderDetail od = new OrderDetail();
            od.setOrderDetailId(rs.getInt("OrderDetailId"));
            od.setOrderId(rs.getInt("OrderId"));
            od.setArticleId(rs.getInt("ArticleId"));
            od.setQuantity(rs.getInt("Quantity"));
            od.setUnitPrice(rs.getBigDecimal("UnitPrice")); // BigDecimal
            return od;
        }
    };

    public List<OrderDetail> findByOrderId(int orderId) {
        return jdbcTemplate.query("SELECT * FROM OrderDetail WHERE OrderId=?", mapper, orderId);
    }
}
