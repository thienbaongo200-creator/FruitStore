CREATE DATABASE FruitShop;
GO

USE FruitShop;
GO

-- Bảng danh mục trái cây
CREATE TABLE Category (
    CategoryId SMALLINT NOT NULL PRIMARY KEY IDENTITY(1,1),
    CategoryName NVARCHAR(64) NOT NULL,
    Description NVARCHAR(512) NOT NULL
);
GO

-- Bảng bài viết/sản phẩm
CREATE TABLE Article (
    ArticleId INT NOT NULL PRIMARY KEY IDENTITY(1,1),
    CategoryId SMALLINT NOT NULL REFERENCES Category(CategoryId),
    Title NVARCHAR(128) NOT NULL,
    Slug NVARCHAR(128),
    Description NVARCHAR(512),
    Content NVARCHAR(MAX),
    Price DECIMAL(10,2),
    Unit NVARCHAR(32),
    ImageUrl VARCHAR(64),
    StockQuantity INT NOT NULL,
    CreatedDate DATETIME DEFAULT GETDATE()
);
GO

-- Bảng thành viên (Admin / Member)
CREATE TABLE Member (
    MemberId CHAR(32) NOT NULL PRIMARY KEY,
    Email NVARCHAR(128) NOT NULL UNIQUE,
    Password VARBINARY(64) NOT NULL,
    Role NVARCHAR(16) NOT NULL
        CONSTRAINT CK_Member_Role CHECK (Role IN ('Admin','Member'))
);
GO

-- Bảng đơn hàng
CREATE TABLE [Order] (
    OrderId INT NOT NULL PRIMARY KEY IDENTITY(1,1),
    MemberId CHAR(32) NOT NULL REFERENCES Member(MemberId),
    OrderDate DATETIME DEFAULT GETDATE(),
    TotalAmount DECIMAL(12,2) NOT NULL,
    Status NVARCHAR(32) DEFAULT N'Chờ xử lý'
);
GO

-- Bảng chi tiết đơn hàng
CREATE TABLE OrderDetail (
    OrderDetailId INT NOT NULL PRIMARY KEY IDENTITY(1,1),
    OrderId INT NOT NULL REFERENCES [Order](OrderId),
    ArticleId INT NOT NULL REFERENCES Article(ArticleId),
    Quantity INT NOT NULL,
    UnitPrice DECIMAL(10,2) NOT NULL
);
GO

-- Bảng lưu giỏ hàng
CREATE TABLE dbo.CartItem (
    CartItemId INT IDENTITY(1,1) PRIMARY KEY,
    MemberId NVARCHAR(200) NOT NULL,
    ArticleId INT NOT NULL,
    Quantity INT NOT NULL CONSTRAINT CK_CartItem_Quantity CHECK (Quantity > 0),
    CreatedDate DATETIME2 DEFAULT SYSUTCDATETIME()
);

ALTER TABLE dbo.CartItem
ADD CONSTRAINT FK_CartItem_Article
FOREIGN KEY (ArticleId) REFERENCES dbo.Article(ArticleId) ON DELETE CASCADE;

CREATE INDEX IX_CartItem_MemberId ON dbo.CartItem(MemberId);
CREATE UNIQUE INDEX UQ_CartItem_Member_Article ON dbo.CartItem(MemberId, ArticleId);


IF OBJECT_ID('dbo.WishlistItem', 'U') IS NOT NULL
    DROP TABLE dbo.WishlistItem;
GO

-- Bảng WishlistItem
CREATE TABLE dbo.WishlistItem (
    WishlistItemId INT IDENTITY(1,1) PRIMARY KEY,
    MemberId CHAR(32) NOT NULL,
    ArticleId INT NOT NULL,
    CreatedDate DATETIME2 DEFAULT SYSUTCDATETIME(),
    CONSTRAINT UQ_Wishlist_Member_Article UNIQUE(MemberId, ArticleId)
);

-- Khóa ngoại liên kết tới Member
ALTER TABLE dbo.WishlistItem
ADD CONSTRAINT FK_WishlistItem_Member
FOREIGN KEY (MemberId) REFERENCES dbo.Member(MemberId)
ON DELETE CASCADE;

-- Khóa ngoại liên kết tới Article
ALTER TABLE dbo.WishlistItem
ADD CONSTRAINT FK_WishlistItem_Article
FOREIGN KEY (ArticleId) REFERENCES dbo.Article(ArticleId)
ON DELETE CASCADE;
GO

-- Dữ liệu cho Category
INSERT INTO Category (CategoryName, Description) VALUES
(N'Trái cây nhập khẩu', N'Các loại trái cây cao cấp nhập khẩu từ Mỹ, Úc, Nhật Bản…'),
(N'Trái cây Việt Nam', N'Trái cây tươi ngon từ các vùng miền Việt Nam'),
(N'Trái cây theo mùa', N'Các loại trái cây đặc sản theo mùa'),
(N'Trái cây hữu cơ', N'Trái cây trồng theo phương pháp hữu cơ, an toàn cho sức khỏe'),
(N'Trái cây sấy khô', N'Trái cây chế biến và sấy khô như mít, chuối, xoài…'),
(N'Combo quà tặng', N'Hộp trái cây đóng gói đẹp mắt, thích hợp làm quà biếu');
GO

