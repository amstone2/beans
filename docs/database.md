# Database

A coffee is one product from one roaster. A bag is one you bought, so buying the same coffee again adds a bag, not another coffee. A recipe is one way you brewed a bag.

## Schema

### Coffees
| Column     | Type    | Notes                              |
| ---------- | ------- | ---------------------------------- |
| coffeeId   | integer | unique identifier                  |
| roaster    | text    |                                    |
| name       | text    |                                    |
| roastLevel | text    | nullable; e.g. light, medium, dark |

`(roaster, name)` has a UNIQUE constraint that ignores letter case, so each coffee is stored once.

### Bags
| Column      | Type    | Notes                     |
| ----------- | ------- | ------------------------- |
| bagId       | integer | unique identifier         |
| coffeeId    | integer | links to Coffees.coffeeId |
| boughtDate  | text    | YYYY-MM-DD                |
| roastedDate | text    | nullable; YYYY-MM-DD      |
| rating      | integer | nullable; 0–10            |

Each bag has its own rating, so different bags of the same coffee can score differently.

### FlavorNotes
| Column       | Type    | Notes                       |
| ------------ | ------- | --------------------------- |
| flavorNoteId | integer | unique identifier           |
| coffeeId     | integer | links to Coffees.coffeeId   |
| flavor       | text    | e.g. "chocolate", "caramel" |

`(coffeeId, flavor)` has a UNIQUE constraint — duplicate flavors per coffee are rejected at the DB level.

### Recipes
| Column       | Type    | Notes                        |
| ------------ | ------- | ---------------------------- |
| recipeId     | integer | unique identifier            |
| bagId        | integer | links to Bags.bagId          |
| grindSize    | real    | grinder setting, e.g. 10.5   |
| temperatureC | real    | nullable; water temp in °C   |
| gramsIn      | real    | nullable; ground coffee used |
| gramsOut     | real    | nullable; brewed coffee made |
| seconds      | integer | nullable; brew time          |

A bag can have many recipes.

All FK columns cascade on delete: deleting a coffee also deletes its bags and flavor notes, and deleting a bag also deletes its recipes.

## Example Query

Get every coffee with how often it was bought and its average rating:

```sql
SELECT
    Coffees.roaster,
    Coffees.name,
    COUNT(Bags.bagId) AS timesBought,
    AVG(Bags.rating) AS averageRating
FROM Coffees
LEFT JOIN Bags ON Bags.coffeeId = Coffees.coffeeId
GROUP BY Coffees.coffeeId;
```

`AVG` skips bags that have no rating.
