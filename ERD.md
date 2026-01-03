# ERD (Logical Overview)

```
Users (id PK, name, email, password_hash, created_at)
Items (id PK, type [LOST|FOUND], name, category, description, location, event_date, image_path, user_id FK->Users.id, is_returned, created_at)
Matches (id PK, lost_item_id FK->Items.id, found_item_id FK->Items.id, score, created_at)
Messages (id PK, lost_item_id, found_item_id, from_user_id FK->Users.id, to_user_id FK->Users.id, content, created_at)
Returns (id PK, item_id FK->Items.id, finder_id FK->Users.id, owner_id FK->Users.id, photo_path, verified_at)
```
Notes:
- Messages are tied to a lost–found pair for context.
- Returns records include both parties for accountability.
