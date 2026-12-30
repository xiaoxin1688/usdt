-- FileUploadUtils already includes /profile/ in the returned URL.
-- Repair only the duplicate prefix introduced by FileServiceImpl.
UPDATE sys_user
SET avatar = REPLACE(avatar, '/profile/profile/', '/profile/')
WHERE avatar LIKE '/profile/profile/%';
