-- 샘플 테이블. 새 프로젝트에서는 이 파일과 sample 패키지를 지우고 시작한다.
create table sample (
    id         bigserial primary key,
    name       varchar(50)    not null,
    amount     numeric(19, 2) not null,
    created_at timestamp      not null,
    updated_at timestamp      not null
);
