INSERT INTO management_users (username, organization_id, role_id, password, created_at, updated_at)
SELECT 'platform-admin',
       NULL,
       roles.ID,
       'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJwbGF0Zm9ybS1hZG1pbiIsIm5hbWUiOiJQbGF0Zm9ybSBBZG1pbiIsImFkbWluIjp0cnVlLCJpYXQiOjE1MTYyMzkwMjJ9._AQlXaLA4lAbn8ozphNOIH0s-1xHu2DMTAp-xabGL34',
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
FROM roles
WHERE roles.name = 'PLATFORM_ADMIN';

INSERT INTO management_users (username, organization_id, role_id, password, created_at, updated_at)
SELECT 'gateway-service',
       NULL,
       roles.id,
       'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJnYXRld2F5LXNlcnZpY2UiLCJuYW1lIjoiR2F0ZXdheSBTZXJ2aWNlIiwiYWRtaW4iOnRydWUsImlhdCI6MTUxNjIzOTAyMn0.eCNvQNGv5p_yBs7F8xJBzTJZLkshSTDKDylK9iXq8WI',
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
FROM roles
WHERE roles.name = 'GATEWAY_SERVICE';