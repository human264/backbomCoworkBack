use upbit;

-- 1) 관리자 계정 테이블
create table if not exists admin_users (
                                           id            char(36)      primary key,
                                           email         varchar(255)  not null unique,
                                           password_hash varchar(255)  not null,
                                           enabled       boolean       not null,
                                           created_at    datetime      not null,
                                           updated_at    datetime      not null
) engine=InnoDB default charset=utf8mb4;

-- 2) 리프레시 토큰 테이블
create table if not exists refresh_tokens (
                                              id          char(36)      primary key,
                                              admin_id    char(36)      not null,
                                              token_hash  char(64)      not null unique,
                                              expires_at  datetime      not null,
                                              created_at  datetime      not null,
                                              revoked_at  datetime      null,
                                              replaced_by char(36)      null,
                                              user_agent  varchar(512)  null,
                                              ip          varchar(64)   null,
                                              constraint fk_refresh_admin foreign key (admin_id) references admin_users(id)
) engine=InnoDB default charset=utf8mb4;

-- 3) 문서 테이블
create table if not exists documents (
                                         id         varchar(64)   primary key,
                                         title      varchar(512)  not null,
                                         icon       varchar(32)   not null,
                                         parent_id  varchar(64)   null,
                                         content    longtext      not null,
                                         type       varchar(32)   not null,
                                         date       varchar(10)   null,
                                         starred    boolean       not null,
                                         ord        int           not null,
                                         created_at datetime      not null,
                                         updated_at datetime      not null
) engine=InnoDB default charset=utf8mb4;

create index if not exists idx_docs_parent on documents(parent_id);
create index if not exists idx_docs_date   on documents(date);
