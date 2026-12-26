UPDATE users
SET role = 'CUSTOMER'
WHERE email = 'user@example.com'
  AND role = 'ADMIN';