-- Dữ liệu cho Article
INSERT INTO Article (CategoryId, Title, Slug, Description, Content, Price, Unit, ImageUrl, StockQuantity)
VALUES
(1, N'Táo Envy Mỹ', N'tao-envy-my', N'Táo Envy nhập khẩu từ Mỹ, giòn ngọt, vỏ đỏ đẹp mắt.', N'Táo Envy Mỹ chất lượng cao.', 129000, N'kg', 'tao_envy.jpg', 50),
(1, N'Nho đen không hạt Úc', N'nho-den-uc', N'Nho đen Úc không hạt, vị ngọt đậm, giàu chất chống oxy hóa.', N'Nho đen Úc cao cấp.', 159000, N'kg', 'nho_den.jpg', 40),
(2, N'Xoài cát Hòa Lộc', N'xoai-cat-hoa-loc', N'Xoài cát Hòa Lộc nổi tiếng miền Tây, thơm ngọt, ít xơ.', N'Xoài đặc sản miền Tây.', 69000, N'kg', 'xoai_cat.jpg', 100),
(3, N'Vải thiều Bắc Giang', N'vai-thieu', N'Vải thiều chính vụ, cùi dày, ngọt thanh.', N'Đặc sản Bắc Giang.', 89000, N'kg', 'vai_thieu.jpg', 80),
(4, N'Dâu tây Đà Lạt hữu cơ', N'dau-tay-huu-co', N'Dâu tây trồng hữu cơ tại Đà Lạt.', N'Dâu tây hữu cơ sạch.', 139000, N'hộp 500g', 'dau_tay.jpg', 30),
(5, N'Mít sấy giòn', N'mit-say', N'Mít sấy giòn vàng, thơm ngon.', N'Mít sấy ăn vặt.', 59000, N'gói 200g', 'mit_say.jpg', 60),
(6, N'Hộp quà trái cây cao cấp', N'hop-qua-cao-cap', N'Combo gồm táo, nho, kiwi, đóng hộp sang trọng.', N'Hộp quà biếu cao cấp.', 499000, N'hộp', 'hop_qua.jpg', 20);
GO

-- Dữ liệu 20 sản phẩm trái cây
INSERT INTO Article (CategoryId, Title, Slug, Description, Content, Price, Unit, ImageUrl, StockQuantity)
VALUES
(1, N'Kiwi New Zealand', N'kiwi-new-zealand', N'Kiwi New Zealand giòn, thơm, giàu vitamin C.',
 N'Kiwi New Zealand - Giòn, ngọt, giàu vitamin C. Xuất xứ: New Zealand. Giá: 189.000 VNĐ',
 189000, N'kg', 'kiwi_nz.jpg', 60),

(1, N'Cherry Mỹ', N'cherry-my', N'Cherry nhập khẩu từ Mỹ, trái đỏ mọng.',
 N'Cherry Mỹ - Trái đỏ mọng, vị ngọt thanh. Xuất xứ: Mỹ. Giá: 450.000 VNĐ',
 450000, N'kg', 'cherry_us.jpg', 30),

(1, N'Nho xanh Mỹ', N'nho-xanh-my', N'Nho xanh không hạt, giòn ngọt.',
 N'Nho xanh Mỹ - Không hạt, giòn và ngọt. Xuất xứ: Mỹ. Giá: 199.000 VNĐ',
 199000, N'kg', 'nho_xanh_us.jpg', 50),

(1, N'Lê Hàn Quốc', N'le-han-quoc', N'Lê Hàn Quốc giòn, thơm.',
 N'Lê Hàn Quốc - Giòn, thơm, thích hợp ăn tươi. Xuất xứ: Hàn Quốc. Giá: 159.000 VNĐ',
 159000, N'kg', 'le_han.jpg', 40),

(1, N'Cam Úc', N'cam-uc', N'Cam nhập khẩu từ Úc, mọng nước.',
 N'Cam Úc - Mọng nước, vị ngọt dịu. Xuất xứ: Úc. Giá: 129.000 VNĐ',
 129000, N'kg', 'cam_uc.jpg', 70),

(2, N'Thanh long ruột đỏ', N'thanh-long-ruot-do', N'Thanh long ruột đỏ, ngọt và mọng nước.',
 N'Thanh long ruột đỏ - Trái cây Việt Nam, ruột đỏ, vị ngọt. Vùng: Bình Thuận. Giá: 89.000 VNĐ',
 89000, N'kg', 'thanh_long.jpg', 80),

(2, N'Cam sành', N'cam-sanh', N'Cam sành Việt Nam, vỏ xanh, vị ngọt đậm.',
 N'Cam sành - Tươi ngon, nhiều nước. Vùng: Hà Giang. Giá: 79.000 VNĐ',
 79000, N'kg', 'cam_sanh.jpg', 120),

