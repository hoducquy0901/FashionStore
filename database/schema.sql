IF DB_ID(N'FashionStoreDB') IS NULL
    CREATE DATABASE [FashionStoreDB];
GO

USE [FashionStoreDB]
GO
/****** Object:  Table [dbo].[ADDRESS]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[ADDRESS](
	[AddressID] [int] IDENTITY(1,1) NOT NULL,
	[UserID] [int] NOT NULL,
	[ReceiverName] [nvarchar](100) NOT NULL,
	[Phone] [varchar](20) NOT NULL,
	[Province] [nvarchar](100) NOT NULL,
	[District] [nvarchar](100) NOT NULL,
	[Ward] [nvarchar](100) NOT NULL,
	[AddressDetail] [nvarchar](255) NOT NULL,
	[IsDefault] [bit] NOT NULL,
 CONSTRAINT [PK_ADDRESS] PRIMARY KEY CLUSTERED 
(
	[AddressID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[CART]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[CART](
	[CartID] [int] IDENTITY(1,1) NOT NULL,
	[UserID] [int] NULL,
	[SessionToken] [varchar](255) NULL,
	[Status] [varchar](20) NOT NULL,
	[CreateAt] [datetime2](0) NOT NULL,
	[UpdateAt] [datetime2](0) NULL,
 CONSTRAINT [PK_CART] PRIMARY KEY CLUSTERED 
(
	[CartID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[CART_ITEM]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[CART_ITEM](
	[CartItemID] [int] IDENTITY(1,1) NOT NULL,
	[CartID] [int] NOT NULL,
	[VariantID] [int] NOT NULL,
	[Quantity] [int] NOT NULL,
 CONSTRAINT [PK_CART_ITEM] PRIMARY KEY CLUSTERED 
(
	[CartItemID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[CATEGORY]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[CATEGORY](
	[CategoryID] [int] IDENTITY(1,1) NOT NULL,
	[ParentCategoryID] [int] NULL,
	[CategoryName] [nvarchar](100) NOT NULL,
	[Description] [nvarchar](255) NULL,
	[Status] [varchar](20) NOT NULL,
 CONSTRAINT [PK_CATEGORY] PRIMARY KEY CLUSTERED 
(
	[CategoryID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[COLOR]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[COLOR](
	[ColorID] [int] IDENTITY(1,1) NOT NULL,
	[ColorName] [nvarchar](50) NOT NULL,
	[ColorHex] [varchar](20) NULL,
 CONSTRAINT [PK_COLOR] PRIMARY KEY CLUSTERED 
(
	[ColorID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[DISCOUNT]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[DISCOUNT](
	[DiscountID] [int] IDENTITY(1,1) NOT NULL,
	[DiscountName] [nvarchar](100) NOT NULL,
	[DiscountType] [varchar](20) NOT NULL,
	[DiscountValue] [decimal](18, 2) NOT NULL,
	[MaxDiscountAmount] [decimal](18, 2) NULL,
	[StartDate] [datetime2](0) NOT NULL,
	[EndDate] [datetime2](0) NOT NULL,
	[Status] [varchar](20) NOT NULL,
	[CreatedBy] [int] NOT NULL,
	[CreatedAt] [datetime2](0) NOT NULL,
	[UpdatedBy] [int] NULL,
 CONSTRAINT [PK_DISCOUNT] PRIMARY KEY CLUSTERED 
(
	[DiscountID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[IMPORT_RECEIPT]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[IMPORT_RECEIPT](
	[ImportReceiptID] [int] IDENTITY(1,1) NOT NULL,
	[ReceiptCode] [varchar](50) NOT NULL,
	[CreateBy] [int] NOT NULL,
	[Status] [varchar](20) NOT NULL,
	[TotalAmount] [decimal](18, 2) NOT NULL,
	[Note] [nvarchar](500) NULL,
	[CreateAt] [datetime2](0) NOT NULL,
	[ConfirmAt] [datetime2](0) NULL,
 CONSTRAINT [PK_IMPORT_RECEIPT] PRIMARY KEY CLUSTERED 
(
	[ImportReceiptID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[IMPORT_RECEIPT_DETAIL]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[IMPORT_RECEIPT_DETAIL](
	[ImportDetailID] [int] IDENTITY(1,1) NOT NULL,
	[ImportReceiptID] [int] NOT NULL,
	[VariantID] [int] NOT NULL,
	[Quantity] [int] NOT NULL,
	[UnitCost] [decimal](18, 2) NOT NULL,
	[SubTotal] [decimal](18, 2) NOT NULL,
 CONSTRAINT [PK_IMPORT_RECEIPT_DETAIL] PRIMARY KEY CLUSTERED 
(
	[ImportDetailID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[INVENTORY]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[INVENTORY](
	[InventoryID] [int] IDENTITY(1,1) NOT NULL,
	[VariantID] [int] NOT NULL,
	[InventoryLocation] [nvarchar](50) NOT NULL,
	[Quantity] [int] NOT NULL,
	[ReservedQuantity] [int] NOT NULL,
	[UpdateAt] [datetime2](0) NOT NULL,
 CONSTRAINT [PK_INVENTORY] PRIMARY KEY CLUSTERED 
(
	[InventoryID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[INVENTORY_TRANSACTION]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[INVENTORY_TRANSACTION](
	[TransactionID] [int] IDENTITY(1,1) NOT NULL,
	[InventoryID] [int] NOT NULL,
	[UserID] [int] NOT NULL,
	[TransactionType] [varchar](20) NOT NULL,
	[Quantity] [int] NOT NULL,
	[Note] [nvarchar](255) NULL,
	[UpdateAt] [datetime2](0) NOT NULL,
 CONSTRAINT [PK_INVENTORY_TRANSACTION] PRIMARY KEY CLUSTERED 
(
	[TransactionID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[ORDER]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[ORDER](
	[OrderID] [int] IDENTITY(1,1) NOT NULL,
	[UserID] [int] NOT NULL,
	[AddressID] [int] NOT NULL,
	[OrderCode] [varchar](50) NOT NULL,
	[OrderStatus] [varchar](30) NOT NULL,
	[TotalAmount] [decimal](18, 2) NOT NULL,
	[ShippingFee] [decimal](18, 2) NOT NULL,
	[FinalAmount] [decimal](18, 2) NOT NULL,
	[CreateAt] [datetime2](0) NOT NULL,
 CONSTRAINT [PK_ORDER] PRIMARY KEY CLUSTERED 
(
	[OrderID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[ORDER_DETAIL]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[ORDER_DETAIL](
	[OrderDetailID] [int] IDENTITY(1,1) NOT NULL,
	[OrderID] [int] NOT NULL,
	[VariantID] [int] NOT NULL,
	[Quantity] [int] NOT NULL,
	[UnitPrice] [decimal](18, 2) NOT NULL,
	[SubTotal] [decimal](18, 2) NOT NULL,
	[DiscountAmount] [decimal](18, 2) NOT NULL,
 CONSTRAINT [PK_ORDER_DETAIL] PRIMARY KEY CLUSTERED 
(
	[OrderDetailID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[ORDER_STATUS_HISTORY]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[ORDER_STATUS_HISTORY](
	[HistoryID] [int] IDENTITY(1,1) NOT NULL,
	[OrderID] [int] NOT NULL,
	[UpdateBy] [int] NOT NULL,
	[Status] [varchar](30) NOT NULL,
	[Note] [nvarchar](255) NULL,
	[CreateAt] [datetime2](0) NOT NULL,
 CONSTRAINT [PK_ORDER_STATUS_HISTORY] PRIMARY KEY CLUSTERED 
(
	[HistoryID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[PASSWORD_RESET_TOKEN]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[PASSWORD_RESET_TOKEN](
	[TokenID] [bigint] IDENTITY(1,1) NOT NULL,
	[UserID] [int] NOT NULL,
	[Token] [varchar](255) NOT NULL,
	[ExpiresAt] [datetime2](0) NOT NULL,
	[UsedAt] [datetime2](0) NULL,
 CONSTRAINT [PK_PASSWORD_RESET_TOKEN] PRIMARY KEY CLUSTERED 
(
	[TokenID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[PAYMENT]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[PAYMENT](
	[PaymentID] [int] IDENTITY(1,1) NOT NULL,
	[OrderID] [int] NOT NULL,
	[PaymentMethod] [varchar](30) NOT NULL,
	[PaymentStatus] [varchar](30) NOT NULL,
	[Amount] [decimal](18, 2) NOT NULL,
	[TransactionCode] [varchar](100) NULL,
	[PaidAt] [datetime2](0) NULL,
 CONSTRAINT [PK_PAYMENT] PRIMARY KEY CLUSTERED 
(
	[PaymentID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[PRODUCT]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[PRODUCT](
	[ProductID] [int] IDENTITY(1,1) NOT NULL,
	[CategoryID] [int] NOT NULL,
	[ProductName] [nvarchar](200) NOT NULL,
	[Description] [nvarchar](max) NULL,
	[Brand] [nvarchar](100) NULL,
	[BasePrice] [decimal](18, 2) NOT NULL,
	[Status] [varchar](20) NOT NULL,
	[DiscountID] [int] NULL,
	[CreateAt] [datetime2](0) NOT NULL,
	[UpdateAt] [datetime2](0) NULL,
 CONSTRAINT [PK_PRODUCT] PRIMARY KEY CLUSTERED 
(
	[ProductID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
GO
/****** Object:  Table [dbo].[PRODUCT_IMAGE]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[PRODUCT_IMAGE](
	[ImageID] [int] IDENTITY(1,1) NOT NULL,
	[ProductID] [int] NULL,
	[ImageURL] [varchar](500) NOT NULL,
	[IsMain] [bit] NOT NULL,
	[VariantID] [int] NULL,
 CONSTRAINT [PK_PRODUCT_IMAGE] PRIMARY KEY CLUSTERED 
(
	[ImageID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[PRODUCT_VARIANT]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[PRODUCT_VARIANT](
	[VariantID] [int] IDENTITY(1,1) NOT NULL,
	[ProductID] [int] NOT NULL,
	[SizeID] [int] NOT NULL,
	[ColorID] [int] NOT NULL,
	[SKU] [varchar](50) NOT NULL,
	[Price] [decimal](18, 2) NOT NULL,
	[Status] [varchar](20) NOT NULL,
 CONSTRAINT [PK_PRODUCT_VARIANT] PRIMARY KEY CLUSTERED 
(
	[VariantID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[REVIEW]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[REVIEW](
	[ReviewID] [int] IDENTITY(1,1) NOT NULL,
	[UserID] [int] NOT NULL,
	[ProductID] [int] NOT NULL,
	[OrderDetailID] [int] NOT NULL,
	[Rating] [int] NOT NULL,
	[Comment] [nvarchar](1000) NULL,
	[Status] [varchar](20) NOT NULL,
	[CreatedAt] [datetime2](0) NOT NULL,
 CONSTRAINT [PK_REVIEW] PRIMARY KEY CLUSTERED 
(
	[ReviewID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[ROLE]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[ROLE](
	[RoleID] [int] IDENTITY(1,1) NOT NULL,
	[RoleName] [varchar](50) NOT NULL,
	[Description] [nvarchar](255) NULL,
 CONSTRAINT [PK_ROLE] PRIMARY KEY CLUSTERED 
(
	[RoleID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[SIZE]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[SIZE](
	[SizeID] [int] IDENTITY(1,1) NOT NULL,
	[SizeName] [varchar](20) NOT NULL,
 CONSTRAINT [PK_SIZE] PRIMARY KEY CLUSTERED 
(
	[SizeID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[USER]    Script Date: 31/10/2026 10:31:33 CH ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[USER](
	[UserID] [int] IDENTITY(1,1) NOT NULL,
	[RoleID] [int] NOT NULL,
	[FullName] [nvarchar](100) NOT NULL,
	[Email] [varchar](255) NOT NULL,
	[Password] [varchar](255) NOT NULL,
	[Phone] [varchar](20) NULL,
	[Status] [varchar](20) NOT NULL,
	[CreateAt] [datetime2](0) NOT NULL,
 CONSTRAINT [PK_USER] PRIMARY KEY CLUSTERED 
(
	[UserID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
SET IDENTITY_INSERT [dbo].[ADDRESS] ON 

INSERT [dbo].[ADDRESS] ([AddressID], [UserID], [ReceiverName], [Phone], [Province], [District], [Ward], [AddressDetail], [IsDefault]) VALUES (2, 2, N'Đức Quí', N'0932699103', N'tp. hcm', N'q6', N'p8', N'42 trường chinh', 1)
SET IDENTITY_INSERT [dbo].[ADDRESS] OFF
GO
SET IDENTITY_INSERT [dbo].[CART] ON 

INSERT [dbo].[CART] ([CartID], [UserID], [SessionToken], [Status], [CreateAt], [UpdateAt]) VALUES (1, 2, NULL, N'CONVERTED', CAST(N'2026-10-28T14:03:39.0000000' AS DateTime2), CAST(N'2026-10-30T22:48:54.0000000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[CART] OFF
GO
SET IDENTITY_INSERT [dbo].[CART_ITEM] ON 

INSERT [dbo].[CART_ITEM] ([CartItemID], [CartID], [VariantID], [Quantity]) VALUES (3, 1, 28, 1)
SET IDENTITY_INSERT [dbo].[CART_ITEM] OFF
GO
SET IDENTITY_INSERT [dbo].[CATEGORY] ON 

INSERT [dbo].[CATEGORY] ([CategoryID], [ParentCategoryID], [CategoryName], [Description], [Status]) VALUES (12, NULL, N'Áo', N'Các loại áo', N'ACTIVE')
INSERT [dbo].[CATEGORY] ([CategoryID], [ParentCategoryID], [CategoryName], [Description], [Status]) VALUES (13, NULL, N'Quần', N'Các loại quần', N'ACTIVE')
INSERT [dbo].[CATEGORY] ([CategoryID], [ParentCategoryID], [CategoryName], [Description], [Status]) VALUES (14, NULL, N'Phụ kiện', N'Mũ, túi, thắt lưng', N'ACTIVE')
SET IDENTITY_INSERT [dbo].[CATEGORY] OFF
GO
SET IDENTITY_INSERT [dbo].[COLOR] ON 

INSERT [dbo].[COLOR] ([ColorID], [ColorName], [ColorHex]) VALUES (1, N'Đen', N'#111111')
INSERT [dbo].[COLOR] ([ColorID], [ColorName], [ColorHex]) VALUES (2, N'Trắng', N'#FFFFFF')
INSERT [dbo].[COLOR] ([ColorID], [ColorName], [ColorHex]) VALUES (3, N'Xanh navy', N'#1F3A5F')
SET IDENTITY_INSERT [dbo].[COLOR] OFF
GO
SET IDENTITY_INSERT [dbo].[IMPORT_RECEIPT] ON 

INSERT [dbo].[IMPORT_RECEIPT] ([ImportReceiptID], [ReceiptCode], [CreateBy], [Status], [TotalAmount], [Note], [CreateAt], [ConfirmAt]) VALUES (1, N'PN26103121534972', 2, N'CANCELLED', CAST(7000000.00 AS Decimal(18, 2)), N'FX. OO1084817 [Hoàn tác: lặp]', CAST(N'2026-10-31T21:53:50.0000000' AS DateTime2), CAST(N'2026-10-31T21:53:50.0000000' AS DateTime2))
INSERT [dbo].[IMPORT_RECEIPT] ([ImportReceiptID], [ReceiptCode], [CreateBy], [Status], [TotalAmount], [Note], [CreateAt], [ConfirmAt]) VALUES (2, N'PN26103121550582', 2, N'CANCELLED', CAST(7000000.00 AS Decimal(18, 2)), N'FX. OO1084817 [Hoàn tác: lặp]', CAST(N'2026-10-31T21:55:06.0000000' AS DateTime2), CAST(N'2026-10-31T21:55:06.0000000' AS DateTime2))
INSERT [dbo].[IMPORT_RECEIPT] ([ImportReceiptID], [ReceiptCode], [CreateBy], [Status], [TotalAmount], [Note], [CreateAt], [ConfirmAt]) VALUES (3, N'PN26103121552773', 2, N'CONFIRMED', CAST(7000000.00 AS Decimal(18, 2)), N'FX. OO1084817', CAST(N'2026-10-31T21:55:27.0000000' AS DateTime2), CAST(N'2026-10-31T21:55:27.0000000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[IMPORT_RECEIPT] OFF
GO
SET IDENTITY_INSERT [dbo].[IMPORT_RECEIPT_DETAIL] ON 

INSERT [dbo].[IMPORT_RECEIPT_DETAIL] ([ImportDetailID], [ImportReceiptID], [VariantID], [Quantity], [UnitCost], [SubTotal]) VALUES (1, 1, 32, 20, CAST(350000.00 AS Decimal(18, 2)), CAST(7000000.00 AS Decimal(18, 2)))
INSERT [dbo].[IMPORT_RECEIPT_DETAIL] ([ImportDetailID], [ImportReceiptID], [VariantID], [Quantity], [UnitCost], [SubTotal]) VALUES (2, 2, 32, 20, CAST(350000.00 AS Decimal(18, 2)), CAST(7000000.00 AS Decimal(18, 2)))
INSERT [dbo].[IMPORT_RECEIPT_DETAIL] ([ImportDetailID], [ImportReceiptID], [VariantID], [Quantity], [UnitCost], [SubTotal]) VALUES (3, 3, 32, 20, CAST(350000.00 AS Decimal(18, 2)), CAST(7000000.00 AS Decimal(18, 2)))
SET IDENTITY_INSERT [dbo].[IMPORT_RECEIPT_DETAIL] OFF
GO
SET IDENTITY_INSERT [dbo].[INVENTORY] ON 

INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (1, 1, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (2, 2, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (3, 3, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (4, 4, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (5, 5, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (6, 6, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (7, 7, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (8, 8, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (9, 9, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (10, 10, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (11, 11, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (12, 12, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (13, 13, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (14, 14, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (15, 15, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (16, 16, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (17, 17, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (18, 18, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (19, 19, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (20, 20, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (21, 21, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (22, 22, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (23, 23, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (24, 24, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (25, 25, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (26, 26, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (27, 27, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (28, 28, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (29, 29, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (30, 30, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (31, 31, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (32, 32, N'MAIN', 68, 0, CAST(N'2026-10-31T22:27:33.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (33, 33, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (34, 34, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (35, 35, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (36, 36, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY] ([InventoryID], [VariantID], [InventoryLocation], [Quantity], [ReservedQuantity], [UpdateAt]) VALUES (37, 37, N'MAIN', 50, 0, CAST(N'2026-10-28T14:10:37.0000000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[INVENTORY] OFF
GO
SET IDENTITY_INSERT [dbo].[INVENTORY_TRANSACTION] ON 

INSERT [dbo].[INVENTORY_TRANSACTION] ([TransactionID], [InventoryID], [UserID], [TransactionType], [Quantity], [Note], [UpdateAt]) VALUES (1, 32, 2, N'IMPORT', 20, N'Nhập kho theo phiếu PN26103121534972', CAST(N'2026-10-31T21:53:50.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY_TRANSACTION] ([TransactionID], [InventoryID], [UserID], [TransactionType], [Quantity], [Note], [UpdateAt]) VALUES (2, 32, 2, N'IMPORT', 20, N'Nhập kho theo phiếu PN26103121550582', CAST(N'2026-10-31T21:55:06.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY_TRANSACTION] ([TransactionID], [InventoryID], [UserID], [TransactionType], [Quantity], [Note], [UpdateAt]) VALUES (3, 32, 2, N'IMPORT', 20, N'Nhập kho theo phiếu PN26103121552773', CAST(N'2026-10-31T21:55:27.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY_TRANSACTION] ([TransactionID], [InventoryID], [UserID], [TransactionType], [Quantity], [Note], [UpdateAt]) VALUES (7, 32, 2, N'ADJUSTMENT', 20, N'[-] Hoàn tác phiếu nhập PN26103121534972: lặp', CAST(N'2026-10-31T22:25:44.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY_TRANSACTION] ([TransactionID], [InventoryID], [UserID], [TransactionType], [Quantity], [Note], [UpdateAt]) VALUES (8, 32, 2, N'ADJUSTMENT', 20, N'[-] Hoàn tác phiếu nhập PN26103121550582: lặp', CAST(N'2026-10-31T22:26:01.0000000' AS DateTime2))
INSERT [dbo].[INVENTORY_TRANSACTION] ([TransactionID], [InventoryID], [UserID], [TransactionType], [Quantity], [Note], [UpdateAt]) VALUES (9, 32, 2, N'ADJUSTMENT', 2, N'[-] Giảm 2 (từ 70 thành 68): DEF(SL:2)', CAST(N'2026-10-31T22:27:33.0000000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[INVENTORY_TRANSACTION] OFF
GO
SET IDENTITY_INSERT [dbo].[ORDER] ON 

INSERT [dbo].[ORDER] ([OrderID], [UserID], [AddressID], [OrderCode], [OrderStatus], [TotalAmount], [ShippingFee], [FinalAmount], [CreateAt]) VALUES (2, 2, 2, N'FS261030224854909', N'CANCELLED', CAST(219000.00 AS Decimal(18, 2)), CAST(30000.00 AS Decimal(18, 2)), CAST(249000.00 AS Decimal(18, 2)), CAST(N'2026-10-30T22:48:54.0000000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[ORDER] OFF
GO
SET IDENTITY_INSERT [dbo].[ORDER_DETAIL] ON 

INSERT [dbo].[ORDER_DETAIL] ([OrderDetailID], [OrderID], [VariantID], [Quantity], [UnitPrice], [SubTotal], [DiscountAmount]) VALUES (2, 2, 28, 1, CAST(219000.00 AS Decimal(18, 2)), CAST(219000.00 AS Decimal(18, 2)), CAST(0.00 AS Decimal(18, 2)))
SET IDENTITY_INSERT [dbo].[ORDER_DETAIL] OFF
GO
SET IDENTITY_INSERT [dbo].[ORDER_STATUS_HISTORY] ON 

INSERT [dbo].[ORDER_STATUS_HISTORY] ([HistoryID], [OrderID], [UpdateBy], [Status], [Note], [CreateAt]) VALUES (1, 2, 2, N'PENDING', N'Khách đặt hàng', CAST(N'2026-10-30T22:48:54.0000000' AS DateTime2))
INSERT [dbo].[ORDER_STATUS_HISTORY] ([HistoryID], [OrderID], [UpdateBy], [Status], [Note], [CreateAt]) VALUES (2, 2, 2, N'CANCELLED', N'Khách hủy đơn', CAST(N'2026-10-31T21:24:28.0000000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[ORDER_STATUS_HISTORY] OFF
GO
SET IDENTITY_INSERT [dbo].[PAYMENT] ON 

INSERT [dbo].[PAYMENT] ([PaymentID], [OrderID], [PaymentMethod], [PaymentStatus], [Amount], [TransactionCode], [PaidAt]) VALUES (1, 2, N'COD', N'FAILED', CAST(249000.00 AS Decimal(18, 2)), NULL, NULL)
SET IDENTITY_INSERT [dbo].[PAYMENT] OFF
GO
SET IDENTITY_INSERT [dbo].[PRODUCT] ON 

INSERT [dbo].[PRODUCT] ([ProductID], [CategoryID], [ProductName], [Description], [Brand], [BasePrice], [Status], [DiscountID], [CreateAt], [UpdateAt]) VALUES (7, 12, N'Áo thun basic', N'Áo thun cotton thoáng mát', N'FashionStore', CAST(199000.00 AS Decimal(18, 2)), N'ACTIVE', NULL, CAST(N'2026-10-21T02:41:18.0000000' AS DateTime2), CAST(N'2026-10-21T02:41:18.0000000' AS DateTime2))
INSERT [dbo].[PRODUCT] ([ProductID], [CategoryID], [ProductName], [Description], [Brand], [BasePrice], [Status], [DiscountID], [CreateAt], [UpdateAt]) VALUES (8, 12, N'Áo sơ mi trắng', N'Áo sơ mi công sở', N'FashionStore', CAST(349000.00 AS Decimal(18, 2)), N'ACTIVE', NULL, CAST(N'2026-10-21T02:41:18.0000000' AS DateTime2), CAST(N'2026-10-21T02:41:18.0000000' AS DateTime2))
INSERT [dbo].[PRODUCT] ([ProductID], [CategoryID], [ProductName], [Description], [Brand], [BasePrice], [Status], [DiscountID], [CreateAt], [UpdateAt]) VALUES (9, 13, N'Quần jean slim fit', N'Quần jean co giãn', N'Levis', CAST(599000.00 AS Decimal(18, 2)), N'ACTIVE', NULL, CAST(N'2026-10-21T02:41:18.0000000' AS DateTime2), CAST(N'2026-10-21T02:41:18.0000000' AS DateTime2))
INSERT [dbo].[PRODUCT] ([ProductID], [CategoryID], [ProductName], [Description], [Brand], [BasePrice], [Status], [DiscountID], [CreateAt], [UpdateAt]) VALUES (10, 14, N'Mũ lưỡi trai', N'Mũ lưỡi trai unisex', N'Nike', CAST(159000.00 AS Decimal(18, 2)), N'ACTIVE', NULL, CAST(N'2026-10-21T02:41:18.0000000' AS DateTime2), CAST(N'2026-10-21T02:41:18.0000000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[PRODUCT] OFF
GO
SET IDENTITY_INSERT [dbo].[PRODUCT_IMAGE] ON 

INSERT [dbo].[PRODUCT_IMAGE] ([ImageID], [ProductID], [ImageURL], [IsMain], [VariantID]) VALUES (1, 7, N'/images/products/ao-thun.jpg', 1, NULL)
INSERT [dbo].[PRODUCT_IMAGE] ([ImageID], [ProductID], [ImageURL], [IsMain], [VariantID]) VALUES (2, 8, N'/images/products/ao-so-mi.jpg', 1, NULL)
INSERT [dbo].[PRODUCT_IMAGE] ([ImageID], [ProductID], [ImageURL], [IsMain], [VariantID]) VALUES (3, 9, N'/images/products/quan-jean.jpg', 1, NULL)
INSERT [dbo].[PRODUCT_IMAGE] ([ImageID], [ProductID], [ImageURL], [IsMain], [VariantID]) VALUES (4, 10, N'/images/products/mu.jpg', 1, NULL)
SET IDENTITY_INSERT [dbo].[PRODUCT_IMAGE] OFF
GO
SET IDENTITY_INSERT [dbo].[PRODUCT_VARIANT] ON 

INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (1, 7, 3, 1, N'SKU-7-1-3', CAST(199000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (2, 7, 2, 1, N'SKU-7-1-2', CAST(199000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (3, 7, 1, 1, N'SKU-7-1-1', CAST(199000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (4, 7, 4, 1, N'SKU-7-1-4', CAST(219000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (5, 8, 3, 1, N'SKU-8-1-3', CAST(349000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (6, 8, 2, 1, N'SKU-8-1-2', CAST(349000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (7, 8, 1, 1, N'SKU-8-1-1', CAST(349000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (8, 8, 4, 1, N'SKU-8-1-4', CAST(369000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (9, 9, 3, 1, N'SKU-9-1-3', CAST(599000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (10, 9, 2, 1, N'SKU-9-1-2', CAST(599000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (11, 9, 1, 1, N'SKU-9-1-1', CAST(599000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (12, 9, 4, 1, N'SKU-9-1-4', CAST(619000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (13, 7, 3, 2, N'SKU-7-2-3', CAST(199000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (14, 7, 2, 2, N'SKU-7-2-2', CAST(199000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (15, 7, 1, 2, N'SKU-7-2-1', CAST(199000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (16, 7, 4, 2, N'SKU-7-2-4', CAST(219000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (17, 8, 3, 2, N'SKU-8-2-3', CAST(349000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (18, 8, 2, 2, N'SKU-8-2-2', CAST(349000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (19, 8, 1, 2, N'SKU-8-2-1', CAST(349000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (20, 8, 4, 2, N'SKU-8-2-4', CAST(369000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (21, 9, 3, 2, N'SKU-9-2-3', CAST(599000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (22, 9, 2, 2, N'SKU-9-2-2', CAST(599000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (23, 9, 1, 2, N'SKU-9-2-1', CAST(599000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (24, 9, 4, 2, N'SKU-9-2-4', CAST(619000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (25, 7, 3, 3, N'SKU-7-3-3', CAST(199000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (26, 7, 2, 3, N'SKU-7-3-2', CAST(199000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (27, 7, 1, 3, N'SKU-7-3-1', CAST(199000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (28, 7, 4, 3, N'SKU-7-3-4', CAST(219000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (29, 8, 3, 3, N'SKU-8-3-3', CAST(349000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (30, 8, 2, 3, N'SKU-8-3-2', CAST(349000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (31, 8, 1, 3, N'SKU-8-3-1', CAST(349000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (32, 8, 4, 3, N'SKU-8-3-4', CAST(369000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (33, 9, 3, 3, N'SKU-9-3-3', CAST(599000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (34, 9, 2, 3, N'SKU-9-3-2', CAST(599000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (35, 9, 1, 3, N'SKU-9-3-1', CAST(599000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (36, 9, 4, 3, N'SKU-9-3-4', CAST(619000.00 AS Decimal(18, 2)), N'ACTIVE')
INSERT [dbo].[PRODUCT_VARIANT] ([VariantID], [ProductID], [SizeID], [ColorID], [SKU], [Price], [Status]) VALUES (37, 10, 5, 1, N'SKU-MU-DEN-FREE', CAST(159000.00 AS Decimal(18, 2)), N'ACTIVE')
SET IDENTITY_INSERT [dbo].[PRODUCT_VARIANT] OFF
GO
SET IDENTITY_INSERT [dbo].[ROLE] ON 

INSERT [dbo].[ROLE] ([RoleID], [RoleName], [Description]) VALUES (1, N'ADMIN', N'Quản trị viên')
INSERT [dbo].[ROLE] ([RoleID], [RoleName], [Description]) VALUES (2, N'CUSTOMER', N'Khách hàng')
SET IDENTITY_INSERT [dbo].[ROLE] OFF
GO
SET IDENTITY_INSERT [dbo].[SIZE] ON 

INSERT [dbo].[SIZE] ([SizeID], [SizeName]) VALUES (5, N'FREE')
INSERT [dbo].[SIZE] ([SizeID], [SizeName]) VALUES (3, N'L')
INSERT [dbo].[SIZE] ([SizeID], [SizeName]) VALUES (2, N'M')
INSERT [dbo].[SIZE] ([SizeID], [SizeName]) VALUES (1, N'S')
INSERT [dbo].[SIZE] ([SizeID], [SizeName]) VALUES (4, N'XL')
SET IDENTITY_INSERT [dbo].[SIZE] OFF
GO
SET IDENTITY_INSERT [dbo].[USER] ON 

INSERT [dbo].[USER] ([UserID], [RoleID], [FullName], [Email], [Password], [Phone], [Status], [CreateAt]) VALUES (2, 1, N'Đức Quí', N'ducquy3001@gmail.com', N'$2a$10$C3U46ozh8lMSgeC2uPTDFOJKrcnQbvUM6o/xFfqsd3Ei3WSc3.SjK', N'0932699103', N'ACTIVE', CAST(N'2026-10-21T03:40:19.0000000' AS DateTime2))
INSERT [dbo].[USER] ([UserID], [RoleID], [FullName], [Email], [Password], [Phone], [Status], [CreateAt]) VALUES (3, 2, N'Duc Hieu', N'duchieu3001@gmail.com', N'$2a$10$0JeCNlauvZjkLl3rCX96curmnEkuFQlOXiWe0aoHZifY6AFcHS8rO', N'0963545784', N'ACTIVE', CAST(N'2026-10-21T20:50:24.0000000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[USER] OFF
GO
/****** Object:  Index [IX_ADDRESS_UserID]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_ADDRESS_UserID] ON [dbo].[ADDRESS]
(
	[UserID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [IX_CART_UserID]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_CART_UserID] ON [dbo].[CART]
(
	[UserID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UQ_CART_ITEM_CartVariant]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[CART_ITEM] ADD  CONSTRAINT [UQ_CART_ITEM_CartVariant] UNIQUE NONCLUSTERED 
(
	[CartID] ASC,
	[VariantID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [IX_CART_ITEM_VariantID]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_CART_ITEM_VariantID] ON [dbo].[CART_ITEM]
(
	[VariantID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ_COLOR_ColorName]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[COLOR] ADD  CONSTRAINT [UQ_COLOR_ColorName] UNIQUE NONCLUSTERED 
(
	[ColorName] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ_IMPORT_RECEIPT_ReceiptCode]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[IMPORT_RECEIPT] ADD  CONSTRAINT [UQ_IMPORT_RECEIPT_ReceiptCode] UNIQUE NONCLUSTERED 
(
	[ReceiptCode] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UQ_IMPORT_RECEIPT_DETAIL_ReceiptVariant]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[IMPORT_RECEIPT_DETAIL] ADD  CONSTRAINT [UQ_IMPORT_RECEIPT_DETAIL_ReceiptVariant] UNIQUE NONCLUSTERED 
(
	[ImportReceiptID] ASC,
	[VariantID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [IX_IMPORT_RECEIPT_DETAIL_ReceiptID]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_IMPORT_RECEIPT_DETAIL_ReceiptID] ON [dbo].[IMPORT_RECEIPT_DETAIL]
(
	[ImportReceiptID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ_INVENTORY_VariantLocation]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[INVENTORY] ADD  CONSTRAINT [UQ_INVENTORY_VariantLocation] UNIQUE NONCLUSTERED 
(
	[VariantID] ASC,
	[InventoryLocation] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [IX_INVENTORY_TRANSACTION_InventoryID]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_INVENTORY_TRANSACTION_InventoryID] ON [dbo].[INVENTORY_TRANSACTION]
(
	[InventoryID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ_ORDER_OrderCode]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[ORDER] ADD  CONSTRAINT [UQ_ORDER_OrderCode] UNIQUE NONCLUSTERED 
(
	[OrderCode] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [IX_ORDER_UserID_CreatedAt]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_ORDER_UserID_CreatedAt] ON [dbo].[ORDER]
(
	[UserID] ASC,
	[CreateAt] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [IX_ORDER_DETAIL_OrderID]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_ORDER_DETAIL_OrderID] ON [dbo].[ORDER_DETAIL]
(
	[OrderID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [IX_ORDER_DETAIL_VariantID]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_ORDER_DETAIL_VariantID] ON [dbo].[ORDER_DETAIL]
(
	[VariantID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [IX_ORDER_STATUS_HISTORY_OrderID]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_ORDER_STATUS_HISTORY_OrderID] ON [dbo].[ORDER_STATUS_HISTORY]
(
	[OrderID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ_PASSWORD_RESET_TOKEN_Token]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[PASSWORD_RESET_TOKEN] ADD  CONSTRAINT [UQ_PASSWORD_RESET_TOKEN_Token] UNIQUE NONCLUSTERED 
(
	[Token] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [IX_PRODUCT_CategoryID]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_PRODUCT_CategoryID] ON [dbo].[PRODUCT]
(
	[CategoryID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [IX_PRODUCT_DiscountID]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_PRODUCT_DiscountID] ON [dbo].[PRODUCT]
(
	[DiscountID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UQ_PRODUCT_VARIANT_Combination]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[PRODUCT_VARIANT] ADD  CONSTRAINT [UQ_PRODUCT_VARIANT_Combination] UNIQUE NONCLUSTERED 
(
	[ProductID] ASC,
	[SizeID] ASC,
	[ColorID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ_PRODUCT_VARIANT_SKU]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[PRODUCT_VARIANT] ADD  CONSTRAINT [UQ_PRODUCT_VARIANT_SKU] UNIQUE NONCLUSTERED 
(
	[SKU] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [IX_PRODUCT_VARIANT_ProductID]    Script Date: 31/10/2026 10:31:33 CH ******/
