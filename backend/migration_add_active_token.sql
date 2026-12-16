-- Migration: Add active_token for Single Active Session
ALTER TABLE siswa ADD COLUMN active_token VARCHAR(255) DEFAULT NULL;
ALTER TABLE admin ADD COLUMN active_token VARCHAR(255) DEFAULT NULL;
