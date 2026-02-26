package ceb.model;

import java.time.LocalDateTime;

public class CartItem {
    private int cartItemId;
    private String memberId;
    private int articleId;      
    private Article article;    
    private int quantity;
    private LocalDateTime createdDate;

    public CartItem() {}

    public int getCartItemId() { 
        return cartItemId; 
    }

    public void setCartItemId(int cartItemId) { 
        this.cartItemId = cartItemId; 
    }

    public String getMemberId() { 
        return memberId; 
    }

    public void setMemberId(String memberId) { 
        this.memberId = memberId; 
    }

    public int getArticleId() { 
        return articleId; 
    }

    public void setArticleId(int articleId) { 
        this.articleId = articleId; 
    }

    public Article getArticle() { 
        return article; 
    }

    public void setArticle(Article article) { 
        this.article = article; 
    }

    public int getQuantity() { 
        return quantity; 
    }

    public void setQuantity(int quantity) { 
        this.quantity = quantity; 
    }

    public LocalDateTime getCreatedDate() { 
        return createdDate; 
    }

    public void setCreatedDate(LocalDateTime createdDate) { 
        this.createdDate = createdDate; 
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "cartItemId=" + cartItemId +
                ", memberId='" + memberId + '\'' +
                ", articleId=" + articleId +
                ", quantity=" + quantity +
                ", createdDate=" + createdDate +
                '}';
    }
}