CREATE NONCLUSTERED INDEX [IX_PRODUCT_VARIANT_ProductID] ON [dbo].[PRODUCT_VARIANT]
(
	[ProductID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UQ_REVIEW_OrderDetail]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[REVIEW] ADD  CONSTRAINT [UQ_REVIEW_OrderDetail] UNIQUE NONCLUSTERED 
(
	[OrderDetailID] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ_ROLE_RoleName]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[ROLE] ADD  CONSTRAINT [UQ_ROLE_RoleName] UNIQUE NONCLUSTERED 
(
	[RoleName] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ_SIZE_SizeName]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[SIZE] ADD  CONSTRAINT [UQ_SIZE_SizeName] UNIQUE NONCLUSTERED 
(
	[SizeName] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ_USER_Email]    Script Date: 31/10/2026 10:31:33 CH ******/
ALTER TABLE [dbo].[USER] ADD  CONSTRAINT [UQ_USER_Email] UNIQUE NONCLUSTERED 
(
	[Email] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
ALTER TABLE [dbo].[ADDRESS] ADD  CONSTRAINT [DF_ADDRESS_IsDefault]  DEFAULT ((0)) FOR [IsDefault]
GO
ALTER TABLE [dbo].[CART] ADD  CONSTRAINT [DF_CART_Status]  DEFAULT ('ACTIVE') FOR [Status]
GO
ALTER TABLE [dbo].[CART] ADD  CONSTRAINT [DF_CART_CreatedAt]  DEFAULT (sysdatetime()) FOR [CreateAt]
GO
ALTER TABLE [dbo].[CATEGORY] ADD  CONSTRAINT [DF_CATEGORY_Status]  DEFAULT ('ACTIVE') FOR [Status]
GO
ALTER TABLE [dbo].[DISCOUNT] ADD  CONSTRAINT [DF_DISCOUNT_Status]  DEFAULT ('INACTIVE') FOR [Status]
GO
ALTER TABLE [dbo].[DISCOUNT] ADD  CONSTRAINT [DF_DISCOUNT_CreatedAt]  DEFAULT (sysdatetime()) FOR [CreatedAt]
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT] ADD  CONSTRAINT [DF_IMPORT_RECEIPT_Status]  DEFAULT ('DRAFT') FOR [Status]
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT] ADD  CONSTRAINT [DF_IMPORT_RECEIPT_TotalAmount]  DEFAULT ((0)) FOR [TotalAmount]
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT] ADD  CONSTRAINT [DF_IMPORT_RECEIPT_CreatedAt]  DEFAULT (sysdatetime()) FOR [CreateAt]
GO
ALTER TABLE [dbo].[INVENTORY] ADD  CONSTRAINT [DF_INVENTORY_Quantity]  DEFAULT ((0)) FOR [Quantity]
GO
ALTER TABLE [dbo].[INVENTORY] ADD  CONSTRAINT [DF_INVENTORY_ReservedQuantity]  DEFAULT ((0)) FOR [ReservedQuantity]
GO
ALTER TABLE [dbo].[INVENTORY] ADD  CONSTRAINT [DF_INVENTORY_UpdatedAt]  DEFAULT (sysdatetime()) FOR [UpdateAt]
GO
ALTER TABLE [dbo].[INVENTORY_TRANSACTION] ADD  CONSTRAINT [DF_INVENTORY_TRANSACTION_UpdatedAt]  DEFAULT (sysdatetime()) FOR [UpdateAt]
GO
ALTER TABLE [dbo].[ORDER] ADD  CONSTRAINT [DF_ORDER_Status]  DEFAULT ('PENDING') FOR [OrderStatus]
GO
ALTER TABLE [dbo].[ORDER] ADD  CONSTRAINT [DF_ORDER_ShippingFee]  DEFAULT ((0)) FOR [ShippingFee]
GO
ALTER TABLE [dbo].[ORDER] ADD  CONSTRAINT [DF_ORDER_CreatedAt]  DEFAULT (sysdatetime()) FOR [CreateAt]
GO
ALTER TABLE [dbo].[ORDER_DETAIL] ADD  CONSTRAINT [DF_ORDER_DETAIL_DiscountAmount]  DEFAULT ((0)) FOR [DiscountAmount]
GO
ALTER TABLE [dbo].[ORDER_STATUS_HISTORY] ADD  CONSTRAINT [DF_ORDER_STATUS_HISTORY_CreatedAt]  DEFAULT (sysdatetime()) FOR [CreateAt]
GO
ALTER TABLE [dbo].[PAYMENT] ADD  CONSTRAINT [DF_PAYMENT_Status]  DEFAULT ('PENDING') FOR [PaymentStatus]
GO
ALTER TABLE [dbo].[PRODUCT] ADD  CONSTRAINT [DF_PRODUCT_Status]  DEFAULT ('ACTIVE') FOR [Status]
GO
ALTER TABLE [dbo].[PRODUCT] ADD  CONSTRAINT [DF_PRODUCT_CreatedAt]  DEFAULT (sysdatetime()) FOR [CreateAt]
GO
ALTER TABLE [dbo].[PRODUCT_IMAGE] ADD  CONSTRAINT [DF_PRODUCT_IMAGE_IsMain]  DEFAULT ((0)) FOR [IsMain]
GO
ALTER TABLE [dbo].[PRODUCT_VARIANT] ADD  CONSTRAINT [DF_PRODUCT_VARIANT_Status]  DEFAULT ('ACTIVE') FOR [Status]
GO
ALTER TABLE [dbo].[REVIEW] ADD  CONSTRAINT [DF_REVIEW_Status]  DEFAULT ('PENDING') FOR [Status]
GO
ALTER TABLE [dbo].[REVIEW] ADD  CONSTRAINT [DF_REVIEW_CreatedAt]  DEFAULT (sysdatetime()) FOR [CreatedAt]
GO
ALTER TABLE [dbo].[USER] ADD  CONSTRAINT [DF_USER_Status]  DEFAULT ('ACTIVE') FOR [Status]
GO
ALTER TABLE [dbo].[USER] ADD  CONSTRAINT [DF_USER_CreatedAt]  DEFAULT (sysdatetime()) FOR [CreateAt]
GO
ALTER TABLE [dbo].[ADDRESS]  WITH CHECK ADD  CONSTRAINT [FK_ADDRESS_USER] FOREIGN KEY([UserID])
REFERENCES [dbo].[USER] ([UserID])
GO
ALTER TABLE [dbo].[ADDRESS] CHECK CONSTRAINT [FK_ADDRESS_USER]
GO
ALTER TABLE [dbo].[CART]  WITH CHECK ADD  CONSTRAINT [FK_CART_USER] FOREIGN KEY([UserID])
REFERENCES [dbo].[USER] ([UserID])
GO
ALTER TABLE [dbo].[CART] CHECK CONSTRAINT [FK_CART_USER]
GO
ALTER TABLE [dbo].[CART_ITEM]  WITH CHECK ADD  CONSTRAINT [FK_CART_ITEM_CART] FOREIGN KEY([CartID])
REFERENCES [dbo].[CART] ([CartID])
GO
ALTER TABLE [dbo].[CART_ITEM] CHECK CONSTRAINT [FK_CART_ITEM_CART]
GO
ALTER TABLE [dbo].[CART_ITEM]  WITH CHECK ADD  CONSTRAINT [FK_CART_ITEM_VARIANT] FOREIGN KEY([VariantID])
REFERENCES [dbo].[PRODUCT_VARIANT] ([VariantID])
GO
ALTER TABLE [dbo].[CART_ITEM] CHECK CONSTRAINT [FK_CART_ITEM_VARIANT]
GO
ALTER TABLE [dbo].[CATEGORY]  WITH CHECK ADD  CONSTRAINT [FK_CATEGORY_PARENT] FOREIGN KEY([ParentCategoryID])
REFERENCES [dbo].[CATEGORY] ([CategoryID])
GO
ALTER TABLE [dbo].[CATEGORY] CHECK CONSTRAINT [FK_CATEGORY_PARENT]
GO
ALTER TABLE [dbo].[DISCOUNT]  WITH CHECK ADD  CONSTRAINT [FK_DISCOUNT_CREATEDBY] FOREIGN KEY([CreatedBy])
REFERENCES [dbo].[USER] ([UserID])
GO
ALTER TABLE [dbo].[DISCOUNT] CHECK CONSTRAINT [FK_DISCOUNT_CREATEDBY]
GO
ALTER TABLE [dbo].[DISCOUNT]  WITH CHECK ADD  CONSTRAINT [FK_DISCOUNT_UPDATEDBY] FOREIGN KEY([UpdatedBy])
REFERENCES [dbo].[USER] ([UserID])
GO
ALTER TABLE [dbo].[DISCOUNT] CHECK CONSTRAINT [FK_DISCOUNT_UPDATEDBY]
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT]  WITH CHECK ADD  CONSTRAINT [FK_IMPORT_RECEIPT_USER] FOREIGN KEY([CreateBy])
REFERENCES [dbo].[USER] ([UserID])
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT] CHECK CONSTRAINT [FK_IMPORT_RECEIPT_USER]
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT_DETAIL]  WITH CHECK ADD  CONSTRAINT [FK_IMPORT_RECEIPT_DETAIL_RECEIPT] FOREIGN KEY([ImportReceiptID])
REFERENCES [dbo].[IMPORT_RECEIPT] ([ImportReceiptID])
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT_DETAIL] CHECK CONSTRAINT [FK_IMPORT_RECEIPT_DETAIL_RECEIPT]
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT_DETAIL]  WITH CHECK ADD  CONSTRAINT [FK_IMPORT_RECEIPT_DETAIL_VARIANT] FOREIGN KEY([VariantID])
REFERENCES [dbo].[PRODUCT_VARIANT] ([VariantID])
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT_DETAIL] CHECK CONSTRAINT [FK_IMPORT_RECEIPT_DETAIL_VARIANT]
GO
ALTER TABLE [dbo].[INVENTORY]  WITH CHECK ADD  CONSTRAINT [FK_INVENTORY_VARIANT] FOREIGN KEY([VariantID])
REFERENCES [dbo].[PRODUCT_VARIANT] ([VariantID])
GO
ALTER TABLE [dbo].[INVENTORY] CHECK CONSTRAINT [FK_INVENTORY_VARIANT]
GO
ALTER TABLE [dbo].[INVENTORY_TRANSACTION]  WITH CHECK ADD  CONSTRAINT [FK_INVENTORY_TRANSACTION_INVENTORY] FOREIGN KEY([InventoryID])
REFERENCES [dbo].[INVENTORY] ([InventoryID])
GO
ALTER TABLE [dbo].[INVENTORY_TRANSACTION] CHECK CONSTRAINT [FK_INVENTORY_TRANSACTION_INVENTORY]
GO
ALTER TABLE [dbo].[INVENTORY_TRANSACTION]  WITH CHECK ADD  CONSTRAINT [FK_INVENTORY_TRANSACTION_USER] FOREIGN KEY([UserID])
REFERENCES [dbo].[USER] ([UserID])
GO
ALTER TABLE [dbo].[INVENTORY_TRANSACTION] CHECK CONSTRAINT [FK_INVENTORY_TRANSACTION_USER]
GO
ALTER TABLE [dbo].[ORDER]  WITH CHECK ADD  CONSTRAINT [FK_ORDER_ADDRESS] FOREIGN KEY([AddressID])
REFERENCES [dbo].[ADDRESS] ([AddressID])
GO
ALTER TABLE [dbo].[ORDER] CHECK CONSTRAINT [FK_ORDER_ADDRESS]
GO
ALTER TABLE [dbo].[ORDER]  WITH CHECK ADD  CONSTRAINT [FK_ORDER_USER] FOREIGN KEY([UserID])
REFERENCES [dbo].[USER] ([UserID])
GO
ALTER TABLE [dbo].[ORDER] CHECK CONSTRAINT [FK_ORDER_USER]
GO
ALTER TABLE [dbo].[ORDER_DETAIL]  WITH CHECK ADD  CONSTRAINT [FK_ORDER_DETAIL_ORDER] FOREIGN KEY([OrderID])
REFERENCES [dbo].[ORDER] ([OrderID])
GO
ALTER TABLE [dbo].[ORDER_DETAIL] CHECK CONSTRAINT [FK_ORDER_DETAIL_ORDER]
GO
ALTER TABLE [dbo].[ORDER_DETAIL]  WITH CHECK ADD  CONSTRAINT [FK_ORDER_DETAIL_VARIANT] FOREIGN KEY([VariantID])
REFERENCES [dbo].[PRODUCT_VARIANT] ([VariantID])
GO
ALTER TABLE [dbo].[ORDER_DETAIL] CHECK CONSTRAINT [FK_ORDER_DETAIL_VARIANT]
GO
ALTER TABLE [dbo].[ORDER_STATUS_HISTORY]  WITH CHECK ADD  CONSTRAINT [FK_ORDER_STATUS_HISTORY_ORDER] FOREIGN KEY([OrderID])
REFERENCES [dbo].[ORDER] ([OrderID])
GO
ALTER TABLE [dbo].[ORDER_STATUS_HISTORY] CHECK CONSTRAINT [FK_ORDER_STATUS_HISTORY_ORDER]
GO
ALTER TABLE [dbo].[ORDER_STATUS_HISTORY]  WITH CHECK ADD  CONSTRAINT [FK_ORDER_STATUS_HISTORY_USER] FOREIGN KEY([UpdateBy])
REFERENCES [dbo].[USER] ([UserID])
GO
ALTER TABLE [dbo].[ORDER_STATUS_HISTORY] CHECK CONSTRAINT [FK_ORDER_STATUS_HISTORY_USER]
GO
ALTER TABLE [dbo].[PASSWORD_RESET_TOKEN]  WITH CHECK ADD  CONSTRAINT [FK_PASSWORD_RESET_TOKEN_USER] FOREIGN KEY([UserID])
REFERENCES [dbo].[USER] ([UserID])
GO
ALTER TABLE [dbo].[PASSWORD_RESET_TOKEN] CHECK CONSTRAINT [FK_PASSWORD_RESET_TOKEN_USER]
GO
ALTER TABLE [dbo].[PAYMENT]  WITH CHECK ADD  CONSTRAINT [FK_PAYMENT_ORDER] FOREIGN KEY([OrderID])
REFERENCES [dbo].[ORDER] ([OrderID])
GO
ALTER TABLE [dbo].[PAYMENT] CHECK CONSTRAINT [FK_PAYMENT_ORDER]
GO
ALTER TABLE [dbo].[PRODUCT]  WITH CHECK ADD  CONSTRAINT [FK_PRODUCT_CATEGORY] FOREIGN KEY([CategoryID])
REFERENCES [dbo].[CATEGORY] ([CategoryID])
GO
ALTER TABLE [dbo].[PRODUCT] CHECK CONSTRAINT [FK_PRODUCT_CATEGORY]
GO
ALTER TABLE [dbo].[PRODUCT]  WITH CHECK ADD  CONSTRAINT [FK_PRODUCT_DISCOUNT] FOREIGN KEY([DiscountID])
REFERENCES [dbo].[DISCOUNT] ([DiscountID])
GO
ALTER TABLE [dbo].[PRODUCT] CHECK CONSTRAINT [FK_PRODUCT_DISCOUNT]
GO
ALTER TABLE [dbo].[PRODUCT_IMAGE]  WITH CHECK ADD  CONSTRAINT [FK_PRODUCT_IMAGE_PRODUCT] FOREIGN KEY([ProductID])
REFERENCES [dbo].[PRODUCT] ([ProductID])
GO
ALTER TABLE [dbo].[PRODUCT_IMAGE] CHECK CONSTRAINT [FK_PRODUCT_IMAGE_PRODUCT]
GO
ALTER TABLE [dbo].[PRODUCT_IMAGE]  WITH CHECK ADD  CONSTRAINT [FK_ProductImage_ProductVariant] FOREIGN KEY([VariantID])
REFERENCES [dbo].[PRODUCT_VARIANT] ([VariantID])
GO
ALTER TABLE [dbo].[PRODUCT_IMAGE] CHECK CONSTRAINT [FK_ProductImage_ProductVariant]
GO
ALTER TABLE [dbo].[PRODUCT_VARIANT]  WITH CHECK ADD  CONSTRAINT [FK_PRODUCT_VARIANT_COLOR] FOREIGN KEY([ColorID])
REFERENCES [dbo].[COLOR] ([ColorID])
GO
ALTER TABLE [dbo].[PRODUCT_VARIANT] CHECK CONSTRAINT [FK_PRODUCT_VARIANT_COLOR]
GO
ALTER TABLE [dbo].[PRODUCT_VARIANT]  WITH CHECK ADD  CONSTRAINT [FK_PRODUCT_VARIANT_PRODUCT] FOREIGN KEY([ProductID])
REFERENCES [dbo].[PRODUCT] ([ProductID])
GO
ALTER TABLE [dbo].[PRODUCT_VARIANT] CHECK CONSTRAINT [FK_PRODUCT_VARIANT_PRODUCT]
GO
ALTER TABLE [dbo].[PRODUCT_VARIANT]  WITH CHECK ADD  CONSTRAINT [FK_PRODUCT_VARIANT_SIZE] FOREIGN KEY([SizeID])
REFERENCES [dbo].[SIZE] ([SizeID])
GO
ALTER TABLE [dbo].[PRODUCT_VARIANT] CHECK CONSTRAINT [FK_PRODUCT_VARIANT_SIZE]
GO
ALTER TABLE [dbo].[REVIEW]  WITH CHECK ADD  CONSTRAINT [FK_REVIEW_ORDER_DETAIL] FOREIGN KEY([OrderDetailID])
REFERENCES [dbo].[ORDER_DETAIL] ([OrderDetailID])
GO
ALTER TABLE [dbo].[REVIEW] CHECK CONSTRAINT [FK_REVIEW_ORDER_DETAIL]
GO
ALTER TABLE [dbo].[REVIEW]  WITH CHECK ADD  CONSTRAINT [FK_REVIEW_PRODUCT] FOREIGN KEY([ProductID])
REFERENCES [dbo].[PRODUCT] ([ProductID])
GO
ALTER TABLE [dbo].[REVIEW] CHECK CONSTRAINT [FK_REVIEW_PRODUCT]
GO
ALTER TABLE [dbo].[REVIEW]  WITH CHECK ADD  CONSTRAINT [FK_REVIEW_USER] FOREIGN KEY([UserID])
REFERENCES [dbo].[USER] ([UserID])
GO
ALTER TABLE [dbo].[REVIEW] CHECK CONSTRAINT [FK_REVIEW_USER]
GO
ALTER TABLE [dbo].[USER]  WITH CHECK ADD  CONSTRAINT [FK_USER_ROLE] FOREIGN KEY([RoleID])
REFERENCES [dbo].[ROLE] ([RoleID])
GO
ALTER TABLE [dbo].[USER] CHECK CONSTRAINT [FK_USER_ROLE]
GO
ALTER TABLE [dbo].[CART]  WITH CHECK ADD  CONSTRAINT [CK_CART_Owner] CHECK  (([UserID] IS NOT NULL OR [SessionToken] IS NOT NULL))
GO
ALTER TABLE [dbo].[CART] CHECK CONSTRAINT [CK_CART_Owner]
GO
ALTER TABLE [dbo].[CART]  WITH CHECK ADD  CONSTRAINT [CK_CART_Status] CHECK  (([Status]='ABANDONED' OR [Status]='CONVERTED' OR [Status]='ACTIVE'))
GO
ALTER TABLE [dbo].[CART] CHECK CONSTRAINT [CK_CART_Status]
GO
ALTER TABLE [dbo].[CART_ITEM]  WITH CHECK ADD  CONSTRAINT [CK_CART_ITEM_Quantity] CHECK  (([Quantity]>(0)))
GO
ALTER TABLE [dbo].[CART_ITEM] CHECK CONSTRAINT [CK_CART_ITEM_Quantity]
GO
ALTER TABLE [dbo].[CATEGORY]  WITH CHECK ADD  CONSTRAINT [CK_CATEGORY_NotSelfParent] CHECK  (([ParentCategoryID] IS NULL OR [ParentCategoryID]<>[CategoryID]))
GO
ALTER TABLE [dbo].[CATEGORY] CHECK CONSTRAINT [CK_CATEGORY_NotSelfParent]
GO
ALTER TABLE [dbo].[CATEGORY]  WITH CHECK ADD  CONSTRAINT [CK_CATEGORY_Status] CHECK  (([Status]='INACTIVE' OR [Status]='ACTIVE'))
GO
ALTER TABLE [dbo].[CATEGORY] CHECK CONSTRAINT [CK_CATEGORY_Status]
GO
ALTER TABLE [dbo].[DISCOUNT]  WITH CHECK ADD  CONSTRAINT [CK_DISCOUNT_Dates] CHECK  (([EndDate]>=[StartDate]))
GO
ALTER TABLE [dbo].[DISCOUNT] CHECK CONSTRAINT [CK_DISCOUNT_Dates]
GO
ALTER TABLE [dbo].[DISCOUNT]  WITH CHECK ADD  CONSTRAINT [CK_DISCOUNT_MaxAmount] CHECK  (([MaxDiscountAmount] IS NULL OR [MaxDiscountAmount]>(0)))
GO
ALTER TABLE [dbo].[DISCOUNT] CHECK CONSTRAINT [CK_DISCOUNT_MaxAmount]
GO
ALTER TABLE [dbo].[DISCOUNT]  WITH CHECK ADD  CONSTRAINT [CK_DISCOUNT_Status] CHECK  (([Status]='EXPIRED' OR [Status]='INACTIVE' OR [Status]='ACTIVE'))
GO
ALTER TABLE [dbo].[DISCOUNT] CHECK CONSTRAINT [CK_DISCOUNT_Status]
GO
ALTER TABLE [dbo].[DISCOUNT]  WITH CHECK ADD  CONSTRAINT [CK_DISCOUNT_Type] CHECK  (([DiscountType]='FIXED_AMOUNT' OR [DiscountType]='PERCENTAGE'))
GO
ALTER TABLE [dbo].[DISCOUNT] CHECK CONSTRAINT [CK_DISCOUNT_Type]
GO
ALTER TABLE [dbo].[DISCOUNT]  WITH CHECK ADD  CONSTRAINT [CK_DISCOUNT_Value] CHECK  (([DiscountValue]>(0)))
GO
ALTER TABLE [dbo].[DISCOUNT] CHECK CONSTRAINT [CK_DISCOUNT_Value]
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT]  WITH CHECK ADD  CONSTRAINT [CK_IMPORT_RECEIPT_Status] CHECK  (([Status]='CANCELLED' OR [Status]='CONFIRMED' OR [Status]='DRAFT'))
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT] CHECK CONSTRAINT [CK_IMPORT_RECEIPT_Status]
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT]  WITH CHECK ADD  CONSTRAINT [CK_IMPORT_RECEIPT_TotalAmount] CHECK  (([TotalAmount]>=(0)))
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT] CHECK CONSTRAINT [CK_IMPORT_RECEIPT_TotalAmount]
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT_DETAIL]  WITH CHECK ADD  CONSTRAINT [CK_IMPORT_RECEIPT_DETAIL_Amounts] CHECK  (([UnitCost]>=(0) AND [SubTotal]>=(0)))
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT_DETAIL] CHECK CONSTRAINT [CK_IMPORT_RECEIPT_DETAIL_Amounts]
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT_DETAIL]  WITH CHECK ADD  CONSTRAINT [CK_IMPORT_RECEIPT_DETAIL_Quantity] CHECK  (([Quantity]>(0)))
GO
ALTER TABLE [dbo].[IMPORT_RECEIPT_DETAIL] CHECK CONSTRAINT [CK_IMPORT_RECEIPT_DETAIL_Quantity]
GO
ALTER TABLE [dbo].[INVENTORY]  WITH CHECK ADD  CONSTRAINT [CK_INVENTORY_Quantities] CHECK  (([Quantity]>=(0) AND [ReservedQuantity]>=(0) AND [ReservedQuantity]<=[Quantity]))
GO
ALTER TABLE [dbo].[INVENTORY] CHECK CONSTRAINT [CK_INVENTORY_Quantities]
GO
ALTER TABLE [dbo].[INVENTORY_TRANSACTION]  WITH CHECK ADD  CONSTRAINT [CK_INVENTORY_TRANSACTION_Quantity] CHECK  (([Quantity]>(0)))
GO
ALTER TABLE [dbo].[INVENTORY_TRANSACTION] CHECK CONSTRAINT [CK_INVENTORY_TRANSACTION_Quantity]
GO
ALTER TABLE [dbo].[INVENTORY_TRANSACTION]  WITH CHECK ADD  CONSTRAINT [CK_INVENTORY_TRANSACTION_Type] CHECK  (([TransactionType]='RELEASE' OR [TransactionType]='RESERVE' OR [TransactionType]='ADJUSTMENT' OR [TransactionType]='RETURN' OR [TransactionType]='SALE' OR [TransactionType]='IMPORT'))
GO
ALTER TABLE [dbo].[INVENTORY_TRANSACTION] CHECK CONSTRAINT [CK_INVENTORY_TRANSACTION_Type]
GO
ALTER TABLE [dbo].[ORDER]  WITH CHECK ADD  CONSTRAINT [CK_ORDER_Amounts] CHECK  (([TotalAmount]>=(0) AND [ShippingFee]>=(0) AND [FinalAmount]>=(0)))
GO
ALTER TABLE [dbo].[ORDER] CHECK CONSTRAINT [CK_ORDER_Amounts]
GO
ALTER TABLE [dbo].[ORDER]  WITH CHECK ADD  CONSTRAINT [CK_ORDER_Status] CHECK  (([OrderStatus]='TROUBLESHOOTING' OR [OrderStatus]='RETURNED' OR [OrderStatus]='CANCELLED' OR [OrderStatus]='PACKING COMPLETE' OR [OrderStatus]='SHIPPED' OR [OrderStatus]='CONFIRMED' OR [OrderStatus]='PENDING'))
GO
ALTER TABLE [dbo].[ORDER] CHECK CONSTRAINT [CK_ORDER_Status]
GO
ALTER TABLE [dbo].[ORDER_DETAIL]  WITH CHECK ADD  CONSTRAINT [CK_ORDER_DETAIL_Amounts] CHECK  (([UnitPrice]>=(0) AND [DiscountAmount]>=(0) AND [SubTotal]>=(0)))
GO
ALTER TABLE [dbo].[ORDER_DETAIL] CHECK CONSTRAINT [CK_ORDER_DETAIL_Amounts]
GO
ALTER TABLE [dbo].[ORDER_DETAIL]  WITH CHECK ADD  CONSTRAINT [CK_ORDER_DETAIL_Quantity] CHECK  (([Quantity]>(0)))
GO
ALTER TABLE [dbo].[ORDER_DETAIL] CHECK CONSTRAINT [CK_ORDER_DETAIL_Quantity]
GO
ALTER TABLE [dbo].[PAYMENT]  WITH CHECK ADD  CONSTRAINT [CK_PAYMENT_Amount] CHECK  (([Amount]>=(0)))
GO
ALTER TABLE [dbo].[PAYMENT] CHECK CONSTRAINT [CK_PAYMENT_Amount]
GO
ALTER TABLE [dbo].[PAYMENT]  WITH CHECK ADD  CONSTRAINT [CK_PAYMENT_Method] CHECK  (([PaymentMethod]='E_WALLET' OR [PaymentMethod]='CREDIT_CARD' OR [PaymentMethod]='BANK_TRANSFER' OR [PaymentMethod]='COD'))
GO
ALTER TABLE [dbo].[PAYMENT] CHECK CONSTRAINT [CK_PAYMENT_Method]
GO
ALTER TABLE [dbo].[PAYMENT]  WITH CHECK ADD  CONSTRAINT [CK_PAYMENT_Status] CHECK  (([PaymentStatus]='REFUNDED' OR [PaymentStatus]='FAILED' OR [PaymentStatus]='SUCCESS' OR [PaymentStatus]='PENDING'))
GO
ALTER TABLE [dbo].[PAYMENT] CHECK CONSTRAINT [CK_PAYMENT_Status]
GO
ALTER TABLE [dbo].[PRODUCT]  WITH CHECK ADD  CONSTRAINT [CK_PRODUCT_BasePrice] CHECK  (([BasePrice]>=(0)))
GO
ALTER TABLE [dbo].[PRODUCT] CHECK CONSTRAINT [CK_PRODUCT_BasePrice]
GO
ALTER TABLE [dbo].[PRODUCT]  WITH CHECK ADD  CONSTRAINT [CK_PRODUCT_Status] CHECK  (([Status]='DRAFT' OR [Status]='INACTIVE' OR [Status]='ACTIVE'))
GO
ALTER TABLE [dbo].[PRODUCT] CHECK CONSTRAINT [CK_PRODUCT_Status]
GO
ALTER TABLE [dbo].[PRODUCT_VARIANT]  WITH CHECK ADD  CONSTRAINT [CK_PRODUCT_VARIANT_Price] CHECK  (([Price]>=(0)))
GO
ALTER TABLE [dbo].[PRODUCT_VARIANT] CHECK CONSTRAINT [CK_PRODUCT_VARIANT_Price]
GO
ALTER TABLE [dbo].[PRODUCT_VARIANT]  WITH CHECK ADD  CONSTRAINT [CK_PRODUCT_VARIANT_Status] CHECK  (([Status]='INACTIVE' OR [Status]='ACTIVE'))
GO
ALTER TABLE [dbo].[PRODUCT_VARIANT] CHECK CONSTRAINT [CK_PRODUCT_VARIANT_Status]
GO
ALTER TABLE [dbo].[REVIEW]  WITH CHECK ADD  CONSTRAINT [CK_REVIEW_Rating] CHECK  (([Rating]>=(1) AND [Rating]<=(5)))
GO
ALTER TABLE [dbo].[REVIEW] CHECK CONSTRAINT [CK_REVIEW_Rating]
GO
ALTER TABLE [dbo].[REVIEW]  WITH CHECK ADD  CONSTRAINT [CK_REVIEW_Status] CHECK  (([Status]='HIDDEN' OR [Status]='VISIBLE' OR [Status]='PENDING'))
GO
ALTER TABLE [dbo].[REVIEW] CHECK CONSTRAINT [CK_REVIEW_Status]
GO
ALTER TABLE [dbo].[USER]  WITH CHECK ADD  CONSTRAINT [CK_USER_Status] CHECK  (([Status]='LOCKED' OR [Status]='INACTIVE' OR [Status]='ACTIVE'))
GO
ALTER TABLE [dbo].[USER] CHECK CONSTRAINT [CK_USER_Status]
GO
USE [master]
GO
ALTER DATABASE [FashionStoreDB] SET  READ_WRITE 
GO

