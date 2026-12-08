-- Helps exact-match lookups and ORDER BY on these columns. Does NOT speed up the
-- leading-wildcard LIKE '%term%' used by GET /v1/employees/search — no B-tree index can:
-- a leading wildcard forces a full scan regardless of indexing. A real fix would need
-- MySQL FULLTEXT (ngram parser) + a native query, which H2 can't run the same way and
-- would fork the search path between test and prod — not worth it for this project's scale.
CREATE INDEX idx_employees_first_name ON employees (first_name);
CREATE INDEX idx_employees_middle_name ON employees (middle_name);
CREATE INDEX idx_employees_paternal_last_name ON employees (paternal_last_name);
CREATE INDEX idx_employees_maternal_last_name ON employees (maternal_last_name);
