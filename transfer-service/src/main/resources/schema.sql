create table if not exists transfers (
    id uuid primary key,
    beneficiary_id uuid not null,
    debit_rib varchar(24) not null,
    amount decimal(19,2) not null,
    description varchar(255) not null,
    created_at timestamp with time zone not null,
    transfer_type varchar(12) not null,
    state varchar(12) not null
);
