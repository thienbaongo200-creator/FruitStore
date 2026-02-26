package ceb.model;

import java.time.LocalDateTime;

public class WishlistItem {
    private int wishlistItemId;
    private String memberId;
    private int articleId;
    private Article article;
    private LocalDateTime createdDate;

    public int getWishlistItemId() { 
        return wishlistItemId; 
    }

    public void setWishlistItemId(int wishlistItemId) { 
        this.wishlistItemId = wishlistItemId; 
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

    public LocalDateTime getCreatedDate() { 
        return createdDate; 
    }

    public void setCreatedDate(LocalDateTime createdDate) { 
        this.createdDate = createdDate; 
    }
}
