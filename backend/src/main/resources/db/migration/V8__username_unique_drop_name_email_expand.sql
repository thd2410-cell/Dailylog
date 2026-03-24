-- username에 UNIQUE 제약조건 추가 (로그인 ID)
ALTER TABLE "users" ADD CONSTRAINT "UQ_USERS_USERNAME" UNIQUE ("username");

-- name 컬럼 삭제 (실명 불필요)
ALTER TABLE "users" DROP COLUMN IF EXISTS "name";

-- email 컬럼 길이 확장 (30 → 100)
ALTER TABLE "users" ALTER COLUMN "email" TYPE VARCHAR(100);