-- Cap nhat rang buoc va gia tri trang thai don hang.
USE [FashionStoreDB]
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;

IF EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE name = N'CK_ORDER_Status' AND parent_object_id = OBJECT_ID(N'dbo.[ORDER]')
)
    ALTER TABLE dbo.[ORDER] DROP CONSTRAINT CK_ORDER_Status;

UPDATE dbo.[ORDER]
SET OrderStatus = CASE OrderStatus
    WHEN 'PREPARING' THEN 'PACKING COMPLETE'
    WHEN 'SHIPPING' THEN 'SHIPPED'
    WHEN 'COMPLETED' THEN 'SHIPPED'
    ELSE OrderStatus
END
WHERE OrderStatus IN ('PREPARING', 'SHIPPING', 'COMPLETED');

UPDATE dbo.ORDER_STATUS_HISTORY
SET Status = CASE Status
    WHEN 'PREPARING' THEN 'PACKING COMPLETE'
    WHEN 'SHIPPING' THEN 'SHIPPED'
    WHEN 'COMPLETED' THEN 'SHIPPED'
    ELSE Status
END
WHERE Status IN ('PREPARING', 'SHIPPING', 'COMPLETED');

ALTER TABLE dbo.[ORDER] WITH CHECK ADD CONSTRAINT CK_ORDER_Status CHECK (
    [OrderStatus] IN ('PENDING', 'CONFIRMED', 'PACKING COMPLETE', 'SHIPPED',
                      'CANCELLED', 'RETURNED', 'TROUBLESHOOTING')
);

