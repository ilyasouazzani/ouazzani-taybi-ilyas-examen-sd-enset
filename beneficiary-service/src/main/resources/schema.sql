create table if not exists beneficiaries (
    id uuid primary key,
    name varchar(120) not null,
    first_name varchar(120) not null,
    rib varchar(24) not null,
    person_type varchar(12) not null
);
