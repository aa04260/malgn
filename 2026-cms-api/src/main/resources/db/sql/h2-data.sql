-- TODO data
-- contents
insert into contents (title, description, view_count, created_date, created_by, last_modified_date, last_modified_by)
values ('첫 번째 콘텐츠', 'CMS API 테스트용 샘플 데이터입니다.', 0, now(), 'seed-admin', null, null);

insert into contents (title, description, view_count, created_date, created_by, last_modified_date, last_modified_by)
values ('두 번째 콘텐츠', '페이징 테스트를 위한 샘플 데이터입니다.', 3, now(), 'seed-user', now(), 'seed-user');


-- users

insert into users (username, password, role)
values ('seed-admin', '$2b$10$Ac3C6.zvmzALCRXgxU.TfORYYPLfKfSXsq1L8cgMaYSYK8YmkxIYq', 'ADMIN');

insert into users (username, password, role)
values ('seed-user', '$2b$10$36aG9LJ0lcykAUI3v4zkouhHJ6r7J1wuJIZHSb62LPcjC./yayYqm', 'USER');