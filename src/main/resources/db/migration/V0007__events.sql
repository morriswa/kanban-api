create table work_item_view(
    board_id uuid not null,
    work_item_id int not null,
    primary key (board_id, work_item_id),
    status varchar(32) not null,
    title text,
    description text,
    assigned_to uuid,
    date_created timestamp not null default current_timestamp,
    created_by uuid not null,
    last_updated timestamp not null default current_timestamp
);

create table next_work_item_id(
    board_id uuid primary key,
    work_item_id int not null
);

create table domain_event(
    event_id uuid primary key default pg_catalog.gen_random_uuid(),
    event_domain varchar(16) not null,
    state_id uuid not null,
    event_type varchar(20) not null,
    date_committed timestamp not null default current_timestamp,
    data jsonb not null
);
create table work_item_state(
    state_id uuid primary key default pg_catalog.gen_random_uuid(),
    board_id uuid not null,
    work_item_id int not null
);