(2, N'Mít tươi', N'mit-tuoi', N'Mít tươi thơm, cùi dày.',
 N'Mít tươi - Thơm, cùi dày, thích hợp ăn trực tiếp. Vùng: Tiền Giang. Giá: 59.000 VNĐ',
 59000, N'kg', 'mit_tuoi.jpg', 90),

(2, N'Chuối tiêu', N'chuoi-tieu', N'Chuối tiêu chín vàng, ngọt tự nhiên.',
 N'Chuối tiêu - Chín vàng, vị ngọt tự nhiên. Vùng: Đồng Nai. Giá: 39.000 VNĐ',
 39000, N'kg', 'chuoi_tieu.jpg', 150),

(3, N'Vú sữa Lò Rèn', N'vu-sua-lo-ren', N'Vú sữa Lò Rèn thơm ngọt theo mùa.',
 N'Vú sữa Lò Rèn - Thơm, vị ngọt thanh. Mùa: Hè. Giá: 99.000 VNĐ',
 99000, N'kg', 'vu_sua.jpg', 60),

(3, N'Mận hậu', N'man-hau', N'Mận hậu chín mọng, vị chua ngọt hài hòa.',
 N'Mận hậu - Chín mọng, vị chua ngọt. Mùa: Hè. Giá: 85.000 VNĐ',
 85000, N'kg', 'man_hau.jpg', 70),

(3, N'Măng cụt', N'mang-cut', N'Măng cụt đặc sản, vỏ tím, cùi ngọt.',
 N'Măng cụt - Tươi, cùi ngọt, thơm. Mùa: Hè. Giá: 220.000 VNĐ',
 220000, N'kg', 'mang_cut.jpg', 25),

(4, N'Mâm xôi hữu cơ Đà Lạt', N'mam-xoi-huu-co-dalat',
 N'Mâm xôi hữu cơ trồng tại Đà Lạt, vị chua ngọt tự nhiên.',
 N'Mâm xôi hữu cơ Đà Lạt - Trái nhỏ, thơm, giàu vitamin. Trồng hữu cơ. Giá: 199.000 VNĐ',
 199000, N'box 250g', 'mam_xoi.jpg', 25),

(4, N'Táo hữu cơ', N'tao-huu-co', N'Táo trồng hữu cơ, an toàn cho sức khỏe.',
 N'Táo hữu cơ - Sạch, giòn, thơm. Trồng hữu cơ. Giá: 149.000 VNĐ',
 149000, N'kg', 'tao_huu_co.jpg', 40),

(4, N'Bơ hữu cơ', N'bo-huu-co', N'Bơ sáp hữu cơ, béo ngậy, giàu dinh dưỡng.',
 N'Bơ hữu cơ - Thịt mềm, vị béo tự nhiên. Trồng hữu cơ. Giá: 129.000 VNĐ',
 129000, N'kg', 'bo_huu_co.jpg', 35),

(5, N'Chuối sấy', N'chuoi-say', N'Chuối sấy giòn, thơm, tiện lợi làm snack.',
 N'Chuối sấy - Giòn, bảo quản lâu. Trọng lượng: gói 200g. Giá: 59.000 VNĐ',
 59000, N'pack 200g', 'chuoi_say.jpg', 120),

(5, N'Xoài sấy', N'xoai-say', N'Xoài sấy dẻo, giữ vị ngọt tự nhiên.',
 N'Xoài sấy - Dẻo, thích hợp ăn vặt. Trọng lượng: gói 200g. Giá: 65.000 VNĐ',
 65000, N'pack 200g', 'xoai_say.jpg', 100),

(6, N'Hộp quà trái cây nhỏ', N'hop-qua-nho', N'Hộp quà gồm 3 loại trái cây tươi, đóng gói đẹp.',
 N'Hộp quà trái cây nhỏ - Gồm táo, nho, kiwi; thích hợp làm quà. Quy cách: hộp. Giá: 299.000 VNĐ',
 299000, N'box', 'hop_qua_nho.jpg', 50),

(6, N'Hộp quà trái cây lớn', N'hop-qua-lon', N'Hộp quà cao cấp gồm nhiều loại trái cây nhập khẩu và nội địa.',
 N'Hộp quà trái cây lớn - Gồm táo, nho, cam, kiwi; đóng hộp sang trọng. Quy cách: hộp. Giá: 699.000 VNĐ',
 699000, N'box', 'hop_qua_lon.jpg', 30),

(6, N'Hộp quà mix sấy', N'hop-qua-say', N'Hộp quà gồm các loại trái cây sấy cao cấp.',
 N'Hộp quà mix sấy - Mix các loại trái cây sấy: mít, xoài, chuối. Quy cách: hộp. Giá: 399.000 VNĐ',
 399000, N'box', 'hop_qua_say.jpg', 40);
GO
-- Dữ liệu cho Member
INSERT INTO Member (MemberId, Email, Password, Role)
VALUES
('A1B2C3D4E5F60718293A4BC5D6E7F890', 'admin@gmail.com', HASHBYTES('SHA2_512', '123'), 'Admin'),
('B2C3D4E5F60718293A4BC5D6E7F890A1', 'user@gmail.com', HASHBYTES('SHA2_512', '1234'), 'Member');
GO
