UPDATE users
SET email = 'legacy-' || id::text || '@example.test'
WHERE email IS NULL;