# Database

A bean is the coffee itself. A purchase is one time you bought it, so buying the same coffee again adds a purchase, not another bean. A recipe is one way you brewed a purchase.

## Schema

### Beans
| Column     | Type    | Notes                              |
| ---------- | ------- | ---------------------------------- |
| beanId     | integer | unique identifier                  |
| brand      | text    |                                    |
| product    | text    |                                    |
| roastLevel | text    | nullable; e.g. light, medium, dark |

`(brand, product)` has a UNIQUE constraint that ignores letter case, so each coffee is stored once.

### Purchases
| Column        | Type    | Notes                 |
| ------------- | ------- | --------------------- |
| purchaseId    | integer | unique identifier     |
| beanId        | integer | links to Beans.beanId |
| purchasedDate | text    | YYYY-MM-DD            |
| roastedDate   | text    | nullable; YYYY-MM-DD  |
| rating        | integer | nullable; 0–10        |

Each purchase has its own rating, so different bags of the same coffee can score differently.

### Notes
| Column | Type    | Notes                       |
| ------ | ------- | --------------------------- |
| noteId | integer | unique identifier           |
| beanId | integer | links to Beans.beanId       |
| tag    | text    | e.g. "chocolate", "caramel" |

`(beanId, tag)` has a UNIQUE constraint — duplicate tags per bean are rejected at the DB level.

### Recipes
| Column       | Type    | Notes                         |
| ------------ | ------- | ----------------------------- |
| recipeId     | integer | unique identifier             |
| purchaseId   | integer | links to Purchases.purchaseId |
| grindSize    | real    | grinder setting, e.g. 10.5    |
| temperatureC | real    | nullable; water temp in °C    |
| gramsIn      | real    | nullable; ground coffee used  |
| gramsOut     | real    | nullable; brewed coffee made  |
| seconds      | integer | nullable; brew time           |

A purchase can have many recipes.

All FK columns cascade on delete: deleting a bean also deletes its purchases and notes, and deleting a purchase also deletes its recipes.

## Example Query

Get every coffee with how often it was bought and its average rating:

```sql
SELECT
    Beans.brand,
    Beans.product,
    COUNT(Purchases.purchaseId) AS timesBought,
    AVG(Purchases.rating) AS averageRating
FROM Beans
LEFT JOIN Purchases ON Purchases.beanId = Beans.beanId
GROUP BY Beans.beanId;
```

`AVG` skips purchases that have no rating.