COMMIT TRANSACTION;

-- Phan SQL tuy chon: gan role STAFF sau khi da dang ky tai khoan.
-- Thay email mau bang email that, sau do bo comment va chay rieng phan nay trong SSMS.
/*
-- Đăng ký tài khoản tại /register trước, sau đó điền email và chạy script này.
-- Không đặt mật khẩu trực tiếp trong SQL; ứng dụng sẽ băm mật khẩu bằng BCrypt.
SET XACT_ABORT ON;
BEGIN TRANSACTION;

DECLARE @StaffEmail NVARCHAR(255) = N'REPLACE_WITH_STAFF_EMAIL';

IF NOT EXISTS (SELECT 1 FROM [USER] WHERE email = @StaffEmail)
BEGIN
    ROLLBACK TRANSACTION;
    THROW 50001, N'Không tìm thấy tài khoản. Hãy đăng ký tài khoản trước và kiểm tra email.', 1;
END;

IF NOT EXISTS (SELECT 1 FROM ROLE WHERE roleName = N'STAFF')
BEGIN
    INSERT INTO ROLE (roleName, description)
    VALUES (N'STAFF', N'Nhân viên: quản lý đơn hàng, nhập hàng, tồn kho và vận hành');
END;

UPDATE [USER]
SET roleId = (SELECT roleId FROM ROLE WHERE roleName = N'STAFF')
WHERE email = @StaffEmail;

COMMIT TRANSACTION;

SELECT u.userId, u.fullName, u.email, r.roleName
FROM [USER] u
JOIN ROLE r ON r.roleId = u.roleId
WHERE u.email = @StaffEmail;

*/
