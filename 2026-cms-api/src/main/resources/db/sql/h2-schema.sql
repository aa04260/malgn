-- TODO schema
create table contents
(
    id                 bigint primary key auto_increment not null,
    title              varchar(100) not null,
    description        text,
    view_count         bigint not null,
    created_date       timestamp,
    created_by         varchar(50) not null,
    last_modified_date timestamp,
    last_modified_by   varchar(50)
);

create table users
(
    id       bigint primary key auto_increment not null,
    username varchar(50) not null unique,
    password varchar(200) not null,
    role     varchar(20) not null
);