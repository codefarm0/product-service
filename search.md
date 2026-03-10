
## 🔍 Keyword Search – Products API

### Endpoint

```
GET /products/search/keyword?q={keyword}
```

### Example

```
GET /products/search/keyword?q=headphones
```

---

## 📌 Purpose

The **Keyword Search** endpoint enables users to search products using free-text keywords (for example: product name, description, or category).
This feature is designed to be:

* **Deterministic** – same input always produces the same output
* **Fast** – optimized for read-heavy workloads
* **Resilient** – includes a fallback mechanism when FULLTEXT search is unavailable

---

## 🧠 Search Strategy Overview

The search implementation uses a **two-level strategy**:

1. **Primary:** MySQL FULLTEXT search (fast & scalable)
2. **Fallback:** SQL `LIKE` query (guaranteed availability)

This ensures the API works reliably across different MySQL configurations and environments.

---

## 🚀 Primary Search: MySQL FULLTEXT

### How it Works

* Uses MySQL’s `FULLTEXT` index on selected columns.
* Performs a relevance-based search using natural language mode.

### Indexed Columns (example)

* `title`
* `description`
* `category`

```sql
FULLTEXT(title, description, category)
```

### enable full text search

```sql
ALTER TABLE products 
ADD FULLTEXT INDEX idx_products_title_desc (title, description);
```

### verify indexes

```sql
SHOW INDEX FROM products;
```

### Query Example

```sql
SELECT *
FROM products
WHERE MATCH(title, description, category)
AGAINST (? IN NATURAL LANGUAGE MODE);
```

### Why FULLTEXT?

* Much faster than `LIKE '%keyword%'` for large datasets
* Uses inverted indexes internally
* Provides relevance scoring

### Limitations

* Requires MySQL InnoDB with FULLTEXT support
* Minimum word length applies (default: 3–4 characters)
* Stop words may be ignored

---

## 🔄 Fallback Search: SQL LIKE

If FULLTEXT search is unavailable (or returns no results), the system automatically falls back to a `LIKE`-based search.

### Query Example

```sql
SELECT *
FROM products
WHERE title       LIKE %?%
   OR description LIKE %?%
   OR category    LIKE %?%;
```

### Why Fallback?

* Works on **any** MySQL version
* No special indexing required
* Guarantees search functionality in constrained environments

### Trade-offs

* Slower for large tables
* No relevance ranking
* Full table scan in worst cases

---

## ⚙️ Deterministic Behavior

The search is deterministic because:

* Input keyword is normalized (trimmed, lowercased)
* Query logic is fixed and order-preserving
* Results are sorted consistently (e.g., by `id` or relevance score)

This ensures:

* Same query → same results
* Stable pagination and caching

---

## ⚡ Performance Characteristics

| Mode     | Speed        | Scalability | Accuracy |
| -------- | ------------ | ----------- | -------- |
| FULLTEXT | Very Fast 🚀 | High        | High     |
| LIKE     | Moderate ⚠️  | Low–Medium  | Medium   |

---

## 🛡️ Error Handling & Safety

* Empty or blank keywords are rejected with `400 Bad Request`
* SQL injection-safe (parameterized queries)
* Graceful fallback if FULLTEXT is unsupported

---

## 📦 API Response (Example)

```json
{
  "query": "headphones",
  "count": 3,
  "products": [
    {
      "id": 12,
      "title": "Wireless Bluetooth Headphones",
      "price": 59.99,
      "category": "electronics"
    }
  ]
}
```

---

## ✅ Summary

* **Primary search:** MySQL FULLTEXT for speed and relevance
* **Fallback:** LIKE-based search for compatibility
* **Deterministic:** predictable and stable results
* **Production-ready:** fast, safe, and resilient

This design balances **performance**, **reliability**, and **simplicity**, making it suitable for both development and production environments.

---

If you want, next I can:

* Add **Spring Data JPA / native query code**
* Suggest **indexes + MySQL tuning**
* Write **unit & integration test cases**
* Add **pagination + sorting behavior**
