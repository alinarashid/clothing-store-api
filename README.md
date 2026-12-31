# Snip API ✂️

The backend for **Snip**, a fictional online clothing store. It's a REST API built with Java and Spring Boot. Customers can browse products, fill a cart, update their profile and check out. Admins can manage what's in the store.

Built as Capstone 3 for the Year Up United Software pathway.

**Website for this API:** [clothing-store-client](https://github.com/alinarashid/clothing-store-client)

---

## Screenshots

| Store | Cart |
|---|---|
| ![Home page](screenshots/home.png) | ![Cart page](screenshots/cart.png) |

| Checkout in Insomnia | Blocked without a login |
|---|---|
| ![Checkout request](screenshots/checkout.png) | ![401 response](screenshots/unauthorized.png) |

---

## What it does

- **Browse** products and categories, and filter by category, price and color
- **Log in** and get a token that proves who you are
- **Cart:** add items, change quantities, remove one item or clear everything
- **Profile:** view and update your details
- **Checkout:** turn the cart into a saved order
- **Admin only:** add, change and delete products and categories

---

## Who can do what

| | Everyone | Logged in | Admin |
|---|:---:|:---:|:---:|
| Look at products and categories | ✅ | ✅ | ✅ |
| Use a cart, profile and checkout | | ✅ | ✅ |
| Add, change or delete products and categories | | | ✅ |

---

## Endpoints

| Method | URL | What it does |
|---|---|---|
| POST | `/register` | Create an account |
| POST | `/login` | Log in and get a token |
| GET | `/products` | All products, with optional filters |
| GET | `/products/{id}` | One product |
| POST, PUT, DELETE | `/products`, `/products/{id}` | Manage products (admin) |
| GET | `/categories` | All categories |
| GET | `/categories/{id}` | One category |
| GET | `/categories/{id}/products` | Products in a category |
| POST, PUT, DELETE | `/categories`, `/categories/{id}` | Manage categories (admin) |
| GET | `/cart` | Your cart |
| POST | `/cart/products/{id}` | Add one of a product |
| PUT | `/cart/products/{id}` | Set the quantity |
| DELETE | `/cart/products/{id}` | Remove one product |
| DELETE | `/cart` | Clear the cart |
| GET, PUT | `/profile` | View or update your profile |
| POST | `/orders` | Check out |

**Filters can be combined.** This finds black shoes between $50 and $100:

```
GET /products?cat=3&subCategory=Black&minPrice=50&maxPrice=100
```

---

## How it's organized

Each layer has one job and only talks to the next one.

```
Request → Controller → Service → Repository → MySQL
```

| Layer | Job |
|---|---|
| Controller | Takes the request, checks who is asking, sends back the answer |
| Service | Holds the store's rules, like what happens at checkout |
| Repository | Reads and saves data |
| Model | The shape of the data, like a product or an order |

---

## What I built

The starter project came with login and register, the product endpoints, most of the models and the database. I added the rest.

| Part | What I wrote |
|---|---|
| **Categories** | View all, view one, view its products, and add, change or delete as an admin. A missing category returns a 404 |
| **Cart** | View, add, change the quantity, remove one product, and clear. Adding the same product again raises its quantity, and a quantity of 0 removes it |
| **Profile** | View and update the logged-in user's details |
| **Checkout** | Built from scratch: two models, two repositories, a service and a controller. It saves the order and its products, then empties the cart |
| **Unit tests** | One for each bug below |

---

## Bugs I fixed

### 1. Search was leaving products out
- **Problem:** searching for shoes returned 5 results instead of all of them.
- **Cause:** an extra filter only kept featured products.
- **Fix:** I removed `.filter(Product::isFeatured)` from the search in `ProductService`.
- **Test:** `search_shouldReturn_nonFeaturedProductsToo`

### 2. Stock changes weren't saved
- **Problem:** updating a product's stock had no effect.
- **Cause:** the update copied every field except stock.
- **Fix:** I added `existing.setStock(product.getStock())` to the update in `ProductService`.
- **Test:** `update_shouldSave_newStock`

---
## Interesting piece of code: adding to the cart

```java
public ShoppingCart addProduct(int userId, int productId)
{
    // You can't add a product that doesn't exist, so send a 404
    if (productService.getById(productId) == null)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");
    
    // Is this product already in this user's cart? If not, item is null.
    CartItem item = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

    if (item == null)
    {
        // Not there yet, so make a new line. The quantity starts at 1.
        item = new CartItem();
        item.setUserId(userId);
        item.setProductId(productId);
    }
    else
    {
        // Already there, so add 1 instead of making a second line
        item.setQuantity(item.getQuantity() + 1);
    }

    shoppingCartRepository.save(item);
    return getByUserId(userId);
}
```

**Why I like it:** one small question keeps the cart clean. Adding the same hoodie twice gives you one line with a quantity of 2, not two separate lines. It also returns the whole cart, so the website can show the new total right away.

---

## What's next

- See your past orders
- Cancel an order
- Lower the stock when someone checks out, and stop orders for items that are sold out

---

## Run it yourself

**You need:** Java 17, MySQL and IntelliJ.

1. Clone this repo and open it in IntelliJ.
2. Run `database/create_database_clothingstore.sql` in MySQL Workbench. It creates the database with sample products.
3. In the run configuration, set two environment variables: `DB_USERNAME` and `DB_PASSWORD`.
4. Run `ECommerceApplication`.
5. Open `http://localhost:8080/products` to check that it works.

To use the store, run the [website](https://github.com/alinarashid/clothing-store-client) too.

---

## Built with

Java 17 · Spring Boot 4 · Spring Security with JWT · Spring Data JPA · MySQL · Maven · JUnit · Insomnia

---

**Alina Rashid** · [GitHub](https://github.com/alinarashid) · [LinkedIn](https://www.linkedin.com/in/rashid-alina/)

*Snip is a made-up store for a class project. The starter code came from Year Up United.*
