# ShopEase - Java OOP Online Shopping System

A console-based shopping system (like a small Daraz) with a Customer side and an Admin side.

## How to run

Open a terminal inside this folder, then:

    javac *.java
    java Main

Needs JDK 8 or newer. In an IDE, put all the .java files in one project and run `Main`.

## Demo logins

| Role     | Username | Password |
|----------|----------|----------|
| Admin    | admin    | admin123 |
| Customer | ali      | 1234     |

New customers can register from the main menu.
Coupons to try at checkout: `WELCOME10` (10% off, min Rs. 1,000) and `SAVE20` (20% off, min Rs. 10,000).

## Features

**Products** (32 sample items in 7 categories): brand, description, price, discount, stock,
units sold, average rating and customer reviews.

**Customer**
- Browse all, search (name / brand / category / description), browse by category, price range filter, sort (price, rating, best selling), hot deals
- Product page with details and reviews; add to cart or wishlist from there
- Cart: add, change quantity, remove, empty, free-delivery hint
- Checkout: saved address and phone, coupon code, payment method, order summary
- Wishlist: view, add, remove, move to cart
- Orders: list, details with tracking, cancel (while "Placed"), buy the same items again
- Rate and review products from delivered orders
- Profile: phone, address, change password

**Admin**
- Products: view, details and reviews, add, edit, set discount, restock, delete, low stock alert, delete reviews
- Orders: view all, filter by status, find by number, move forward (Shipped, Delivered) or cancel
- Customers: list with total spent, details and order history, reset password
- Coupons: view, create, activate / deactivate
- Reports: sales summary, best sellers, top rated, sales by category, inventory overview

**Rules built in:** delivery costs Rs. 200 and is free from Rs. 5,000; stock is checked when adding to cart and at checkout;
cancelling an order returns the stock; old orders keep their original prices; only delivered purchases can be reviewed.

**Saved data:** everything is saved to `shopease.dat` when someone logs out or the program exits.
Delete that file to go back to the sample data.

## Classes

| Group            | Files |
|------------------|-------|
| Start and helpers | Main, InputHelper (safe keyboard input), Ui (neat printing), DataStore (save / load) |
| Users            | User (abstract), Customer, Admin |
| Shop data        | Product, Review, CartItem, Cart, OrderItem, Order, Coupon, Shop (holds all lists and the shop logic) |
| Customer screens | CustomerMenu, BrowseMenu, ProductPage, CartMenu, WishlistMenu, OrderMenu, ProfileMenu |
| Admin screens    | AdminMenu, ProductAdminMenu, OrderAdminMenu, CustomerAdminMenu, CouponAdminMenu, ReportMenu |

Suggested reading order: Product, Review, Cart, Order, then User / Customer / Admin, then Shop, then the menus, and Main last.

## OOP concepts used

- Encapsulation: private fields with getters and setters (Product, Order, User)
- Inheritance: Customer and Admin extend User
- Abstraction: User is abstract with abstract methods getRole() and showMenu()
- Polymorphism: user.showMenu(shop) opens the right menu for any kind of user
- Composition: a Customer has a Cart and a wishlist, a Cart has CartItems, a Product has Reviews, an Order has OrderItems
- Serialization: all model classes implement Serializable so the whole shop is saved with one call
