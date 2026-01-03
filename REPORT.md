# Lost & Found Portal — Project Report

## 1. Title
Lost & Found Portal — Centralized Item Recovery for College/Office

## 2. Team
- Member 1: (You) — UI/Matching
- Member 2: (Friend) — DB/Chat/Admin

## 3. Objective & Motivation
To streamline discovery and return of lost items using a simple, transparent and fast workflow.

## 4. Problem Statement
Existing manual processes are slow and fragmented; no centralized visibility, poor matching, and limited accountability.

## 5. Proposed Solution (Overview)
Java Swing GUI + MySQL backend, keyword+category matching, notifications, chat for negotiation, and return verification records.

## 6. Scope
- User auth, report lost/found, browse, search & filters
- Automatic suggestions for matches
- Chat, return verification record
- Admin stats and charts

## 7. System Architecture
- UI: Swing (FlatLaf, MigLayout)
- Services: Matching, Notification, Validation
- Data: JDBC DAO (Users/Items/Matches/Messages/Returns)
- Storage: MySQL, local file system for images/proofs

## 8. Database Design (ERD summary)
See **ERD.md** for tables & relationships.

## 9. Algorithms
- Matching: Tokenization, stop-words removal, Jaccard similarity + category/date boosts.
- Search: LIKE-based keyword filter + structured filters.

## 10. Implementation
- Rounded, modern UI; tabbed dashboard
- Auto-refresh chat using SwingWorker
- Return verification dialog saving photo proof

## 11. Testing
- Manual test cases included in sections: Auth, Item CRUD, Matching, Chat, Return flow, Admin stats

## 12. Results
- Faster reporting; clear audit via returns; discoverability via filters & charts

## 13. Conclusion & Future Work
- Future: TF-IDF, push notifications, role-based admin, cloud storage (S3), email OTP.

## 14. Screenshots (Placeholders)
Add screenshots here after you run the app in your environment.

